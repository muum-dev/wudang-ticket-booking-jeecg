package org.jeecg.modules.wds.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 景点表 wds_scenic
 */
@Data
@TableName("wds_scenic")
@EqualsAndHashCode(callSuper = false)
public class WdsScenic implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    /** 景点名称 */
    @NotBlank(message = "景点名称不能为空")
    @Size(max = 100, message = "景点名称不能超过100个字符")
    private String scenicName;

    /** 景点编码 */
    @NotBlank(message = "景点编码不能为空")
    @Size(max = 30, message = "景点编码不能超过30个字符")
    @Pattern(regexp = "^[A-Za-z0-9_\\-]+$", message = "景点编码只能包含字母、数字、下划线和短横线")
    private String scenicCode;

    /** 开放时间 */
    @JsonFormat(pattern = "HH:mm:ss")
    @DateTimeFormat(pattern = "HH:mm:ss")
    private LocalTime openTime;

    /** 关闭时间 */
    @JsonFormat(pattern = "HH:mm:ss")
    @DateTimeFormat(pattern = "HH:mm:ss")
    private LocalTime closeTime;

    /** 日最大承载量 */
    @Min(value = 0, message = "日最大承载量不能小于0")
    @Max(value = 99999999, message = "日最大承载量过大")
    private Integer dailyCapacity;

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
