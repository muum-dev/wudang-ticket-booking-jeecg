package org.jeecg.modules.wds.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class WdsScenicQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private String scenicName;
    private String scenicCode;
    private String status;
}
