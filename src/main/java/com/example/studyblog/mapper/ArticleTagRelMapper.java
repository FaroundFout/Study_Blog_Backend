package com.example.studyblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.studyblog.entity.ArticleTagRel;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

public interface ArticleTagRelMapper extends BaseMapper<ArticleTagRel> {

    @Delete("DELETE FROM article_tag_rel WHERE article_id = #{articleId}")
    int hardDeleteByArticleId(@Param("articleId") Long articleId);
}
