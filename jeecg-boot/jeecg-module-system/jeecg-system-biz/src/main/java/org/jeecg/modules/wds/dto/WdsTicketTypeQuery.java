package org.jeecg.modules.wds.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class WdsTicketTypeQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private String scenicId;
    private String typeName;
    private String typeCode;
    private String stockMode;
    private String categoryName;
    private String includeJinding;
    private String status;
}
