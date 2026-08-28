package com.example.studyblog.common.config;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClient;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.env.MockEnvironment;

import static org.junit.jupiter.api.Assertions.*;

class OssConfigurationTest {
    @ParameterizedTest
    @ValueSource(strings = {"application-dev.yml", "application-prod.yml"})
    void externalCloudDefaultsToPublicEndpointAndHonorsOverrides(String resource) throws Exception {
        MockEnvironment env = environment(resource);
        OssProperties props = Binder.get(env).bind("study-blog.oss", Bindable.of(OssProperties.class)).get();
        UploadProperties upload = Binder.get(env).bind("study-blog.upload", Bindable.of(UploadProperties.class)).get();
        assertEquals("test-bucket", props.getBucketName());
        assertEquals("https://assets.example.test", props.getPublicBaseUrl());
        assertEquals("images", props.getDirPrefix());
        assertEquals("local", upload.getStorageType());
        assertEquals("/var/test-uploads", upload.getLocalPath());
        assertEquals("/media", upload.getUrlPrefix());
        assertFalse(props.getUseInternalEndpoint());
        assertEndpoint(props, "https://oss-cn-hangzhou.aliyuncs.com");
    }

    @ParameterizedTest
    @ValueSource(strings = {"application-dev.yml", "application-prod.yml"})
    void internalEndpointRequiresExplicitOptIn(String resource) throws Exception {
        MockEnvironment env = environment(resource).withProperty("OSS_USE_INTERNAL_ENDPOINT", "true");
        OssProperties props = Binder.get(env).bind("study-blog.oss", Bindable.of(OssProperties.class)).get();
        assertEndpoint(props, "https://oss-cn-hangzhou-internal.aliyuncs.com");
    }

    private MockEnvironment environment(String resource) throws Exception {
        MockEnvironment env = new MockEnvironment()
                .withProperty("OSS_ENDPOINT", "https://oss-cn-hangzhou.aliyuncs.com")
                .withProperty("OSS_INTERNAL_ENDPOINT", "https://oss-cn-hangzhou-internal.aliyuncs.com")
                .withProperty("OSS_BUCKET_NAME", "test-bucket")
                .withProperty("OSS_PUBLIC_BASE_URL", "https://assets.example.test")
                .withProperty("OSS_DIR_PREFIX", "images")
                .withProperty("UPLOAD_STORAGE_TYPE", "local")
                .withProperty("UPLOAD_LOCAL_PATH", "/var/test-uploads")
                .withProperty("UPLOAD_URL_PREFIX", "/media")
                .withProperty("ALIYUN_OSS_ACCESS_KEY_ID", "test-only-id")
                .withProperty("ALIYUN_OSS_ACCESS_KEY_SECRET", "test-only-secret");
        new YamlPropertySourceLoader().load(resource, new ClassPathResource(resource))
                .forEach(source -> env.getPropertySources().addLast(source));
        return env;
    }

    private void assertEndpoint(OssProperties props, String expected) {
        // Constructing the SDK client does not make an upload or contact OSS.
        OSS client = new OssConfig().ossClient(props);
        try {
            assertEquals(expected, assertInstanceOf(OSSClient.class, client).getEndpoint().toString());
        } finally {
            client.shutdown();
        }
    }
}
