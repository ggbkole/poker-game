package org.jeecg.modules.ztSystem.vo;

import lombok.Data;
import org.jeecg.modules.myValidator.ComLinkCheckCode;
import org.jeecg.modules.validation.AddAction;
import org.jeecg.modules.ztSystem.entity.SysCommonLink;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author 13603
 */
@Data
public class ComLinkBatchAddVo {
    @NotBlank(groups = AddAction.class, message = "id不允许为空")
    private String id;
    @NotNull(groups = AddAction.class, message = "是否左id 不允许为空")
    private Boolean isLeft;

    @NotBlank(groups = AddAction.class, message = "左表-右表(说明)不能为空")
    @ComLinkCheckCode(groups = AddAction.class, message = "值在后台未定义，请检查传递是否正确")
    private String code;

    @NotNull(groups = AddAction.class, message = "licks 不允许为空")
    private List<SysCommonLink> links;
}
