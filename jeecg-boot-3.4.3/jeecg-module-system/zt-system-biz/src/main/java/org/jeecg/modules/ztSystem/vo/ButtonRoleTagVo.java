package org.jeecg.modules.ztSystem.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * @author 13603
 */
@Data
public class ButtonRoleTagVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**部门id*/
    @NotBlank(message = "roleId 不能为空")
    private String roleId;

    /**
     *是路由菜单id
     */
    @NotBlank(message = "路由菜单id 不能为空")
    private String menuId;
    /**对应的配置树的 treeIds集合*/
    private List<String> treeIdList;
    /** 授权的直接是code 就直接给该菜单添加对应code 的按钮权限 **/
    private List<String> codeList;

    public ButtonRoleTagVo() {
        super();
    }

    public ButtonRoleTagVo(String roleId,String menuId,List<String> treeIdList,List<String> codeList) {
        super();
        this.roleId = roleId;
        this.menuId = menuId;
        this.treeIdList = treeIdList;
        this.codeList = codeList;
    }
}
