package org.jeecg.modules.ZtKhBj.vo;


import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecg.modules.myValidator.ZtDictCheck;
import org.jeecg.modules.validation.AddAction;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.annotation.ExcelCollection;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class ZtKhBjExVo {

    /**客户信息*/
    @ApiModelProperty(value = "客户信息")
    @Dict(dictTable = "zt_khxx", dicText = "name", dicCode = "id")
    @Excel(name = "客户信息",needMerge = true,width = 15,dictTable = "zt_khxx", dicText = "name", dicCode = "id")
    private String kh;

    @Excel(name = "状态",needMerge = true, width = 15,dicCode = "bjzbzt")
    @ApiModelProperty(value = "状态")
    @Dict(dicCode = "bjzbzt")
    private String state;


    @Excel(name = "强瑞编码",needMerge = true, width = 15)
    @ApiModelProperty(value = "强瑞编码")
    private String qrbm;


    /**
     * 总数
     */
    @TableField(exist = false)
    @Excel(name = "总数",needMerge = true, width = 15)
    @ApiModelProperty(value = "总数")
    private Integer totalNum;


    @ExcelCollection(name="零件列表")
    private List<LjbjExVo> ljbjExVoList;




}
