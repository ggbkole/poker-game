package org.jeecg.modules.bjConfig.ZtLxbm.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.ZtKhBj.Enums.BjlxEnum;
import org.jeecg.modules.bjConfig.ZtBmcl.entity.ZtBmcl;
import org.jeecg.modules.bjConfig.ZtClcb.entity.ZtClcb;
import org.jeecg.modules.bjConfig.ZtLxbm.entity.ZtLxbm;
import org.jeecg.modules.bjConfig.ZtLxbm.mapper.ZtLxbmMapper;
import org.jeecg.modules.bjConfig.ZtLxbm.service.IZtLxbmService;
import org.jeecg.modules.bjConfig.ZtRcl.entity.ZtRcl;
import org.jeecg.modules.bjConfig.ZtRcl.service.IZtRclService;
import org.jeecg.modules.bjConfig.util.StrSimilarityUtil;
import org.jeecg.modules.util.StrCommonUtil;
import org.jeecg.modules.vlChat.vo.TuzhiData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 类型别名表
 * @Author: jeecg-boot
 * @Date:   2025-08-07
 * @Version: V1.0
 */
@Service
public class ZtLxbmServiceImpl extends ServiceImpl<ZtLxbmMapper, ZtLxbm> implements IZtLxbmService {

    @Value("${jeecg.path.upload}")
    private String upLoadPath;

    @Value("${zt.max_double}")
    private Double  maxDouble;

    // 方式1：静态变量直接初始化
    private static final Map<String, String> RULE_MAP = new HashMap<String, String>() {{
        put("无", "包含");
        put("未", "包含");
        put("/", "等于");
        put("不做表面处理", "包含");
        put("不需要表面处理", "包含");
        put("所有经过表面处理在尺寸应在表面处理后达到标注的公差", "包含");
        put("表面处理达到标注的公差", "包含");
        put("材料表面不得有压痕", "包含");
        put("请按毛坯", "包含");
        put("请按附图", "包含");
    }};



    @Autowired
    @Lazy
    private IZtRclService ztRclService;

