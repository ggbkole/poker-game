package org.jeecg.modules.ZtKhBj.util;

import org.jeecg.modules.util.ImageCropperUtil;
import org.jeecg.modules.vlChat.util.ChatVoFactoryUtil;
import org.jeecg.modules.vlChat.vo.IdCode;
import org.jeecg.modules.vlChat.vo.MatVl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 材料定向提取工具
 */
@Component
public class MatUtil {

    @Value("${zt.ollama.chat}")
    private String chatUrl;

    /**
     * 根据图纸识别材料信息
     * @param imgPath
     * @return
     */
    public String getMat(String imgPath) {
        String matBase64= ImageCropperUtil.cropImageByRatios(imgPath, 0.8, 0, 0, 0.5);
        return ChatVoFactoryUtil.getTuData(chatUrl, matBase64, MatVl.class).getMat();
    }
}
