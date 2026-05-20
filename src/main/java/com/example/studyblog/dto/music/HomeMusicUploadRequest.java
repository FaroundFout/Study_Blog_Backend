package com.example.studyblog.dto.music;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class HomeMusicUploadRequest {

    @NotBlank(message = "音乐标题不能为空")
    private String title;

    @NotBlank(message = "音乐作者不能为空")
    private String artist;

    @Min(value = 0, message = "音乐时长不能小于 0")
    private Integer durationSeconds;

    @Min(value = 0, message = "播放次数不能小于 0")
    private Long playCount = 0L;

    @Min(value = 0, message = "点赞次数不能小于 0")
    private Long likeCount = 0L;

    @Pattern(regexp = "draft|published|archived", message = "音乐状态仅支持 draft、published、archived")
    private String status = "published";

    private MultipartFile audioFile;

    private MultipartFile coverFile;
}
