package org.jeecg.modules.config;

import lombok.Data;

import java.util.Objects;

/**
 * 重新识别的任务
 */
@Data
public class TaskRecognize extends Task{
    /**
     * 重新识别的零件的id
     */
    private String ljId;
    // TaskEnum 枚举值
    private Integer status;

    /**
     * 识别类型 0全部 1 stp
     */
    private  Integer sbType;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TaskRecognize that = (TaskRecognize) o;
        return Objects.equals(this.getMsgId(), that.getMsgId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.getMsgId());
    }

}
