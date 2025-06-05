package org.jeecg.modules.layerManage.strategy.menTag;

import cn.hutool.core.bean.BeanUtil;
import org.jeecg.modules.layerManage.entity.ZtLayer;
import org.jeecg.modules.layerManage.service.IZtLayerService;
import org.jeecg.modules.layerManage.vo.ZtLayerVo;
import org.jeecg.modules.ztSystem.entity.SysTag;
import org.jeecg.modules.ztSystem.service.ISysTagService;
import org.jeecg.modules.ztSystem.strategy.AbstractMenuTagHandle;
import org.jeecg.modules.ztSystem.strategy.MenuTagStrategy;
import org.jeecg.modules.ztSystem.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author 13603
 * 成果目录图层 构建出树形数据
 * 参数传递 ?templateCode=menu_zt_layer&type= 0（树）或1（列表)  请求体空对象  {}
 */
@Component("menu_zt_layer")
public class MenuTagHandle  extends AbstractMenuTagHandle{
    @Autowired
    private IZtLayerService ztLayerService;

    @Autowired
    private ISysTagService sysTagService;

    @Autowired
    private CommonUtil commonUtil;

    @Override
    public List<SysTag> getTargetList(String id, String templateCode,Map<String,String> params) {

        List<ZtLayer> list = new ArrayList<>();
        // 当前用户是否是管理员角色
        Boolean bool = commonUtil.checkLoginUserContainsOneAdminRoles();
        if (bool){
            list = ztLayerService.list();
        }else {
            list = ztLayerService.listByUser();
        }
        List<SysTag> layerList = Optional.ofNullable(list)
                .orElse(new ArrayList<>()).stream()
                .map(item -> {
                    SysTag ztLayerVo = new ZtLayerVo();
                    BeanUtil.copyProperties(item,ztLayerVo);
                    // 上级 就是他的菜单id
                    ztLayerVo.setPid(item.getMenuId());
                    ztLayerVo.setPids(item.getMenuIds());
                    return ztLayerVo;
                }) .collect(Collectors.toList());
        return layerList;
    }

    @Override
    public Boolean isDiyQuerySysTag() {
        return true;
    }

    @Override
    public List<SysTag> getSysTagList(String id, String templateCode, Map<String, String> params) {
        List<SysTag> sysTagList =null;
        // 当前用户是否是管理员角色
        Boolean bool = commonUtil.checkLoginUserContainsOneAdminRoles();
        // 获取sysTagList 并设置setChildren起关联的图层数据
        if (bool){
            sysTagList = sysTagService.queryListByCode(templateCode);
        }else {
            sysTagList = sysTagService.queryListByUserAndCode(templateCode);
        }
        return sysTagList;
    }

}
