package org.example.cmmaicodebacktend.model.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * DeepSeek 余额信息 VO
 */
@Data
public class DeepSeekBalanceVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 当前账户是否有余额可供 API 调用
     */
    private Boolean isAvailable;

    /**
     * 余额详情列表
     */
    private List<BalanceInfo> balanceInfos;

    /**
     * 余额信息
     */
    @Data
    public static class BalanceInfo implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        /**
         * 货币类型 (CNY, USD)
         */
        private String currency;

        /**
         * 总的可用余额
         */
        private String totalBalance;

        /**
         * 未过期的赠金余额
         */
        private String grantedBalance;

        /**
         * 充值余额
         */
        private String toppedUpBalance;
    }
}
