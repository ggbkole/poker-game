package org.jeecg.modules.ZtKhBj.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.GisSystem.util.ShpFileUtil;
import org.jeecg.modules.ZtKhBj.Enums.BJStateEnum;
import org.jeecg.modules.ZtKhBj.Enums.FyTypeEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.ZtKhBj.entity.ZtKhBj;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.mapper.ZtLjbjMapper;
import org.jeecg.modules.ZtKhBj.service.IZtFymxService;
import org.jeecg.modules.ZtKhBj.service.IZtKhBjService;
import org.jeecg.modules.ZtKhBj.service.IZtLjbjService;
import org.jeecg.modules.bjConfig.ZtKhxx.entity.ZtKhxx;
import org.jeecg.modules.bjConfig.ZtKhxx.service.IZtKhxxService;
import org.jeecg.modules.bjConfig.rgcb.vo.Mpyl;
import org.jeecg.modules.bjConfig.rgcb.vo.Qtcb;
import org.jeecg.modules.bjConfig.rgcb.vo.Rgcb;
import org.jeecg.modules.bjConfig.util.CbMatchInterface;
import org.jeecg.modules.bjConfig.util.CbMatchUtil;
import org.jeecg.modules.enums.SocketLinkTypeEnum;
import org.jeecg.modules.message.websocket.WebSocketSendUtil;
import org.jeecg.modules.util.StrCommonUtil;
import org.jeecg.modules.util.TableBeanUtil;
import org.jeecg.modules.vlChat.annotation.BjNotBlank;
import org.jeecg.modules.vlChat.util.BjZipUtil;
import org.jeecg.modules.vlChat.util.ChatVoFactoryUtil;
import org.jeecg.modules.vlChat.vo.StpData;
import org.jeecg.modules.vlChat.vo.TuZhi;
import org.jeecg.modules.vlChat.vo.TuzhiData;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * @Description: 零件报价附表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
@Service
@Slf4j
public class ZtLjbjServiceImpl extends ServiceImpl<ZtLjbjMapper, ZtLjbj> implements IZtLjbjService {

    @Autowired
    @Lazy
    private IZtKhBjService ztKhBjService;

    @Autowired
    private BjZipUtil bjZipUtil;

    @Autowired
    private CbMatchUtil cbMatchUtil;


    @Autowired
    private IZtFymxService ztFymxService;

    @Autowired
    private IZtKhxxService ztKhxxService;

    /**
     * 人工成本配置
     */
    @Autowired
    private Rgcb rgcbConfig;

    @Autowired
    private Qtcb qtcbConfig;

    @Autowired
    private Mpyl mpylConfig;

    @Value("${jeecg.path.upload}")
    private String upLoadPath;

    /**
     * 执行线程池
     */
    private final ExecutorService executor  = Executors.newFixedThreadPool(2);

    @Autowired
    private WebSocketSendUtil webSocketSendUtil;

