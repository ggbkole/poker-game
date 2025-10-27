package org.jeecg.modules.ZtKhBj.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.Serializable;
import java.util.Date;

/**
 * 更多复杂查询
 */
@Data
public class QueryZtLjbjVo extends ZtLjbj {
    // 加工时长范围 最小
    private Integer jgTimeMin;
    // 加工时长范围 最大
    private Integer jgTimeMax;

    /**
     * 材料是否没匹配
     */
    private Boolean clBlank;

    /**
     * 查询ids
     */
    private String ids;

}
