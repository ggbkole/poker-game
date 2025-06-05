package org.jeecg.modules.layerManage.vo;

import lombok.Data;
import org.jeecg.modules.ztSystem.entity.SysTag;

import java.io.Serializable;

/**
 * @author 13603
 */
@Data
public class SysRoleCheckVo extends SysTag implements Serializable {
    private static final long serialVersionUID = 1L;

    /**分类 菜单id*/
    private String menuId;
    private String title;
    /**文档管理 表单table默认选中*/
    private boolean checked;
    /**文档管理 表单table 用户账号*/
    private String username;
    /**文档管理 表单table 用户邮箱*/
    private String email;
    /**文档管理 表单table 角色编码*/
    private String roleCode;
}
