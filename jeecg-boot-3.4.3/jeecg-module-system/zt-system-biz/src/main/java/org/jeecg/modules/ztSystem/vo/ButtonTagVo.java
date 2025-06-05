package org.jeecg.modules.ztSystem.vo;

import lombok.Data;
import org.jeecg.modules.myValidator.ZtDictCheck;
import org.jeecg.modules.validation.AddAction;

import javax.validation.constraints.NotBlank;

/**
 * 按钮类型的 sysTreeTag
 * @author 13603
 */
@Data
public class ButtonTagVo {
    private String id;

    @NotBlank(groups = AddAction.class, message = "pid不能为空")
    @ZtDictCheck(groups = AddAction.class, message = "pid上级不存在",dictTable = "sys_tree_tag", dicCode = "id")
    private String pid;

    @NotBlank(groups = AddAction.class, message = "按钮名称不能为空")
    private String name;

    private Integer sort;

    /**
     * 按钮的code 对应到 sysTreeTag的childCode 上
     */
    @NotBlank(groups = AddAction.class, message = "按钮的code不能为空")
    private String childCode;

    /**
     * 是否生效
     */
    private String hasOpen;

}
