package org.jeecg.modules.excel.util;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.CommonAPI;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.modules.excel.*;
import org.jeecg.modules.excel.annotation.ZtExcelCheckCode;
import org.jeecg.modules.excel.annotation.ZtExcelNotNull;
import org.jeecg.modules.excel.annotation.ZtExcelTableVal;
import org.jeecg.modules.excel.vo.ZtExcelMsg;
import org.jeecg.modules.util.StrCommonUtil;
import org.jeecg.modules.validation.ExcelAction;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 导入的数据检查
 * @author 13603
 */
@Component
public class ZtExcelImportUtil  {


    @Autowired
    private CommonAPI commonAPI;

    @Autowired
    private TransactionTemplate transactionTemplate;


    @Autowired(required = false)
    private Map<String, ZtExcelBeanCheck<?>> checkMap;

    private static Map<String,ZtExcelBeanCheck<?>>   staticCheckMap;
    private static CommonAPI  staticCommonAPI;

    private static TransactionTemplate staticTransactionTemplate;

    private static Validator validator;

    @PostConstruct
    public void init() {
        if (this.checkMap==null){
            this.checkMap = new HashMap<>();
        }
        staticCheckMap = this.checkMap;
        staticCommonAPI = this.commonAPI;
        staticTransactionTemplate = this.transactionTemplate;
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    /**
     * 错误信息
     */
    private static final String ERROR_MSG ="errorMsg";
    /**
     * excel 错误行数
     */
    private static final String EXCEL_LINE ="excelLine";


    /**
     * 检查数据格式 和其他错误
     * @param file
     * @param clazz
     * @return
     * @throws Exception
     */
    public static List<Map<String,Object>> importExcelCheck(MultipartFile file , Class<?> clazz) throws Exception {
        List<Field> excelFields = ZtExcelImportUtil.getExcelFields(clazz);
        List<Map<String, Object>> textMapList = ZtExcelImportUtil.importExcelCheckOfText(file, clazz);
        List<Map<String, Object>> keyMapList = new ArrayList<>();
        for (Map<String, Object> textMap : textMapList) {
            Map<String, Object> keyMap = ZtExcelImportUtil.textObjToKeyObj(textMap, excelFields);
            keyMap.put(ERROR_MSG,textMap.get(ERROR_MSG));
            keyMap.put(EXCEL_LINE,textMap.get(EXCEL_LINE));
            keyMapList.add(keyMap);
        }
        return keyMapList;
    }

    /**
     * 事务执行一个方法 有异常错误直接回滚
     * @param fun
     * @return
     */
    public static Boolean executeTransaction(Runnable fun){
        return staticTransactionTemplate.execute(status -> {
            try {
                fun.run();
                return true;
            } catch (Exception e) {
                status.setRollbackOnly();
                e.printStackTrace();
                throw new JeecgBootException(e.getMessage());
            }
        });
    }


    /**
     * 数据格式检查
     * @param map
     * @param clazz
     * @return
     */
    public static List<String> check(Map<String,Object> map,Class<?> clazz){
        // 所有标注了导出的字段列列表
        List<Field> excelFields = ZtExcelImportUtil.getExcelFields(clazz);
        return ZtExcelImportUtil.check(map,excelFields);
    }


    /**
     * 根据实体类 字段格式检查
     * @param map
     * @param excelFields
     * @return
     */
    public static List<String> check(Map<String,Object> map,List<Field> excelFields){
        List<String> errorMsgList  =new ArrayList<>();
        for (Field field : excelFields) {
            Excel excel = field.getAnnotation(Excel.class);
            Object value = map.get(excel.name());
            // 是否必填
            boolean hasBt = field.isAnnotationPresent(ZtExcelNotNull.class);
            if (!hasBt && value==null){
                continue;
            }
            // 字段格式 与 非空检查
            String fieldErrorMsg = ZtExcelImportUtil.checkFieldFormat(field, value);
            if (StringUtils.isNotBlank(fieldErrorMsg)){
                errorMsgList.add(fieldErrorMsg);
            }
            // 字典 检查是否存在
            String dictMsg = ZtExcelImportUtil.checkDictFormat(field, value);
            if (StringUtils.isNotBlank(dictMsg)){
                errorMsgList.add(dictMsg);
            }
            // 检查外键数据是否存在
            String valueMsg = ZtExcelImportUtil.checkTableValue(field,value);
            if (StringUtils.isNotBlank(valueMsg)){
                errorMsgList.add(valueMsg);
            }
            // 业务检查
        }
        return errorMsgList;
    }

    /**
     * 获取检查数据
     * @param request
     * @param clazz
     * @return
     * @param <T>
     * @throws Exception
     */
    public static<T> ZtExcelMsg<T> getExcelDate(HttpServletRequest request, Class<T> clazz) throws Exception {
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
        ZtExcelMsg<T> msg = new ZtExcelMsg<>();

        for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
            // 获取上传文件对象
            MultipartFile file = entity.getValue();
            ImportParams params = new ImportParams();
            params.setTitleRows(2);
            params.setHeadRows(1);
            params.setNeedSave(true);
            List<Map<String, Object>> msgList = ZtExcelImportUtil.importExcelCheck(file, clazz);
            if (msgList.size()>0){
                msg.setMsgList(msgList);
                return msg;
            }
            List<T> list = ExcelImportUtil.importExcel(file.getInputStream(), clazz, params);
            msg.setDateList(list);
            return msg;
        }
        throw new JeecgBootException("错误，无法获取Excel数据！");
    }





