package org.jeecg.modules.ZtKhBj.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.lang.StringUtils;
import org.jeecg.modules.order.mapper.ErpSzhInfoMapper;
import org.jeecg.modules.order.vo.ErpSzhInfo;
import org.jeecg.modules.util.ImageCropperUtil;
import org.jeecg.modules.util.StrCommonUtil;
import org.jeecg.modules.vlChat.util.ChatVoFactoryUtil;
import org.jeecg.modules.vlChat.util.CodeExtractor;
import org.jeecg.modules.vlChat.vo.IdCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 试制号 提取工具类 根据一张图纸提取
 */
@Component
public class SzhUtil {
    /**
     * 数据源是erp系统
     */
    @Autowired
    private ErpSzhInfoMapper erpSzhInfoMapper;


    @Value("${zt.ollama.chat}")
    private String chatUrl;


    /**
     * 检查拼接的试制号
     * @param codes
     * @return
     */
    public Boolean checkSzhs(String codes){
        if (!codes.contains("+")){
            return checkSzh(codes);
        }
        String[] split = codes.split("\\+");
        for (String szh : split) {
            Boolean check = checkSzh(szh);
            if (!check){
                return false;
            }
        }
        return true;
    }



    /**
     * 检查试制号 如果出现匹配不到 会拼接错误关键字
     * @param code
     * @return
     */
    private Boolean checkSzh(String code){
        try {
            QueryWrapper<ErpSzhInfo> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(ErpSzhInfo::getSzh,code);
            List<ErpSzhInfo> erpSzhInfos = Optional.ofNullable( erpSzhInfoMapper.selectList(queryWrapper)).orElse(new ArrayList<>());
            if (erpSzhInfos.isEmpty()){
                return false;
            }
            return true;
        }catch (Exception e){
            e.printStackTrace();
            return  false;
        }
    }

    /**
     * 根据图纸获取试制号
     * @param path
     * @return
     */
    public String getSzh(String path) {
        String szhBase64 = ImageCropperUtil.imageCropperSzh(path);
        String idCode =getSzhBase64(szhBase64);
        if (StringUtils.isNotBlank(idCode)) {
            return  idCode;
        }
        szhBase64= ImageCropperUtil.cropImageByRatios(path, 0.016, 0.25, 0.85, 0.018);
        idCode =getSzhBase64(szhBase64);
        // 去掉所有的空格
        idCode = idCode.replaceAll("\\s+", "");
        if (StringUtils.isNotBlank(idCode)) {
            return  idCode;
        }
        return "错误";
    }


    /**
     * 更具base64 获取试制号
     * @param szhBase64
     * @return
     */
    public String getSzhBase64(String szhBase64){
        String szhStr = QRCodeReaderUtil.getOrcByBase64(szhBase64);
        String idCode = CodeExtractor.extractCodeOcr(szhStr);
        if (!checkSzhs(idCode)){
            szhStr = ChatVoFactoryUtil.getTuData(chatUrl, szhBase64, IdCode.class).getCode();
            idCode = CodeExtractor.extractCodeOcr(szhStr);
            if (!checkSzhs(idCode)){
                return null;
            }
        }
        return idCode;
    }

    /**
     * 根据字符串 提取试制号
     * @param szhStr
     * @return
     */
    public String getSzhByStr(String szhStr){
        String idCode = CodeExtractor.extractCodeOcr(szhStr);
        Boolean b = checkSzhs(idCode);
        if (b){
            return idCode;
        }
        return null;
    }





}
