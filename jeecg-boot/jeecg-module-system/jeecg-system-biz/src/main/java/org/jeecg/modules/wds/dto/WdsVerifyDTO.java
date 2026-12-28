package org.jeecg.modules.wds.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 核销入参。
 */
@Data
public class WdsVerifyDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "核销码不能为空")
    @Size(max = 64, message = "核销码长度不能超过64个字符")
    private String verifyCode;

    /** GATE闸机 / HANDHELD手持机 / BACKEND后台；为空时默认 BACKEND */
    @Pattern(regexp = "^(GATE|HANDHELD|BACKEND)$", message = "核销渠道只能为GATE、HANDHELD或BACKEND")
    private String channel;
}
