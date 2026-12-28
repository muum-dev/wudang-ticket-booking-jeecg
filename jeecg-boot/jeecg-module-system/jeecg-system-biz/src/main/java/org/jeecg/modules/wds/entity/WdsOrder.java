package org.jeecg.modules.wds.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单主表 wds_order
 */
@Data
@TableName("wds_order")
@EqualsAndHashCode(callSuper = false)
public class WdsOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    /** 订单号 */
    private String orderNo;

    /** 联系人 */
    private String contactName;

    /** 联系人手机号 */
    private String contactPhone;

    /** 订单原价合计 */
    private BigDecimal totalAmount;

    /** 实付金额（支付成功时写入） */
    private BigDecimal payAmount;

    /** 0待支付 1已支付 2已核销 3已退票 4已取消 */
    private String orderStatus;

    /** 支付时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;

    private String createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    private String updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 删除标识：0正常 1已删除 */
    @TableLogic(value = "0", delval = "1")
    private Integer delFlag;
}
