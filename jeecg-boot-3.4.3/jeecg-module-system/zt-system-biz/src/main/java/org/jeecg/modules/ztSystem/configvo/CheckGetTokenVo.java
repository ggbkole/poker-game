package org.jeecg.modules.ztSystem.configvo;

import lombok.Data;

/**
 * 检查对应的配置项是否可以 通过用户名获取token的校验         LoginController  -->  getTokenByName
 * @author 13603
 */
@Data
public class CheckGetTokenVo {
    private Boolean open;
    private String menuId;
}
