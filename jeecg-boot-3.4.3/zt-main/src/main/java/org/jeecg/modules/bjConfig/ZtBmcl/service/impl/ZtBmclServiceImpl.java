package org.jeecg.modules.bjConfig.ZtBmcl.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.lang.StringUtils;
import org.jeecg.modules.ZtKhBj.Enums.BjlxEnum;
import org.jeecg.modules.ZtKhBj.Enums.FyTypeEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.service.IZtFymxService;
import org.jeecg.modules.ZtKhBj.vo.BjAllDataVo;
import org.jeecg.modules.bjConfig.ZtBmcl.entity.ZtBmcl;
import org.jeecg.modules.bjConfig.ZtBmcl.mapper.ZtBmclMapper;
import org.jeecg.modules.bjConfig.ZtBmcl.service.IZtBmclService;
import org.jeecg.modules.bjConfig.ZtClcb.entity.ZtClcb;
import org.jeecg.modules.bjConfig.ZtLxbm.entity.ZtLxbm;
import org.jeecg.modules.bjConfig.ZtLxbm.service.IZtLxbmService;
import org.jeecg.modules.bjConfig.ZtRcl.controller.ZtRclController;
import org.jeecg.modules.bjConfig.ZtRcl.entity.ZtRcl;
import org.jeecg.modules.bjConfig.ZtRcl.service.IZtRclService;
import org.jeecg.modules.bjConfig.bjzcfy.service.BjftTypeServiceImpl;
import org.jeecg.modules.bjConfig.rgcb.vo.Bmcl;
import org.jeecg.modules.bjConfig.util.MatchPriority;
import org.jeecg.modules.vlChat.util.ChatVoFactoryUtil;
import org.jeecg.modules.vlChat.vo.TuzhiData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 表面处理成本
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Service
@MatchPriority(6)
public class ZtBmclServiceImpl extends ServiceImpl<ZtBmclMapper, ZtBmcl> implements IZtBmclService {

    @Autowired
    private IZtFymxService ztFymxService;

    @Autowired
    private Bmcl bmclConfig;

    /**
     * 报价组成 配置
     */
    @Autowired
    private BjftTypeServiceImpl bjftTypeService;


    @Autowired
    private IZtLxbmService ztLxbmService;

    @Autowired
    @Lazy
    private IZtRclService ztRclService;

    /**
     * 表面处理类型
     * @param item
     * @param tuzhiData
     */
    @Override
    public void matchExecute(ZtLjbj item, TuzhiData tuzhiData) {
        // 获取表面处理类型
        String finish = tuzhiData.getTuZhi().getFinish();
        if (StringUtils.isBlank(finish)){
            return;
        }
        finish = finish.replaceAll("\\s", "");

        List<ZtBmcl> bmclList = this.getBmclList();
        // 获取相似度最高的材料
        ZtBmcl bmclItem = ztLxbmService.getSimilarityBmcl(finish, bmclList, tuzhiData);
        if (bmclItem==null){
            // 如果没有有可能被分配到热处理了 因为图纸原因这两个可能混淆
            List<ZtRcl> rclList = ztRclService.getRclList();
            // 获取相似度最高的材料
            ZtRcl rclItem = ztLxbmService.getSimilarityRcl(finish, rclList, tuzhiData);
            if (rclItem!=null){
                // 热处理
                item.setRcl(rclItem.getId());
            }
            return;
        }

//        QueryWrapper<ZtBmcl> queryWrapper = new QueryWrapper<>();
//        queryWrapper.lambda().eq(ZtBmcl::getName,finish);
//        ZtBmcl one = this.getOne(queryWrapper);
//        if (one==null){
//            // 这里没有证明库里面没有
//            one = new ZtBmcl();
//            one.setName(finish);
//            this.save(one);
//            return;
//        }
        // 设置匹配到的表面处理类型
        item.setBmcl(bmclItem.getId());
    }

