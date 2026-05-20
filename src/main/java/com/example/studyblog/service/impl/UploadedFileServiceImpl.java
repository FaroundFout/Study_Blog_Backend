package com.example.studyblog.service.impl;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.config.OssProperties;
import com.example.studyblog.common.config.UploadProperties;
import com.example.studyblog.common.exception.BusinessException;
import com.example.studyblog.dto.upload.UploadedFileQueryRequest;
import com.example.studyblog.entity.UploadedFile;
import com.example.studyblog.mapper.UploadedFileMapper;
import com.example.studyblog.service.UploadedFileService;
import com.example.studyblog.vo.upload.UploadedFileVO;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.UUID;

@Service
public class UploadedFileServiceImpl extends ServiceImpl<UploadedFileMapper, UploadedFile> implements UploadedFileService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    private final UploadProperties uploadProperties;
    private final OssProperties ossProperties;
    private final ObjectProvider<OSS> ossClientProvider;

    public UploadedFileServiceImpl(UploadProperties uploadProperties,
                                   OssProperties ossProperties,
                                   ObjectProvider<OSS> ossClientProvider) {
        this.uploadProperties = uploadProperties;
        this.ossProperties = ossProperties;
        this.ossClientProvider = ossClientProvider;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UploadedFileVO upload(MultipartFile file, String directory) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        if ("oss".equalsIgnoreCase(uploadProperties.getStorageType())) {
            return uploadToOss(file, directory);
        }
        return uploadToLocal(file, directory);
    }

    @Override
    public PageResult<UploadedFileVO> getAdminPage(UploadedFileQueryRequest request) {
        Page<UploadedFile> page = page(new Page<>(request.getPageNum(), request.getPageSize()),
                new LambdaQueryWrapper<UploadedFile>()
                        .and(StringUtils.hasText(request.getKeyword()),
                                wrapper -> wrapper.like(UploadedFile::getOriginalName, request.getKeyword())
                                        .or()
                                        .like(UploadedFile::getStoredName, request.getKeyword())
                                        .or()
                                        .like(UploadedFile::getFilePath, request.getKeyword())
                                        .or()
                                        .like(UploadedFile::getContentType, request.getKeyword()))
                        .orderByDesc(UploadedFile::getCreatedAt));
        return new PageResult<>(
                page.getTotal(),
                request.getPageNum(),
                request.getPageSize(),
                page.getRecords().stream().map(this::toVO).toList()
        );
    }

    @Override
    public UploadedFileVO getDetail(Long id) {
        return toVO(getByIdOrThrow(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        UploadedFile entity = getByIdOrThrow(id);
        deleteStoredFile(entity);
        if (!removeById(id)) {
            throw new BusinessException("文件记录删除失败");
        }
    }

    private UploadedFileVO uploadToLocal(MultipartFile file, String directory) {
        try {
            Path uploadDir = Paths.get(uploadProperties.getLocalPath()).toAbsolutePath();
            String normalizedDirectory = normalizeDirectory(directory);
            Path targetDirectory = uploadDir.resolve(normalizedDirectory);
            Files.createDirectories(targetDirectory);
            String originalName = file.getOriginalFilename();
            String storedName = buildStoredName(originalName);
            Path target = targetDirectory.resolve(storedName);
            file.transferTo(target.toFile());
            String relativePath = normalizedDirectory + "/" + storedName;

            UploadedFile entity = buildUploadedFileEntity(
                    originalName,
                    storedName,
                    target.toString(),
                    trimTrailingSlash(uploadProperties.getUrlPrefix()) + "/" + relativePath,
                    file
            );
            save(entity);
            return toVO(entity);
        } catch (IOException ex) {
            throw new BusinessException("本地文件上传失败: " + ex.getMessage());
        }
    }

    private UploadedFileVO uploadToOss(MultipartFile file, String directory) {
        validateOssUploadConfig();
        OSS ossClient = getOssClient();

        String originalName = file.getOriginalFilename();
        String storedName = buildStoredName(originalName);
        String objectKey = buildObjectKey(directory, storedName);

        try (InputStream inputStream = file.getInputStream()) {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            if (StringUtils.hasText(file.getContentType())) {
                metadata.setContentType(file.getContentType());
            }

            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    ossProperties.getBucketName(),
                    objectKey,
                    inputStream,
                    metadata
            );
            ossClient.putObject(putObjectRequest);

            UploadedFile entity = buildUploadedFileEntity(
                    originalName,
                    storedName,
                    objectKey,
                    buildPublicUrl(objectKey),
                    file
            );
            save(entity);
            return toVO(entity);
        } catch (OSSException ex) {
            throw new BusinessException("OSS 上传失败: " + ex.getErrorMessage());
        } catch (ClientException ex) {
            throw new BusinessException("OSS 客户端异常: " + ex.getMessage());
        } catch (IOException ex) {
            throw new BusinessException("读取上传文件失败: " + ex.getMessage());
        }
    }

    private void deleteStoredFile(UploadedFile entity) {
        if (isOssFile(entity)) {
            deleteFromOss(entity);
            return;
        }
        deleteFromLocal(entity);
    }

    private void deleteFromLocal(UploadedFile entity) {
        if (!StringUtils.hasText(entity.getFilePath())) {
            return;
        }
        try {
            Files.deleteIfExists(Paths.get(entity.getFilePath()));
        } catch (InvalidPathException | IOException ex) {
            throw new BusinessException("本地文件删除失败: " + ex.getMessage());
        }
    }

    private void deleteFromOss(UploadedFile entity) {
        validateOssClientConfig();
        OSS ossClient = getOssClient();
        try {
            if (StringUtils.hasText(entity.getFilePath())) {
                ossClient.deleteObject(ossProperties.getBucketName(), entity.getFilePath());
            }
        } catch (OSSException ex) {
            throw new BusinessException("OSS 删除失败: " + ex.getErrorMessage());
        } catch (ClientException ex) {
            throw new BusinessException("OSS 客户端异常: " + ex.getMessage());
        }
    }

    private boolean isOssFile(UploadedFile entity) {
        String fileUrl = entity.getFileUrl();
        String publicBaseUrl = ossProperties.getPublicBaseUrl();
        if (StringUtils.hasText(fileUrl) && StringUtils.hasText(publicBaseUrl)) {
            if (trimTrailingSlash(fileUrl).startsWith(trimTrailingSlash(publicBaseUrl))) {
                return true;
            }
        }
        return !looksLikeLocalPath(entity.getFilePath());
    }

    private boolean looksLikeLocalPath(String filePath) {
        if (!StringUtils.hasText(filePath)) {
            return false;
        }
        return filePath.matches("^[A-Za-z]:[\\\\/].*")
                || filePath.startsWith("/")
                || filePath.startsWith("\\\\");
    }

    private OSS getOssClient() {
        OSS ossClient = ossClientProvider.getIfAvailable();
        if (ossClient == null) {
            throw new BusinessException("OSS 客户端未初始化，请检查 OSS 配置");
        }
        return ossClient;
    }

    private void validateOssClientConfig() {
        if (!StringUtils.hasText(ossProperties.getBucketName())
                || !StringUtils.hasText(resolveEndpoint())
                || !StringUtils.hasText(ossProperties.getAccessKeyId())
                || !StringUtils.hasText(ossProperties.getAccessKeySecret())) {
            throw new BusinessException("OSS 配置不完整，请检查 endpoint、bucket 和访问密钥");
        }
    }

    private void validateOssUploadConfig() {
        validateOssClientConfig();
        if (!StringUtils.hasText(ossProperties.getPublicBaseUrl())) {
            throw new BusinessException("OSS 上传缺少 publicBaseUrl 配置");
        }
    }

    private String resolveEndpoint() {
        if (Boolean.TRUE.equals(ossProperties.getUseInternalEndpoint())
                && StringUtils.hasText(ossProperties.getInternalEndpoint())) {
            return ossProperties.getInternalEndpoint();
        }
        return ossProperties.getEndpoint();
    }

    private String buildStoredName(String originalName) {
        String extension = "";
        if (StringUtils.hasText(originalName) && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf("."));
        }
        return UUID.randomUUID().toString().replace("-", "") + extension;
    }

    private String buildObjectKey(String directory, String storedName) {
        String dirPrefix = StringUtils.hasText(ossProperties.getDirPrefix()) ? ossProperties.getDirPrefix().trim() : "blog";
        dirPrefix = trimSlashes(dirPrefix);
        String normalizedDirectory = normalizeDirectory(directory);
        String datePath = LocalDate.now().format(DATE_FORMATTER);
        return dirPrefix + "/" + normalizedDirectory + "/" + datePath + "/" + storedName;
    }

    private String buildPublicUrl(String objectKey) {
        return trimTrailingSlash(ossProperties.getPublicBaseUrl()) + "/" + objectKey;
    }

    private String trimSlashes(String value) {
        return value.replaceAll("^/+", "").replaceAll("/+$", "");
    }

    private String trimTrailingSlash(String value) {
        return value.replaceAll("/+$", "");
    }

    private String normalizeDirectory(String directory) {
        if (!StringUtils.hasText(directory)) {
            return "upload";
        }

        String normalized = Arrays.stream(trimSlashes(directory).split("/+"))
                .map(segment -> segment.replaceAll("[^A-Za-z0-9_-]+", "-").replaceAll("^-+|-+$", ""))
                .filter(StringUtils::hasText)
                .reduce((left, right) -> left + "/" + right)
                .orElse("upload");

        return trimSlashes(normalized);
    }

    private UploadedFile buildUploadedFileEntity(String originalName,
                                                 String storedName,
                                                 String filePath,
                                                 String fileUrl,
                                                 MultipartFile file) {
        UploadedFile entity = new UploadedFile();
        entity.setOriginalName(originalName);
        entity.setStoredName(storedName);
        entity.setFilePath(filePath);
        entity.setFileUrl(fileUrl);
        entity.setFileSize(file.getSize());
        entity.setContentType(file.getContentType());
        return entity;
    }

    private UploadedFile getByIdOrThrow(Long id) {
        UploadedFile entity = getById(id);
        if (entity == null) {
            throw new BusinessException("文件不存在或已删除");
        }
        return entity;
    }

    private UploadedFileVO toVO(UploadedFile entity) {
        UploadedFileVO vo = new UploadedFileVO();
        vo.setId(entity.getId());
        vo.setOriginalName(entity.getOriginalName());
        vo.setStoredName(entity.getStoredName());
        vo.setFilePath(entity.getFilePath());
        vo.setFileUrl(entity.getFileUrl());
        vo.setFileSize(entity.getFileSize());
        vo.setContentType(entity.getContentType());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }
}
