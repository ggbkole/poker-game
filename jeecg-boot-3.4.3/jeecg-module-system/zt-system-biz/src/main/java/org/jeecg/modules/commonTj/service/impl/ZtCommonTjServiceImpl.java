package org.jeecg.modules.commonTj.service.impl;


import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.query.ZtQueryGenerator;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.util.SqlInjectionUtil;
import org.jeecg.modules.aspect.annotation.ZtDict;
import org.jeecg.modules.commonTj.enums.FormatEnum;
import org.jeecg.modules.commonTj.enums.OperateEnum;
import org.jeecg.modules.commonTj.mapper.ZtCommonTjMapper;
import org.jeecg.modules.commonTj.service.ZtCommonTjService;
import org.jeecg.modules.commonTj.vo.TjFyVo;
import org.jeecg.modules.commonTj.vo.TjVo;
import org.jeecg.modules.commonTj.vo.ZtTjInfoVo;
import org.jeecg.modules.system.service.ISysDictService;
import org.jeecg.modules.util.PlaceHolderUtil;
import org.jeecg.modules.util.StrCommonUtil;
import org.jeecg.modules.util.TableBeanUtil;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author 13603
 */
@Service
public class ZtCommonTjServiceImpl implements ZtCommonTjService {
    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private TableBeanUtil tableBeanUtil;

    @Autowired
    private ZtCommonTjMapper commonTjMapper;

    /**
     * 忽略的表
     */
    private static final String IGNORE_TABLE="zt_cn_calendar,sys_depart_role,sys_tree_tag,sys_tag,zt_user_layer,sys_variable_record,sys_depart,zt_data_rule,sys_position,sys_tenant,sys_role_index,onl_cgform_enhance_java,sys_category,jeecg_order_main,onl_cgreport_head,sys_data_source,sys_role_tag,onl_auth_data,zt_tj_info,onl_cgreport_param,sys_gateway_route,jeecg_order_customer,sys_check_rule,sys_quartz_job,onl_cgform_index,demo,sys_depart_role_permission,sys_user_agent,sys_announcement_send,onl_cgform_enhance_js,onl_cgform_head,onl_auth_relation,sys_user_depart,sys_common_link,onl_cgform_button,sys_announcement,sys_third_account,onl_cgreport_item,sys_depart_permission,onl_cgform_field,oss_file,sys_sms_template,sys_depart_role_user,jeecg_order_ticket,sys_sms,onl_cgform_enhance_sql,sys_form_file,sys_comment,sys_fill_rule,joa_demo,onl_auth_page,sys_files,sys_role_tree";

    @Override
    public void check(List<TjVo> list) {
        for (TjVo tjVo : list) {
            this.check(tjVo);
        }
    }

