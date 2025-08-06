package org.jeecg.modules.bjConfig.ZtRcl.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.lang.StringUtils;
import org.jeecg.modules.ZtKhBj.Enums.FyTypeEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.service.IZtFymxService;
import org.jeecg.modules.ZtKhBj.vo.BjAllDataVo;
import org.jeecg.modules.bjConfig.ZtRcl.entity.ZtRcl;
import org.jeecg.modules.bjConfig.ZtRcl.mapper.ZtRclMapper;
import org.jeecg.modules.bjConfig.ZtRcl.service.IZtRclService;
import org.jeecg.modules.bjConfig.bjzcfy.service.BjftTypeServiceImpl;
import org.jeecg.modules.bjConfig.util.MatchPriority;
import org.jeecg.modules.vlChat.util.ChatVoFactoryUtil;
import org.jeecg.modules.vlChat.vo.TuzhiData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Map;

/**
 * @Description: 热处理成本
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Service
@MatchPriority(2)
public class ZtRclServiceImpl extends ServiceImpl<ZtRclMapper, ZtRcl> implements IZtRclService {

    @Autowired
    private IZtFymxService ztFymxService;

    /**
     * 报价组成 配置
     */
    @Autowired
    private BjftTypeServiceImpl bjftTypeService;

    /**
     * 热处理匹配
     * @param item
     * @param tuzhiData
     */
    @Override
    public void matchExecute(ZtLjbj item, TuzhiData tuzhiData) {
        // 热处理
        String rcl = tuzhiData.getTuZhi().getRcl();
        if (StringUtils.isBlank(rcl)){
            return;
        }
        rcl = rcl.replaceAll("\\s", "");
        QueryWrapper<ZtRcl> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtRcl::getType,rcl);
        ZtRcl one = this.getOne(queryWrapper);
        if (one==null){
            // 这里没有证明 成本热处理库不存在
            one = new ZtRcl();
            one.setType(rcl);
            this.save(one);
            return;
        }
        // 热处理
        item.setRcl(one.getId());
    }


    /**
     * 计算热处理成本
     * @param item
     * @param bjAllDataVo
     */
    @Override
    public void computeBj(ZtLjbj item, BjAllDataVo bjAllDataVo) {
        int px = bjAllDataVo.getIndex();
        bjAllDataVo.setIndex(px+1);
        String rcl = item.getRcl();
        ZtRcl rclItem=null;
        if (StringUtils.isNotBlank(rcl) ){
            rclItem = this.getById(rcl);
        }
        bjAllDataVo.setTableData(FyTypeEnum.RCLF,rclItem);
        // 热处理费 = 毛重(kg) × 成本（元/kg） × 数量
        Double mz = item.gainMz();
        Integer num = item.getNum();
        String bz="未匹配到对应的热处理,无法计算热处理成本！";
        Double cbdj=0.0;
        if (rclItem!=null){
            cbdj = rclItem.getCbdj();
        }
        Double fy = mz * cbdj * num;

        mz = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(mz);
        cbdj = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(cbdj);


        // 检查报价组成中材料费是否开启
        Boolean flag = bjftTypeService.check(FyTypeEnum.RCLF);
        if (!flag){
            fy = 0.0;
            bz += ";"+FyTypeEnum.RCLF.getText()+"组成被关闭";
        }


        // 保存数据
        ZtFymx ztFymx = new ZtFymx();
        ztFymx.setType(FyTypeEnum.RCLF.getValue());
        ztFymx.setFy(fy);
        ztFymx.setJsgsInfo("毛重(kg) × 成本（元/kg） × 数量");
        ztFymx.setJsgs(mz+"*"+cbdj + "*" + num);
        ztFymx.setPx(px);
        ztFymx.setBz(bz);
        ztFymx.setMainId(item.getId());
        ztFymxService.save(ztFymx);
        // 热处理费
        bjAllDataVo.setFymx(FyTypeEnum.RCLF,ztFymx);
    }
}
