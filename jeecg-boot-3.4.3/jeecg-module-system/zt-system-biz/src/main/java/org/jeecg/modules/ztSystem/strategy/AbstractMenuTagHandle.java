package org.jeecg.modules.ztSystem.strategy;

import org.jeecg.modules.ztSystem.entity.SysTag;
import org.jeecg.modules.ztSystem.service.ISysTagService;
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
 */
@Component
public abstract class AbstractMenuTagHandle implements MenuTagStrategy{
    @Autowired
    private ISysTagService sysTagService;

    /**
     * 返回 Tree 结构数据
     * @param id
     * @param templateCode
     * @return
     */
    public List<? extends SysTag> createTree(String id, String templateCode,Map<String,String> params) {
        List<SysTag> sysTagList =new ArrayList<>();
        if (this.isDiyQuerySysTag()){
            sysTagList = Optional.ofNullable(this.getSysTagList(id, templateCode, params)).orElse(new ArrayList<>()) ;
        }else {
            sysTagList = sysTagService.queryListByCode(templateCode);
        }
        List<SysTag> layerList = this.getTargetList(id,templateCode,params);
        boolean b = sysTagList.addAll(layerList);
        return sysTagService.createTree(sysTagList,id);
    }

    /**
     * 返回list 数据
     * @param id
     * @param templateCode
     * @return
     */
    public List<? extends SysTag> createList(String id, String templateCode,Map<String,String> params) {
        List<SysTag> sysTagList =new ArrayList<>();
        if (this.isDiyQuerySysTag()){
            sysTagList = Optional.ofNullable(this.getSysTagList(id, templateCode, params)).orElse(new ArrayList<>()) ;
        }else {
            sysTagList = sysTagService.queryListByCode(templateCode);
        }
        List<SysTag> layerList = this.getTargetList(id,templateCode,params);
        layerList.addAll(sysTagList);
        return layerList;
    }
}
