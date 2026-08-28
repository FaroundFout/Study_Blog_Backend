package com.example.studyblog.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.example.studyblog.common.config.JwtProperties;
import com.example.studyblog.common.config.MybatisPlusMetaObjectHandler;
import com.example.studyblog.common.context.LoginUserContext;
import com.example.studyblog.common.context.UserSession;
import com.example.studyblog.common.exception.BusinessException;
import com.example.studyblog.common.exception.UnauthorizedException;
import com.example.studyblog.common.interceptor.AuthInterceptor;
import com.example.studyblog.common.util.JwtUtil;
import com.example.studyblog.dto.auth.ChangePasswordRequest;
import com.example.studyblog.dto.auth.LoginRequest;
import com.example.studyblog.mapper.SysUserMapper;
import com.example.studyblog.mapper.SysUserRefreshTokenMapper;
import com.example.studyblog.service.impl.AuthServiceImpl;
import com.example.studyblog.vo.auth.AuthSessionResult;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

// Real Spring transactions and MyBatis SQL against an isolated, in-memory database.
@SpringJUnitConfig(AuthSessionTest.TestConfig.class)
class AuthSessionTest {
    private static final String OLD_PASSWORD = "Before-change-123!";
    private static final String NEW_PASSWORD = "After-change-456!";

    @Autowired AuthService auth;
    @Autowired AuthInterceptor interceptor;
    @Autowired DataSource dataSource;
    @Autowired PasswordEncoder encoder;
    @Autowired PlatformTransactionManager transactionManager;
    private JdbcTemplate jdbc;

    @BeforeEach
    void initializeDatabase() {
        jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("DROP TABLE IF EXISTS sys_user_refresh_token");
        jdbc.execute("DROP TABLE IF EXISTS sys_user");
        jdbc.execute("""
                CREATE TABLE sys_user (
                  id BIGINT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(100) UNIQUE,
                  password VARCHAR(255), nickname VARCHAR(100), role VARCHAR(30),
                  avatar VARCHAR(255), status INT, is_deleted INT DEFAULT 0,
                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)
                """);
        jdbc.execute("""
                CREATE TABLE sys_user_refresh_token (
                  id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT, token_id VARCHAR(64) UNIQUE,
                  family_id VARCHAR(64), token_hash VARCHAR(255), expires_at TIMESTAMP,
                  last_used_at TIMESTAMP, revoked_at TIMESTAMP, revoke_reason VARCHAR(64),
                  replaced_by_token_id VARCHAR(64), user_agent VARCHAR(255), ip_address VARCHAR(64),
                  is_deleted INT DEFAULT 0, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)
                """);
        for (long id = 1; id <= 2; id++) {
            jdbc.update("INSERT INTO sys_user(id,username,password,status,role) VALUES (?,?,?,?,?)",
                    id, "admin" + id, encoder.encode(OLD_PASSWORD), 1, "ADMIN");
        }
        LoginUserContext.set(new UserSession(1L, "admin1", "ADMIN"));
    }

    @AfterEach
    void clearContext() {
        LoginUserContext.clear();
    }