    @Override
    public void removeByMainId(String id) {
        QueryWrapper<ZtLjbj> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtLjbj::getMainId,id);
        List<ZtLjbj> list = this.list(queryWrapper);
        if (list==null || list.size()==0){
            return;
        }
        List<String> ids = list.stream().map(ZtLjbj::getId).collect(Collectors.toList());
        this.myRemoveByIds(ids);
    }

    @Override
    public void removeByMainIds(List<String> mainIds) {
        QueryWrapper<ZtLjbj> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(ZtLjbj::getMainId,mainIds);
        List<ZtLjbj> list = this.list(queryWrapper);
        if (list==null || list.size()==0){
            return;
        }
        List<String> ids = list.stream().map(ZtLjbj::getId).collect(Collectors.toList());
        this.myRemoveByIds(ids);
    }

    /**
     * 匹配识别的数据
     * @param file
     * @param id
     */
    @Override
    public void sbZipData(MultipartFile file,String id) {
        File zipfile = null;
        try {
            zipfile = ShpFileUtil.convert(file,id);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        sbZipData(zipfile,id);
    }
    /**
     *  异步 匹配识别的数据
     * @param file
     * @param id
     */
    @Override
    public void sbZipDataAsync(MultipartFile file,String id){
        String type="aiZipUpload";
        Long time = 20L;
        // 获取当前用户
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<String> userIds = StrCommonUtil.split(sysUser.getId());
        // 异步执行
        CompletableFuture.runAsync(() -> {
            this.sbZipData(file,id);
        },executor).exceptionally(ex -> {
            webSocketSendUtil.relayMessageSend("错误:"+ex.getMessage(),type,SocketLinkTypeEnum.HT,userIds,time);
            return null;
        }).thenRun(() -> {
            // websocket 通知完成
            webSocketSendUtil.relayMessageSend("成功",type,SocketLinkTypeEnum.HT,userIds,time);
        });
    }

    /**
     * 识别的数据
     * @param zipFile
     * @param id
     */
    @Override
    public void sbZipData(File zipFile, String id) {
        ZtKhBj byId = ztKhBjService.getById(id);
        if (byId==null){
            throw new JeecgBootException("错误不存在该id");
        }
        // 解压获取数据
        String uid= IdWorker.getIdStr();
        TuzhiData tuzhiData = bjZipUtil.getTuzhiDataByZip(zipFile, uid);
        // 添加数据
        ZtLjbj ljbj = new ZtLjbj();
        ljbj.setName(tuzhiData.getFileName());
        ljbj.setId(uid);
        ljbj.setMainId(id);
        StpData stpData = tuzhiData.getStpData();
        TuZhi tuZhi = tuzhiData.getTuZhi();
        // 实际的体积
        ljbj.setSjtj(stpData.getSjTj());
        ljbj.setBmj(stpData.getSjBmj());
        ljbj.setJgTime(stpData.getTime());
        List<Double> mpcc = stpData.getMpcc();
        // 使用 BigDecimal 进行精确四舍五入
        // 设置毛坯尺寸
        Mpyl.Flyl flyl =  mpylConfig.getFlyl();
        Double c = BigDecimal.valueOf(mpcc.get(0)+flyl.getLength()).setScale(2, RoundingMode.HALF_UP).doubleValue();
        Double k = BigDecimal.valueOf(mpcc.get(1)+flyl.getWidth()).setScale(2, RoundingMode.HALF_UP).doubleValue();
        Double g = BigDecimal.valueOf(mpcc.get(2)).setScale(2, RoundingMode.HALF_UP).doubleValue()  ;
        ljbj.setMpcc(c+"x"+k+"x"+g);
        // 设置件数
        ljbj.setNum(tuZhi.getPcs());
        //  TODO 设置文件列表
        String pdf2dPath = getPathStr(tuzhiData.getFile2DPath());
        String img2dPath = getPathStr(tuzhiData.getFileImgPath());

        String stp3dPath = getPathStr(tuzhiData.getFile3DPath());
        String stl3dPath = getPathStr(tuzhiData.getStpData().getStl());
        String img3dPath = getPathStr(tuzhiData.getStpData().getImg());


        String file2dPaths = StrCommonUtil.stringSplitAdd(pdf2dPath, img2dPath);
        String file3dPaths = StrCommonUtil.stringSplitAdd(stp3dPath, stl3dPath,img3dPath);
        ljbj.setFiles(file3dPaths);
        ljbj.setTuzFile(file2dPaths);

        // 匹配识别到的数据 并填加数据
        List<CbMatchInterface> cbMatchList = cbMatchUtil.getSortedByCustomPriority();
        for (CbMatchInterface cbMatchItem : cbMatchList) {
            // TODO 内部方法增加 匹配的日志  输出的图纸--> 匹配的数据
            cbMatchItem.matchExecute(ljbj,tuzhiData);
        }
//        ljbj.setSjtj()
        log.info("识别的图纸数据：{}",tuzhiData.toString());
        ljbj.setState(BJStateEnum.WBJ.getValue());
        this.save(ljbj);
        // 判断是否 可以进行自动报价
        Boolean flag = hasWs(ljbj);
        if (!flag){
            // 开始报价
            updateBjById(uid,BJStateEnum.ZDBJWC);
        }
    }

    @Override
    public void sbZipDataAsync(File file, String id) {
        String type="aiZipUpload";
        // 获取当前用户
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<String> userIds = StrCommonUtil.split(sysUser.getId());
        // 异步执行
        CompletableFuture.runAsync(() -> {
            this.sbZipData(file,id);
        },executor).exceptionally(ex -> {
            webSocketSendUtil.relayMessageSend("错误:"+ex.getMessage(),type,SocketLinkTypeEnum.HT,userIds);
            return null;
        }).thenRun(() -> {
            // websocket 通知完成
            webSocketSendUtil.relayMessageSend("成功",type,SocketLinkTypeEnum.HT,userIds);
        });
    }

    /**
     * 判断是否需要 待完善
     * @param ljbj
     * @return
     */
    private Boolean hasWs(ZtLjbj ljbj) {
        // 获取实体类的所有的表字段
        Field[] allFields = TableBeanUtil.getAllFields(ljbj.getClass());
        for (Field  item : allFields) {
            BjNotBlank annotation = item.getAnnotation(BjNotBlank.class);
            if (annotation==null){
                continue;
            }
            // 如果不为空
            Object value=null;
            try {
                item.setAccessible(true);
                value  = item.get(ljbj);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
            if (value == null){
                return true;
            }
            // 如果是字符串类型
            if(value instanceof String){
                String valueItem = (String)value;
                if (StringUtils.isBlank(valueItem)){
                    return true;
                }
            }

        }
        return false;
    }

    /**
     * 开始报价
     * @param id
     */
    @Override
    public void updateBjById(String id,BJStateEnum type) {
        ZtLjbj ljItem = this.getById(id);
        if (ljItem==null){
            throw new JeecgBootException("错误！，该数据不存在。");
        }
        // 是否需要完善
        Boolean aBoolean = hasWs(ljItem);
        if (aBoolean){
            throw new JeecgBootException("错误！请完善报价，再自动报价。");
        }
        // 如果存在历史报价明细，就将其删除
        ztFymxService.removeByMainId(id);
        List<CbMatchInterface> cbMatchInterfaceList = cbMatchUtil.getSortedByCustomPriority();
        Map<FyTypeEnum,Object> map = new HashMap<>();
        Map<FyTypeEnum,ZtFymx> fyMap = new HashMap<>();
        int index = 0;
        for (CbMatchInterface item : cbMatchInterfaceList) {
            index++;
            item.computeBj(ljItem,map,fyMap,index);
        }
        // 计算人工成本  和 其他费用  、 管理费和利润费
        computeRgfBj(ljItem,map,fyMap,++index);
        computeQtfBj(ljItem,map,fyMap,++index);
        computeGllrBj(ljItem,map,fyMap,++index);
        ljItem.setState(type.getValue());
        this.updateById(ljItem);
    }

    /**
     * @param id
     * @return
     */
    @Override
    public ZtLjbj getInfoById(String id) {
        ZtLjbj item = this.getById(id);
        if (item==null){
            return null;
        }
        QueryWrapper<ZtFymx> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtFymx::getMainId,id);
        List<ZtFymx> list = Optional.ofNullable(ztFymxService.list(queryWrapper)).orElse(new ArrayList<>());
        Double sum = 0.0;
        for (ZtFymx ztFymx : list) {
            String name = FyTypeEnum.getTextByValue(ztFymx.getType());
            ztFymx.setName(name);
            sum += ztFymx.getFy();
        }
        // 计算总费用
        item.setZfy(sum);
        item.setFymxList(list);
        return item;
    }


    /**
     * 计算人工费
     * @param ljItem
     * @param map
     * @param index
     */
    private void computeRgfBj(ZtLjbj ljItem,Map<FyTypeEnum,Object> map,Map<FyTypeEnum,ZtFymx> fyMap,Integer index){
        Rgcb.Bcf bcf = rgcbConfig.getBcf();
        Rgcb.Tjf tjf = rgcbConfig.getTjf();

        Integer num = ljItem.getNum();
        // 加工时间 小时
        Double jgTime = ljItem.getJgTime() / 3600.0;
        Double bcfNum = bcf.getBcf()*bcf.getBcxs()*jgTime;
        // 值机时间小时
        Double zjsj = tjf.getTjsj()/60;
        Double tjfNum =  tjf.getTjjg()*zjsj*num;
        Double fy = bcfNum+tjfNum;

        jgTime = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(jgTime);
        zjsj = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(zjsj);

        String info ="编程费 × 编程系数 × 加工时长(小时) + 值机费×固定操作人员时长(小时) × 数量";
        String jsgs = bcf.getBcf()+"*"+bcf.getBcxs()+"*"+jgTime+"+"+tjf.getTjjg()+"*"+zjsj+"*"+num;
        String bz ="";
        // 是否无需计算
        if (true){
            fy = 0.0;
            bz ="设置关闭了人工费计算所以金额为0";
        }
        // 保存数据
        ZtFymx ztFymx = new ZtFymx();
        ztFymx.setType(FyTypeEnum.RGF.getValue());
        ztFymx.setFy(fy);
        ztFymx.setJsgsInfo(info);

        ztFymx.setJsgs(jsgs);
        ztFymx.setPx(index);
        ztFymx.setBz("");
        ztFymx.setMainId(ljItem.getId());
        ztFymx.setBz(bz);
        ztFymxService.save(ztFymx);
        fyMap.put(FyTypeEnum.RGF,ztFymx);
    }

    /**
     * TODO 计算其他费
     * @param ljItem
     * @param map
     * @param index
     */
    private void computeQtfBj(ZtLjbj ljItem,Map<FyTypeEnum,Object> map,Map<FyTypeEnum,ZtFymx> fyMap,Integer index){
        // 其他费 =（材料费+热处理费+机加费+表处费+人工费）×税率
        Double clf = fyMap.get(FyTypeEnum.CLF).getFy();
        Double rclf = fyMap.get(FyTypeEnum.RCLF).getFy();
        Double jjf = fyMap.get(FyTypeEnum.JJF).getFy();
        Double bcf = fyMap.get(FyTypeEnum.BCF).getFy();
        Double rgf = fyMap.get(FyTypeEnum.RGF).getFy();
        //  其他费
        double sl = qtcbConfig.getSl()/100.0;

        Double fy = (clf+rclf+jjf+bcf+rgf)*sl;

        // 4舍5入
        clf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(clf);
        rclf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(rclf);
        jjf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(jjf);
        bcf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(bcf);
        rgf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(rgf);

        // 保存数据
        ZtFymx ztFymx = new ZtFymx();
        ztFymx.setType(FyTypeEnum.QTF.getValue());
        ztFymx.setFy(fy);
        ztFymx.setJsgsInfo("(材料费+热处理费+机加费+表处费+人工费)×税率");
        ztFymx.setJsgs("("+clf+"+"+rclf+"+"+jjf+"+"+bcf+"+"+rgf+")*"+sl);
        ztFymx.setPx(index);
        ztFymx.setBz("");
        ztFymx.setMainId(ljItem.getId());
        ztFymxService.save(ztFymx);
        // 其他费用
        fyMap.put(FyTypeEnum.QTF,ztFymx);
    }

    /**
     *  TODO 计算管理利润费
     * @param ljItem
     * @param map
     * @param index
     */
    private void computeGllrBj(ZtLjbj ljItem,Map<FyTypeEnum,Object> map,Map<FyTypeEnum,ZtFymx> fyMap,Integer index){
        // 管理利润费 =(材料费+热处理费+机加费+表处费+人工费+其他费)×管理费系数&利润;
        Double clf = fyMap.get(FyTypeEnum.CLF).getFy();
        Double rclf = fyMap.get(FyTypeEnum.RCLF).getFy();
        Double jjf = fyMap.get(FyTypeEnum.JJF).getFy();
        Double bcf = fyMap.get(FyTypeEnum.BCF).getFy();
        Double rgf = fyMap.get(FyTypeEnum.RGF).getFy();
        Double qtf = fyMap.get(FyTypeEnum.QTF).getFy();
         // 根据客户 获取 管理费系数&利润
        ZtKhxx khxx = getKhxxByMainId(ljItem.getMainId());
        // 利润率
        Double lrl = khxx == null ? 0.0 : (khxx.getLrl() == null ? 0.0 : khxx.getLrl());
        lrl = lrl/100.0;

        // 计算管理利润费
        Double fy = (clf+rclf+jjf+bcf+rgf+qtf)* lrl;

        // 4舍5入
        clf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(clf);
        rclf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(rclf);
        jjf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(jjf);
        bcf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(bcf);
        rgf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(rgf);
        qtf = ChatVoFactoryUtil.roundHalfUpToTwoDecimals(qtf);

        // 保存数据
        ZtFymx ztFymx = new ZtFymx();
        ztFymx.setType(FyTypeEnum.GLLRF.getValue());
        ztFymx.setFy(fy);
        ztFymx.setJsgsInfo("(材料费+热处理费+机加费+表处费+人工费+其他费)×管理费系数&利润");
        ztFymx.setJsgs("("+clf+"+"+rclf+"+"+jjf+"+"+bcf+"+"+rgf+"+"+qtf+")*"+lrl);
        ztFymx.setPx(index);
        ztFymx.setBz("");
        ztFymx.setMainId(ljItem.getId());
        ztFymxService.save(ztFymx);
        // 其他费用
        fyMap.put(FyTypeEnum.GLLRF,ztFymx);
    }

    /**
     * 根据主表id 获取 客户信息
     * @param mainId
     * @return
     */
    private ZtKhxx getKhxxByMainId(String mainId){
        ZtKhBj byId = ztKhBjService.getById(mainId);
        if (byId==null){
            return null;
        }
        String khId = byId.getKh();
        if (StringUtils.isBlank(khId)){
            return null;
        }
        return ztKhxxService.getById(khId);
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


    @Override
    public void myRemoveById(String id) {
        ztFymxService.removeByMainId(id);
        this.removeById(id);
    }

    @Override
    public void myRemoveByIds(List<String> ids) {
        ztFymxService.removeByMainIds(ids);
        this.removeByIds(ids);
    }

    /**
     * 设置费用明细
     * @param records
     */
    @Override
    public void setFymxList(List<ZtLjbj> records) {
        if (records==null || records.size()==0){
            return;
        }
        List<String> ljIds = records.stream().map(ZtLjbj::getId).collect(Collectors.toList());
        // 费用明细 list
        QueryWrapper<ZtFymx> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(ZtFymx::getMainId,ljIds);
        List<ZtFymx> list = Optional.ofNullable(ztFymxService.list(queryWrapper)).orElse(new ArrayList<>());

        Map<String, List<ZtFymx>> groupedMap = list.stream().collect(Collectors.groupingBy(ZtFymx::getMainId));
        for (ZtLjbj record : records) {
            String id = record.getId();
            List<ZtFymx> ztFymxes = Optional.ofNullable(groupedMap.get(id)).orElse(new ArrayList<>());
            record.setFymxList(ztFymxes);
            for (ZtFymx ztFymx : ztFymxes) {
                String name = FyTypeEnum.getTextByValue(ztFymx.getType());
                ztFymx.setName(name);
            }

            // 计算总费用
            Double sum = ztFymxes.stream().mapToDouble(ZtFymx::getFy).sum();
            sum = ChatVoFactoryUtil.roundHalfUpDecimals(sum,2);
            record.setZfy(sum);
        }
    }

    /**
     * 根据主表id 获取详细的信息
     * @param id
     * @return
     */
    @Override
    public List<ZtLjbj> getInfoListByMainId(String id) {
        QueryWrapper<ZtLjbj> queryWrapper =new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtLjbj::getMainId,id);
        List<ZtLjbj> list = Optional.ofNullable(this.list(queryWrapper)).orElse(new ArrayList<>()) ;
        this.setFymxList(list);
        return list;
    }
}
