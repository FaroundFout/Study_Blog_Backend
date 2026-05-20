package com.example.studyblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.studyblog.entity.StudyDiary;
import com.example.studyblog.vo.common.ArchiveVO;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface StudyDiaryMapper extends BaseMapper<StudyDiary> {

    @Select("""
            SELECT DATE_FORMAT(diary_date, '%Y-%m') AS archiveMonth, COUNT(*) AS count
            FROM study_diary
            WHERE visibility = 'public' AND is_deleted = 0
            GROUP BY DATE_FORMAT(diary_date, '%Y-%m')
            ORDER BY archiveMonth DESC
            """)
    List<ArchiveVO> selectArchiveList();
}
