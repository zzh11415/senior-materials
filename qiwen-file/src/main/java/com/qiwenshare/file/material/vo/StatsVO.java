package com.qiwenshare.file.material.vo;

import lombok.Data;

import java.util.List;

/**
 * 管理端数据概览（全部数字来自 SQL 聚合）
 */
@Data
public class StatsVO {
    private Long userCount;
    private Long materialCount;
    private Long downloadTotal;
    private Long thanksTotal;
    private Long recent7DayDownloads;
    private List<CourseStatVO> topCourses;
    private List<TypeStatVO> typeDistribution;
}
