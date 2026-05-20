package com.example.studyblog.service;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.dto.resource.ResourceItemQueryRequest;
import com.example.studyblog.dto.resource.ResourceItemSaveRequest;
import com.example.studyblog.vo.resource.ResourceItemVO;

import java.util.List;

public interface ResourceItemService {

    Long create(ResourceItemSaveRequest request);

    void update(Long id, ResourceItemSaveRequest request);

    void delete(Long id);

    ResourceItemVO getDetail(Long id);

    PageResult<ResourceItemVO> getAdminPage(ResourceItemQueryRequest request);

    List<ResourceItemVO> getByCollectionId(Long collectionId);
}
