package org.jeecg.modules.commonTj.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.xmlbeans.impl.xb.xsdschema.Public;
import org.jeecg.modules.validation.AddAction;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author 13603
 */
@Data
public class ZtTjInfoVo {

    @Data
    public static class ParamOne{
        private String key;
        private String name;
        private String value;
    }


    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;
    /**创建人*/
    @ApiModelProperty(value = "创建人")
    private String createBy;
    /**创建日期*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;
    /**更新人*/
    @ApiModelProperty(value = "更新人")
    private String updateBy;
    /**更新日期*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private Date updateTime;

    /**编码*/
    @ApiModelProperty(value = "分类菜单id")
    @NotBlank(message = "分类菜单id")
    private String menuId;

    /**编码*/
    @ApiModelProperty(value = "编码")
    @NotBlank(message = "编码不能为空")
    private String code;
    /**名称*/
    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "统计详细信息列表")
    @NotNull(message = "tjVoList不能为空")
    private List<TjVo> tjVoList;

    @ApiModelProperty(value = "参数信息")
    private List<ParamOne> paramList;

    @ApiModelProperty(hidden = true,value = "统计数据")
    private Map<String, Object> info;
}
