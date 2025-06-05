package org.jeecg.modules.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.Feature;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.CommonAPI;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.aspect.annotation.ZtDict;
import org.jeecg.modules.aspect.annotation.ZtTreeDict;
import org.jeecg.modules.myValidator.ZtFilePath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author 13603
 */
@Component
@Slf4j
public class DictTranslateUtil {

    @Lazy
    @Autowired
    private CommonAPI commonApi;
    @Autowired
    public RedisTemplate redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String JAVA_UTIL_DATE = "java.util.Date";


    @Value("${server.servlet.context-path}")
    private String contextPath;

    @Value("${zt.kkFewView.url}")
    private String kkFewViewUrl;

    @Value("${zt.nginx.url}")
    private String nginxPath;


    /**
     * 给一个列表 翻译列表上需要翻的值
     * @param records
     * @return
     */
    public List<?> parseDictList(List<?> records){
        //取出结果集
        //update-begin--Author:zyf -- Date:20220606 ----for：【VUEN-1230】 判断是否含有字典注解,没有注解返回-----
        if (records ==null || records.size()==0){
            return records;
        }
        Object bean = records.get(0);
        // 检查是否包含翻译相关注解
        Boolean isHasDictXg = checkTranslateDict(bean);
        if (!isHasDictXg){
            return records;
        }
        // 包含翻译相关注解
        //step.1 筛选出加了 Dict 注解的字段列表
        List<Field> dictFieldList = new ArrayList<>();
        List<Field> filePathList = new ArrayList<>();
        List<Field> treeDictList = new ArrayList<>();

        List<JSONObject> beanJsonList = new ArrayList<>();
        // 字典数据列表， key = 字典code，value=数据列表
        Map<String, List<String>> dataListMap = new HashMap<>(5);
        log.debug(" __ 进入字典翻译切面 DictAspect —— " );
        //update-end--Author:zyf -- Date:20220606 ----for：【VUEN-1230】 判断是否含有字典注解,没有注解返回-----
        for (Object record : records) {
            JSONObject beanJson = this.beanToJson(record);

            // 遍历所有字段，把字典Code取出来，放到 map 里
            for (Field field : oConvertUtils.getAllFields(record)) {
                String value = beanJson.getString(field.getName());
                if (oConvertUtils.isEmpty(value)) {
                    continue;
                }
                ZtDict ztDict = field.getAnnotation(ZtDict.class);
                Dict dict = field.getAnnotation(Dict.class);
                //update-end--Author:scott  -- Date:20190603 ----for：解决继承实体字段无法翻译问题------
                if (ztDict != null || dict!=null) {
                    if (!dictFieldList.contains(field)) {
                        dictFieldList.add(field);
                    }
                    String code =  ztDict != null?ztDict.dicCode():dict.dicCode();
                    String text =  ztDict != null?ztDict.dicText():dict.dicText();
                    String table = ztDict != null?ztDict.dictTable():dict.dictTable();

                    List<String> dataList;
                    String dictCode = code;
                    if (!StringUtils.isEmpty(table)) {
                        dictCode = String.format("%s,%s,%s", table, text, code);
                    }
                    dataList = dataListMap.computeIfAbsent(dictCode, k -> new ArrayList<>());
                    this.listAddAllDeduplicate(dataList, Arrays.asList(value.split(",")));
                }
                // 标识了文件全路径翻译的字段
                if ( field.getAnnotation(ZtFilePath.class) != null){
                    if (!filePathList.contains(field)) {
                        filePathList.add(field);
                    }
                }
                // 标识了 ZtTreeDict 翻译的字段
                if (field.getAnnotation(ZtTreeDict.class) != null){
                    if (!treeDictList.contains(field)) {
                        treeDictList.add(field);
                    }
                }
            }
            beanJsonList.add(beanJson);
        }

        //step.2 调用翻译方法，一次性翻译
        Map<String, List<DictModel>> translText = this.translateAllDict(dataListMap);
        //step.3 将翻译结果填充到返回结果里
        for (JSONObject record : beanJsonList) {
            //普通字典翻译
            this.dictTranslateHandel(record,dictFieldList,translText);
            // 文件翻译
            this.filePathHandel(record,filePathList);
            // 树形字典翻译
            this.treeDictTranslateHandel(record,treeDictList);
        }
        return beanJsonList;
    }



