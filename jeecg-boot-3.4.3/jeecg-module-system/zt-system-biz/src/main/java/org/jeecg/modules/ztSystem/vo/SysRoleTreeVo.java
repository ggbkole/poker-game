package org.jeecg.modules.ztSystem.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * @author xue
 */
@Data
public class SysRoleTreeVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**部门id*/
    @NotBlank(message = "roleId 不能为空")
    private String roleId;

    /**
     * 如果是按钮类型 该code 是路由菜单id
     */
    @NotBlank(message = "code 不能为空")
    private String code;
    /**对应的配置树的 treeIds集合*/
    private List<String> treeIdList;

    public SysRoleTreeVo() {
        super();
    }

    public SysRoleTreeVo(String roleId,String code,List<String> treeIdList) {
        super();
        this.roleId = roleId;
        this.code = code;
        this.treeIdList = treeIdList;
    }
}
