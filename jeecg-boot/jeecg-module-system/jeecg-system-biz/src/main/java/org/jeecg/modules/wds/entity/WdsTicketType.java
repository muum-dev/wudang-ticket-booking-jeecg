package org.jeecg.modules.wds.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 票种表 wds_ticket_type
 */
@Data
@TableName("wds_ticket_type")
@EqualsAndHashCode(callSuper = false)
public class WdsTicketType implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    /** 所属景点ID */
    @NotBlank(message = "所属景点不能为空")
    private String scenicId;

    /** 票种名称 */
    @NotBlank(message = "票种名称不能为空")
    @Size(max = 80, message = "票种名称不能超过80个字符")
    private String typeName;

    /** 票种编码 */
    @NotBlank(message = "票种编码不能为空")
    @Size(max = 30, message = "票种编码不能超过30个字符")
    @Pattern(regexp = "^[A-Za-z0-9_\\-]+$", message = "票种编码只能包含字母、数字、下划线和短横线")
    private String typeCode;

    /** 票面单价 */
    @NotNull(message = "票价不能为空")
    @DecimalMin(value = "0.00", message = "票价不能小于0")
    @Digits(integer = 8, fraction = 2, message = "票价最多保留两位小数")
    private BigDecimal price;

    /** 是否实名：1是 0否 */
    @NotBlank(message = "实名标识不能为空")
    @Pattern(regexp = "^[01]$", message = "实名标识只能为1或0")
    private String needRealname;

    /** 库存模式：SLOT按场次 GLOBAL全场通用（按日库存池） */
    @NotBlank(message = "库存模式不能为空")
    @Pattern(regexp = "^(SLOT|GLOBAL)$", message = "库存模式只能为SLOT或GLOBAL")
    private String stockMode;

    /** 票种分类（套餐分类，如：成人票(提前订) / 成人票(含金顶) / 索道票） */
    @Size(max = 50, message = "票种分类不能超过50个字符")
    private String categoryName;

    /** 套餐说明 */
    @Size(max = 255, message = "套餐说明不能超过255个字符")
    private String ticketDesc;

    /** 提前预订天数：0当日可订，1提前1天 */
    @Min(value = 0, message = "提前预订天数不能小于0")
    @Max(value = 30, message = "提前预订天数不能超过30")
    private Integer advanceDays;

    /** 是否含金顶/需分时：1是 0否 */
    @Pattern(regexp = "^[01]$", message = "是否含金顶只能为1或0")
    private String includeJinding;

    /** 费用说明详情：含/不含金顶、景区观光巴士、可游景点范围等 */
    @Size(max = 500, message = "费用说明不能超过500个字符")
    private String feeDesc;

    /** 状态：1启用 0停用 */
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
