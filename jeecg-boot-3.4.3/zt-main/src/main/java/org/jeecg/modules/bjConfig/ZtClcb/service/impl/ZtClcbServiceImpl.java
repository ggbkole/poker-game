package org.jeecg.modules.bjConfig.ZtClcb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.lang.StringUtils;
import org.jeecg.modules.ZtKhBj.Enums.BjlxEnum;
import org.jeecg.modules.ZtKhBj.Enums.FyTypeEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.service.IZtFymxService;
import org.jeecg.modules.ZtKhBj.vo.BjAllDataVo;
import org.jeecg.modules.bjConfig.ZtClcb.entity.ZtClJgmx;
import org.jeecg.modules.bjConfig.ZtClcb.entity.ZtClcb;
import org.jeecg.modules.bjConfig.ZtClcb.mapper.ZtClcbMapper;
import org.jeecg.modules.bjConfig.ZtClcb.service.IZtClJgmxService;
import org.jeecg.modules.bjConfig.ZtClcb.service.IZtClcbService;
import org.jeecg.modules.bjConfig.ZtLxbm.entity.ZtLxbm;
import org.jeecg.modules.bjConfig.ZtLxbm.service.IZtLxbmService;
import org.jeecg.modules.bjConfig.bjzcfy.service.BjftTypeServiceImpl;
import org.jeecg.modules.bjConfig.util.MatchPriority;
import org.jeecg.modules.bjConfig.util.StrSimilarityUtil;
import org.jeecg.modules.util.StrCommonUtil;
import org.jeecg.modules.vlChat.util.ChatVoFactoryUtil;
import org.jeecg.modules.vlChat.vo.TuZhi;
import org.jeecg.modules.vlChat.vo.TuzhiData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Description: 材料成本
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Service
@MatchPriority(1)
public class ZtClcbServiceImpl extends ServiceImpl<ZtClcbMapper, ZtClcb> implements IZtClcbService{


    @Autowired
    private IZtFymxService ztFymxService;

    /**
     * 报价组成 配置
     */
    @Autowired
    private BjftTypeServiceImpl bjftTypeService;


    @Autowired
    private IZtLxbmService ztLxbmService;

    @Autowired
    private IZtClJgmxService ztClJgmxService;

    /**
     * 匹配材料成本 需要设置 材料 和密度
     * @param item
     * @param tuzhiData
     */
    @Override
    public void matchExecute(ZtLjbj item, TuzhiData tuzhiData) {
        // 匹配材料
        TuZhi tuZhi = tuzhiData.getTuZhi();
        String cl = tuZhi.getMat();
        if (StringUtils.isBlank(cl)){
            return;
        }
        cl = cl.replaceAll("\\s", "");
        if (cl.contains("+")){
            cl = cl.split("\\+")[0];
        }
        // 不为空
        List<ZtClcb> clbmList = this.getClbmList();
        // 获取相似度最高的材料
        ZtClcb clItem  = ztLxbmService.getSimilarityCl(cl,clbmList,tuzhiData);
        if (clItem==null){
            return;
        }
        item.setCl(clItem.getId());
        item.setClMd(clItem.getMd());
    }



    /**
     *  计算材料成本  毛重(kg) × 含税单价(元/kg)
     * @param item
     * @param bjAllDataVo
     */
    @Override
    public void computeBj(ZtLjbj item, BjAllDataVo bjAllDataVo) {
        ZtClcb clItem = null;
        int px = bjAllDataVo.getIndex();
        bjAllDataVo.setIndex(px+1);
        if (StringUtils.isNotBlank(item.getCl()) ){
            clItem = this.getInfoById(item.getCl());
        }
        bjAllDataVo.setTableData(FyTypeEnum.CLF,clItem);
        // 材料费 = 毛重(kg) × 含税单价(元/kg)
        Double hsdj = 0.0;
        String bz ="未匹配到对应的材料,无法计算材料成本！";
        if (clItem!=null){
            // 根据尺寸去匹配含税单价
            List<ZtClJgmx> clJgmxList = clItem.getClJgmxList();
            hsdj = this.getHsdj(clJgmxList,item.gainHd());
            item.setClMd(clItem.getMd());
            bz = "";
        }
        // 毛重
        Double mz = item.gainMz();
        item.setMz(mz);
        // 设置净重
        item.setJz(item.gainJz());
        Integer num = item.getNum();
        Double fy = mz * hsdj*num;

        // 4舍5入 保留2位小数
        mz = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(mz);
        hsdj = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(hsdj);

        // 检查报价组成中材料费是否开启
        Boolean flag = bjftTypeService.check(FyTypeEnum.CLF);
        if (!flag){
            fy = 0.0;
            bz += ";材料费组成被关闭";
        }

        ZtFymx ztFymx = new ZtFymx();
        ztFymx.setType(FyTypeEnum.CLF.getValue());
        ztFymx.setFy(fy);
        ztFymx.setJsgsInfo("毛重(kg) × 含税单价(元/kg) × 数量");
        ztFymx.setJsgs(mz+"*"+hsdj+"*"+num);
        ztFymx.setPx(px);
        ztFymx.setBz(bz);
        ztFymx.setMainId(item.getId());
        //ztFymxService.save(ztFymx);
        // 材料费
        bjAllDataVo.setFymx(FyTypeEnum.CLF,ztFymx);
    }

