package org.jeecg.modules.wds.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.jeecg.modules.wds.entity.WdsScenic;

import java.util.List;

@Mapper
public interface WdsScenicMapper extends BaseMapper<WdsScenic> {

    /** 启用中的景点下拉列表 */
    List<WdsScenic> selectEnabledList();
}
