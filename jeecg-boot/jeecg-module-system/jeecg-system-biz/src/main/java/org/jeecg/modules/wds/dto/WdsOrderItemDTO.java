package org.jeecg.modules.wds.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 下单票明细入参：一条记录对应一位游客的一张票。
 */
@Data
public class WdsOrderItemDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "票种不能为空")
    private String ticketTypeId;

    /**
     * 库存批次ID。
     * SLOT 票种必填；GLOBAL 票种无需传（后端按票种+日期解析全天库存池）。
     */
    private String slotId;

    /** 游玩日期，必填 */
    @NotNull(message = "游玩日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate bizDate;

    /** 游客姓名；实名票必填 */
    @Size(max = 60, message = "游客姓名不能超过60个字符")
    private String visitorName;

    /** 游客证件号；实名票必填 */
    @Size(max = 30, message = "证件号不能超过30个字符")
    private String visitorIdCard;
}