    /**
     * 数据格式校验
     * @param item
     */
    @Override
    public void check(TjVo item) {
        String tableName = SqlInjectionUtil.getSqlInjectTableName(StrUtil.toUnderlineCase(item.getTable()));
        item.setTable(tableName);

        List<TjVo.Operate> operateList = item.getOperateList();
        List<TjVo.Group> groupList =  Optional.ofNullable(item.getGroupList()).orElse(new ArrayList<>());
        if (operateList==null ||operateList.size()==0){
            throw new JeecgBootException("该[key:"+item.getKey()+"对应的【operateList】操作列表这段是必填字段（"+OperateEnum.getString()+"）");
        }
        // 检查表名
        String table = item.getTable();
        Boolean aBoolean = tableBeanUtil.checkTable(table);
        if (!aBoolean){
            throw new JeecgBootException("该[key:"+item.getKey()+"对应的]【table】表名不存在");
        }
        for (TjVo.Group group : groupList) {
            // 统一转成下划线格式
            group.setGroupName(StrUtil.toUnderlineCase(group.getGroupName()));

            // 检查表名对应的字段名
            String groupName = group.getGroupName();
            FormatEnum groupFormat = group.getGroupFormat();
            groupName =StrUtil.toCamelCase(groupName);
            Boolean bool = tableBeanUtil.checkTableAndField(table, groupName);
            if (!bool){
                throw new JeecgBootException("该[key:"+item.getKey()+"对应的]【groupName】分组字段不存在");
            }
            // 如果分组字段存在 且该分组是时间类型 必须指定格式化方法
            Field tableField = tableBeanUtil.getTableField(table, groupName);
            if (groupFormat==null && tableField.getType() == Date.class){
                throw new JeecgBootException("该[key:"+item.getKey()+"对应的]分组字段如果为时间类型，必须【groupFormat】传递"+FormatEnum.getString());
            }
            if (FormatEnum.DATE_FORMAT.equals(groupFormat) && StringUtils.isBlank(group.getForMatStr())){
                throw new JeecgBootException("该[key:"+item.getKey()+"对应的]分组字段如果为时间类型，指定格式化方式为"+groupFormat.getText()+"时，需传递【forMatStr】例：【%Y-%m-%d】");
            }else {
                SqlInjectionUtil.specialFilterContentForDictSql(group.getForMatStr());
            }

        }

        for (TjVo.Operate operate : operateList) {
            operate.setOperateName(StrUtil.toUnderlineCase(operate.getOperateName()));
            // 检查操作类型
            if (operate.getOperateType()==null){
                throw new JeecgBootException("该[key:"+item.getKey()+"对应的【operateType】操作类型这段是必填字段（"+OperateEnum.getString()+"）");
            }
            //检查表名对应的字段名 是否存在 和 聚合字段是否是数字类型
            String operateName = operate.getOperateName();
            if (!OperateEnum.COUNT.equals(operate.getOperateType()) && StringUtils.isBlank(operateName)){
                throw new JeecgBootException("该[key:"+item.getKey()+"对应的【operateName】字段，在"+operate.getOperateType().getText()+"时是必填的");
            }
            if (StringUtils.isNotBlank(operateName)){
                operateName =StrUtil.toCamelCase(operateName);
                Boolean bool = tableBeanUtil.checkTableAndField(table, operateName);
                if (!bool){
                    throw new JeecgBootException("该[key:"+item.getKey()+"对应的]【operateName】字段不存在");
                }
                // 如果求和字段存在 检查求和是否是数字类型
                Field tableField = tableBeanUtil.getTableField(table, operateName);
                boolean isNum = this.isNumericType(tableField.getType());
                if (!isNum && !OperateEnum.COUNT.equals(operate.getOperateType())){
                    throw new JeecgBootException("该[key:"+item.getKey()+"对应的]【operateName】求和字段必须是数字类型");
                }
            }

        }

        try {
            this.setQueryWrapper(item);
        }catch (JeecgBootException e){
            throw new JeecgBootException("该[key:"+item.getKey()+"对应的]"+e.getMessage());
        }

    }

    /**
     * 获取统计值
     * @param tjVo
     * @return
     */
    @Override
    public Double getNum(TjVo tjVo) {
        List<TjVo.Operate> operateList = tjVo.getOperateList();
        if (operateList==null || operateList.size()!=1){
            throw new JeecgBootException("错误");
        }
        TjVo.Operate operate = operateList.get(0);
        OperateEnum operateType = operate.getOperateType();
        String jhName = operateType.getFormat(operate.getOperateName());
        Double sum = commonTjMapper.getSum(tjVo.getTable(), jhName, tjVo.getQueryWrapper());
        if (sum==null){
            sum = 0.0;
        }
        return sum;
    }

    /**
     * 多个计算类型
     * @param tjVo
     * @return
     */
    @Override
    public Map<String, Object> getNumMap(TjVo tjVo) {
        List<String> jhNameList = new ArrayList<>();
        List<TjVo.Operate> operateList = tjVo.getOperateList();
        for (TjVo.Operate operate : operateList) {
            // 计数的格式化
            OperateEnum operateType = operate.getOperateType();
            String jhName = operateType.getFormat(operate.getOperateName());
            jhNameList.add(jhName);
        }
        Map<String, Object> sumMap = commonTjMapper.getSumMap(tjVo.getTable(), jhNameList, tjVo.getQueryWrapper());
        for (String key : sumMap.keySet()) {
            sumMap.putIfAbsent(key, 0);
        }
        return sumMap;
    }

