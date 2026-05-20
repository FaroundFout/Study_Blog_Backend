package com.example.studyblog.service;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.dto.friendlink.FriendLinkQueryRequest;
import com.example.studyblog.dto.friendlink.FriendLinkSaveRequest;
import com.example.studyblog.vo.friendlink.FriendLinkVO;

import java.util.List;

public interface FriendLinkService {

    Long create(FriendLinkSaveRequest request);

    void update(Long id, FriendLinkSaveRequest request);

    void delete(Long id);

    FriendLinkVO getDetail(Long id);

    PageResult<FriendLinkVO> getAdminPage(FriendLinkQueryRequest request);

    List<FriendLinkVO> getApprovedList();
}
