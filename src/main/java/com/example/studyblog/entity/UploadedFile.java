package com.example.studyblog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("uploaded_file")
@EqualsAndHashCode(callSuper = true)
public class UploadedFile extends BaseEntity {

    private String originalName;
    private String storedName;
    /**
     * 本地模式存本地路径，OSS 模式存 Object Key。
     */
    private String filePath;
    private String fileUrl;
    private Long fileSize;
    private String contentType;
}
