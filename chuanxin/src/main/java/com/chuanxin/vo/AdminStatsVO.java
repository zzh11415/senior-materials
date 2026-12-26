package com.chuanxin.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 管理端统计：全部由数据库聚合查询得出
 */
@Data
public class AdminStatsVO {

    /** 注册用户数 */
    private long userCount;

    /** 资料数 */
    private long materialCount;

    /** 下载总数（SUM download_count） */
    private long downloadTotal;

    /** 感谢总数 */
    private long thanksTotal;

    /** 课程资料量 Top3 */
    private List<CourseStat> courseTop3 = new ArrayList<>();

    /** 资料类型分布 */
    private List<TypeStat> typeDistribution = new ArrayList<>();

    @Data
    public static class CourseStat {
        private Long courseId;
        private String courseName;
        private long count;

        public CourseStat(Long courseId, String courseName, long count) {
            this.courseId = courseId;
            this.courseName = courseName;
            this.count = count;
        }
    }

    @Data
    public static class TypeStat {
        private Integer type;
        private String typeName;
        private long count;

        public TypeStat(Integer type, String typeName, long count) {
            this.type = type;
            this.typeName = typeName;
            this.count = count;
        }
    }
}