    /**
     * 计算表面处理成本
     * @param item
     * @param bjAllDataVo
     */
    @Override
    public void computeBj(ZtLjbj item,BjAllDataVo bjAllDataVo) {
        int px = bjAllDataVo.getIndex();
        bjAllDataVo.setIndex(px+1);
        // bmclConfig
        String bmcl = item.getBmcl();
        Integer num = item.getNum();
        // 毛重
        Double mz = item.gainMz();
        ZtBmcl bmclItem = null;
        if (StringUtils.isNotBlank(bmcl) ){
            bmclItem = this.getById(bmcl);
        }
        bjAllDataVo.setTableData(FyTypeEnum.BCF,bmclItem);
        // 总费用
        Double fy = 0.0;
        String bz="";
        String info="";
        String jsgs="";
        if (bmclItem==null){
            bz="未匹配到对应的表面处理,无法计算【表处费】";
        }else {
            // 可以匹配到的
            Double mjdj = bmclItem.getMjdj();
            // 面积单价有填的按照面积计算
            if (mjdj>0){
                // 按照面积计算(dm2)
                // 按面积核算的成本单价(元/dm²) * 表面积
                Double bmj = item.getBmj();
                bmj = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(bmj);
                fy = bmj * mjdj*num;
                info="表面积 × 按面积核算的成本单价(元/dm²)  × 数量";
                jsgs = bmj+"*"+mjdj+"*"+num;
           // 如果表面积没有 判断重量是否 大于 设定的值 是按照重量算
            }else if (mz > bmclConfig.getZl()){
                // 表处理成本 = 毛重 × 按重量核算单价（元/kg） × 数量
                fy = mz * bmclItem.getZldj() * num;

                info="毛重(kg) × 按重量核算单价（元/kg）× 数量";
                mz = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(mz);
                jsgs = mz+"*"+bmclItem.getZldj() +"*"+num;
           // 不然安装件数来算
            }else {
                fy = bmclItem.getSldj()* num;
                info="件单价× 数量";
                jsgs = bmclItem.getSldj()+"*"+ num;
            }
            // 如果最终的费用 没有大于最低消费 则是最低消费
            if (fy<bmclItem.getZdxf()){
                info = "["+ info+"] < 最低消费（"+bmclItem.getZdxf()+")";
                jsgs = ""+bmclItem.getZdxf();
                fy = bmclItem.getZdxf();
            }
        }


        // 检查报价组成中材料费是否开启
        Boolean flag = bjftTypeService.check(FyTypeEnum.BCF);
        if (!flag){
            fy = 0.0;
            bz += ";"+FyTypeEnum.BCF.getText()+"组成被关闭";
        }


        // 保存数据
        ZtFymx ztFymx = new ZtFymx();
        ztFymx.setType(FyTypeEnum.BCF.getValue());
        ztFymx.setFy(fy);
        ztFymx.setJsgsInfo(info);
        ztFymx.setJsgs(jsgs);
        ztFymx.setPx(px);
        ztFymx.setBz(bz);
        ztFymx.setMainId(item.getId());
        //ztFymxService.save(ztFymx);
        // 表面处理费用
        bjAllDataVo.setFymx(FyTypeEnum.BCF,ztFymx);
    }


    /**
     * 获取表面处理 并且带别名的数据
     * @return
     */
    @Override
    public List<ZtBmcl> getBmclList() {
        List<ZtBmcl> list = Optional.ofNullable(this.list()).orElse(new ArrayList<>());
        // 材料id 列表
        List<String> bmclIdList = list.stream().map(ZtBmcl::getId).collect(Collectors.toList());
        // 获取数据
        Map<String,List<ZtLxbm>> mapLxbm= ztLxbmService.getMapByTypeAndMainIds(BjlxEnum.BMCL,bmclIdList);
        for (ZtBmcl item : list) {
            List<ZtLxbm> lxbmList = Optional.ofNullable(mapLxbm.get(item.getId())).orElse(new ArrayList<>());
            item.setLxbmList(lxbmList);
        }
        return list;
    }


    /**
     * 批量删除
     * @param ids
     */
    @Override
    public void myRemoveByIds(List<String> ids) {
        for (String id : ids) {
            this.myRemoveById(id);
        }
    }

    /**
     * 级联删除
     * @param id
     */
    @Override
    public void myRemoveById(String id) {
        this.removeById(id);
        ztLxbmService.removeByMainId(id);
    }

    @Override
    public List<ZtBmcl> xsdQuery(String name) {
        List<ZtBmcl> list = Optional.ofNullable(this.list()).orElse(new ArrayList<>()) ;
        // 材料id 列表
        List<String> bmclIdList = list.stream().map(ZtBmcl::getId).collect(Collectors.toList());
        // 获取数据
        Map<String,List<ZtLxbm>> mapLxbm= ztLxbmService.getMapByTypeAndMainIds(BjlxEnum.BMCL,bmclIdList);
        for (ZtBmcl item : list) {
            List<ZtLxbm> lxbmList = Optional.ofNullable(mapLxbm.get(item.getId())).orElse(new ArrayList<>());
            item.setLxbmList(lxbmList);
        }

        // 执行相似度查询
        for (ZtBmcl item : list) {
            String czmc = item.getName();
            String keyWord = item.getKeyWord();
            List<String> bmList = item.getLxbmList().stream().map(ZtLxbm::getName).collect(Collectors.toList());
            bmList.add(czmc);
            double ssdMax = ztLxbmService.getSsdMax(name, bmList, keyWord);
            item.setXsd(ssdMax);
        }
        list.sort(Comparator.comparingDouble(ZtBmcl::getXsd).reversed());
        return list;
    }
}
