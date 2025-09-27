package org.jeecg.modules.ZtKhBj.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;

/**
 * 更多复杂查询
 */
@Data
public class QueryZtLjbjVo {
    // 加工时长范围查询
    private FwInteger jgTimeFw;

    // 材料费用范围查询
//    private FwDouble clfy;
    /**
     * 材料是否没匹配
     */
    private Boolean clBlank;

    /**
     * 查询ids
     */
    private String ids;

    private Integer pageNo;

    private Integer pageSize;

    @Data
    public static class FwTime{
        // 开始时间
        @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
        @DateTimeFormat(pattern="yyyy-MM-dd")
        private Date startTime;
         // 结束时间
         @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
         @DateTimeFormat(pattern="yyyy-MM-dd")
        private Date endTime;
    }

    @Data
    public static class FwInteger{
        // 开始的范围
        private Integer start;
        // 结束的范围
        private Integer end;
    }
}
