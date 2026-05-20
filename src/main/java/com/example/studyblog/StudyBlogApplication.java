package com.example.studyblog;

import com.example.studyblog.common.config.BootstrapAdminProperties;
import com.example.studyblog.common.config.JwtProperties;
import com.example.studyblog.common.config.OssProperties;
import com.example.studyblog.common.config.UploadProperties;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@MapperScan("com.example.studyblog.mapper")
@EnableConfigurationProperties({
        JwtProperties.class,
        UploadProperties.class,
        OssProperties.class,
        BootstrapAdminProperties.class
})
public class StudyBlogApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudyBlogApplication.class, args);
    }
}
