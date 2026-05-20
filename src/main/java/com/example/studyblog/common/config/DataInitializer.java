package com.example.studyblog.common.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.studyblog.entity.SiteConfig;
import com.example.studyblog.entity.SysUser;
import com.example.studyblog.mapper.SiteConfigMapper;
import com.example.studyblog.mapper.SysUserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class DataInitializer implements CommandLineRunner {

    private final SysUserMapper sysUserMapper;
    private final SiteConfigMapper siteConfigMapper;
    private final PasswordEncoder passwordEncoder;
    private final BootstrapAdminProperties bootstrapAdminProperties;

    public DataInitializer(SysUserMapper sysUserMapper,
                           SiteConfigMapper siteConfigMapper,
                           PasswordEncoder passwordEncoder,
                           BootstrapAdminProperties bootstrapAdminProperties) {
        this.sysUserMapper = sysUserMapper;
        this.siteConfigMapper = siteConfigMapper;
        this.passwordEncoder = passwordEncoder;
        this.bootstrapAdminProperties = bootstrapAdminProperties;
    }

    @Override
    public void run(String... args) {
        initAdmin();
        initSiteConfig();
    }

    private void initAdmin() {
        if (!bootstrapAdminProperties.isEnabled()
                || !StringUtils.hasText(bootstrapAdminProperties.getUsername())
                || !StringUtils.hasText(bootstrapAdminProperties.getPassword())) {
            return;
        }

        Long count = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, bootstrapAdminProperties.getUsername()));
        if (count != null && count > 0) {
            return;
        }

        SysUser admin = new SysUser();
        admin.setUsername(bootstrapAdminProperties.getUsername());
        admin.setPassword(passwordEncoder.encode(bootstrapAdminProperties.getPassword()));
        admin.setNickname(bootstrapAdminProperties.getNickname());
        admin.setRole(bootstrapAdminProperties.getRole());
        admin.setStatus(1);
        sysUserMapper.insert(admin);
    }

    private void initSiteConfig() {
        Long count = siteConfigMapper.selectCount(new LambdaQueryWrapper<>());
        if (count != null && count > 0) {
            return;
        }

        SiteConfig siteConfig = new SiteConfig();
        siteConfig.setSiteName("My Study Blog");
        siteConfig.setSiteSubtitle("Notes on learning, projects, and growth");
        siteConfig.setHomeBrandLabel("wwt home board");
        siteConfig.setHomeIntroText("A place to organize learning notes, project ideas, and personal progress.");
        siteConfig.setAnnouncement("Welcome to the study blog. This site records learning, projects, and experiments.");
        siteConfigMapper.insert(siteConfig);
    }
}
