package com.qiwenshare.file.material.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.material.domain.Material;
import com.qiwenshare.file.material.vo.CourseStatVO;
import com.qiwenshare.file.material.vo.HotMaterialVO;
import com.qiwenshare.file.material.vo.TypeStatVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface MaterialMapper extends BaseMapper<Material> {

    @Select("SELECT IFNULL(SUM(downloadCount), 0) FROM material")
    Long selectDownloadTotal();

    @Select("SELECT c.courseName, COUNT(m.materialId) AS total " +
            "FROM material m JOIN course c ON m.courseId = c.courseId " +
            "GROUP BY c.courseId, c.courseName ORDER BY total DESC LIMIT 3")
    List<CourseStatVO> selectTopCourses();

    @Select("SELECT type, CASE type WHEN 1 THEN '笔记' WHEN 2 THEN '真题' WHEN 3 THEN '课件' " +
            "WHEN 4 THEN '经验贴' ELSE '其他' END AS typeName, COUNT(*) AS total " +
            "FROM material GROUP BY type")
    List<TypeStatVO> selectTypeDistribution();

    @Select("SELECT COUNT(*) FROM download_record WHERE createTime >= DATE_SUB(NOW(), INTERVAL 7 DAY)")
    Long selectRecent7DayDownloads();

    @Select("SELECT m.materialId, m.title, COUNT(d.id) AS weekDownloads " +
            "FROM download_record d JOIN material m ON d.materialId = m.materialId " +
            "WHERE d.createTime >= DATE_SUB(NOW(), INTERVAL 7 DAY) " +
            "GROUP BY m.materialId, m.title ORDER BY weekDownloads DESC LIMIT #{limit}")
    List<HotMaterialVO> selectHotMaterials(@Param("limit") int limit);
}
