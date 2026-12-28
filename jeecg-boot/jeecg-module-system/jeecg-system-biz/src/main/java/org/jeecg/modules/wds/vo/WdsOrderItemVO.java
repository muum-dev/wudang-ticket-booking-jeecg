package org.jeecg.modules.wds.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.jeecg.modules.wds.entity.WdsOrderItem;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 票明细视图：JOIN wds_ticket_type 带出票种名称、票价、库存模式，JOIN 批次/订单带出关联信息。
 */
public class WdsOrderItemVO extends WdsOrderItem {

    private static final long serialVersionUID = 1L;

    /** wds_ticket_type.type_name */
    private String typeName;
    private String typeCode;
    private BigDecimal price;
    private String stockMode;
    private String needRealname;

    private String scenicId;
    private String scenicName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate bizDate;

    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime startTime;

    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime endTime;

    /** 以下字段在订单/票明细列表关联 wds_order 时填充 */
    private String orderNo;
    private String contactName;
    private String contactPhone;
    private String orderStatus;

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

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getStockMode() {
        return stockMode;
    }

    public void setStockMode(String stockMode) {
        this.stockMode = stockMode;
    }

    public String getNeedRealname() {
        return needRealname;
    }

    public void setNeedRealname(String needRealname) {
        this.needRealname = needRealname;
    }

    public String getScenicId() {
        return scenicId;
    }

    public void setScenicId(String scenicId) {
        this.scenicId = scenicId;
    }

    public String getScenicName() {
        return scenicName;
    }

    public void setScenicName(String scenicName) {
        this.scenicName = scenicName;
    }

    public LocalDate getBizDate() {
        return bizDate;
    }

    public void setBizDate(LocalDate bizDate) {
        this.bizDate = bizDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }
}