    /**
     * 实现类 转json 字符串
     * @param bean
     * @return
     */
    private JSONObject beanToJson(Object bean){
        String json="{}";
        try {
            json = objectMapper.writeValueAsString(bean);
        } catch (JsonProcessingException e) {
            log.error("json解析失败"+e.getMessage(),e);
        }
        return JSONObject.parseObject(json, Feature.OrderedField);
    }

    /**
     * 普通字典 翻译处理
     * @param record  行数据
     * @param fieldList 需要翻译的字段 信息列表
     * @param translText 已经一次性翻译好的 值
     */
    private void dictTranslateHandel(JSONObject record ,List<Field> fieldList,Map<String, List<DictModel>> translText){
        for (Field field : fieldList) {
            ZtDict ztDict = field.getAnnotation(ZtDict.class);
            Dict dict = field.getAnnotation(Dict.class);
            String code =  ztDict != null?ztDict.dicCode():dict.dicCode();
            String text =  ztDict != null?ztDict.dicText():dict.dicText();
            String table = ztDict != null?ztDict.dictTable():dict.dictTable();

            String fieldDictCode = code;
            if (!StringUtils.isEmpty(table)) {
                fieldDictCode = String.format("%s,%s,%s", table, text, code);
            }

            String value = record.getString(field.getName());
            if (oConvertUtils.isNotEmpty(value)) {
                List<DictModel> dictModels = translText.get(fieldDictCode);
                if(dictModels==null || dictModels.size()==0){
                    continue;
                }

                String textValue = this.translDictText(dictModels, value);
                log.debug(" 字典Val : " + textValue);
                log.debug(" __翻译字典字段__ " + field.getName() + CommonConstant.DICT_TEXT_SUFFIX + "： " + textValue);

                // TODO-sun 测试输出，待删
                log.debug(" ---- dictCode: " + fieldDictCode);
                log.debug(" ---- value: " + value);
                log.debug(" ----- text: " + textValue);
                log.debug(" ---- dictModels: " + JSON.toJSONString(dictModels));

                record.put(field.getName() + CommonConstant.DICT_TEXT_SUFFIX, textValue);
            }
        }
    }

    /**
     * 文件路径 翻译切割处理
     * @param record
     * @param fieldList
     */
    private void filePathHandel(JSONObject record ,List<Field> fieldList){
        for (Field field : fieldList) {
            String fileValue = record.getString(field.getName());
            String fieldName = field.getName()+CommonConstant.DICT_TEXT_SUFFIX;
            // 不为空
            List<JSONObject> pathList =new ArrayList<>();

            if (StringUtils.isNotBlank(fileValue)){
                List<String> pathTempList = Arrays.asList(fileValue.split(","));
                for (String path : pathTempList) {
                    if (StringUtils.isBlank(path) || !path.contains(".")){
                        continue;
                    }
                    JSONObject pathJson = handelFilePath(path);

                    pathList.add(pathJson);
                }

            }
            record.put(fieldName,pathList);
        }
    }

    /**
     * 树形字典 翻译
     * @param record
     * @param fieldList
     */
    private void treeDictTranslateHandel(JSONObject record ,List<Field> fieldList){
        for (Field field :  fieldList){
            ZtTreeDict ztTreeDict = field.getAnnotation(ZtTreeDict.class);
            String value = record.getString(field.getName());
            if (oConvertUtils.isNotEmpty(value)) {
                String dictValue = this.translateDictValue(ztTreeDict.dicCode(), ztTreeDict.dicText(), ztTreeDict.pCode(), ztTreeDict.dictTable(), value);
                record.put(field.getName() + CommonConstant.DICT_TEXT_SUFFIX, dictValue);
            }else {
                record.put(field.getName() + CommonConstant.DICT_TEXT_SUFFIX, null);
            }
        }
    }




    /**
     * list 去重添加
     */
    private void listAddAllDeduplicate(List<String> dataList, List<String> addList) {
        // 筛选出dataList中没有的数据
        List<String> filterList = addList.stream().filter(i -> !dataList.contains(i)).collect(Collectors.toList());
        dataList.addAll(filterList);
    }

