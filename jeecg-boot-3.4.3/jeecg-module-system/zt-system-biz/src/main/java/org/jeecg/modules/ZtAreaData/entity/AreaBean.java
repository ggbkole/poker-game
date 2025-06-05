package org.jeecg.modules.ZtAreaData.entity;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * @author 13603
 */
@Data
public class AreaBean {
    private String code;
    private String name;

    /**
     * 县
     */
    private String areaCode;

    /**
     * 市
     */
    private String cityCode;

    /**
     * 省
     */
    private String provinceCode;

    /**
     * 获取上级id
     * @return
     */
    public String getPCode() {
        if (StringUtils.isNotBlank(this.areaCode)){
            return this.areaCode;
        }
        if (StringUtils.isNotBlank(this.cityCode)){
            return this.cityCode;
        }
        if (StringUtils.isNotBlank(this.provinceCode)){
            return this.provinceCode;
        }
        return "0";
    }
}
