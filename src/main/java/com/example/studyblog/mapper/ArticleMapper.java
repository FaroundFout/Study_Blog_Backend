package com.example.studyblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.studyblog.entity.Article;
import com.example.studyblog.vo.common.ArchiveVO;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ArticleMapper extends BaseMapper<Article> {

    @Select("""
            SELECT DATE_FORMAT(publish_time, '%Y-%m') AS archiveMonth, COUNT(*) AS count
            FROM article
            WHERE status = 'published' AND is_deleted = 0
            GROUP BY DATE_FORMAT(publish_time, '%Y-%m')
            ORDER BY archiveMonth DESC
            """)
    List<ArchiveVO> selectArchiveList();
}
