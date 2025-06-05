package org.jeecg.common.aspect;

import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.CommonAPI;
import org.jeecg.common.aspect.annotation.ZtPermissionData;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.system.vo.SysPermissionDataRuleModel;
import org.jeecg.common.util.SpringContextUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @Description: TODO
 * @author: XJQ
 * @date: 2021年12月12日 21:01
 */
@Component
public class ZtPermissionDataArgumentResolve implements HandlerMethodArgumentResolver {
    @Autowired
    private CommonAPI commonAPI;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        // 只有在方法参数上加了 ZtPermissionData 这个注解 并且被赋值的参数必须是 String 字符串才可以生效
        if(parameter.getParameterType().isAssignableFrom(String.class)&&parameter.hasParameterAnnotation(ZtPermissionData.class)){
            return true;
        }
        return false;
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
        HttpServletRequest request = SpringContextUtils.getHttpServletRequest();
        String requestPath = request.getRequestURI().substring(request.getContextPath().length());
        String username = JwtUtil.getUserNameByToken(request);
        ZtPermissionData pd = parameter.getParameterAnnotation(ZtPermissionData.class);
        String component = pd.pageComponent();
        String id = pd.id();

        List<SysPermissionDataRuleModel> dataRules = commonAPI.queryPermissionDataRule(component, requestPath, username);
        if (dataRules==null || dataRules.size()<1){
            return "";
        }
        String ruleValue="",ruleName;
        for (int i = 0,len=dataRules.size(); i < len; i++) {
            ruleName = dataRules.get(i).getRuleName();
            if (StringUtils.isBlank(ruleName)){
                continue;
            }
            String ruleId = ruleName.split("-")[0];
            if (id.equals(ruleId)){
                ruleValue = dataRules.get(i).getRuleValue();
                break;
            }
        }
        if (StringUtils.isBlank(ruleValue)){
            return "";
        }

        String sqlRuleValue = QueryGenerator.getSqlRuleValue(ruleValue);
        return sqlRuleValue;
    }
}
