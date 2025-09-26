package org.jeecg.modules.ZtKhBj.util;

import org.jeecg.modules.ZtKhBj.vo.QrPurchaseOrder;
import org.jeecg.modules.util.ImageCropperUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 图纸的二维码识别 工具类
 */
public class TzQrCodeUtil {

    public static final List<List<Double>> ALL_GROUPS;

    // 静态初始化块，集中初始化所有数据组
    static {
        ALL_GROUPS = new ArrayList<>();
        // 上 右 下 左
        ALL_GROUPS.add(Arrays.asList(0.06, 0.018, 0.7, 0.75));
        ALL_GROUPS.add(Arrays.asList(0.06, 0.23, 0.75, 0.25));
        ALL_GROUPS.add(Arrays.asList(0.26, 0.018, 0.25, 0.8));
        ALL_GROUPS.add(Arrays.asList(0.28, 0.745, 0.14, 0.07));
    }




    /**
     * 通过图片路径 识别图片中包含的二维码信息
     * @param imgPath
     * @return
     */
    public static QrPurchaseOrder getQrPurchaseByBase64(String imgPath){
        for (List<Double> allGroup : ALL_GROUPS) {
            String qrCodeBase64 = ImageCropperUtil.cropImageByRatios(imgPath,allGroup.get(0),allGroup.get(1),allGroup.get(2),allGroup.get(3));
            QrPurchaseOrder qrPurchaseOrder = QRCodeReaderUtil.qrCodeByBase64(qrCodeBase64);
            if (qrPurchaseOrder!=null){
                return qrPurchaseOrder;
            }
        }
        return null;
    }


}
