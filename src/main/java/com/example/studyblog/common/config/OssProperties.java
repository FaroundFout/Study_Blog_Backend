package com.example.studyblog.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "study-blog.oss")
public class OssProperties {

    private String endpoint;
    private String internalEndpoint;
    private String bucketName;
    private String publicBaseUrl;
    private String accessKeyId;
    private String accessKeySecret;
    private String dirPrefix = "blog";
    private Boolean useInternalEndpoint = false;
}
