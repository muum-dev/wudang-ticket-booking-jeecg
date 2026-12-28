package org.jeecg.modules.wds.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;

@Data
public class WdsTicketSlotQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private String scenicId;
    private String ticketTypeId;
    private String status;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate beginDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    /** true 时只查询剩余可售大于0的批次 */
    private Boolean onlyAvailable;
}
