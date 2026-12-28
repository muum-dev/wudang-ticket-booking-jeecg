package org.jeecg.modules.wds.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 通用主键入参：支付 / 取消 / 退票。
 * 退票时 id 传票明细ID，服务层按整单退票处理。
 */
@Data
public class WdsIdDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "主键不能为空")
    private String id;
}