    /**
     * 获取分组统计值
     * @param tjVo
     * @return
     */
    @Override
    public List<Map<String, Object>> getGroup(TjVo tjVo) {

        List<String> jhNameList = new ArrayList<>();
        List<TjVo.Operate> operateList = tjVo.getOperateList();
        for (TjVo.Operate operate : operateList) {
            // 计数的格式化
            OperateEnum operateType = operate.getOperateType();
            String jhName = operateType.getFormat(operate.getOperateName());
            jhNameList.add(jhName);
        }

        List<TjVo.Group> groupList = tjVo.getGroupList();
        List<String> groupNameList = new ArrayList<>();
        List<String> groupByNameList = new ArrayList<>();
        for (TjVo.Group group : groupList) {
            // 分组的字段格式化
            FormatEnum groupFormat = group.getGroupFormat();
            String groupName = " COALESCE("+group.getGroupName()+", '') as "+group.getGroupName()+" " ;
            String groupByName =" COALESCE("+group.getGroupName()+", '')";
            if (groupFormat != null){
                groupByName = groupFormat.getFormatName(group.getGroupName());
                groupName = groupFormat.getFormat(group.getGroupName(),group.getForMatStr());
            }
            groupNameList.add(groupName);
            groupByNameList.add(groupByName);
        }
        return commonTjMapper.getGroup(tjVo.getTable(),groupNameList,groupByNameList,jhNameList,tjVo.getQueryWrapper());
    }

    @Override
    public Object get(TjVo tjVo) {
        this.check(tjVo);
        List<TjVo.Group> groupList = tjVo.getGroupList();
        if (groupList!=null && groupList.size()>0){
            // 字段翻译
            List<Map<String, Object>> mapList = this.getGroup(tjVo);
            TjFyVo tjFyVo = new TjFyVo();
            for (TjVo.Group group : groupList) {
                Field field = tableBeanUtil.getTableField(tjVo.getTable(),StrUtil.toCamelCase(group.getGroupName()));
                String name = field.getName();

                // 转下划线
                name =camelToSnake(name);

                Dict dict = field.getAnnotation(Dict.class);
                ZtDict ztDict = field.getAnnotation(ZtDict.class);
                String code ="";
                if (dict!=null){
                    code = dict.dicCode();
                }
                if (ztDict!=null){
                    code = ztDict.dicCode();
                }
                if (StringUtils.isNotBlank(code)){
                    tjFyVo.addDictField(name,code);
                }
            }
            if (tjFyVo.getDictFieldList().size()>0){
                List<TjVo.Operate> operateList = tjVo.getOperateList();
                for (TjVo.Operate operate : operateList) {
                    tjFyVo.addOperate(operate.getOperateName(),operate.getOperateType());
                }
                return  this.setDataList(mapList,tjFyVo);
            }
            return mapList;
        }else if (tjVo.getOperateList().size()>1){
           return this.getNumMap(tjVo);
        }
        return this.getNum(tjVo);
    }

