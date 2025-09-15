package org.jeecg.modules.external.vo;

import lombok.Data;
import org.jeecg.modules.validation.AddAction;

import javax.validation.constraints.NotBlank;

@Data
public class AutoUploadKhBj {

    @NotBlank(groups = AddAction.class, message = "客户名称不能为空")
    private String name;

    @NotBlank(groups = AddAction.class, message = "编码不能为空")
    private String qrbm;
}