    /**
     * 一次性把所有的字典都翻译了
     * 1.  所有的普通数据字典的所有数据只执行一次SQL
     * 2.  表字典相同的所有数据只执行一次SQL
     * @param dataListMap
     * @return
     */
    private Map<String, List<DictModel>> translateAllDict(Map<String, List<String>> dataListMap) {
        // 翻译后的字典文本，key=dictCode
        Map<String, List<DictModel>> translText = new HashMap<>(5);
        // 需要翻译的数据（有些可以从redis缓存中获取，就不走数据库查询）
        List<String> needTranslData = new ArrayList<>();
        //step.1 先通过redis中获取缓存字典数据
        for (String dictCode : dataListMap.keySet()) {
            List<String> dataList = dataListMap.get(dictCode);
            if (dataList.size() == 0) {
                continue;
            }
            // 表字典需要翻译的数据
            List<String> needTranslDataTable = new ArrayList<>();
            for (String s : dataList) {
                String data = s.trim();
                if (data.length() == 0) {
                    continue; //跳过循环
                }
                if (dictCode.contains(",")) {
                    String keyString = String.format("sys:cache:dictTable::SimpleKey [%s,%s]", dictCode, data);
                    if (redisTemplate.hasKey(keyString)) {
                        try {
                            String text = oConvertUtils.getString(redisTemplate.opsForValue().get(keyString));
                            List<DictModel> list = translText.computeIfAbsent(dictCode, k -> new ArrayList<>());
                            list.add(new DictModel(data, text));
                        } catch (Exception e) {
                            log.warn(e.getMessage());
                        }
                    } else if (!needTranslDataTable.contains(data)) {
                        // 去重添加
                        needTranslDataTable.add(data);
                    }
                } else {
                    String keyString = String.format("sys:cache:dict::%s:%s", dictCode, data);
                    if (redisTemplate.hasKey(keyString)) {
                        try {
                            String text = oConvertUtils.getString(redisTemplate.opsForValue().get(keyString));
                            List<DictModel> list = translText.computeIfAbsent(dictCode, k -> new ArrayList<>());
                            list.add(new DictModel(data, text));
                        } catch (Exception e) {
                            log.warn(e.getMessage());
                        }
                    } else if (!needTranslData.contains(data)) {
                        // 去重添加
                        needTranslData.add(data);
                    }
                }

            }
            //step.2 调用数据库翻译表字典
            if (needTranslDataTable.size() > 0) {
                String[] arr = dictCode.split(",");
                String table = arr[0], text = arr[1], code = arr[2];
                String values = String.join(",", needTranslDataTable);
                log.debug("translateDictFromTableByKeys.dictCode:" + dictCode);
                log.debug("translateDictFromTableByKeys.values:" + values);
                List<DictModel> texts = commonApi.translateDictFromTableByKeys(table, text, code, values);
                log.debug("translateDictFromTableByKeys.result:" + texts);
                List<DictModel> list = translText.computeIfAbsent(dictCode, k -> new ArrayList<>());
                list.addAll(texts);

                // 做 redis 缓存
                for (DictModel dict : texts) {
                    String redisKey = String.format("sys:cache:dictTable::SimpleKey [%s,%s]", dictCode, dict.getValue());
                    try {
                        // update-begin-author:taoyan date:20211012 for: 字典表翻译注解缓存未更新 issues/3061
                        // 保留5分钟
                        redisTemplate.opsForValue().set(redisKey, dict.getText(), 300, TimeUnit.SECONDS);
                        // update-end-author:taoyan date:20211012 for: 字典表翻译注解缓存未更新 issues/3061
                    } catch (Exception e) {
                        log.warn(e.getMessage(), e);
                    }
                }
            }
        }

        //step.3 调用数据库进行翻译普通字典
        if (needTranslData.size() > 0) {
            List<String> dictCodeList = Arrays.asList(dataListMap.keySet().toArray(new String[]{}));
            // 将不包含逗号的字典code筛选出来，因为带逗号的是表字典，而不是普通的数据字典
            List<String> filterDictCodes = dictCodeList.stream().filter(key -> !key.contains(",")).collect(Collectors.toList());
            String dictCodes = String.join(",", filterDictCodes);
            String values = String.join(",", needTranslData);
            log.debug("translateManyDict.dictCodes:" + dictCodes);
            log.debug("translateManyDict.values:" + values);
            Map<String, List<DictModel>> manyDict = commonApi.translateManyDict(dictCodes, values);
            log.debug("translateManyDict.result:" + manyDict);
            for (String dictCode : manyDict.keySet()) {
                List<DictModel> list = translText.computeIfAbsent(dictCode, k -> new ArrayList<>());
                List<DictModel> newList = manyDict.get(dictCode);
                list.addAll(newList);

                // 做 redis 缓存
                for (DictModel dict : newList) {
                    String redisKey = String.format("sys:cache:dict::%s:%s", dictCode, dict.getValue());
                    try {
                        redisTemplate.opsForValue().set(redisKey, dict.getText());
                    } catch (Exception e) {
                        log.warn(e.getMessage(), e);
                    }
                }
            }
        }
        return translText;
    }

