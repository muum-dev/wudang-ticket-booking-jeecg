package org.jeecg.modules.wds.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.wds.dto.WdsTicketSlotQuery;
import org.jeecg.modules.wds.entity.WdsTicketSlot;
import org.jeecg.modules.wds.vo.WdsTicketSlotVO;

import java.time.LocalDate;
import java.util.List;

public interface IWdsTicketSlotService extends IService<WdsTicketSlot> {

    IPage<WdsTicketSlotVO> queryPage(Page<WdsTicketSlotVO> page, WdsTicketSlotQuery query);

    List<WdsTicketSlotVO> listAvailable(String ticketTypeId, LocalDate bizDate);

    /** includeAll=true 时同时返回已售罄 / 已关闭批次，供预约页展示置灰态 */
    List<WdsTicketSlotVO> listAvailable(String ticketTypeId, LocalDate bizDate, boolean includeAll);

    WdsTicketSlotVO getSlotDetail(String id);

    void saveSlot(WdsTicketSlot slot);

    void updateSlot(WdsTicketSlot slot);

    void deleteSlot(String id);
}
