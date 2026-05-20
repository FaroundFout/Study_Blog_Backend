package com.example.studyblog.controller.admin;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.common.api.Result;
import com.example.studyblog.dto.upload.UploadedFileQueryRequest;
import com.example.studyblog.service.UploadedFileService;
import com.example.studyblog.vo.upload.UploadedFileVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Validated
@Tag(name = "后台文件管理")
@RestController
@RequestMapping("/api/admin/upload")
public class AdminUploadController {

    private final UploadedFileService uploadedFileService;

    public AdminUploadController(UploadedFileService uploadedFileService) {
        this.uploadedFileService = uploadedFileService;
    }

    @Operation(summary = "上传文件")
    @PostMapping
    public Result<UploadedFileVO> upload(@RequestPart("file") MultipartFile file,
                                         @RequestParam(value = "directory", required = false) String directory) {
        return Result.success(uploadedFileService.upload(file, directory));
    }

    @Operation(summary = "分页查询文件")
    @GetMapping("/files")
    public Result<PageResult<UploadedFileVO>> page(@Valid UploadedFileQueryRequest request) {
        return Result.success(uploadedFileService.getAdminPage(request));
    }

    @Operation(summary = "获取文件详情")
    @GetMapping("/files/{id}")
    public Result<UploadedFileVO> detail(@PathVariable Long id) {
        return Result.success(uploadedFileService.getDetail(id));
    }

    @Operation(summary = "删除文件")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        uploadedFileService.delete(id);
        return Result.success();
    }
}