    @Override
    public List<ZtLxbm> getListByType(BjlxEnum bjlxEnum) {
        QueryWrapper<ZtLxbm> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtLxbm::getType,bjlxEnum.getValue());
        return Optional.ofNullable(this.list(queryWrapper)).orElse(new ArrayList<>());
    }


    /**
     * 根据材料类型 和主表id 获取全部别名 并分组
     * @param cl
     * @return
     */
    @Override
    public Map<String, List<ZtLxbm>> getMapByTypeAndMainIds(BjlxEnum bjlxEnum, List<String> clIdList) {
        if (clIdList==null || clIdList.size()==0){
            return new HashMap<>();
        }
        QueryWrapper<ZtLxbm> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtLxbm::getType,bjlxEnum.getValue()).in(ZtLxbm::getMainId,clIdList);
        List<ZtLxbm> lxbmList = Optional.ofNullable(this.list(queryWrapper)).orElse(new ArrayList<>());
        return lxbmList.stream().collect(Collectors.groupingBy(ZtLxbm::getMainId));
    }


    /**
     * 获取相似度最高的材料
     * @param cl
     * @param clbmList
     * @return
     */
    @Override
    public ZtClcb getSimilarityCl(String names, List<ZtClcb> clbmList, TuzhiData tuzhiData) {
        List<String> nameList = StrCommonUtil.split(names);
        Double max = 0.0;
        ZtClcb clItem = null;
        for (ZtClcb ztClcb : clbmList) {
            String czmc = ztClcb.getCzmc();
            String keyWord = ztClcb.getKeyWord();
            String preciseKeyWord = ztClcb.getPreciseKeyWord();
            List<String> bmList = ztClcb.getLxbmList().stream().map(ZtLxbm::getName).collect(Collectors.toList());
            bmList.add(czmc);
            for (String bm : bmList) {
                for (String name : nameList) {
                    double fs = StrSimilarityUtil.calculateCombinedSimilarityAndKeyWork(name, bm,keyWord,preciseKeyWord);
                    if (fs > max){
                        clItem = ztClcb;
                        max = fs;
                    }
                }
            }
            if (max == 1.0){
                break;
            }
        }
        // 小于0.5 不认为匹配上了
        if (max < maxDouble){
            String name = nameList.get(nameList.size() - 1);
            Boolean aBoolean = this.checkClAdd(name, tuzhiData);
            if (!aBoolean){
                return null;
            }

            // 记录新增一个类型
            ZtLxbm item = new ZtLxbm();
            item.setType(BjlxEnum.CL.getValue());
            item.setName(name);
            String imgPath = getPathStr(tuzhiData.getFileImgPath());
            item.setTp(imgPath);
            item.setHasSb("1");
            try {
                this.save(item);
            }catch (Exception e){
                log.error(e.getMessage());
            }
            return null;
        }
        return clItem;
    }


    /**
     * 获取最高的相似度
     * @param name
     * @param names
     * @param keyWord
     * @return
     */
    @Override
    public double getSsdMax(String name, List<String> names, String keyWord){
        Double max = 0.0;
        for (String bm : names) {
            double fs = StrSimilarityUtil.calculateCombinedSimilarity(name, bm,keyWord);
            if (fs > max){
                max = fs;
                if (max == 1.0){
                    break;
                }
            }
        }
        return max;
    }

    /**
     * 匹配表面处理的 类型
     * @param name 表面处理名称
     * @param bmclList
     * @param tuzhiData
     * @return
     */
    @Override
    public ZtBmcl getSimilarityBmcl(String names, List<ZtBmcl> bmclList, TuzhiData tuzhiData) {
        List<String> nameList = StrCommonUtil.split(names);
        Double max = 0.0;
        ZtBmcl bmItem = null;
        for (ZtBmcl bmcl : bmclList) {
            String bmclName = bmcl.getName();
            String keyWord = bmcl.getKeyWord();
            List<String> bmList = bmcl.getLxbmList().stream().map(ZtLxbm::getName).collect(Collectors.toList());
            bmList.add(bmclName);
            for (String bm : bmList) {

                for (String name : nameList) {
                    double fs = StrSimilarityUtil.calculateCombinedSimilarity(name, bm,keyWord);
                    if (fs > max){
                        bmItem = bmcl;
                        max = fs;
                    }
                }
            }
            if (max == 1.0){
                break;
            }
        }
        // 小于0.5 不认为匹配上了
        if (max < maxDouble){
            String name = nameList.get(nameList.size() - 1);
            Boolean aBoolean = this.checkBmclAdd(name, tuzhiData);
            if (!aBoolean){
                return null;
            }
            // 记录新增一个类型
            ZtLxbm item = new ZtLxbm();
            item.setType(BjlxEnum.BMCL.getValue());
            item.setName(name);
            String imgPath = getPathStr(tuzhiData.getFileImgPath());
            item.setTp(imgPath);
            item.setHasSb("1");
            try {
                this.save(item);
            }catch (Exception e){
                log.error(e.getMessage());
            }
            return null;
        }
        return bmItem;
    }


    @Override
    public ZtBmcl getSimilarityBmcl2(String names, List<ZtBmcl> bmclList, TuzhiData tuzhiData) {
        List<String> nameList = StrCommonUtil.split(names);
        Double max = 0.0;
        ZtBmcl bmItem = null;
        for (ZtBmcl bmcl : bmclList) {
            String bmclName = bmcl.getName();
            String keyWord = bmcl.getKeyWord();
            List<String> bmList = bmcl.getLxbmList().stream().map(ZtLxbm::getName).collect(Collectors.toList());
            bmList.add(bmclName);
            for (String bm : bmList) {
                for (String name : nameList) {
                    double fs = StrSimilarityUtil.calculateCombinedSimilarity(name, bm,keyWord);
                    if (fs > max){
                        bmItem = bmcl;
                        max = fs;
                    }
                }
            }
            if (max == 1.0){
                break;
            }
        }
        // 小于0.5 不认为匹配上了
        if (max < maxDouble){
            return null;
        }
        return bmItem;
    }



    /**
     * 热处理相似度匹配
     * @param name 热处理名称
     * @param rclList
     * @param tuzhiData
     * @return
     */
    @Override
    public ZtRcl getSimilarityRcl(String name, List<ZtRcl> rclList, TuzhiData tuzhiData) {
        Double max = 0.0;
        ZtRcl rclItem = null;
        for (ZtRcl rcl : rclList) {
            String bmclName = rcl.getType();
            String keyWord = rcl.getKeyWord();
            List<String> bmList = rcl.getLxbmList().stream().map(ZtLxbm::getName).collect(Collectors.toList());
            bmList.add(bmclName);
            for (String bm : bmList) {
                double fs = StrSimilarityUtil.calculateCombinedSimilarity(name, bm,keyWord);
                if (fs > max){
                    rclItem = rcl;
                    max = fs;
                }
            }
            if (max == 1.0){
                break;
            }
        }
        // 小于0.5 不认为匹配上了
        if (max < maxDouble){
            // 记录新增一个类型
            ZtLxbm item = new ZtLxbm();
            item.setType(BjlxEnum.RCL.getValue());
            item.setName(name);
            String imgPath = getPathStr(tuzhiData.getFileImgPath());
            item.setTp(imgPath);
            //this.save(item);
            return null;
        }
        return rclItem;
    }

    @Override
    public void removeByMainId(String id) {
        QueryWrapper<ZtLxbm> deleteWrapper = new QueryWrapper<>();
        deleteWrapper.lambda().eq(ZtLxbm::getMainId,id);
        this.remove(deleteWrapper);
    }


    /**
     * 获取相对路径
     * @param path
     * @return
     */
    private String getPathStr(String path){
        if (path == null || path.isEmpty()) {
            return "";
        }
        // 统一将反斜杠替换为正斜杠
        String normalizedPath = path.replace('\\', '/');
        // 使用基准路径分割字符串
        int index = normalizedPath.indexOf(upLoadPath);
        if (index != -1) {
            // 提取基准路径后的部分
            return normalizedPath.substring(index + upLoadPath.length()+1);
        }
        return "";
    }


    /**
     * 检查表面处理是否需要新增
     * @param name
     * @param tuzhiData
     * @return
     */
    private Boolean checkBmclAdd(String name,TuzhiData tuzhiData){
        // 表面处理匹配不上但是热处理可以匹配上就不新增了
        List<ZtRcl> rclList = ztRclService.getRclList();
        ZtRcl rcl = this.getSimilarityRcl(name, rclList, tuzhiData);
        if (rcl!=null){
            return false;
        }
        // 判断是否包含 无的  是的也不必新增
        for (Map.Entry<String, String> entry : RULE_MAP.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if ("包含".equals(value)){
                boolean contains = name.contains(key);
                if (contains){
                    return false;
                }
            }else {
                boolean equals = name.equals(key);
                if (equals){
                    return false;
                }
            }
        }
        // 如果 main_id 为空的有相似度高的 也不新增
        QueryWrapper<ZtLxbm> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtLxbm::getType,BjlxEnum.BMCL.getValue()).and(item->item.isNull(ZtLxbm::getMainId).or().eq(ZtLxbm::getMainId, ""));
        List<ZtLxbm> lxbmList = Optional.ofNullable(this.list(queryWrapper)).orElse(new ArrayList<>());
        Double max = 0.0;
        for (ZtLxbm ztLxbm : lxbmList) {
            double fs = StrSimilarityUtil.calculateCombinedSimilarity(name, ztLxbm.getName());
            if (fs > max){
                max = fs;
            }
        }
        if (max >= maxDouble){
            return false;
        }
        return true;
    }

    /**
     * 检查材料是否需要新增
     * @param name
     * @param tuzhiData
     * @return
     */
    private Boolean checkClAdd(String name,TuzhiData tuzhiData){
        // 材料带 “棒” 字的无需匹配
        if (name.contains("棒")){
            return false;
        }
        // 如果 main_id 为空的有相似度高的 也不新增
        QueryWrapper<ZtLxbm> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtLxbm::getType,BjlxEnum.CL.getValue()).and(item->item.isNull(ZtLxbm::getMainId).or().eq(ZtLxbm::getMainId, ""));
        List<ZtLxbm> lxbmList = Optional.ofNullable(this.list(queryWrapper)).orElse(new ArrayList<>());
        Double max = 0.0;
        for (ZtLxbm ztLxbm : lxbmList) {
            double fs = StrSimilarityUtil.calculateCombinedSimilarity(name, ztLxbm.getName());
            if (fs > max){
                max = fs;
            }
        }
        if (max >= maxDouble){
            return false;
        }

        return true;
    }

}
