package org.example.cmmaicodebacktend.model.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 应用统计信息 VO
 */
@Data
public class AppStatisticsVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 总应用数
     */
    private Long totalApps;

    /**
     * 本周新增应用数
     */
    private Long weeklyNewApps;

    /**
     * 今日新增应用数
     */
    private Long todayNewApps;

    /**
     * 各类型应用数量
     */
    private List<TypeCount> codeGenTypeCounts;

    /**
     * 每日新增应用趋势（最近7天）
     */
    private List<DailyCount> dailyAppTrend;

    /**
     * 类型统计
     */
    @Data
    public static class TypeCount implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private String type;
        private String typeName;
        private Long count;
    }

    /**
     * 每日统计
     */
    @Data
    public static class DailyCount implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private String date;
        private Long count;
    }
}
