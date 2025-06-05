package org.jeecg.modules.excel.vo;

import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * @author 13603
 */
@Data
public class ErrorMsg implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 错误行数
     */
    @Excel(name = "Excel错误行数", width = 15)
    private Integer excelLine;

    @Excel(name = "ID", width = 22)
    private String id;

    @Excel(name = "名称", width = 25)
    private String name;
    /**
     * 错误信息
     */
    @Excel(name = "错误信息", width = 200,height = 20)
    private String errorMsg;


}
