package com.example.studyblog.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "study-blog.upload")
public class UploadProperties {

    private String storageType = "local";
    private String localPath;
    private String urlPrefix;
}
