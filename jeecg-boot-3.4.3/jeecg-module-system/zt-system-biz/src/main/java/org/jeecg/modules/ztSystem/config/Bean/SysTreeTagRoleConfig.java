package org.jeecg.modules.ztSystem.config.Bean;

import lombok.Data;
import org.jeecg.modules.aspect.annotation.comLink.*;
import org.jeecg.modules.enums.ComLinkEnum;
import org.jeecg.modules.myValidator.ZtDictCheck;
import org.jeecg.modules.validation.AddAction;
import org.jeecg.modules.validation.DeleteAction;

import javax.validation.constraints.NotBlank;

/**
 * @author 13603
 */
@Data
@ZtLinkCode(ComLinkEnum.DATA_RULE_ROLE)
public class SysTreeTagRoleConfig {

    /**
     * 一个数据规则可以被多个 不同角色持有
     */
    @ZtLinkLeftId(prefixName = "Rule", type = LinkMany.class)
    @ZtDictCheck(groups = AddAction.class, message = "未找到 数据规则id",dictTable = "zt_data_rule", dicCode = "id")
    @NotBlank(groups = DeleteAction.class, message = "删除数据时：dataRuleId：数据规则id不能为空")
    private String dataRuleId;
    /**
     * 角色id 一个角色只能持有一个数据规则
     */
    @ZtLinkRightId(tableName = "sys_role", prefixName = "role", type = LinkOne.class)
    @ZtDictCheck(groups = AddAction.class, message = "roleId：没有这个角色请检查",dictTable = "sys_role", dicCode = "id")
    @NotBlank(groups = DeleteAction.class, message = "删除数据时：roleId：roleId不能为空")
    private String roleId;

}
