package org.jeecg.modules.wds.constant;

import java.time.LocalTime;
import java.util.Set;

/**
 * 武当山票务业务常量。
 */
public final class WdsConstants {

    private WdsConstants() {
    }

    /** 通用启用/是 */
    public static final String YES = "1";
    /** 通用停用/否 */
    public static final String NO = "0";

    /** 库存模式：按场次 */
    public static final String STOCK_SLOT = "SLOT";
    /** 库存模式：全场通用（按日库存池，不要求游客选择时段） */
    public static final String STOCK_GLOBAL = "GLOBAL";

    /** 订单状态 */
    public static final String ORDER_PENDING = "0";
    public static final String ORDER_PAID = "1";
    public static final String ORDER_VERIFIED = "2";
    public static final String ORDER_REFUNDED = "3";
    public static final String ORDER_CANCELLED = "4";

    /** 票明细状态 */
    public static final String ITEM_UNVERIFIED = "0";
    public static final String ITEM_VERIFIED = "1";
    public static final String ITEM_REFUNDED = "2";

    /** 核销渠道 */
    public static final String CHANNEL_GATE = "GATE";
    public static final String CHANNEL_HANDHELD = "HANDHELD";
    public static final String CHANNEL_BACKEND = "BACKEND";
    public static final Set<String> VERIFY_CHANNELS = Set.of(CHANNEL_GATE, CHANNEL_HANDHELD, CHANNEL_BACKEND);

    /** GLOBAL 票种的全天库存池起止时间（业务上不绑定时段，仅作为按日原子库存桶） */
    public static final LocalTime GLOBAL_POOL_START = LocalTime.of(0, 0, 0);
    public static final LocalTime GLOBAL_POOL_END = LocalTime.of(23, 59, 59);

    /** 实名证件校验：18 位身份证号（末位可为 X） */
    public static final String ID_CARD_REGEX = "^\\d{17}[0-9Xx]$";

    /** 联系人手机号：11 位大陆手机号 */
    public static final String PHONE_REGEX = "^1[3-9]\\d{9}$";

    /** 联系人 / 游客姓名长度范围（去除首尾空白后） */
    public static final int NAME_MIN_LENGTH = 2;
    public static final int NAME_MAX_LENGTH = 30;
}