    /**
     * 检查数据格式 和其他错误
     * @param file
     * @param clazz
     * @return
     * @throws Exception
     */
    private static List<Map<String,Object>> importExcelCheckOfText(MultipartFile file ,Class<?> clazz) throws Exception {
        ImportParams params = new ImportParams();
        params.setTitleRows(2);
        params.setHeadRows(1);
        params.setNeedSave(true);
        List<Map<String,Object>> mapList = ExcelImportUtil.importExcel(file.getInputStream(), Map.class, params);
        List<Field> excelFields = ZtExcelImportUtil.getExcelFields(clazz);

        ZtExcelCheckCode checkCode = clazz.getAnnotation(ZtExcelCheckCode.class);
        // 生成个独立的id
        String uid= IdWorker.getIdStr();

        // 自定义实体类检查
        ZtExcelBeanCheck<?> ztExcelBeanCheck =null;
        if (checkCode!=null){
            String value = checkCode.value();
            ztExcelBeanCheck  = staticCheckMap.get(value);
        }
        List<Map<String,Object>> msgList  = new ArrayList<>();
        Integer excelLine =3;
        for (Map<String, Object> item : mapList) {
            // 字段检查
            List<String> errorMsgList = ZtExcelImportUtil.check(item, excelFields);
            item.put(ERROR_MSG,errorMsgList);
            excelLine++;
            item.put(EXCEL_LINE,excelLine);

            // 整合 Validator 校验
            Object beadObj = clazz.newInstance();
            // 数据转化
            Map<String, Object> beanMap = ZtExcelImportUtil.textObjToKeyObj(item, excelFields);
            beadObj = BeanUtil.fillBeanWithMap(beanMap, beadObj, false);
            List<String> errList = validatorExcelCheck(beadObj);
            errorMsgList.addAll(errList);
            if (errorMsgList.size()>0){
                msgList.add(item);
                continue;
            }

            // 业务校验
            if (ztExcelBeanCheck!=null){
                List<String> check = ztExcelBeanCheck.check(uid,beadObj);
                errorMsgList.addAll(check);
                if (check.size()>0){
                    msgList.add(item);
                }
            }
        }
        return msgList;
    }

    /**
     * 整合validator 的参数校验
     * @param entity
     * @return
     * @param <T>
     */
    private static<T> List<String> validatorExcelCheck(T entity){
        Set<ConstraintViolation<T>> violations = validator.validate(entity, ExcelAction.class);
        List<String> msgList = new ArrayList<>();
        if (violations.isEmpty()) {
            return msgList;
        }
        for (ConstraintViolation<T> violation : violations) {
            String errMsg = String.format("字段[%s]的值错误: %s", violation.getPropertyPath(), violation.getMessage());
            msgList.add(errMsg);
        }
       return msgList;
    }


    /**
     * 将excel 中文map 转化为表字段map
     * @param excelTextMap
     * @param excelFields
     * @return
     */
    private static Map<String,Object> textObjToKeyObj(Map<String,Object> excelTextMap,List<Field> excelFields){
        Map<String,Object> keyMap = new HashMap<>();
        for (Field field : excelFields) {
            Excel excel = field.getAnnotation(Excel.class);

            String fieldName = field.getName();
            Class<?> fieldType = field.getType();

            Object value = excelTextMap.get(excel.name());

            // 检查时间类型
            if (Date.class.equals(fieldType) && value instanceof String) {
                String format = excel.format();
                if (format==null){
                    throw new JeecgBootException("未设置时间格式错误！");
                }
                String dataStr = (String) value;
                try {
                    value = DateUtil.parse(dataStr, format);
                }catch (Exception e){
                    value = null;
//                    throw new JeecgBootException("未设置时间格式错误！");
                }
            }
            keyMap.put(field.getName(),value);
        }
        return keyMap;
    }




    /**
     * 检查是否存在
     * @param field
     * @param value
     * @return
     */
    private static String checkTableValue(Field field, Object value) {
        String fieldName = field.getName();
        Class<?> fieldType = field.getType();
        ZtExcelTableVal tableVal = field.getAnnotation(ZtExcelTableVal.class);
        Excel excel = field.getAnnotation(Excel.class);
        String excelName = excel.name();
        if (tableVal==null){
            return null;
        }
        if (value==null){
            return String.format("字段[%s]的值[%s]错误"+tableVal.errorMsg(), excelName, value);
        }
        String valText = value.toString();

        String text = staticCommonAPI.translateDictFromTable(tableVal.dictTable(),tableVal.dicCode(),tableVal.dicCode(), valText);
        if (StringUtils.isNotEmpty(text)){
            return null;
        }
        return String.format("字段[%s]的值[%s]错误"+tableVal.errorMsg(), excelName, value);
    }