    /**
     * 字典值替换文本
     *
     * @param dictModels
     * @param values
     * @return
     */
    private String translDictText(List<DictModel> dictModels, String values) {
        List<String> result = new ArrayList<>();

        // 允许多个逗号分隔，允许传数组对象
        String[] splitVal = values.split(",");
        for (String val : splitVal) {
            String dictText = val;
            for (DictModel dict : dictModels) {
                if (val.equals(dict.getValue())) {
                    dictText = dict.getText();
                    break;
                }
            }
            result.add(dictText);
        }
        return String.join(",", result);
    }

    /**
     *  翻译字典文本
     * @param code
     * @param text
     * @param table
     * @param key
     * @return
     */
    @Deprecated
    private String translateDictValue(String code, String text, String table, String key) {
        if(oConvertUtils.isEmpty(key)) {
            return null;
        }
        StringBuffer textValue=new StringBuffer();
        String[] keys = key.split(",");
        for (String k : keys) {
            String tmpValue = null;
            log.debug(" 字典 key : "+ k);
            if (k.trim().length() == 0) {
                continue; //跳过循环
            }
            //update-begin--Author:scott -- Date:20210531 ----for： !56 优化微服务应用下存在表字段需要字典翻译时加载缓慢问题-----
            if (!StringUtils.isEmpty(table)){
                log.debug("--DictAspect------dicTable="+ table+" ,dicText= "+text+" ,dicCode="+code);
                String keyString = String.format("sys:cache:dictTable::SimpleKey [%s,%s,%s,%s]",table,text,code,k.trim());
                if (redisTemplate.hasKey(keyString)){
                    try {
                        tmpValue = oConvertUtils.getString(redisTemplate.opsForValue().get(keyString));
                    } catch (Exception e) {
                        log.warn(e.getMessage());
                    }
                }else {
                    tmpValue= commonApi.translateDictFromTable(table,text,code,k.trim());
                }
            }else {
                String keyString = String.format("sys:cache:dict::%s:%s",code,k.trim());
                if (redisTemplate.hasKey(keyString)){
                    try {
                        tmpValue = oConvertUtils.getString(redisTemplate.opsForValue().get(keyString));
                    } catch (Exception e) {
                        log.warn(e.getMessage());
                    }
                }else {
                    tmpValue = commonApi.translateDict(code, k.trim());
                }
            }
            //update-end--Author:scott -- Date:20210531 ----for： !56 优化微服务应用下存在表字段需要字典翻译时加载缓慢问题-----

            if (tmpValue != null) {
                if (!"".equals(textValue.toString())) {
                    textValue.append(",");
                }
                textValue.append(tmpValue);
            }

        }
        return textValue.toString();
    }

    /**
     * TODO xue 翻译字典树结构文本 20240422 旧版本完成了树节点的翻译 新的也要实现这个 待实现
     * @param code
     * @param text
     * @param table
     * @param key
     * @return
     */
    private String translateDictValue(String code, String text,String pText, String table, String key) {
        if(oConvertUtils.isEmpty(key)) {
            return null;
        }
        StringBuilder textValue=new StringBuilder();
        String[] keys = key.split(",");
        for (String k : keys) {
            String tmpValue = null;
            log.debug(" 字典 key : "+ k);
            if (k.trim().length() == 0) {
                continue; //跳过循环
            }
            tmpValue= commonApi.translateDictFromTreeTable(table,text,pText,code,k.trim());
            if (tmpValue != null) {
                if (!"".equals(textValue.toString())) {
                    textValue.append(",");
                }
                textValue.append(tmpValue);
            }

        }
        return textValue.toString();
    }


