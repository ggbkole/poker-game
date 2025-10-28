package org.jeecg.modules.external.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.modules.ZtKhBj.Enums.FyTypeEnum;
import org.jeecg.modules.ZtKhBj.entity.ZtFymx;
import org.jeecg.modules.ZtKhBj.entity.ZtLjJgcc;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.service.IZtLjbjService;
import org.jeecg.modules.external.service.ExternalService;
import org.jeecg.modules.external.vo.LibjYmt;
import org.jeecg.modules.external.vo.LibjYmtInfoVo;
import org.jeecg.modules.external.vo.LjbjInfoVo;
import org.jeecg.modules.thirdparty.mapper.ErpQrCodeViewMapper;
import org.jeecg.modules.thirdparty.entity.QrCodeView;
import org.jeecg.modules.thirdparty.mapper.ErpTzInfoMapper;
import org.jeecg.modules.util.StrCommonUtil;
import org.jeecg.modules.vlChat.util.ChatVoFactoryUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class ExternalServiceImpl implements ExternalService {
    @Autowired
    private IZtLjbjService ztLjbjService;


    @Value("${zt.nginx.url}")
    private String nginxPath;

    /**
     * 一码通存储的视图数据
     */
//    @Autowired
//    private ErpQrCodeViewMapper erpQrCodeViewMapper;


//    @Autowired
//    private ErpTzInfoMapper erpTzInfoMapper;


    /**
     * 获取报价详细信息
     * @param query
     * @return
     */
    @Override
    public LjbjInfoVo queryLjbjInfo(LjbjInfoVo query) {
        /**
         * 根据试制号和零件名称 获取数据
         */
        ZtLjbj ljbj = ztLjbjService.getInfoBySzhAndLjName(query.getSzh(),query.getTitle());
        if (ljbj == null) {
            return null;
        }
        return this.getLjbjInfoVo(ljbj);
    }

    @Override
    public LibjYmtInfoVo queryInfoByYmt(LibjYmt query) {
        /**
         * 根据试制号和零件名称 获取数据
         */
        ZtLjbj ljbj = ztLjbjService.getInfoByYmt(query.getYmt());
        if (ljbj == null) {
            return null;
        }
        String nFaces = query.getNFaces();
        if (StringUtils.isBlank(nFaces)) {
            return null;
        }

        LjbjInfoVo ljbjInfoVo = this.getLjbjInfoVo(ljbj);

//        QrCodeView qrCodeView = null;
//        try {
//            QueryWrapper<QrCodeView> queryWrapper = new QueryWrapper<>();
//            queryWrapper.lambda().eq(QrCodeView::getYmt, query.getYmt());
//            qrCodeView = erpQrCodeViewMapper.selectOne(queryWrapper);
//        }catch (Exception e){
//            log.info("查询erp系统错误：{}",e.getMessage());
//        }

        // 开始设置组装信息
        LibjYmtInfoVo item = new LibjYmtInfoVo();
        item.setNowTime(new Date());
        // 一码通
        item.setYmt(query.getYmt());
        // 状态
        item.setState(ljbj.getState());
        item.setPm(ljbj.getTitle());
        item.setFh(ljbj.getSzh());
        item.setNum(ljbj.getNum());
//        if (qrCodeView != null) {
//            // 品名
//            item.setPm(qrCodeView.getMc());
//            // 番号
//            item.setFh(qrCodeView.getFh());
//            // 数量
//            item.setNum(qrCodeView.getNum());
//            item.setTh(qrCodeView.getLjth());
//        }else {
//            // 数量
//            item.setNum(ljbj.getNum());
//        }

        //  查询对应面的 加工时长 与金额
        List<LjbjInfoVo.LjJc> ljJcList = Optional.ofNullable(ljbjInfoVo.getLjJcList()).orElse(new ArrayList<>());
        Double jgTime = 0.0;
        Double Money = 0.0;
        for (LjbjInfoVo.LjJc ljJc : ljJcList) {
            if (!nFaces.equals(ljJc.getName())){
                continue;
            }
            // 相等就找到了
            jgTime = ljJc.getJgTime();
            Money = ljJc.getMoney();
        }

        item.setJgTime(jgTime);
        item.setMoney(Money);
        return item;
    }

    /**
     * 根据零件信息 组装返回的结构信息
     * @param ljbj
     * @return
     */
    private LjbjInfoVo getLjbjInfoVo(ZtLjbj ljbj) {
        // 零件报价
        LjbjInfoVo ljbjInfoVo = new LjbjInfoVo();
        ljbjInfoVo.setNowTime(new Date());
        BeanUtils.copyProperties(ljbj,ljbjInfoVo);

        // 设置图纸
        List<String> tuList = StrCommonUtil.split(ljbj.getTuzFile());
        Optional<String> pngFileOpt = tuList.stream().filter(path -> path.toLowerCase().endsWith(".png")).findFirst();
        String imgFilePath = pngFileOpt.orElse(null);
        if (StringUtils.isNotBlank(imgFilePath)) {
            String  path = nginxPath+"/zt-bjtlnew/sys/common/static/"+imgFilePath;
            ljbjInfoVo.setImg(path);
        }

        // 分钟
        double jgTime = ChatVoFactoryUtil.roundHalfUpDecimals(ljbj.getJgTime() / 60.0,2);
        ljbjInfoVo.setJgTime(jgTime);
        ljbjInfoVo.setDj(ljbj.getZzJg());

        List<ZtFymx> fymxList = Optional.ofNullable(ljbj.getFymxList()).orElse(new ArrayList<>()) ;
        List<LjbjInfoVo.Fymx> fyList = new ArrayList<>();
        // 机加费用
        Double jjFy = 0.0;
        for (ZtFymx ztFymx : fymxList) {
            LjbjInfoVo.Fymx item = new LjbjInfoVo.Fymx();
            item.setName(ztFymx.getName());
            Double dj = ChatVoFactoryUtil.roundHalfUpDecimals(ztFymx.getFy() / ljbj.getNum(),2);
            item.setDj(dj);
            fyList.add(item);

            if (FyTypeEnum.JJF.getValue().equals(ztFymx.getType())){
                jjFy = dj;
            }
        }
        List<ZtLjJgcc> ljJgccList = Optional.ofNullable(ljbj.getLjJgccList()).orElse(new ArrayList<>());
        List<LjbjInfoVo.LjJc> ljJcList = new ArrayList<>();
        for (ZtLjJgcc jgcc : ljJgccList) {
            LjbjInfoVo.LjJc item = new LjbjInfoVo.LjJc();
            item.setName(jgcc.getName());
            // 加工时长
            double jcJgTime = ChatVoFactoryUtil.roundHalfUpDecimals(jgcc.getJgTime() / 60.0,2);
            item.setJgTime(jcJgTime);
            // 加工费用 单价
            item.setMoney(jjFy*jgcc.getScZb());
            ljJcList.add(item);
        }

        ljbjInfoVo.setFymxList(fyList);
        ljbjInfoVo.setLjJcList(ljJcList);
        return ljbjInfoVo;
    }
}
