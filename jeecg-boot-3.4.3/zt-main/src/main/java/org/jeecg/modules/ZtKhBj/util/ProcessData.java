package org.jeecg.modules.ZtKhBj.util;

import lombok.Data;
import org.jeecg.modules.config.Task;
import org.jeecg.modules.config.TaskData;

import java.util.List;

@Data
public class ProcessData<T extends Task> {
    private  FileProcessPipeline<T>  processPipeline;
    private List<T> taskData;
}
