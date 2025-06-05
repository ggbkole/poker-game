package org.jeecg.modules.commonTj.vo;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.commonTj.enums.FormatEnum;
import org.jeecg.modules.commonTj.enums.OperateEnum;
import org.jeecg.modules.util.StrCommonUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * @author 13603
 */
@Data
public class TjVo {



    /**
     * 操作类型
     */
    @Data
    public static class Operate{
        /**
         * 操作类型
         */
        @ApiModelProperty(value = "操作类型包含（[COUNT:计数;, SUM:求和;, AVG:求平均;, MAX:求最大;, MIN:求最小;]）")
        OperateEnum operateType;
        /**
         * 操作字段
         */
        @ApiModelProperty(value = "操作的字段名")
        String operateName;

        public void setOperateType(String operateType) {
            if (StringUtils.isBlank(operateType)){
                return;
            }
            this.operateType = OperateEnum.getEnumByValue(operateType);

        }
    }

    /**
     * 分组字段格式
     */
    @Data
    public static class Group{
        /**
         * 分组字段名
         */
        @ApiModelProperty(value = "分组的字段名")
        private String groupName;

        /**
         * 分组格式化类型
         */
        @ApiModelProperty(value = "【groupName】传递的分组字段如果为时间类型，必须【groupFormat】传递[YEAR:年;, WEEK:周;, MONTH:月;, QUARTER:季度;]")
        private FormatEnum groupFormat;

        @ApiModelProperty(value = "groupFormat 为 DATE_FORMAT 可传递时间格式化的格式 '%Y-%m-%d'")
        private String forMatStr;

        public void setGroupFormat(String groupFormat) {
            if (StringUtils.isBlank(groupFormat)){
                return;
            }
            this.groupFormat = FormatEnum.getEnumByValue(groupFormat);
        }
    }


    @ApiModelProperty(value = "多个查询时可以补充唯一值")
    private String key;
    /**
     * 表名
     */
    @ApiModelProperty(value = "表名")
    private String table;

    /**
     * 筛选条件
     */
    @ApiModelProperty(value = "筛选条件，url传参格式一样,高级查询")
    private String filterSql;

    /**
     * 根据filterSql 转化而来
     */
    @ApiModelProperty(hidden = true)
    @JsonIgnore
    private QueryWrapper<?> queryWrapper;

    @ApiModelProperty(value = "操作列表")
    private List<Operate> operateList;

    @ApiModelProperty(value = "分组列表")
    private List<Group> groupList;

}

