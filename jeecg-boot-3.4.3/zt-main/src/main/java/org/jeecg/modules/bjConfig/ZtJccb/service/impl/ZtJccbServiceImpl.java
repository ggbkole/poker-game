package org.jeecg.modules.bjConfig.ZtJccb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.lang.StringUtils;
import org.jeecg.modules.ZtKhBj.Enums.FyTypeEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.service.IZtFymxService;
import org.jeecg.modules.ZtKhBj.vo.BjAllDataVo;
import org.jeecg.modules.bjConfig.ZtCcd.entity.ZtCcd;
import org.jeecg.modules.bjConfig.ZtClcb.entity.ZtClcb;
import org.jeecg.modules.bjConfig.ZtClcb.service.IZtClcbService;
import org.jeecg.modules.bjConfig.ZtJccb.entity.ZtJccb;
import org.jeecg.modules.bjConfig.ZtJccb.entity.ZtJccbJt;
import org.jeecg.modules.bjConfig.ZtJccb.mapper.ZtJccbMapper;
import org.jeecg.modules.bjConfig.ZtJccb.service.IZtJccbJtService;
import org.jeecg.modules.bjConfig.ZtJccb.service.IZtJccbService;
import org.jeecg.modules.bjConfig.ZtJdcb.entity.ZtJdcb;
import org.jeecg.modules.bjConfig.bjzcfy.service.BjftTypeServiceImpl;
import org.jeecg.modules.bjConfig.util.MatchPriority;
import org.jeecg.modules.vlChat.util.ChatVoFactoryUtil;
import org.jeecg.modules.vlChat.vo.TuzhiData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 机床成本表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Service
@MatchPriority(5)
public class ZtJccbServiceImpl extends ServiceImpl<ZtJccbMapper, ZtJccb> implements IZtJccbService {

    /**
     * 材料成本
     */
    @Autowired
    private IZtClcbService ztClcbService;

    @Autowired
    private IZtFymxService ztFymxService;

    /**
     * 报价组成 配置
     */
    @Autowired
    private BjftTypeServiceImpl bjftTypeService;

    @Autowired
    private IZtJccbJtService ztJccbJtService;

    /**
     * 匹配机床
     * 1. 按尺寸 和 材料匹配可加工机床；
     * 2. 选择单价最低的机床；
     * @param item
     * @param tuzhiData
     */
    @Override
    public void matchExecute(ZtLjbj item, TuzhiData tuzhiData) {
        // 获取尺寸
        String mpcc = item.getMpcc();
        if (StringUtils.isBlank(mpcc)){
            return;
        }
        String clId = item.getCl();
        if (StringUtils.isBlank(clId)){
            return;
        }
        List<ZtJccb> hgJcList = matchJcList(mpcc, clId);
        // 获取最低单价的 机床
        ZtJccb ztJccb = hgJcList.stream().min(Comparator.comparingDouble(ZtJccb::getGsdj)).orElse(null);
        if (ztJccb==null){
            return;
        }
        // 设置匹配到的机床
        item.setJc(ztJccb.getId());
    }

