package com.example.studyblog.service;

import com.example.studyblog.common.api.PageResult;
import com.example.studyblog.dto.tag.TagQueryRequest;
import com.example.studyblog.dto.tag.TagSaveRequest;
import com.example.studyblog.vo.tag.TagVO;

import java.util.List;
import java.util.Map;

public interface ArticleTagService {

    Long create(TagSaveRequest request);

    void update(Long id, TagSaveRequest request);

    void delete(Long id);

    TagVO getDetail(Long id);

    PageResult<TagVO> getAdminPage(TagQueryRequest request);

    List<TagVO> getPublicList();

    List<TagVO> getByArticleId(Long articleId);

    Map<Long, TagVO> getTagMap(List<Long> ids);
}
