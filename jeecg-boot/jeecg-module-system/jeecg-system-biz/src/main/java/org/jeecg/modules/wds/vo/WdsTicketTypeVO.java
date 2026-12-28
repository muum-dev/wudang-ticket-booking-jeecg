package org.jeecg.modules.wds.vo;

import org.jeecg.modules.wds.entity.WdsTicketType;

/**
 * 票种视图：JOIN wds_scenic 带出景点名称。
 */
public class WdsTicketTypeVO extends WdsTicketType {

    private static final long serialVersionUID = 1L;

    private String scenicName;

    public String getScenicName() {
        return scenicName;
    }

    public void setScenicName(String scenicName) {
        this.scenicName = scenicName;
    }
}
