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
import java.time.LocalDateTime;

/**
 * 票明细表 wds_order_item（订单的子表，一条记录对应一位游客的一张票）
 */
@Data
@TableName("wds_order_item")
@EqualsAndHashCode(callSuper = false)
public class WdsOrderItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    /** 订单ID */
    private String orderId;

    /** 库存批次ID（SLOT 指向具体时段；GLOBAL 指向全天库存池） */
    private String slotId;

    /** 票种ID */
    private String ticketTypeId;

    /** 游客姓名 */
    private String visitorName;

    /** 游客证件号 */
    private String visitorIdCard;

    /** 核销码（全局唯一） */
    private String verifyCode;

    /** 0未核销 1已核销 2已退票 */
    private String itemStatus;

    /** 核销时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime verifyTime;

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
