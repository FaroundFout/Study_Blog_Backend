package com.example.studyblog.service.impl;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import com.example.studyblog.common.config.OssProperties;
import com.example.studyblog.common.exception.BusinessException;
import com.example.studyblog.service.OssStorageService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Service
public class OssStorageServiceImpl implements OssStorageService {

    private final OssProperties ossProperties;
    private final ObjectProvider<OSS> ossClientProvider;

    public OssStorageServiceImpl(OssProperties ossProperties, ObjectProvider<OSS> ossClientProvider) {
        this.ossProperties = ossProperties;
        this.ossClientProvider = ossClientProvider;
    }

    @Override
    public OssStoredObject upload(MultipartFile file, String objectKey) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Upload file must not be empty");
        }
        if (!StringUtils.hasText(objectKey)) {
            throw new BusinessException("OSS object key must not be empty");
        }

        validateOssUploadConfig();
        OSS ossClient = getOssClient();

        try (InputStream inputStream = file.getInputStream()) {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            if (StringUtils.hasText(file.getContentType())) {
                metadata.setContentType(file.getContentType());
            }

            // OSS has no physical folders, so upload directly with the final full object key.
            PutObjectRequest request = new PutObjectRequest(
                    ossProperties.getBucketName(),
                    trimLeadingSlash(objectKey),
                    inputStream,
                    metadata
            );
            ossClient.putObject(request);
            return new OssStoredObject(trimLeadingSlash(objectKey), buildPublicUrl(objectKey));
        } catch (OSSException ex) {
            throw new BusinessException("OSS upload failed: " + ex.getErrorMessage());
        } catch (ClientException ex) {
            throw new BusinessException("OSS client error: " + ex.getMessage());
        } catch (IOException ex) {
            throw new BusinessException("Failed to read upload file: " + ex.getMessage());
        }
    }

    @Override
    public void delete(String objectKey) {
        if (!StringUtils.hasText(objectKey)) {
            return;
        }

        validateOssClientConfig();
        OSS ossClient = getOssClient();
        try {
            ossClient.deleteObject(ossProperties.getBucketName(), trimLeadingSlash(objectKey));
        } catch (OSSException ex) {
            throw new BusinessException("OSS delete failed: " + ex.getErrorMessage());
        } catch (ClientException ex) {
            throw new BusinessException("OSS client error: " + ex.getMessage());
        }
    }

    private OSS getOssClient() {
        OSS ossClient = ossClientProvider.getIfAvailable();
        if (ossClient == null) {
            throw new BusinessException("OSS client is not initialized. Check OSS configuration.");
        }
        return ossClient;
    }

    private void validateOssClientConfig() {
        if (!StringUtils.hasText(ossProperties.getBucketName())
                || !StringUtils.hasText(resolveEndpoint())
                || !StringUtils.hasText(ossProperties.getAccessKeyId())
                || !StringUtils.hasText(ossProperties.getAccessKeySecret())) {
            throw new BusinessException("OSS configuration is incomplete. Check endpoint, bucket, and access keys.");
        }
    }

    private void validateOssUploadConfig() {
        validateOssClientConfig();
        if (!StringUtils.hasText(ossProperties.getPublicBaseUrl())) {
            throw new BusinessException("OSS publicBaseUrl is required for music uploads.");
        }
    }

    private String resolveEndpoint() {
        if (Boolean.TRUE.equals(ossProperties.getUseInternalEndpoint())
                && StringUtils.hasText(ossProperties.getInternalEndpoint())) {
            return ossProperties.getInternalEndpoint();
        }
        return ossProperties.getEndpoint();
    }

    private String buildPublicUrl(String objectKey) {
        return trimTrailingSlash(ossProperties.getPublicBaseUrl()) + "/" + trimLeadingSlash(objectKey);
    }

    private String trimLeadingSlash(String value) {
        return value.replaceAll("^/+", "");
    }

    private String trimTrailingSlash(String value) {
        return value.replaceAll("/+$", "");
    }
}
