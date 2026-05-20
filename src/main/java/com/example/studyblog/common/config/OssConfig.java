package com.example.studyblog.common.config;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.util.StringUtils;

@Configuration
public class OssConfig {

    @Bean(destroyMethod = "shutdown")
    @Lazy
    public OSS ossClient(OssProperties ossProperties) {
        String endpoint = resolveEndpoint(ossProperties);
        return new OSSClientBuilder().build(endpoint, ossProperties.getAccessKeyId(), ossProperties.getAccessKeySecret());
    }

    private String resolveEndpoint(OssProperties ossProperties) {
        if (Boolean.TRUE.equals(ossProperties.getUseInternalEndpoint())
                && StringUtils.hasText(ossProperties.getInternalEndpoint())) {
            return ossProperties.getInternalEndpoint();
        }
        return ossProperties.getEndpoint();
    }
}
