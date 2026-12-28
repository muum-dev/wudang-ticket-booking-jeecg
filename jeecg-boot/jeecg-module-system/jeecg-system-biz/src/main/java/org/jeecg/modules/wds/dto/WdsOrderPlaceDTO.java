package org.jeecg.modules.wds.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 下单入参：联系人 + 多位游客的票明细。
 */
@Data
public class WdsOrderPlaceDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "联系人姓名不能为空")
    @Size(max = 60, message = "联系人姓名不能超过60个字符")
    private String contactName;

    @NotBlank(message = "联系人手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "联系人手机号格式不正确")
    private String contactPhone;

    @NotEmpty(message = "至少选择一位游客")
    @Size(max = 20, message = "单笔订单最多预订20张票")
    @Valid
    private List<WdsOrderItemDTO> items;
}
