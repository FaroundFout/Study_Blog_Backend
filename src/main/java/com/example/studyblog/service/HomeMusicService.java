package com.example.studyblog.service;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.dto.music.HomeMusicQueryRequest;
import com.example.studyblog.dto.music.HomeMusicUploadRequest;
import com.example.studyblog.vo.music.HomeMusicVO;

public interface HomeMusicService {

    HomeMusicVO upload(HomeMusicUploadRequest request);

    PageResult<HomeMusicVO> getAdminPage(HomeMusicQueryRequest request);

    HomeMusicVO getAdminDetail(Long id);

    void delete(Long id);

    HomeMusicVO getCurrentPublished();

    HomeMusicVO incrementPlayCount(Long id);

    HomeMusicVO incrementLikeCount(Long id);
}
