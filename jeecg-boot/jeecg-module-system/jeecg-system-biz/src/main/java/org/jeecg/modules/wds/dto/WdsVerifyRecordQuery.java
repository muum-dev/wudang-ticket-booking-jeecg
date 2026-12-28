package org.jeecg.modules.wds.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class WdsVerifyRecordQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private String orderNo;
    private String verifyCode;
    private String visitorName;
    private String verifyBy;
    private String verifyChannel;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime beginTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
