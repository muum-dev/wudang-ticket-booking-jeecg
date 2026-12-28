package org.jeecg.modules.wds.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 游客端票种分组视图：按 category_name 分组返回可售套餐。
 */
public class WdsTicketTypeGroupVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 票种分类（如：成人票(含金顶)） */
    private String categoryName;

    /** 该分类下套餐数量 */
    private int count;

    /** 该分类下的套餐列表（按价格升序） */
    private List<WdsTicketTypeVO> types = new ArrayList<>();

    public WdsTicketTypeGroupVO() {
    }

    public WdsTicketTypeGroupVO(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public List<WdsTicketTypeVO> getTypes() {
        return types;
    }

    public void setTypes(List<WdsTicketTypeVO> types) {
        this.types = types == null ? new ArrayList<>() : types;
    }
}
