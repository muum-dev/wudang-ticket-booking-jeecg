package org.jeecg.modules.wds.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.wds.dto.WdsOrderQuery;
import org.jeecg.modules.wds.entity.WdsOrder;
import org.jeecg.modules.wds.vo.WdsOrderVO;

import java.time.LocalDateTime;

@Mapper
public interface WdsOrderMapper extends BaseMapper<WdsOrder> {

    /**
     * B5 订单分页（主子表嵌套）：resultMap 中 collection 通过子查询
     * WdsOrderItemMapper.selectItemsByOrderId 带出票明细列表（票明细再 JOIN 票种带出 type_name）。
     */
    IPage<WdsOrderVO> selectOrderPage(Page<WdsOrderVO> page, @Param("query") WdsOrderQuery query);

    /** 订单详情（含票明细列表） */
    WdsOrderVO selectOrderDetail(@Param("id") String id);

    /** 锁定订单行，串行化同一订单的支付/取消/核销/退票，避免状态竞争 */
    WdsOrder selectByIdForUpdate(@Param("id") String id);

    /** B2 支付：仅当订单仍为待支付时置为已支付，并写入 pay_time、pay_amount */
    int markPaid(@Param("id") String id, @Param("payTime") LocalDateTime payTime, @Param("operator") String operator);

    /** 取消：仅待支付 -> 已取消 */
    int markCancelled(@Param("id") String id, @Param("operator") String operator);

    /** B3 全部票明细核销完成：已支付 -> 已核销 */
    int markVerified(@Param("id") String id, @Param("operator") String operator);

    /** B4 退票：已支付 -> 已退票 */
    int markRefunded(@Param("id") String id, @Param("operator") String operator);
}
