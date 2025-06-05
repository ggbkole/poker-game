package org.jeecg.modules.system.constant;
import org.jeecg.common.constant.CacheConstant;

/**
 * @author 13603
 */
public interface ZtCacheConstant extends CacheConstant{
    /**
     * 系统变量记录表缓存
     */
    public static final String SYS_VARIABLE_CACHE = "sys:cache:variable";

    /**
     * 用户图层表缓存
     */
    public static final String USER_LAYER_ALL_CACHE = "all:user:layer:cache";
    public static final String USER_LAYER_CACHE = "user:layer:cache";

    /**
     * 数据规则的 缓存
     */
    public static final String DATA_RULE_CACHE = "data:rule:cache";

    public static final String WEB_SOCKET_CACHE = "webSocket:cache";
}
