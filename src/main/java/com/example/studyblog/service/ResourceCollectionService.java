package com.example.studyblog.service;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.dto.resource.ResourceCollectionQueryRequest;
import com.example.studyblog.dto.resource.ResourceCollectionSaveRequest;
import com.example.studyblog.vo.resource.ResourceCollectionVO;

import java.util.List;

public interface ResourceCollectionService {

    Long create(ResourceCollectionSaveRequest request);

    void update(Long id, ResourceCollectionSaveRequest request);

    void delete(Long id);

    ResourceCollectionVO getDetail(Long id);

    PageResult<ResourceCollectionVO> getAdminPage(ResourceCollectionQueryRequest request);

    List<ResourceCollectionVO> getPublicCollections(boolean includeItems);
}