    /**
     * 检查是否包含 翻译相关注解
     * @param bean
     * @return
     */
    private Boolean checkTranslateDict(Object bean){
        if (bean==null){
            return false;
        }
        for (Field field : oConvertUtils.getAllFields(bean)) {
            boolean ztDictNotEmpty = oConvertUtils.isNotEmpty(field.getAnnotation(ZtDict.class));
            boolean dictNotEmpty = oConvertUtils.isNotEmpty(field.getAnnotation(Dict.class));
            boolean filePathNotEmpty = oConvertUtils.isNotEmpty(field.getAnnotation(ZtFilePath.class));
            boolean treeDictNotEmpty = oConvertUtils.isNotEmpty(field.getAnnotation(ZtTreeDict.class));
            if (ztDictNotEmpty || dictNotEmpty || filePathNotEmpty || treeDictNotEmpty){
                return true;
            }

        }
        return false;
    }


    /**
     * 检测返回结果集中是否包含ZtDict注解
     * @param records
     * @return
     */
    private Boolean checkHasDict(List<Object> records){
        if(oConvertUtils.isNotEmpty(records) && records.size()>0){
            for (Field field : oConvertUtils.getAllFields(records.get(0))) {
                if (oConvertUtils.isNotEmpty(field.getAnnotation(ZtDict.class))) {
                    return true;
                }
                if (oConvertUtils.isNotEmpty(field.getAnnotation(Dict.class))) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 检测返回结果集中是否包含ZtFilePath注解
     * @param records
     * @return
     */
    private Boolean checkHasFilePath(List<Object> records){
        if(oConvertUtils.isNotEmpty(records) && records.size()>0){
            for (Field field : oConvertUtils.getAllFields(records.get(0))) {
                if (oConvertUtils.isNotEmpty(field.getAnnotation(ZtFilePath.class))) {
                    return true;
                }
            }
        }
        return false;
    }


    /**
     * 检测返回结果集中是否包含ZtTreeDict注解
     * @param records
     * @return
     */
    private Boolean checkHasTreeDict(List<Object> records){
        if(oConvertUtils.isNotEmpty(records) && records.size()>0){
            for (Field field : oConvertUtils.getAllFields(records.get(0))) {
                if (oConvertUtils.isNotEmpty(field.getAnnotation(ZtTreeDict.class))) {
                    return true;
                }
            }
        }
        return false;
    }


    /**
     * 处理文件路径
     * @param path
     * @return
     */
    private JSONObject handelFilePath(String path) {
        String[] imgType = {"jpg", "JPG", "png", "PNG", "bmp", "BMP"};
        List<String> imgTypeList = Arrays.asList(imgType);

        // 相对全路径
        String fullPath ="sys/common/static/"+path;
        // 文件后缀
        String fileSuffix = path.substring(path.lastIndexOf(".") + 1);
        // 分组
        String group = fileSuffix;
        if (imgTypeList.contains(fileSuffix)){
            group = "img";
        }

        // 文件名
        int lastSlashIndex = path.lastIndexOf("/");
        int lastUnderscoreIndex = path.lastIndexOf("_");
        String fileName = path.substring(lastSlashIndex + 1, lastUnderscoreIndex);
        // kkFewViewUrl
        String absolutePath = nginxPath+contextPath+"/"+fullPath;
        String kkFewViewPath = kkFewViewUrl+"?url=";
        try {
            kkFewViewPath += URLEncoder.encode(Base64.getEncoder().encodeToString(absolutePath.getBytes()), "UTF-8");
        }catch (UnsupportedEncodingException e){
            log.info(e.getMessage());
        }

        JSONObject pathJson = new JSONObject();
        pathJson.put("fileName",fileName);
        pathJson.put("fileSuffix",fileSuffix);
        pathJson.put("group",group);
        pathJson.put("path",path);
        pathJson.put("absolutePath",absolutePath);
        pathJson.put("kkFewViewPath",kkFewViewPath);

        return pathJson;
    }

}
