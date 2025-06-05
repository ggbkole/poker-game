package org.jeecg.modules.ztSystem.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author 13603
 */
@Data
public class SysTagSortVo {
    @NotBlank(message = "id 不能未空")
    private String id;
    @NotBlank(message = "排序 不能为空")
    private Integer sort;
}
