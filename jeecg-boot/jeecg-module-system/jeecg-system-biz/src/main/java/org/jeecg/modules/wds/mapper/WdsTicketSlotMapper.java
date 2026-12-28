package org.jeecg.modules.wds.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.wds.dto.WdsTicketSlotQuery;
import org.jeecg.modules.wds.entity.WdsTicketSlot;
import org.jeecg.modules.wds.vo.WdsTicketSlotVO;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface WdsTicketSlotMapper extends BaseMapper<WdsTicketSlot> {

    // ==================== 原子库存操作（禁止先 SELECT 再在 Java 中判断回写） ====================

    /**
     * B1 下单锁定库存：条件 UPDATE 原子扣减可售余量。
     * 影响行数为 0 表示余量不足/批次停售/不存在，调用方必须抛异常回滚。
     */
    int lockStock(@Param("slotId") String slotId, @Param("qty") int qty);

    /**
     * B2 支付确认：锁定转售出。带 locked >= qty 与 capacity - sold >= qty 保护，防止超卖和负库存。
     */
    int confirmSale(@Param("slotId") String slotId, @Param("qty") int qty);

    /**
     * 取消订单：释放锁定量。
     */
    int releaseLock(@Param("slotId") String slotId, @Param("qty") int qty);

    /**
     * B4 退票：回补库存（已售数量减少，可售余量随之恢复）。
     */
    int restoreSold(@Param("slotId") String slotId, @Param("qty") int qty);

    // ==================== 查询 ====================

    /** 库存分页：JOIN 票种、景点，带出 remaining = capacity - sold - locked */
    IPage<WdsTicketSlotVO> selectSlotPage(Page<WdsTicketSlotVO> page, @Param("query") WdsTicketSlotQuery query);

    /**
     * 某票种某天的库存批次，按开始时间升序。
     *
     * @param includeAll false：仅返回启用且剩余 > 0 的可售批次（兼容旧调用）；
     *                   true ：返回全部批次（含已售罄、已关闭），供预约页展示「已售罄 / 已关闭」置灰态
     */
    List<WdsTicketSlotVO> selectAvailableSlots(@Param("ticketTypeId") String ticketTypeId,
                                               @Param("bizDate") LocalDate bizDate,
                                               @Param("includeAll") boolean includeAll);

    /** 库存批次详情（带票种、景点） */
    WdsTicketSlotVO selectSlotDetail(@Param("id") String id);

    /** GLOBAL 票种的全天库存池：biz_date + 00:00:00 开始（不限定状态，由 Service 判断已关闭/未配置） */
    WdsTicketSlot selectGlobalPool(@Param("ticketTypeId") String ticketTypeId, @Param("bizDate") LocalDate bizDate);
}