    // t驼峰转下划线
    public static String camelToSnake(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            char ch = str.charAt(i);
            if (Character.isUpperCase(ch)) {
                result.append('_').append(Character.toLowerCase(ch));
            } else {
                result.append(ch);
            }
        }
        return result.toString();
    }

    @Override
    public Map<String,Object> get(List<TjVo> list) {
        Map<String,Object> allMap = new HashMap<>();
        for (TjVo item : list) {
            Object value = this.get(item);
            allMap.put(item.getKey(),value);
        }
        return allMap;
    }

    @Override
    public Map<String, Object> get(List<TjVo> list, List<ZtTjInfoVo.ParamOne> paramOneList) {
        for (TjVo tjVo : list) {
            if (paramOneList==null || paramOneList.size()==0){
                break;
            }
            // 替换高级查询参数
            String filterSql = tjVo.getFilterSql();
            if (StringUtils.isBlank(filterSql)){
                continue;
            }
            // 转化为
            try {
                filterSql = URLDecoder.decode(filterSql, StandardCharsets.UTF_8.toString());
            } catch (UnsupportedEncodingException e) {
                throw new RuntimeException(e);
            }
            Map<String, String> map = paramOneList.stream().collect(Collectors.toMap(ZtTjInfoVo.ParamOne::getKey, ZtTjInfoVo.ParamOne::getValue));
            // 字符串替换... ${ key } 替换字符串
            filterSql = PlaceHolderUtil.replaceWithObject(filterSql, map);
            tjVo.setFilterSql(filterSql);
        }
        return this.get(list);
    }


    /**
     * 翻译字典数据
     * @param mapList
     * @param tjFyVo
     * @return
     */
    private List<Map<String,Object>> setDataList(List<Map<String, Object>> mapList,TjFyVo tjFyVo){
        mapList = Optional.ofNullable(mapList).orElse(new ArrayList<>());
        // 获取字典
        List<TjFyVo.FyDict> dictFieldList = tjFyVo.getDictFieldList();
        List<TjFyVo.Operate> operateList = tjFyVo.getOperateList();
        for (TjFyVo.FyDict fyDict : dictFieldList) {
            List<DictModel> dictItems = Optional.ofNullable(sysDictService.getDictItems(fyDict.getDictCode())).orElse(new ArrayList<>());
            fyDict.setDictModelList(dictItems);
            Map<String, DictModel> dictMap = dictItems.stream().collect(Collectors.toMap(DictModel::getValue, item -> item));
            fyDict.setDictModelMap(dictMap);
        }
        tjFyVo.createSet();
        Set<String> addSet = delete(tjFyVo, mapList);
        // 添加缺失的字典组合
        for (String dictValue : addSet) {
            List<String> split = StrCommonUtil.split(dictValue);
            Map<String, Object> addMap = new HashMap<>();
            for (int i = 0; i < dictFieldList.size(); i++) {
                TjFyVo.FyDict fyDict = dictFieldList.get(i);
                String value = split.get(i);
                String fieldName = fyDict.getFieldName();
                addMap.put(fieldName,value);
            }
            // 追加数量
            for (TjFyVo.Operate operate : operateList) {
                String formatName = operate.getOperateEnum().getFormatName(operate.getFieldName());
                addMap.put(formatName,0);
            }
            mapList.add(addMap);
        }

        for (Map<String, Object> map : mapList) {
            for (TjFyVo.FyDict fyDict : dictFieldList) {
                String fieldName = fyDict.getFieldName();
                Map<String, DictModel> dictMap = fyDict.getDictModelMap();
                if (!map.containsKey(fieldName)){
                    break;
                }
                String value = (String)map.get(fieldName);
                DictModel dictModel = dictMap.get(value);
                if (dictModel==null){
                    continue;
                }
                String text = dictModel.getText();
                map.put(fieldName,text);
            }
        }
        return mapList;
    }

    /**
     * 删除掉已经存在的数据
     * @param tjFyVo
     * @return
     */
    private Set<String> delete(TjFyVo tjFyVo,List<Map<String, Object>> mapList){
        Set<String> set = tjFyVo.getDictSet();
        List<TjFyVo.FyDict> dictFieldList = tjFyVo.getDictFieldList();
        for (Map<String, Object> map : mapList) {
            List<String> list = new ArrayList<>();
            for (TjFyVo.FyDict fyDict : dictFieldList) {
                String value = (String)map.get(fyDict.getFieldName());
                list.add(value);
            }
            String join = StringUtils.join(list, ",");
            set.remove(join);
        }
        return set;
    }



    /**
     * 设置查询条件
     * @param item
     */
    private void setQueryWrapper(TjVo item) {
        String filterSql = removeSpaces(item.getFilterSql());
        item.setFilterSql(filterSql);
        if (StringUtils.isBlank(filterSql)){
            item.setQueryWrapper(new QueryWrapper<>());
            return;
        }
        // 如果不为空 获取
        Class<?> beadClazz = tableBeanUtil.getClassByTableName(item.getTable());
        if (beadClazz==null){
            item.setQueryWrapper(new QueryWrapper<>());
            return;
        }
        QueryWrapper<?> queryWrapper = ZtQueryGenerator.initQueryWrapper(beadClazz, filterSql);
        item.setQueryWrapper(queryWrapper);
    }


    /**
     * 替换掉字符串所有的空格字符串 除了单引号里面的
     */
    public static String removeSpaces(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        // 保留单引号内的内容，去除外部空格
        return input.replaceAll("\\s+(?=(?:[^']*'[^']*')*[^']*$)", "");
    }

    /**
     * 判断字段类型是否 是数字类型
     * @param clazz
     * @return
     */
    private boolean isNumericType(Class<?> clazz) {
        // 检查原始数据类型
        if (clazz == int.class || clazz == long.class || clazz == float.class || clazz == double.class || clazz == short.class || clazz == byte.class || clazz == char.class) {
            return true;
        }
        // 检查包装类型
        if (clazz == Integer.class || clazz == Long.class || clazz == Float.class || clazz == Double.class || clazz == Short.class || clazz == Byte.class || clazz == Character.class) {
            return true;
        }
        // 检查BigDecimal和BigInteger
        if (clazz == BigDecimal.class || clazz == BigInteger.class) {
            return true;
        }
        // 如果不是上述类型之一，则返回false
        return false;
    }


    /**
     * 获取表字段信息
     * @param tableName
     * @return
     */
    public List<Map<String,Object>> getTableInfoList(String tableName){
        if (StringUtils.isBlank(tableName)){
            return new ArrayList<>();
        }
        Field[] fieldList = tableBeanUtil.getAllFields(tableName);
        List<Map<String,Object>> supperList = new ArrayList<>();
        for (Field field : fieldList) {
            // 跳过排除的字段
            TableField tableField = field.getAnnotation(TableField.class);
            if (tableField!=null && !tableField.exist()){
                continue;
            }
            if ("serialVersionUID".equals(field.getName())){
                continue;
            }

            Map<String,Object> item = new HashMap<>();
            item.put("type",field.getType().getSimpleName());
            item.put("value",field.getName());
            boolean isNum = this.isNumericType(field.getType());
            item.put("isNum",isNum);

            Excel excel = field.getAnnotation(Excel.class);
            ApiModelProperty api = field.getAnnotation(ApiModelProperty.class);
            if (excel!=null && StringUtils.isNotBlank(excel.name())){
                item.put("text",excel.name());
            }else if (api!=null && StringUtils.isNotBlank(api.value())){
                item.put("text",api.value());
            }else {
                item.put("text",field.getName());
            }

            Dict dict = field.getAnnotation(Dict.class);
            ZtDict ztDict = field.getAnnotation(ZtDict.class);
            String code ="";
            if (dict!=null){
                code = dict.dicCode();
            }
            if (ztDict!=null){
                code = ztDict.dicCode();
            }
            if (StringUtils.isNotBlank(code)){
                item.put("dictCode",code);
            }
            supperList.add(item);
        }
        return supperList;
    }

    /**
     * 获取所有表信息
     * @return
     */
    @Override
    public List<DictModel> getAllTable() {
        Map<String, Class<?>> allTableMap = tableBeanUtil.getTableMap();
        Set<String> ignoreTableSet = new HashSet<>(StrCommonUtil.split(IGNORE_TABLE));

        List<DictModel> tableList = new ArrayList<>();
        for (String tableName : allTableMap.keySet()) {
            if (ignoreTableSet.contains(tableName)){
                continue;
            }
            Class<?> clazz = allTableMap.get(tableName);
            ApiModel annotation = clazz.getAnnotation(ApiModel.class);
            String zhName = tableName;
            if (annotation!=null && StringUtils.isNotBlank(annotation.description())){
                zhName=annotation.description();
            }
            DictModel dictModel = new DictModel(tableName,zhName);
            tableList.add(dictModel);
        }
        return tableList;
    }


}
