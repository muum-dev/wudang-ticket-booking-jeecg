package org.jeecg.modules.wds.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.wds.dto.WdsTicketTypeQuery;
import org.jeecg.modules.wds.entity.WdsTicketType;
import org.jeecg.modules.wds.vo.WdsTicketTypeGroupVO;
import org.jeecg.modules.wds.vo.WdsTicketTypeVO;

import java.util.List;

public interface IWdsTicketTypeService extends IService<WdsTicketType> {

    IPage<WdsTicketTypeVO> queryPage(Page<WdsTicketTypeVO> page, WdsTicketTypeQuery query);

    List<WdsTicketTypeVO> listEnabled(String scenicId);

    /** 游客端票种：按 category_name 分组返回（含 fee_desc 等费用说明字段） */
    List<WdsTicketTypeGroupVO> listGrouped(String scenicId);

    WdsTicketTypeVO getTypeDetail(String id);

    void saveType(WdsTicketType type);

    void updateType(WdsTicketType type);

    void deleteType(String id);
}
