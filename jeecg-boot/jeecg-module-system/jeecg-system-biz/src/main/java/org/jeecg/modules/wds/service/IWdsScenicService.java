package org.jeecg.modules.wds.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.wds.dto.WdsScenicQuery;
import org.jeecg.modules.wds.entity.WdsScenic;

import java.util.List;

public interface IWdsScenicService extends IService<WdsScenic> {

    IPage<WdsScenic> queryPage(Page<WdsScenic> page, WdsScenicQuery query);

    List<WdsScenic> listEnabled();

    void saveScenic(WdsScenic scenic);

    void updateScenic(WdsScenic scenic);

    void deleteScenic(String id);
}