    /**
     * 根据尺寸和材质类型 匹配可以加工的机床列表 用单价升序排序
     * @param mpcc
     * @param
     * @return
     */
    @Override
    public List<ZtJccb> matchJcList(String mpcc,String clId){
        // 根据材料名 获取材料分类
        String czlx = ztClcbService.getCzlxByczmc(clId);
        if (StringUtils.isBlank(czlx)){
            return new ArrayList<>();
        }
        // 获取可以加工该材料的所有数据
        QueryWrapper<ZtJccb> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtJccb::getYxcl,czlx);
        List<ZtJccb> list = this.list(queryWrapper);
        if (list==null || list.size()==0){
            return new ArrayList<>();
        }
        // 开始安装尺寸匹配 可以加工的机床
        List<ZtJccb> hgJcList = getHgJcList(mpcc, list);
        hgJcList.sort(Comparator.comparingDouble(ZtJccb::getGsdj));
        return hgJcList;
    }




    /**
     * 计算机床成本  机加费 = 机床单价(元/小时) × 加工时长（小时）× 真实加工时长系数 × (精度系数 × 粗糙度系数) × 数量
     * @param item
     * @param bjAllDataVo
     */
    @Override
    public void computeBj(ZtLjbj item, BjAllDataVo bjAllDataVo) {
        int px = bjAllDataVo.getIndex();
        bjAllDataVo.setIndex(px+1);

        String jcxh = item.getJc();
        Integer num = item.getNum();
        ZtJccb jc = null;
        if (StringUtils.isNotBlank(jcxh) ){
            jc = this.getInfoById(jcxh);
        }
        bjAllDataVo.setTableData(FyTypeEnum.JJF,jc);
        // 机床单价(元/小时) × 加工时长（小时）× 真实加工时长系数 × (精度系数 × 粗糙度系数) × 数量
        String bz="未匹配到对应的机床,无法计算机加费";
        ZtJdcb jdItem = bjAllDataVo.getTableData(FyTypeEnum.JD,ZtJdcb.class);
        ZtCcd ccdItem = bjAllDataVo.getTableData(FyTypeEnum.CCD,ZtCcd.class);
        // 获取真实加工时长系数
        ZtClcb ztClcb = bjAllDataVo.getTableData(FyTypeEnum.CLF,ZtClcb.class);
        Double zsjgccXs = ztClcb.getZsjgccXs() == null ? 1 : ztClcb.getZsjgccXs();
        Double  jcdj=0.0;
        // 如果匹配到机床
        if (jc!=null){
            // 根据数量匹配机床单价
            jcdj = matchJcDj(jc,num);
            bz = "";
        }
        Double jdxs=1.0;
        if (jdItem!=null){
            jdxs = jdItem.getXs();
        }else {
            bz ="未匹配到处理精度(默认值为1.0)";
        }
        Double ccdxs=1.0;
        if (ccdItem!=null){
            ccdxs = ccdItem.getXs();
        }else {
            bz ="未匹配到粗糙度（默认值为1.0）;";
        }
        Double time = Double.valueOf(item.getJgTime()) / 3600;

        // 总费用
        // 机床单价(元/小时) × 加工时长（小时）× 真实加工时长系数 × (精度系数 × 粗糙度系数) × 数量
        Double fy = jcdj * time * zsjgccXs  *(jdxs*ccdxs) * num;

        jcdj = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(jcdj);
        time = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(time);


        // 检查报价组成中材料费是否开启
        Boolean flag = bjftTypeService.check(FyTypeEnum.JJF);
        if (!flag){
            fy = 0.0;
            bz += ";"+FyTypeEnum.JJF.getText()+"组成被关闭";
        }



        // 保存数据
        ZtFymx ztFymx = new ZtFymx();
        ztFymx.setType(FyTypeEnum.JJF.getValue());
        ztFymx.setFy(fy);
        ztFymx.setJsgsInfo("机床单价(元/小时) × 加工时长（小时）× 真实加工时长系数  × (精度系数 × 粗糙度系数)  × 数量");
        ztFymx.setJsgs(jcdj+"*"+time+"*"+zsjgccXs+"*("+jdxs+"*"+ccdxs+")"+"*"+num);
        ztFymx.setPx(px);
        ztFymx.setBz(bz);
        ztFymx.setMainId(item.getId());
        //ztFymxService.save(ztFymx);

        bjAllDataVo.setFymx(FyTypeEnum.JJF,ztFymx);

    }


    /**
     * 根据阶梯价格 匹配机床单价
     * @param jc
     * @return
     */
    private Double matchJcDj(ZtJccb jc,Integer num) {
        Double jcdj = jc.getGsdj();
        List<ZtJccbJt> jtList = jc.getJtList();
        if (jtList==null || jtList.isEmpty()){
            return jcdj;
        }
        jtList.sort(Comparator.comparingInt(ZtJccbJt::getNum).reversed());
        for (ZtJccbJt ztJccbJt : jtList) {
            Integer jcNum = ztJccbJt.getNum();
            if (num >= jcNum){
               return ztJccbJt.getJg();
            }
        }
        return jcdj;
    }

    /**
     * 获取可以加工的机床
     * @return
     */
    private List<ZtJccb> getHgJcList(String mpcc,List<ZtJccb> list){
        if (StringUtils.isBlank(mpcc)){
            return new ArrayList<>();
        }
        List<Double> mpccList = formatCc(mpcc);
        List<ZtJccb> resultList = new ArrayList<>();
        for (ZtJccb jcItem : list) {
            String zdxc = jcItem.getZdxc();
            if (StringUtils.isBlank(zdxc)){
                continue;
            }
            List<Double> jcCcList = formatCc(zdxc);
            if (jcCcList.size()==0){
                continue;
            }
            // 比较机床尺寸和材料尺寸
            if (canProcess(mpccList, jcCcList)) {
                resultList.add(jcItem);
            }
        }
        return resultList;
    }


    /**
     * 判断机床是否能加工材料
     * @param clDimensions 材料尺寸列表
     * @param jcDimensions 机床尺寸列表
     * @return 如果机床能加工材料返回true，否则返回false
     */
    private boolean canProcess(List<Double> clDimensions, List<Double> jcDimensions) {
        // 遍历材料的每个维度
        for (int i = 0; i < clDimensions.size(); i++) {
            // 如果机床维度数不足，但当前是第三个维度，认为机床该维度无限大
            if (i >= jcDimensions.size()) {
                // 假设第三个维度是高度
                if (i == 2) {
                    // 高度维度不检查，认为机床高度足够
                    continue;
                }
                // 其他维度不足则不能加工
                return false;
            }

            // 比较当前维度
            if (clDimensions.get(i) > jcDimensions.get(i)) {
                return false;
            }
        }

        return true;
    }


    /**
     * 格式化尺寸
     * @param cc
     * @return
     */
    private List<Double> formatCc(String cc){
        String[] dimensions = cc.split("x");
        List<Double>  itemList = new ArrayList<>();
        if (dimensions.length < 2) {
            return itemList;
        }
        // 单位为毫米
        double length = Double.parseDouble(dimensions[0].trim());
        double width = Double.parseDouble(dimensions[1].trim());
        itemList.add(length);
        itemList.add(width);
        if (dimensions.length==3){
            double height = Double.parseDouble(dimensions[2].trim());
            itemList.add(height);
        }
        return itemList;
    }


    /**
     * 根据id 删除数据
     * @param id
     */
    @Override
    public void myRemoveById(String id) {
        boolean b = this.removeById(id);
        if (b){
         // 级联删除数据
            ztJccbJtService.removeByMainId(id);
        }
    }

    /**
     * 通过主表ids 级联删除数据
     * @param mainIds
     */
    @Override
    public void myRemoveByIds(List<String> mainIds) {
        boolean b = this.removeByIds(mainIds);
        if (b){
            ztJccbJtService.removeByMainIds(mainIds);
        }
    }

    /**
     * 设置详细信息
     * @param records
     */
    @Override
    public void setInfo(List<ZtJccb> records) {
        if (records == null || records.isEmpty()){
            return;
        }
        List<String> mainIds = records.stream().map(ZtJccb::getId).collect(Collectors.toList());
        Map<String,List<ZtJccbJt>> map = ztJccbJtService.getMapList(mainIds);
        for (ZtJccb record : records) {
            List<ZtJccbJt> list = map.get(record.getId());
            record.setJtList(list);
        }
    }

    /**
     * 根据id 查询详细的信息
     * @param id
     * @return
     */
    @Override
    public ZtJccb getInfoById(String id) {
        ZtJccb byId = this.getById(id);
        if (byId == null){
            return null;
        }
        List<ZtJccbJt> list = ztJccbJtService.listbyMainId(id);
        byId.setJtList(list);
        return byId;
    }

    /**
     * 编辑详细的信息
     * @param ztJccb
     */
    @Override
    public void updateInfoById(ZtJccb ztJccb) {
        this.updateById(ztJccb);
        List<ZtJccbJt> jtList = ztJccb.getJtList();
        if (jtList==null){
            return;
        }
        // 先删除所有 后添加
        String mainId = ztJccb.getId();
        ztJccbJtService.removeByMainId(mainId);
        if (jtList.isEmpty()){
            return;
        }
        // 添加
        for (ZtJccbJt ztJccbJt : jtList) {
            ztJccbJt.setMainId(mainId);
        }
        ztJccbJtService.saveBatch(jtList);
    }

    /**
     * 添加详细信息
     * @param ztJccb
     */
    @Override
    public void saveInfo(ZtJccb ztJccb) {
        boolean save = this.save(ztJccb);
        if (!save){
            return;
        }
        List<ZtJccbJt> jtList = ztJccb.getJtList();
        if (jtList==null ||  jtList.isEmpty()){
            return;
        }
        String mainId = ztJccb.getId();
        for (ZtJccbJt ztJccbJt : jtList) {
            ztJccbJt.setMainId(mainId);
        }
        ztJccbJtService.saveBatch(jtList);
    }

}
