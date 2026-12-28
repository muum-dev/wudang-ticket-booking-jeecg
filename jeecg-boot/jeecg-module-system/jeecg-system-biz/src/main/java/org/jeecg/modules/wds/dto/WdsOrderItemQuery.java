package org.jeecg.modules.wds.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class WdsOrderItemQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private String orderId;
    private String orderNo;
    private String ticketTypeId;
    private String visitorName;
    private String visitorIdCard;
    private String itemStatus;
    private String verifyCode;
}
