package com.example.studyblog.service;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.dto.upload.UploadedFileQueryRequest;
import com.example.studyblog.vo.upload.UploadedFileVO;
import org.springframework.web.multipart.MultipartFile;

public interface UploadedFileService {

    default UploadedFileVO upload(MultipartFile file) {
        return upload(file, null);
    }

    UploadedFileVO upload(MultipartFile file, String directory);

    PageResult<UploadedFileVO> getAdminPage(UploadedFileQueryRequest request);

    UploadedFileVO getDetail(Long id);

    void delete(Long id);
}
