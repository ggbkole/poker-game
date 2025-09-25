package org.jeecg.modules.external.controller;

import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoDict;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.ZtKhBj.entity.ZtKhBj;
import org.jeecg.modules.ZtKhBj.entity.ZtLjbj;
import org.jeecg.modules.ZtKhBj.service.IZtKhBjService;
import org.jeecg.modules.ZtKhBj.service.IZtLjbjService;
import org.jeecg.modules.ZtKhBj.util.ProcessData;
import org.jeecg.modules.ZtKhBj.util.SzhUtil;
import org.jeecg.modules.aspect.annotation.ZtAutoDict;
import org.jeecg.modules.bjConfig.ZtKhxx.entity.ZtKhxx;
import org.jeecg.modules.bjConfig.ZtKhxx.service.IZtKhxxService;
import org.jeecg.modules.bjConfig.util.OrderNumberGenerator;
import org.jeecg.modules.config.Enums.TaskEnum;
import org.jeecg.modules.config.TaskData;
import org.jeecg.modules.external.vo.AutoUploadKhBj;
import org.jeecg.modules.validation.AddAction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Api(tags="自动上传所有接口汇总")
@RestController
@RequestMapping("/autoUpload")
@Slf4j
public class AutoUploadController {

    /**
     * 客户信息相关
     */
    @Autowired
    private IZtKhxxService ztKhxxService;


    @Autowired
    private IZtKhBjService ztKhBjService;


    @Autowired
    private IZtLjbjService ztLjbjService;

    @Autowired
    private SzhUtil szhUtil;



    /**
     * 获取客户列表信息
     * @param ztKhxx
     * @param req
     * @return
     */
    //@AutoLog(value = "客户信息-分页列表查询")
    @ApiOperation(value="自动上传-获取客户名称列表信息", notes="自动上传-获取客户列表信息")
    @GetMapping(value = "/nameList")
    public Result<?> nameList(ZtKhxx ztKhxx, HttpServletRequest req) {
        QueryWrapper<ZtKhxx> queryWrapper = QueryGenerator.initQueryWrapper(ztKhxx, req.getParameterMap());
        List<ZtKhxx> list = Optional.ofNullable(ztKhxxService.list(queryWrapper)).orElse(new ArrayList<>());
        List<String> names = list.stream().map(ZtKhxx::getName).collect(Collectors.toList());
        return Result.OK(names);
    }


    /**
     *   添加
     *
     * @return
     */
    @AutoLog(value = "自动上传-获取指定的客户和强瑞编码的分组，没有就创建一条")
    @ApiOperation(value="自动上传-获取指定的客户和强瑞编码的分组，没有就创建一条", notes="客户报价主表-获取指定的客户和强瑞编码的分组，没有就创建一条")
    //@RequiresPermissions("org.jeecg.modules:zt_kh_bj:add")
    @PostMapping(value = "/queryOrAddKhBj")
    public Result<?> queryOrAddKhBj(@RequestBody @Validated({AddAction.class}) AutoUploadKhBj autoUploadKhBj) {
        QueryWrapper<ZtKhxx> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtKhxx::getName, autoUploadKhBj.getName());
        List<ZtKhxx> list = ztKhxxService.list(queryWrapper);
        if (list==null || list.isEmpty()) {
            return Result.error("错误不存在该客户");
        }
        // 获取当前的客户id
        ZtKhxx ztKhxx = list.get(0);
        String id = ztKhxx.getId();

