package org.example.cmmaicodebacktend.model.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 用户统计信息 VO
 */
@Data
public class UserStatisticsVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 总用户数
     */
    private Long totalUsers;

    /**
     * 本周新增用户数
     */
    private Long weeklyNewUsers;

    /**
     * 今日新增用户数
     */
    private Long todayNewUsers;

    /**
     * 管理员数量
     */
    private Long adminCount;

    /**
     * 每日新增用户趋势（最近7天）
     */
    private List<DailyCount> dailyUserTrend;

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
