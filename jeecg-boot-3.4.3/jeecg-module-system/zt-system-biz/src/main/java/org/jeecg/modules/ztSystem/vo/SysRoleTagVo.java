package org.jeecg.modules.ztSystem.vo;

import lombok.Data;
import org.jeecg.modules.ztSystem.entity.SysRoleTag;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author 13603
 */
@Data
public class SysRoleTagVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**部门id*/
    @NotBlank(message = "roleId 不能为空")
    private String roleId;

    @NotBlank(message = "code 不能为空")
    private String code;
    /**对应的配置树的 treeIds集合*/

    private List<TableTagId> tableTagIds = new ArrayList<>();


    @Data
    public static class TableTagId implements Serializable{
        private static final long serialVersionUID = 1L;

        @NotBlank(message = "tableName 不能为空")
        private String tableName;

        private List<SysRoleTag> tagIdList;

    }
}
