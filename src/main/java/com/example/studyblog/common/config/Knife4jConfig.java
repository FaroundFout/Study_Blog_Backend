package com.example.studyblog.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerMethod;

@Configuration
public class Knife4jConfig {

    private static final String SECURITY_SCHEME_NAME = "BearerAuth";

    @Bean
    public OpenAPI studyBlogOpenApi() {
        return new OpenAPI()
                .info(new Info().title("Study Blog API").version("1.0.0").description("个人学习博客后端接口文档"))
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME_NAME,
                        new SecurityScheme()
                                .name("Authorization")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }

    @Bean
    public OperationCustomizer adminSecurityOperationCustomizer() {
        return (operation, handlerMethod) -> {
            if (requiresAdminSecurity(handlerMethod)) {
                operation.addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME));
            }
            return operation;
        };
    }

    @Bean
    public GroupedOpenApi adminApi(OperationCustomizer adminSecurityOperationCustomizer) {
        return GroupedOpenApi.builder()
                .group("admin")
                .pathsToMatch("/api/admin/**")
                .addOperationCustomizer(adminSecurityOperationCustomizer)
                .build();
    }

    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("public")
                .pathsToMatch("/api/public/**")
                .build();
    }

    private boolean requiresAdminSecurity(HandlerMethod handlerMethod) {
        Class<?> beanType = handlerMethod.getBeanType();
        if (!beanType.getPackageName().startsWith("com.example.studyblog.controller.admin")) {
            return false;
        }
        return !(beanType.getSimpleName().equals("AdminAuthController")
                && handlerMethod.getMethod().getName().equals("login"));
    }
}
