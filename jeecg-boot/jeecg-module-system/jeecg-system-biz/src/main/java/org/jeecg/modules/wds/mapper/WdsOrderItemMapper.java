package org.jeecg.modules.wds.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.wds.dto.WdsOrderItemQuery;
import org.jeecg.modules.wds.entity.WdsOrderItem;
import org.jeecg.modules.wds.vo.WdsOrderItemVO;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface WdsOrderItemMapper extends BaseMapper<WdsOrderItem> {

    /** 票明细分页：JOIN wds_ticket_type 带出 type_name，JOIN 订单/批次/景点带出关联信息 */
    IPage<WdsOrderItemVO> selectItemPage(Page<WdsOrderItemVO> page, @Param("query") WdsOrderItemQuery query);

    /** 票明细详情（带票种名称等） */
    WdsOrderItemVO selectItemDetail(@Param("id") String id);

    /**
     * B5 按订单查票明细列表（主子表嵌套子查询入口）：
     * LEFT JOIN wds_ticket_type 带出 type_name，LEFT JOIN 批次、景点。
     */
    List<WdsOrderItemVO> selectItemsByOrderId(@Param("orderId") String orderId);

    /** 按订单查票明细实体（不加 JOIN，用于支付/取消/退票事务内计算） */
    List<WdsOrderItem> selectPlainByOrderId(@Param("orderId") String orderId);

    /** 按核销码查票明细 */
    WdsOrderItem selectByVerifyCode(@Param("verifyCode") String verifyCode);

    /** B3 核销：仅未核销票可更新为已核销，条件 UPDATE 防并发重复核销 */
    int verifyItem(@Param("id") String id, @Param("verifyTime") LocalDateTime verifyTime, @Param("operator") String operator);

    /** B4 退票：仅未核销票可更新为已退票 */
    int refundItem(@Param("id") String id, @Param("operator") String operator);

    /** 统计订单下仍未核销的票数；为 0 时订单状态升级为已核销 */
    int countUnverifiedByOrderId(@Param("orderId") String orderId);

    /**
     * 重复预约校验：同一证件号 + 同一票种 + 同一游玩日期下仍有效的购买数量
     * （仅统计待支付 / 已支付 / 已核销的订单与票明细，已退票、已取消、逻辑删除不计入）。
     */
    int countActivePurchase(@Param("visitorIdCard") String visitorIdCard,
                            @Param("ticketTypeId") String ticketTypeId,
                            @Param("bizDate") java.time.LocalDate bizDate);

    /**
     * 含金顶重复预约校验：同一证件号 + 同一游玩日期下，已存在任意含金顶套餐
     * （wds_ticket_type.include_jinding='1'）的有效购买。
     */
    int countActiveJindingPurchase(@Param("visitorIdCard") String visitorIdCard,
                                   @Param("bizDate") java.time.LocalDate bizDate);
}