        QueryWrapper<ZtKhBj> query = new QueryWrapper<>();
        String qrbmStr = autoUploadKhBj.getQrbm();
        String qrbm = szhUtil.getSzhByStr(qrbmStr);
        if (StringUtils.isBlank(qrbm)) {
            qrbm = "错误"+SecureUtil.md5(qrbmStr);
        }
        query.lambda().eq(ZtKhBj::getKh, id).eq(ZtKhBj::getQrbm, qrbm);
        List<ZtKhBj> khList = Optional.ofNullable(ztKhBjService.list(query)).orElse(new ArrayList<>());
        ZtKhBj ztKhBj =null;
        if (khList.isEmpty()) {
            ztKhBj = new ZtKhBj();
            ztKhBj.setKh(id);
            ztKhBj.setQrbm(qrbm);
            ztKhBjService.mySave(ztKhBj);
        }else {
            ztKhBj = khList.get(0);
        }
        return Result.OK(ztKhBj);
    }


    /**
     *
     * @return
     */
    @AutoLog(value = "自动上传-传递文件夹名称，提取试制号")
    @ApiOperation(value="自动上传-传递文件夹名称，提取试制号", notes="客户报价主表-传递文件夹名称，提取试制号")
    //@RequiresPermissions("org.jeecg.modules:zt_kh_bj:add")
    @PostMapping(value = "/matchSzh")
    public Result<?> matchSzh(@RequestParam(name="str", required = true) String str){
        String strItem = szhUtil.getSzhByStr(str);
        if (StringUtils.isBlank(strItem)) {
            strItem = "错误"+SecureUtil.md5(str);
        }
        return Result.OK(strItem);
    }



    /**
     * 获取识别的进度列表
     * @return
     */
    @AutoLog(value = "自动上传-获取识别的进度列表")
    @ApiOperation(value="自动上传-获取识别的进度列表", notes="自动上传-获取识别的进度列表")
    //@RequiresPermissions("org.jeecg.modules:zt_kh_bj:add")
    @PostMapping(value = "/getMapProgressList")
    @ZtAutoDict
    public Result<?> getMapProgressList(){
        Map<String, ProcessData<TaskData>> mapProgressList = ztLjbjService.getMapProgressList();
        Map<String,List<TaskData>> mapList = new HashMap<>();
        List<String> ids = new ArrayList<>(mapProgressList.keySet());
        if (ids.isEmpty()){
            return Result.OK(new ArrayList<>());
        }

        for (Map.Entry<String, ProcessData<TaskData>> entry : mapProgressList.entrySet()) {
            String key = entry.getKey();
            ProcessData<TaskData> processData = entry.getValue();
            List<TaskData> taskData = processData.getTaskData();
            mapList.put(key,taskData);
        }
        // 获取自动上传的
        QueryWrapper<ZtKhBj> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(ZtKhBj::getId, ids);
        List<ZtKhBj> list = Optional.ofNullable(ztKhBjService.list(queryWrapper)).orElse(new ArrayList<>());

        for (ZtKhBj ztKhBj : list) {
            List<TaskData> taskDataList = mapList.get(ztKhBj.getId());

            List<TaskData> success = taskDataList.stream()
                    // 先过滤掉null的taskData对象
                    .filter(Objects::nonNull)
                    .filter(item -> {
                        // 处理状态判断（避免getStatus()返回null）
                        Integer status = item.getStatus();
                        boolean statusMatch = TaskEnum.SBWC.getValue().equals(status);
                        // 处理stop判断（不为null且为true）
                        Boolean stop = item.getStop();
                        boolean stopMatch = stop != null && stop;
                        // 两个条件满足一个即可
                        return statusMatch || stopMatch;
                    })
                    .collect(Collectors.toList());
            double successRate = BigDecimal.valueOf((double) success.size() / taskDataList.size()).setScale(2, RoundingMode.HALF_UP).doubleValue();

            ztKhBj.setSbTaskData(taskDataList);
            ztKhBj.setSbProgress(successRate);
        }

        return Result.OK(list);
    }

    /**
     * 根据分组的订单id 查询历史的文件名进行去重
     * @return
     */
    @AutoLog(value = "自动上传-获取历史识别的文件名称")
    @ApiOperation(value="自动上传-根据分组订单id获取历史识别的文件名称", notes="自动上传-根据分组订单id获取历史识别的文件名称")
    //@RequiresPermissions("org.jeecg.modules:zt_kh_bj:add")
    @PostMapping(value = "/getHistoryFileNames")
    public Result<?> getHistoryFileNames(@RequestParam(name="orderId", required = true) String orderId){
        List<String> fileNames = ztLjbjService.getHistoryFileNames(orderId);
        return Result.OK(fileNames);
    }




}
