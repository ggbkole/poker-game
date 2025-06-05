package org.jeecg.modules.ztSystem.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 13603
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VariableObjVo {
    private Object Obj;
    private Class<? > typeClass;
}
