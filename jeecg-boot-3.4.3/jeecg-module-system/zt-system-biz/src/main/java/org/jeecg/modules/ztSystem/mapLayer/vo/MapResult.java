package org.jeecg.modules.ztSystem.mapLayer.vo;

import lombok.Data;

import java.util.List;

/**
 * @author 13603
 */
@Data
public class MapResult {

    @Data
    public static class Result{
        private Integer objectId;
        private Boolean success = false;

        private Error error;
    }

    @Data
    public static class Error{
        private Integer code;
        private String message;

        private List<String> details;
    }

    /**
     * 添加 更新 删除 请求返回的格式
     */
    private List<Result> addResults;

    private List<Result> updateResults;

    private List<Result> deleteResults;


    private Error error;


    /**
     * 设置错误信息
     * @param code
     * @param msg
     */
    public void setErrorMsg(int code,String msg){
        MapResult.Error error = new MapResult.Error();
        error.setCode(code);
        error.setMessage(msg);
        this.setError(error);
    }


}
