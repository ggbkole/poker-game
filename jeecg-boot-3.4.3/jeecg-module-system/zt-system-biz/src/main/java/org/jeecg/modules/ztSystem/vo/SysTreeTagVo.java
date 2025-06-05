package org.jeecg.modules.ztSystem.vo;

import lombok.Data;
import org.jeecg.modules.ztSystem.entity.SysTreeTag;

import java.io.Serializable;

/**
 * @author 13603
 */
@Data
public class SysTreeTagVo extends SysTreeTag  implements Serializable {
    private static final long serialVersionUID = 1L;

    /* sys_role_tree 表id  */
    private String keyId;
}