    /**
     * 检查字典格式
     * @param field
     * @param value
     * @return
     */
    private static String checkDictFormat(Field field, Object value) {
        Excel excel = field.getAnnotation(Excel.class);
        String excelName = excel.name();
        if (excel==null){
            return null;
        }
        String code =excel.dicCode();
        String table = excel.dictTable();
        String text = excel.dicText();
        if (StringUtils.isBlank(code)){
            return null;
        }

        List<DictModel> dictModels = new ArrayList<>();
        Boolean isTableCode = StringUtils.isNotBlank(table);
        List<String> dictTextList= new ArrayList<>();
        if (isTableCode){
            dictModels = staticCommonAPI.queryTableDictItemsByCode(table, text, code);
        }else {
            dictModels   = staticCommonAPI.queryEnableDictItemsByCode(code);
            dictTextList = dictModels.stream().map(DictModel::getText).collect(Collectors.toList());
        }
        if (!(value instanceof String)){
            return String.format("字段[%s]的值[%s]和字典对应不上,字典值包含%s", excelName, value,dictTextList);
        }
        String valueStr = (String)value;
        if (StringUtils.isBlank(valueStr)){
            return null;
        }
        String fieldName = field.getName();
        Class<?> fieldType = field.getType();

        List<String> values = StrCommonUtil.split(valueStr);
        Boolean allFlag = true;
        for (String vas : values) {
            Boolean flag= false;
            for (DictModel dictModel : dictModels) {
                if (dictModel.getText().equals(vas)){
                    flag = true;
                    break;
                }
            }
            allFlag = flag;
            if (!allFlag){
                break;
            }

        }
        if (allFlag){
           return null;
        }
        // 如果是表单字典
        if (isTableCode){
            return String.format("字段[%s]的值[%s]错误", excelName, value);
        }
        return String.format("字段[%s]的值[%s]和字典对应不上,字典值包含%s", excelName, value,dictTextList);
    }

    /**
     * 字段数据格式检查 并返回提示信息
     * @param field 字段
     * @param value 值
     * @return
     */
    private static String checkFieldFormat(Field field,Object value){

        String fieldName = field.getName();
        Class<?> fieldType = field.getType();
        Excel excel = field.getAnnotation(Excel.class);
        String excelName = excel.name();
        // 是否必填
        boolean hasBt = field.isAnnotationPresent(ZtExcelNotNull.class);
        if (value==null && hasBt){
            return String.format("字段[%s]的值[%s]是必填项", excelName, value);
        }
        if (value instanceof String && StringUtils.isBlank((String)value) && hasBt){
            return String.format("字段[%s]的值[%s]是必填项", excelName, value);
        }

        try {
            // 检查数字类型
            if (isNumberType(fieldType) && !isValidNumber(value)) {
                return String.format("字段[%s]的值[%s]不是有效的数字类型", excelName, value);
            }
            // 检查时间类型
            if (Date.class.equals(fieldType)) {
                String format = excel.format();
                if (format==null){
                    throw new JeecgBootException("未设置时间格式错误！");
                }
                if (value instanceof String){
                    String dataStr = (String) value;
                    try {
                        Date date = DateUtil.parse(dataStr, format);
                    }catch (Exception e){
                        String nowDateFormat = DateUtil.format(new Date(), format);
                        return String.format("字段[%s]的值[%s]日期格式错误，且在excel表中为文本格式，正确格式为[%s]", excelName, value,nowDateFormat);
                    }
                }else {
                    String nowDateFormat = DateUtil.format(new Date(), format);
                    return String.format("字段[%s]的值[%s]日期格式错误，且在excel表中为文本格式，正确格式为[%s]", excelName, value,nowDateFormat);
                }
            }

        } catch (Exception e) {
            return String.format("字段[%s]格式检查异常: %s", excelName, e.getMessage());
        }
        return "";
    }




    /**
     * 判断是否为数字类型
     */
    private static boolean isNumberType(Class<?> type) {
        return Number.class.isAssignableFrom(type) ||
                type.equals(int.class) ||
                type.equals(long.class) ||
                type.equals(float.class) ||
                type.equals(double.class) ||
                type.equals(short.class) ||
                type.equals(byte.class);
    }

    /**
     * 检查是否为有效数字
     */
    private static boolean isValidNumber(Object value) {
        try {
            if (value instanceof Number) {
                return true;
            }
            // 尝试转换为BigDecimal
            new BigDecimal(value.toString());
            return true;
        } catch (Exception e) {
            return false;
        }
    }





    /**
     * 获取实体类的所有和导入导出相关的字段
     * @param clazz
     * @return
     */
    private static List<Field> getExcelFields(Class<?> clazz){
        List<Field> fieldList = new ArrayList<>();
        while (clazz != null) {
            fieldList.addAll(new ArrayList<>(Arrays.asList(clazz.getDeclaredFields())));
            clazz = clazz.getSuperclass();
        }
        fieldList = fieldList.stream().filter(field -> field.isAnnotationPresent(Excel.class)).collect(Collectors.toList());
        return fieldList;
    }




}
