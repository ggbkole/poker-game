package org.jeecg.modules.layerManage.vo;


import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.modules.ztSystem.entity.SysTag;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @author 13603
 */
@Data
public class ZtLayerVo extends SysTag implements Serializable {

    private static final long serialVersionUID = 1L;

    /**属性名*/
    private java.lang.String propertyName;
    /**资源url*/
    private java.lang.String resourceUrl;
    /**服务类型*/
    private java.lang.String serviceType;

    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "图层日期")
    private Date layerData;

    /**星源*/
    private String starSource;
    /**分辨率*/
    private String resolutionRate;
    /**区域覆盖率*/
    private Double coverageRate;
    /**图片*/
    private String img;

    /**原始位置*/
    private java.lang.String originalPosition;
    /**拓展参数*/
    private java.lang.String exten;
    /**备注*/
    private java.lang.String remarks;

    /**是否打开 0否1是*/
    private String expand;

    /**菜单id*/
    private java.lang.String menuId;
}
