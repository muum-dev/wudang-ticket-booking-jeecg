package org.jeecg.modules.wds.util;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 订单号、核销码生成器。唯一性最终由数据库唯一键 uk_order_no / uk_item_verify_code 兜底。
 */
public final class WdsBizNoGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DateTimeFormatter ORDER_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final DateTimeFormatter CODE_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private WdsBizNoGenerator() {
    }

    /** 订单号：WDS + 14位时间 + 6位随机数，共23位 */
    public static String nextOrderNo(LocalDateTime now) {
        return "WDS" + ORDER_TIME.format(now) + String.format("%06d", RANDOM.nextInt(1_000_000));
    }

    /** 核销码：WDS + 8位日期 + 8位随机数，共19位，便于人工输入与闸机扫描 */
    public static String nextVerifyCode(LocalDateTime now) {
        return "WDS" + CODE_DATE.format(now) + String.format("%08d", RANDOM.nextInt(100_000_000));
    }
}
