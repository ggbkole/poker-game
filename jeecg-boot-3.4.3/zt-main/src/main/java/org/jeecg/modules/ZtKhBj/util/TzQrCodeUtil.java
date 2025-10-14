package org.jeecg.modules.ZtKhBj.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.ZtKhBj.vo.QrPurchaseOrder;
import org.jeecg.modules.order.mapper.ErpQrCodeViewMapper;
import org.jeecg.modules.order.vo.QrCodeView;
import org.jeecg.modules.util.ImageCropperUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 图纸的二维码识别 工具类
 */
@Component
public class TzQrCodeUtil {

    /**
     * 一码通存储的视图数据
     */
    @Autowired
    private ErpQrCodeViewMapper erpQrCodeViewMapper;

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
    public QrPurchaseOrder getQrPurchaseByBase64(String imgPath){
        for (List<Double> allGroup : ALL_GROUPS) {
            String qrCodeBase64 = ImageCropperUtil.cropImageByRatios(imgPath,allGroup.get(0),allGroup.get(1),allGroup.get(2),allGroup.get(3));
            String qrCodeText = QRCodeReaderUtil.readQRCodeByBase64(qrCodeBase64);
            if (StringUtils.isBlank(qrCodeText)) {
                continue;
            }
            // 第一种明文存储的数据
            if (qrCodeText.contains("申购单号")){
                return new QrPurchaseOrder(qrCodeText);
            }
            // 第二种 是存储一个一码通的数据
//            erpQrCodeViewMapper
            QrCodeView qrCodeView = null;
            QrPurchaseOrder qrPurchaseOrder = new QrPurchaseOrder(qrCodeText);
            try {
                QueryWrapper<QrCodeView> queryWrapper = new QueryWrapper<>();
                queryWrapper.lambda().eq(QrCodeView::getYmt, qrCodeText);
                qrCodeView = erpQrCodeViewMapper.selectOne(queryWrapper);
            }catch (Exception e){

            }
            if (qrCodeView==null){
                // 设置是一码通查询出来的数据
                return qrPurchaseOrder;
            }
            qrPurchaseOrder.setPm(qrCodeView.getMc());
            qrPurchaseOrder.setPartDrawingNo(qrCodeView.getLjth());
            qrPurchaseOrder.setMaterial(qrCodeView.getCl());
            qrPurchaseOrder.setTotalNum(qrCodeView.getNum());
            qrPurchaseOrder.setFh(qrCodeView.getFh());
            return qrPurchaseOrder;
        }
        return null;
    }


}
