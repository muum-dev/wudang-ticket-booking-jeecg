package org.jeecg.modules.wds.vo;

import org.jeecg.modules.wds.entity.WdsTicketSlot;

import java.math.BigDecimal;

/**
 * 分时库存视图：带出票种、景点名称及剩余可售数量。
 */
public class WdsTicketSlotVO extends WdsTicketSlot {

    private static final long serialVersionUID = 1L;

    private String typeName;
    private String typeCode;
    private String stockMode;
    private String scenicName;
    private BigDecimal price;

    /** capacity - sold - locked */
    private Integer remaining;

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getTypeCode() {
        return typeCode;
    }

    public void setTypeCode(String typeCode) {
        this.typeCode = typeCode;
    }

    public String getStockMode() {
        return stockMode;
    }

    public void setStockMode(String stockMode) {
        this.stockMode = stockMode;
    }

    public String getScenicName() {
        return scenicName;
    }

    public void setScenicName(String scenicName) {
        this.scenicName = scenicName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getRemaining() {
        return remaining;
    }

    public void setRemaining(Integer remaining) {
        this.remaining = remaining;
    }
}
