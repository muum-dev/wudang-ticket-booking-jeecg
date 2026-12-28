package org.jeecg.modules.wds.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 分时库存表 wds_ticket_slot
 * <p>
 * 库存扣减只能通过 WdsTicketSlotMapper 中的条件 UPDATE 完成，禁止先查余量再回写。
 */
@Data
@TableName("wds_ticket_slot")
@EqualsAndHashCode(callSuper = false)
public class WdsTicketSlot implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    /** 所属景点ID（由票种自动带出，后端强制校验） */
    private String scenicId;

    /** 票种ID */
    @NotBlank(message = "票种不能为空")
    private String ticketTypeId;

    /** 游玩日期 */
    @NotNull(message = "游玩日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate bizDate;

    /** 时段开始时间；GLOBAL 库存池固定为 00:00:00 */
    @JsonFormat(pattern = "HH:mm:ss")
    @DateTimeFormat(pattern = "HH:mm:ss")
    private LocalTime startTime;

    /** 时段结束时间；GLOBAL 库存池固定为 23:59:59 */
    @JsonFormat(pattern = "HH:mm:ss")
    @DateTimeFormat(pattern = "HH:mm:ss")
    private LocalTime endTime;

    /** 可售总量 */
    @NotNull(message = "库存总量不能为空")
    @Min(value = 1, message = "库存总量必须大于0")
    private Integer capacity;

    /** 已售数量（只能由支付/退票 SQL 变更） */
    private Integer sold;

    /** 已锁定数量（只能由下单/取消/支付 SQL 变更） */
    private Integer locked;

    /** 状态：1可售 0停售 */
    @NotBlank(message = "状态不能为空")
    @Pattern(regexp = "^[01]$", message = "状态只能为1或0")
    private String status;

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
