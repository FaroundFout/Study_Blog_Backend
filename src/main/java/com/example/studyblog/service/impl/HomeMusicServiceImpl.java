package com.example.studyblog.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.config.OssProperties;
import com.example.studyblog.common.exception.BusinessException;
import com.example.studyblog.dto.music.HomeMusicQueryRequest;
import com.example.studyblog.dto.music.HomeMusicUploadRequest;
import com.example.studyblog.entity.HomeMusic;
import com.example.studyblog.mapper.HomeMusicMapper;
import com.example.studyblog.service.HomeMusicService;
import com.example.studyblog.service.OssStorageService;
import com.example.studyblog.vo.music.HomeMusicVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
public class HomeMusicServiceImpl extends ServiceImpl<HomeMusicMapper, HomeMusic> implements HomeMusicService {

    private static final String STATUS_PUBLISHED = "published";
    private static final DateTimeFormatter YEAR_MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM");
    private static final Set<String> AUDIO_EXTENSIONS = Set.of(".mp3", ".wav", ".ogg", ".m4a", ".flac", ".aac");
    private static final Set<String> IMAGE_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif", ".avif");

    private final OssStorageService ossStorageService;
    private final OssProperties ossProperties;

    public HomeMusicServiceImpl(OssStorageService ossStorageService, OssProperties ossProperties) {
        this.ossStorageService = ossStorageService;
        this.ossProperties = ossProperties;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public HomeMusicVO upload(HomeMusicUploadRequest request) {
        validateUploadRequest(request);
        MultipartFile audioFile = request.getAudioFile();
        MultipartFile coverFile = request.getCoverFile();

        OssStorageService.OssStoredObject uploadedAudio = null;
        OssStorageService.OssStoredObject uploadedCover = null;

        try {
            uploadedAudio = ossStorageService.upload(audioFile, buildAudioObjectKey(resolveOriginalName(audioFile)));
            if (coverFile != null && !coverFile.isEmpty()) {
                uploadedCover = ossStorageService.upload(coverFile, buildCoverObjectKey(resolveOriginalName(coverFile)));
            }

            HomeMusic entity = new HomeMusic();
            entity.setTitle(request.getTitle().trim());
            entity.setArtist(request.getArtist().trim());
            entity.setCoverUrl(uploadedCover != null ? uploadedCover.fileUrl() : null);
            entity.setOssObjectKey(uploadedAudio.objectKey());
            entity.setFileUrl(uploadedAudio.fileUrl());
            entity.setFileName(resolveOriginalName(audioFile));
            entity.setContentType(audioFile.getContentType());
            entity.setFileSize(audioFile.getSize());
            entity.setDurationSeconds(resolveDurationSeconds(audioFile, request.getDurationSeconds()));
            entity.setPlayCount(normalizeCounter(request.getPlayCount()));
            entity.setLikeCount(normalizeCounter(request.getLikeCount()));
            entity.setStatus(normalizeStatus(request.getStatus()));
            save(entity);
            return toVO(entity);
        } catch (RuntimeException ex) {
            cleanupUploadedObject(uploadedCover);
            cleanupUploadedObject(uploadedAudio);
            throw ex;
        }
    }

    @Override
    public PageResult<HomeMusicVO> getAdminPage(HomeMusicQueryRequest request) {
        Page<HomeMusic> page = page(new Page<>(request.getPageNum(), request.getPageSize()),
                new LambdaQueryWrapper<HomeMusic>()
                        .and(StringUtils.hasText(request.getKeyword()),
                                wrapper -> wrapper.like(HomeMusic::getTitle, request.getKeyword())
                                        .or()
                                        .like(HomeMusic::getArtist, request.getKeyword())
                                        .or()
                                        .like(HomeMusic::getFileName, request.getKeyword()))
                        .eq(StringUtils.hasText(request.getStatus()), HomeMusic::getStatus, request.getStatus())
                        .orderByDesc(HomeMusic::getUpdatedAt)
                        .orderByDesc(HomeMusic::getId));

        return new PageResult<>(
                page.getTotal(),
                request.getPageNum(),
                request.getPageSize(),
                page.getRecords().stream().map(this::toVO).toList()
        );
    }

    @Override
    public HomeMusicVO getAdminDetail(Long id) {
        return toVO(getByIdOrThrow(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        HomeMusic entity = getByIdOrThrow(id);
        cleanupUploadedObject(new OssStorageService.OssStoredObject(entity.getOssObjectKey(), entity.getFileUrl()));

        String coverObjectKey = extractObjectKeyFromPublicUrl(entity.getCoverUrl());
        if (StringUtils.hasText(coverObjectKey)) {
            cleanupUploadedObject(new OssStorageService.OssStoredObject(coverObjectKey, entity.getCoverUrl()));
        }

        if (!removeById(id)) {
            throw new BusinessException("Failed to delete home music");
        }
    }

    @Override
    public HomeMusicVO getCurrentPublished() {
        HomeMusic entity = getOne(new LambdaQueryWrapper<HomeMusic>()
                .eq(HomeMusic::getStatus, STATUS_PUBLISHED)
                .orderByDesc(HomeMusic::getUpdatedAt)
                .orderByDesc(HomeMusic::getId)
                .last("limit 1"));
        if (entity == null) {
            return null;
        }
        return toVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public HomeMusicVO incrementPlayCount(Long id) {
        return incrementCounter(id, "play_count = play_count + 1");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public HomeMusicVO incrementLikeCount(Long id) {
        return incrementCounter(id, "like_count = like_count + 1");
    }

    private HomeMusicVO incrementCounter(Long id, String sqlSegment) {
        getPublishedByIdOrThrow(id);
        boolean updated = update(new LambdaUpdateWrapper<HomeMusic>()
                .eq(HomeMusic::getId, id)
                .eq(HomeMusic::getStatus, STATUS_PUBLISHED)
                .setSql(sqlSegment));
        if (!updated) {
            throw new BusinessException("Failed to update music counter");
        }
        return toVO(getPublishedByIdOrThrow(id));
    }

    private void validateUploadRequest(HomeMusicUploadRequest request) {
        MultipartFile audioFile = request.getAudioFile();
        if (audioFile == null || audioFile.isEmpty()) {
            throw new BusinessException("Audio file must not be empty");
        }
        if (!looksLikeAudio(audioFile)) {
            throw new BusinessException("Unsupported audio file format");
        }

        MultipartFile coverFile = request.getCoverFile();
        if (coverFile != null && !coverFile.isEmpty() && !looksLikeImage(coverFile)) {
            throw new BusinessException("Unsupported cover image format");
        }
    }

    private HomeMusic getPublishedByIdOrThrow(Long id) {
        HomeMusic entity = getOne(new LambdaQueryWrapper<HomeMusic>()
                .eq(HomeMusic::getId, id)
                .eq(HomeMusic::getStatus, STATUS_PUBLISHED)
                .last("limit 1"));
        if (entity == null) {
            throw new BusinessException("Home music does not exist or is not published");
        }
        return entity;
    }

    private HomeMusic getByIdOrThrow(Long id) {
        HomeMusic entity = getById(id);
        if (entity == null) {
            throw new BusinessException("Home music does not exist");
        }
        return entity;
    }

    private Integer resolveDurationSeconds(MultipartFile audioFile, Integer requestedDurationSeconds) {
        if (requestedDurationSeconds != null && requestedDurationSeconds > 0) {
            return requestedDurationSeconds;
        }
        Integer parsedDuration = parseDurationSeconds(audioFile);
        return parsedDuration != null && parsedDuration > 0 ? parsedDuration : 0;
    }

    private Integer parseDurationSeconds(MultipartFile audioFile) {
        try (AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(audioFile.getInputStream())) {
            AudioFormat format = audioInputStream.getFormat();
            long frameLength = audioInputStream.getFrameLength();
            if (frameLength > 0 && format.getFrameRate() > 0) {
                return (int) Math.ceil(frameLength / format.getFrameRate());
            }
        } catch (UnsupportedAudioFileException | IOException ignored) {
            // Compressed audio formats are not always parsed by Java Sound; fall through to metadata probing.
        }

        try (var inputStream = audioFile.getInputStream()) {
            Map<String, Object> properties = AudioSystem.getAudioFileFormat(inputStream).properties();
            Object durationMicros = properties.get("duration");
            if (durationMicros instanceof Long value && value > 0) {
                return (int) Math.ceil(value / 1_000_000D);
            }
        } catch (UnsupportedAudioFileException | IOException ignored) {
            log.debug("Unable to parse audio duration for {}", resolveOriginalName(audioFile));
        }

        return null;
    }

    private String buildAudioObjectKey(String originalName) {
        return buildObjectKey("site/home/music", originalName);
    }

    private String buildCoverObjectKey(String originalName) {
        return buildObjectKey("site/home/music-cover", originalName);
    }

    private String buildObjectKey(String categoryPath, String originalName) {
        String dirPrefix = StringUtils.hasText(ossProperties.getDirPrefix()) ? trimSlashes(ossProperties.getDirPrefix()) : "blog";
        String datePath = LocalDate.now().format(YEAR_MONTH_FORMATTER);
        return dirPrefix + "/" + categoryPath + "/" + datePath + "/" + buildStoredName(originalName);
    }

    private String buildStoredName(String originalName) {
        String extension = resolveExtension(originalName);
        return UUID.randomUUID().toString().replace("-", "") + extension;
    }

    private String resolveExtension(String originalName) {
        if (StringUtils.hasText(originalName) && originalName.contains(".")) {
            return originalName.substring(originalName.lastIndexOf("."));
        }
        return "";
    }

    private String resolveOriginalName(MultipartFile file) {
        return StringUtils.hasText(file.getOriginalFilename()) ? file.getOriginalFilename() : "unknown-file";
    }

    private boolean looksLikeAudio(MultipartFile file) {
        String contentType = file.getContentType();
        if (StringUtils.hasText(contentType) && contentType.toLowerCase(Locale.ROOT).startsWith("audio/")) {
            return true;
        }
        return AUDIO_EXTENSIONS.stream().anyMatch(resolveOriginalName(file).toLowerCase(Locale.ROOT)::endsWith);
    }

    private boolean looksLikeImage(MultipartFile file) {
        String contentType = file.getContentType();
        if (StringUtils.hasText(contentType) && contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            return true;
        }
        return IMAGE_EXTENSIONS.stream().anyMatch(resolveOriginalName(file).toLowerCase(Locale.ROOT)::endsWith);
    }

    private String trimSlashes(String value) {
        return value.replaceAll("^/+", "").replaceAll("/+$", "");
    }

    private Long normalizeCounter(Long value) {
        return value == null || value < 0 ? 0L : value;
    }

    private String normalizeStatus(String status) {
        return StringUtils.hasText(status) ? status.trim().toLowerCase(Locale.ROOT) : STATUS_PUBLISHED;
    }

    private void cleanupUploadedObject(OssStorageService.OssStoredObject uploadedObject) {
        if (uploadedObject == null) {
            return;
        }
        try {
            ossStorageService.delete(uploadedObject.objectKey());
        } catch (RuntimeException ex) {
            log.warn("Failed to cleanup uploaded OSS object: {}", uploadedObject.objectKey(), ex);
        }
    }

    private String extractObjectKeyFromPublicUrl(String fileUrl) {
        if (!StringUtils.hasText(fileUrl) || !StringUtils.hasText(ossProperties.getPublicBaseUrl())) {
            return null;
        }

        String baseUrl = trimTrailingSlash(ossProperties.getPublicBaseUrl());
        String normalizedUrl = fileUrl.trim();
        if (!normalizedUrl.startsWith(baseUrl + "/")) {
            return null;
        }
        return normalizedUrl.substring(baseUrl.length() + 1);
    }

    private String trimTrailingSlash(String value) {
        return value.replaceAll("/+$", "");
    }

    private HomeMusicVO toVO(HomeMusic entity) {
        HomeMusicVO vo = new HomeMusicVO();
        vo.setId(entity.getId());
        vo.setTitle(entity.getTitle());
        vo.setArtist(entity.getArtist());
        vo.setCoverUrl(entity.getCoverUrl());
        vo.setOssObjectKey(entity.getOssObjectKey());
        vo.setFileUrl(entity.getFileUrl());
        vo.setFileName(entity.getFileName());
        vo.setContentType(entity.getContentType());
        vo.setFileSize(entity.getFileSize());
        vo.setDurationSeconds(entity.getDurationSeconds());
        vo.setPlayCount(entity.getPlayCount());
        vo.setLikeCount(entity.getLikeCount());
        vo.setStatus(entity.getStatus());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }
}
