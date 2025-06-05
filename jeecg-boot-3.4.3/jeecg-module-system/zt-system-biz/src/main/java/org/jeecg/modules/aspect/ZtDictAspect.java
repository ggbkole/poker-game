package org.jeecg.modules.aspect;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.Feature;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.jeecg.common.api.CommonAPI;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.aspect.annotation.ZtDict;
import org.jeecg.modules.aspect.annotation.ZtTreeDict;
import org.jeecg.modules.myValidator.ZtFilePath;
import org.jeecg.modules.util.DictTranslateUtil;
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
@Aspect
@Component
@Slf4j
public class ZtDictAspect {

    /**
     * 字典翻译工具类
     */
    @Autowired
    private DictTranslateUtil dictTranslateUtil;


    /**
     * 定义切点Pointcut
     */
    @Pointcut("execution(public * org.jeecg.modules..*.*Controller.queryPageList(..)) || @annotation(org.jeecg.modules.aspect.annotation.ZtAutoDict)")
    public void excudeService() {
    }

    @Around("excudeService()")
    public Object doAround(ProceedingJoinPoint pjp) throws Throwable {
        long time1=System.currentTimeMillis();
        Object result = pjp.proceed();
        long time2=System.currentTimeMillis();
        log.debug("获取JSON数据 耗时："+(time2-time1)+"ms");
        long start=System.currentTimeMillis();
        result=this.parseDictText(result);
        long end=System.currentTimeMillis();
        log.debug("注入字典到JSON数据  耗时"+(end-start)+"ms");
        return result;
    }

    /**
     * 本方法针对返回对象为Result 的列表数据进行动态字典注入
     * 字典注入实现 通过对实体类添加注解@dict 来标识需要的字典内容,字典分为单字典code即可 ，table字典 code table text配合使用与原来jeecg的用法相同
     * 示例为SysUser   字段为sex 添加了注解@Dict(dicCode = "sex") 会在字典服务立马查出来对应的text 然后在请求list的时候将这个字典text，已字段名称加_dictText形式返回到前端
     * 例输入当前返回值的就会多出一个sex_dictText字段
     * {
     *      sex:1,
     *      sex_dictText:"男"
     * }
     * 前端直接取值sext_dictText在table里面无需再进行前端的字典转换了
     *  customRender:function (text) {
     *               if(text==1){
     *                 return "男";
     *               }else if(text==2){
     *                 return "女";
     *               }else{
     *                 return text;
     *               }
     *             }
     *             目前vue是这么进行字典渲染到table上的多了就很麻烦了 这个直接在服务端渲染完成前端可以直接用
     * @param result
     */
    private Object parseDictText(Object result) {
        if (!(result instanceof Result)) {
            return result;
        }
        List<Object> records =null;
        String type = "list";
        if (((Result) result).getResult() instanceof List) {
            records=(List)((Result) result).getResult();
        } else if (  ((Result) result).getResult() instanceof IPage ) {
            //取出结果集
            records=((IPage) ((Result) result).getResult()).getRecords();
            type="page";
        }else {
            type="obj";
            records = new ArrayList<>();
            Object item = ((Result) result).getResult();
            if(item==null){
                return result;
            }
            records.add(item);
        }

        List<?> handelRecords = dictTranslateUtil.parseDictList(records);

        // 如果是分页的
        if ("page".equals(type)){
            ((IPage) ((Result) result).getResult()).setRecords(handelRecords);
        }else if ("list".equals(type)){
            ((Result) result).setResult(handelRecords);
        }else if ("obj".equals(type)){
            Object item = handelRecords.get(0);
            ((Result) result).setResult(item);
        }

        return result;
    }


}