    @Test
    void passwordChangeRevokesEveryDeviceButNotOtherUsers() {
        AuthSessionResult first = login("admin1", OLD_PASSWORD);
        AuthSessionResult second = login("admin1", OLD_PASSWORD);
        AuthSessionResult otherUser = login("admin2", OLD_PASSWORD);

        auth.changePassword(passwordChange(), null, first.refreshToken());

        assertEquals(0L, activeSessions(1L));
        assertEquals(1L, activeSessions(2L));
        assertEquals(2L, jdbc.queryForObject(
                "SELECT COUNT(*) FROM sys_user_refresh_token WHERE user_id=1 AND revoke_reason='PASSWORD_CHANGED'", Long.class));
        for (AuthSessionResult oldSession : new AuthSessionResult[]{first, second}) {
            MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/admin/auth/me");
            request.addHeader("Authorization", "Bearer " + oldSession.loginInfo().getToken());
            assertThrows(UnauthorizedException.class,
                    () -> interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
            assertThrows(UnauthorizedException.class,
                    () -> auth.refresh(oldSession.refreshToken(), "127.0.0.1", "test"));
        }
        assertNotNull(auth.refresh(otherUser.refreshToken(), "127.0.0.1", "test"));
        assertThrows(BusinessException.class, () -> login("admin1", OLD_PASSWORD));
        assertNotNull(login("admin1", NEW_PASSWORD));
    }

    @Test
    void wrongOldPasswordDoesNotRevokeSessions() {
        AuthSessionResult session = login("admin1", OLD_PASSWORD);
        ChangePasswordRequest request = passwordChange();
        request.setOldPassword("wrong-password");
        assertThrows(BusinessException.class, () -> auth.changePassword(request, null, session.refreshToken()));
        assertEquals(1L, activeSessions(1L));
        assertTrue(encoder.matches(OLD_PASSWORD, storedPassword()));
    }

    @Test
    void failedRevocationRollsBackPasswordUpdate() {
        AuthSessionResult session = login("admin1", OLD_PASSWORD);
        jdbc.execute("ALTER TABLE sys_user_refresh_token ADD CONSTRAINT reject_password_revocation "
                + "CHECK (revoke_reason IS NULL OR revoke_reason <> 'PASSWORD_CHANGED')");
        assertThrows(DataAccessException.class,
                () -> auth.changePassword(passwordChange(), null, session.refreshToken()));
        assertTrue(encoder.matches(OLD_PASSWORD, storedPassword()));
        assertEquals(1L, activeSessions(1L));
    }

    @Test
    void refreshWaitingForPasswordChangeCannotCreateAnotherSession() throws Exception {
        AuthSessionResult session = login("admin1", OLD_PASSWORD);
        assertIssuanceWaitsForPasswordChange(() -> auth.refresh(session.refreshToken(), "127.0.0.1", "test"),
                UnauthorizedException.class);
    }

    @Test
    void oldPasswordLoginWaitingForPasswordChangeIsRejected() throws Exception {
        assertIssuanceWaitsForPasswordChange(() -> login("admin1", OLD_PASSWORD), BusinessException.class);
    }

    @Test
    void replayRevocationIsCommittedDespiteUnauthorizedResponse() {
        AuthSessionResult oldSession = login("admin1", OLD_PASSWORD);
        auth.refresh(oldSession.refreshToken(), "127.0.0.1", "test");
        assertThrows(UnauthorizedException.class,
                () -> auth.refresh(oldSession.refreshToken(), "127.0.0.1", "test"));
        assertEquals(0L, activeSessions(1L));
    }

    private void assertIssuanceWaitsForPasswordChange(Callable<AuthSessionResult> issuance,
                                                      Class<? extends Throwable> expected) throws Exception {
        ExecutorService worker = Executors.newSingleThreadExecutor();
        try {
            Future<AuthSessionResult> blocked = new TransactionTemplate(transactionManager).execute(status -> {
                jdbc.queryForObject("SELECT id FROM sys_user WHERE id=1 FOR UPDATE", Long.class);
                CountDownLatch started = new CountDownLatch(1);
                Future<AuthSessionResult> future = worker.submit(() -> {
                    started.countDown();
                    return issuance.call();
                });
                try {
                    assertTrue(started.await(3, TimeUnit.SECONDS));
                    assertThrows(TimeoutException.class, () -> future.get(500, TimeUnit.MILLISECONDS));
                    auth.changePassword(passwordChange(), null, null);
                    return future;
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(ex);
                }
            });
            ExecutionException failure = assertThrows(ExecutionException.class,
                    () -> blocked.get(5, TimeUnit.SECONDS));
            assertInstanceOf(expected, failure.getCause());
            assertEquals(0L, activeSessions(1L));
        } finally {
            worker.shutdownNow();
            assertTrue(worker.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    private AuthSessionResult login(String username, String password) {
        LoginRequest request = new LoginRequest();
        request.setUsername(username);
        request.setPassword(password);
        return auth.login(request, "127.0.0.1", "test");
    }

    private ChangePasswordRequest passwordChange() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setOldPassword(OLD_PASSWORD);
        request.setNewPassword(NEW_PASSWORD);
        request.setConfirmPassword(NEW_PASSWORD);
        return request;
    }

    private long activeSessions(long userId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM sys_user_refresh_token WHERE user_id=? AND revoked_at IS NULL",
                Long.class, userId);
    }

    private String storedPassword() {
        return jdbc.queryForObject("SELECT password FROM sys_user WHERE id=1", String.class);
    }

    @Configuration
    @EnableTransactionManagement
    static class TestConfig {
        @Bean DataSource dataSource() {
            return new DriverManagerDataSource("jdbc:h2:mem:auth_sessions;MODE=MySQL;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=5000", "sa", "");
        }
        @Bean PlatformTransactionManager transactionManager(DataSource ds) {
            return new DataSourceTransactionManager(ds);
        }
        @Bean SqlSessionFactory sqlSessionFactory(DataSource ds) throws Exception {
            MybatisSqlSessionFactoryBean factory = new MybatisSqlSessionFactoryBean();
            factory.setDataSource(ds);
            MybatisConfiguration configuration = new MybatisConfiguration();
            configuration.setMapUnderscoreToCamelCase(true);
            factory.setConfiguration(configuration);
            GlobalConfig global = new GlobalConfig();
            global.setDbConfig(new GlobalConfig.DbConfig());
            global.setMetaObjectHandler(new MybatisPlusMetaObjectHandler());
            factory.setGlobalConfig(global);
            SqlSessionFactory result = factory.getObject();
            result.getConfiguration().addMapper(SysUserMapper.class);
            result.getConfiguration().addMapper(SysUserRefreshTokenMapper.class);
            return result;
        }
        @Bean SqlSessionTemplate sqlSessionTemplate(SqlSessionFactory factory) { return new SqlSessionTemplate(factory); }
        @Bean SysUserMapper users(SqlSessionTemplate template) { return template.getMapper(SysUserMapper.class); }
        @Bean SysUserRefreshTokenMapper tokens(SqlSessionTemplate template) { return template.getMapper(SysUserRefreshTokenMapper.class); }
        @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(4); }
        @Bean JwtProperties jwtProperties() {
            JwtProperties props = new JwtProperties();
            props.setSecret("test-only-secret-that-is-at-least-32-bytes-long");
            props.setIssuer("auth-session-test");
            props.setAccessExpireSeconds(900L);
            props.setRefreshExpireSeconds(604800L);
            return props;
        }
        @Bean JwtUtil jwtUtil(JwtProperties props) { return new JwtUtil(props); }
        @Bean AuthService authService(SysUserMapper users, SysUserRefreshTokenMapper tokens,
                                     PasswordEncoder encoder, JwtUtil jwt, JwtProperties props) {
            return new AuthServiceImpl(users, tokens, encoder, jwt, props);
        }
        @Bean AuthInterceptor authInterceptor(JwtUtil jwt, SysUserMapper users, SysUserRefreshTokenMapper tokens) {
            return new AuthInterceptor(jwt, users, tokens);
        }
    }
}