    /**
     * 根据厚度匹配 含税单价
     * @param clJgmxList
     * @param hd
     * @return
     */
    private Double getHsdj(List<ZtClJgmx> clJgmxList, Double hd) {

        clJgmxList = Optional.ofNullable(clJgmxList).orElse(new ArrayList<>());
        for (ZtClJgmx ztClJgmx : clJgmxList) {
            if (hd>=ztClJgmx.getZxHd() && hd <= ztClJgmx.getZdHd()){
               return ztClJgmx.getHsdj();
            }
        }
        // 如果没有完全匹配的范围，查找最小厚度大于等于当前厚度的材料
        // 按最小厚度升序排序，找到第一个最小厚度大于等于当前厚度的材料
        return clJgmxList.stream()
                .filter(jgmx -> hd <= jgmx.getZxHd())
                .min(Comparator.comparingDouble(ZtClJgmx::getZxHd))
                .map(ZtClJgmx::getHsdj)
                .orElse(0.0);
    }

    @Override
    public String getCzlxByczmc(String clId) {
        ZtClcb clItem = this.getById(clId);
        if (clItem==null){
            return null;
        }
        return clItem.getCzlx();
    }

    @Override
    public void setClbmList(List<ZtClcb> records) {
        if (records==null || records.size()==0){
            return;
        }
        // 材料id 列表
        List<String> clIdList = records.stream().map(ZtClcb::getId).collect(Collectors.toList());
        // 获取数据
        Map<String,List<ZtLxbm>> mapLxbm= ztLxbmService.getMapByTypeAndMainIds(BjlxEnum.CL,clIdList);
        for (ZtClcb clItem : records) {
            List<ZtLxbm> lxbmList = Optional.ofNullable(mapLxbm.get(clItem.getId())).orElse(new ArrayList<>());
            clItem.setLxbmList(lxbmList);
        }
    }

    @Override
    public void setClJgmxList(List<ZtClcb> records) {
        if (records==null || records.size()==0){
            return;
        }
        // 材料id 列表
        List<String> clIdList = records.stream().map(ZtClcb::getId).collect(Collectors.toList());

        Map<String,List<ZtClJgmx>> mapList = ztClJgmxService.getMapByMainId(clIdList);
        for (ZtClcb record : records) {
            List<ZtClJgmx> ztClJgmxes = Optional.ofNullable( mapList.get(record.getId())).orElse(new ArrayList<>());
            record.setClJgmxList(ztClJgmxes);
        }
    }

    @Override
    public List<ZtClcb> getClbmList() {
        List<ZtClcb> list = this.list();
        this.setClbmList(list);
        return list;
    }

    @Override
    public void myRemoveByIds(List<String> ids) {
        for (String id : ids) {
            this.myRemoveById(id);
        }
    }

    @Override
    public void myRemoveById(String id) {
        this.removeById(id);
        // 删除别名
        ztLxbmService.removeByMainId(id);
        // 删除掉规格价格表
        ztClJgmxService.removeByMainId(id);
    }

    /**
     * 获取详细信息
     * @param id
     * @return
     */
    @Override
    public ZtClcb getInfoById(String id) {
        ZtClcb byId = this.getById(id);
        if (byId==null){
            return null;
        }
        List<ZtClJgmx> list = ztClJgmxService.getListByMainId(id);
        byId.setClJgmxList(list);
        return byId;
    }

    /**
     * 保存详细信息
     * @param ztClcb
     */
    @Override
    public Boolean saveInfo(ZtClcb ztClcb) {
        boolean save = this.save(ztClcb);
        if (!save) {
            return false;
        }
        String mainId = ztClcb.getId();
        List<ZtClJgmx> clJgmxList = ztClcb.getClJgmxList();
        clJgmxList = Optional.ofNullable(clJgmxList).orElse(new ArrayList<>());
        for (ZtClJgmx ztClJgmx : clJgmxList) {
            ztClJgmx.setMainId(mainId);
        }
        ztClJgmxService.saveBatch(clJgmxList);
        return true;
    }

    /**
     * 更新材料信息
     * @param ztClcb
     * @return
     */
    @Override
    public Boolean updateInfoById(ZtClcb ztClcb) {
        String mainId = ztClcb.getId();
        if (StringUtils.isBlank(mainId)){
            return false;
        }
        boolean b = this.updateById(ztClcb);
        if (!b) {
            return false;
        }
        ztClJgmxService.removeByMainId(mainId);
        List<ZtClJgmx> clJgmxList = ztClcb.getClJgmxList();
        if (!clJgmxList.isEmpty()){
            for (ZtClJgmx ztClJgmx : clJgmxList) {
                ztClJgmx.setMainId(mainId);
            }
            ztClJgmxService.saveOrUpdateBatch(clJgmxList);
        }
        return true;
    }

    /**
     * 查询相似度列表 排序
     * @param name
     * @return
     */
    @Override
    public List<ZtClcb> xsdQuery(String czlx,String name) {
        QueryWrapper<ZtClcb> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(czlx)){
            queryWrapper.lambda().eq(ZtClcb::getCzlx,czlx);
        }
        List<ZtClcb> list = Optional.ofNullable(this.list(queryWrapper)).orElse(new ArrayList<>()) ;
        this.setClbmList(list);
        // 执行相似度查询
        for (ZtClcb ztClcb : list) {
            String czmc = ztClcb.getCzmc();
            String keyWord = ztClcb.getKeyWord();
            String preciseKeyWord = ztClcb.getPreciseKeyWord();
            List<String> bmList = ztClcb.getLxbmList().stream().map(ZtLxbm::getName).collect(Collectors.toList());
            bmList.add(czmc);
            // 如果不包含 精准关键词直接 就是
            Boolean b = StrSimilarityUtil.similarityAndKeyWork(name, preciseKeyWord);
            if (!b){
                ztClcb.setXsd(0.0);
                continue;
            }
            double ssdMax = ztLxbmService.getSsdMax(name, bmList, keyWord);
            ztClcb.setXsd(ssdMax);
        }
        list.sort(Comparator.comparingDouble(ZtClcb::getXsd).reversed());
        return list;
    }
}
