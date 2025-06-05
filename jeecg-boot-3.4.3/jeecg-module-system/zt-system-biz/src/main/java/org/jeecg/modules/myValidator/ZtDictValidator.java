package org.jeecg.modules.myValidator;

import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.CommonAPI;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

/**
 * 字典表的校验
 * @author 13603
 */
public class ZtDictValidator implements ConstraintValidator<ZtDictCheck, String> {
    private String code;
    private String table;


    @Autowired
    private CommonAPI commonAPI;

    @Override
    public void initialize(ZtDictCheck ztDictCheck) {
        this.code = ztDictCheck.dicCode();
        this.table = ztDictCheck.dictTable();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (StringUtils.isBlank(value)){
            return true;
        }
        String text;
        // 如果表名为空 直接校验普通字典表
        if (StringUtils.isBlank(this.table)){
            text = commonAPI.translateDict(this.code, value);
        }else {
            // 如果有表名
            text = commonAPI.translateDictFromTable(this.table, this.code, this.code, value);
        }
        return  StringUtils.isNotEmpty(text);
    }
}
