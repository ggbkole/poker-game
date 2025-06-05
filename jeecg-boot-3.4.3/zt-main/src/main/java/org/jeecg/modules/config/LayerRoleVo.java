package org.jeecg.modules.config;

import lombok.Data;
import org.jeecg.modules.aspect.annotation.comLink.*;
import org.jeecg.modules.enums.ComLinkEnum;
import org.jeecg.modules.myValidator.ZtDictCheck;
import org.jeecg.modules.validation.AddAction;

/**
 *  demo 后面删除
 * @author 13603
 */
@Data
@ZtLinkCode(ComLinkEnum.LAYER_ROLE)
public class LayerRoleVo {

    /**
     * 图层id  表示一个图层 可以被多个角色持有
     */
    @ZtLinkLeftId(prefixName = "layer", type = LinkMany.class)
    @ZtDictCheck(groups = AddAction.class, message = "layerId：没有这个图层请检查",dictTable = "zt_layer", dicCode = "id")
    private String layerId;
    /**
     * 角色id  表示一个角色可以持有多个不同的图层
     */
    @ZtLinkRightId(tableName = "sys_role", prefixName = "role", type = LinkMany.class)
    @ZtDictCheck(groups = AddAction.class, message = "roleId：没有这个角色请检查",dictTable = "sys_role", dicCode = "id")
    private String roleId;

    /**
     * 是否打开
     */
    @ZtFieldMapping("expand1")
    private String isOpen;

}
