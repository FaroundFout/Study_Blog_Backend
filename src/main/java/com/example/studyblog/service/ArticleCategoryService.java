package com.example.studyblog.service;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.dto.category.CategoryQueryRequest;
import com.example.studyblog.dto.category.CategorySaveRequest;
import com.example.studyblog.vo.category.CategoryVO;

import java.util.List;
import java.util.Map;

public interface ArticleCategoryService {

    Long create(CategorySaveRequest request);

    void update(Long id, CategorySaveRequest request);

    void delete(Long id);

    CategoryVO getDetail(Long id);

    PageResult<CategoryVO> getAdminPage(CategoryQueryRequest request);

    List<CategoryVO> getPublicList();

    Map<Long, String> getNameMap(List<Long> ids);
}
