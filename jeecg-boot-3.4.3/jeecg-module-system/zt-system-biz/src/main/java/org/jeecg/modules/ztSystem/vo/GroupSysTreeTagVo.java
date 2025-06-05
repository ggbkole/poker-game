package org.jeecg.modules.ztSystem.vo;

import lombok.Data;
import org.jeecg.modules.ztSystem.entity.SysTreeTag;

import java.util.List;

/**
 * @author 13603
 */
@Data
public class GroupSysTreeTagVo {
    private String name;
    private String code;
    private List<SysTreeTag> tagList;
}
