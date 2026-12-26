package com.qiwenshare.file.material.service;

import com.qiwenshare.file.mapper.UserMapper;
import com.qiwenshare.file.material.mapper.MaterialMapper;
import com.qiwenshare.file.material.mapper.ThanksRecordMapper;
import com.qiwenshare.file.material.vo.StatsVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 管理端数据概览：所有数字来自 SQL 聚合（GROUP BY / COUNT / SUM）
 */
@Service
public class StatsService {

    @Resource
    private MaterialMapper materialMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private ThanksRecordMapper thanksRecordMapper;

    public StatsVO stats() {
        StatsVO vo = new StatsVO();
        vo.setUserCount(userMapper.selectCount(null));
        vo.setMaterialCount(materialMapper.selectCount(null));
        Long downloadTotal = materialMapper.selectDownloadTotal();
        vo.setDownloadTotal(downloadTotal == null ? 0L : downloadTotal);
        vo.setThanksTotal(thanksRecordMapper.selectCount(null));
        Long recent = materialMapper.selectRecent7DayDownloads();
        vo.setRecent7DayDownloads(recent == null ? 0L : recent);
        vo.setTopCourses(materialMapper.selectTopCourses());
        vo.setTypeDistribution(materialMapper.selectTypeDistribution());
        return vo;
    }
}
