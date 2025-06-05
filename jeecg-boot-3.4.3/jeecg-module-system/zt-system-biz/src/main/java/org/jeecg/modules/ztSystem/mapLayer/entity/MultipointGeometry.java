package org.jeecg.modules.ztSystem.mapLayer.entity;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import lombok.Data;
import org.jeecg.common.exception.JeecgBootException;

import java.util.ArrayList;
import java.util.List;

/**多点
 * @author 13603
 */
@Data
public class MultipointGeometry extends MapGeometry{

    /**
     * 多点位
     */
    private List<double[]> points = new ArrayList<>();

    public void addPoint(double x, double y) {
        points.add(new double[]{x, y});
    }


    @Override
    public MapGeometry setAttribute(String json) {
        JsonArray pointsArray = JsonParser.parseString(json).getAsJsonArray();
        // 遍历并验证每个点
        for (JsonElement pointElement : pointsArray) {
            if (!pointElement.isJsonArray()) {
                return null;
            }
            JsonArray pointArray = pointElement.getAsJsonArray();
            // 检查是否包含两个数值
            if (pointArray.size() != 2  || !pointArray.get(0).isJsonPrimitive() || !pointArray.get(1).isJsonPrimitive()) {
                throw new JeecgBootException("多点格式错误！");
            }
            // 添加点
            double x = pointArray.get(0).getAsDouble();
            double y = pointArray.get(1).getAsDouble();
            this.addPoint(x, y);
        }
        return this;

    }
}
