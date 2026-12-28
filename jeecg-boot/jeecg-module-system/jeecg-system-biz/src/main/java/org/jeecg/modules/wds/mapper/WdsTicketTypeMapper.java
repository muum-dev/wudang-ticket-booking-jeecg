package org.jeecg.modules.wds.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.wds.dto.WdsTicketTypeQuery;
import org.jeecg.modules.wds.entity.WdsTicketType;
import org.jeecg.modules.wds.vo.WdsTicketTypeVO;

import java.util.List;

@Mapper
public interface WdsTicketTypeMapper extends BaseMapper<WdsTicketType> {

    /** 票种分页：LEFT JOIN wds_scenic 带出景点名称 */
    IPage<WdsTicketTypeVO> selectTypePage(Page<WdsTicketTypeVO> page, @Param("query") WdsTicketTypeQuery query);

    /** 启用票种下拉（scenicId 为空时返回全部启用票种） */
    List<WdsTicketTypeVO> selectEnabledTypes(@Param("scenicId") String scenicId);

    /** 票种详情（带景点名称） */
    WdsTicketTypeVO selectTypeDetail(@Param("id") String id);
}
