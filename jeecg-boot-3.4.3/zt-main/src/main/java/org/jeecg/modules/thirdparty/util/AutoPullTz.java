package org.jeecg.modules.thirdparty.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.lang.StringUtils;
import org.jeecg.modules.GisSystem.util.ShpFileUtil;
import org.jeecg.modules.ZtKhBj.entity.ZtKhBj;
import org.jeecg.modules.ZtKhBj.service.IZtFileUploadService;
import org.jeecg.modules.ZtKhBj.service.IZtKhBjService;
import org.jeecg.modules.ZtKhBj.service.IZtLjbjService;
import org.jeecg.modules.config.Enums.TaskEnum;
import org.jeecg.modules.config.TaskData;
import org.jeecg.modules.thirdparty.entity.ErpTzInfo;
import org.jeecg.modules.thirdparty.mapper.ErpTzInfoMapper;
import org.jeecg.modules.thirdparty.vo.QrResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 自动拉取图纸
 */
@Component
public class AutoPullTz {

    /**
     * 上传的文件路径
     */
    @Value("${jeecg.path.upload}")
    private String upLoadPath;

    @Autowired
    private ErpTzInfoMapper erpTzInfoMapper;

    @Autowired
    private IZtKhBjService ztKhBjService;

    @Autowired
    private IZtLjbjService ztLjbjService;
    @Autowired
    private IZtFileUploadService ztFileUploadService;




    /**
     * 拉取图纸
     */
    public void pullTz(){
        // 获取当前日期的 Calendar 实例
        Calendar calendar = Calendar.getInstance();
        // 设置 startTime 为当天 00:00:00
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startTime = calendar.getTime();
        // 设置 endTime 为明天 00:00:00（当前日期 + 1 天）
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        Date endTime = calendar.getTime();

        this.pullTz(startTime,endTime);
    }

    /**
     *
     * @param startTime
     * @param endTime
     */
    public void pullTz(Date startTime, Date endTime){
        QueryWrapper<ErpTzInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().between(ErpTzInfo::getCreateTime, startTime, endTime).orderByAsc(ErpTzInfo::getFh);
        List<ErpTzInfo> erpTzInfoList = Optional.ofNullable(erpTzInfoMapper.selectList(queryWrapper)).orElse(new ArrayList<>());
         erpTzInfoList = erpTzInfoList.stream().limit(10).collect(Collectors.toList());
        // 根据番号进行分组
        Map<String, List<ErpTzInfo>> fhTzMap = erpTzInfoList.stream().collect(Collectors.groupingBy(ErpTzInfo::getFh));
        for (String fhKey : fhTzMap.keySet()) {
            List<ErpTzInfo> erpTzInfos = fhTzMap.get(fhKey);
            if (erpTzInfos == null || erpTzInfos.isEmpty()) {
                continue;
            }
            erpTzInfos = erpTzInfos.stream().filter(item-> {

                // 如果是无法报价的类型的材料 直接过滤 包含【绒布，标签，泡棉，硅胶皮】或者组合材料，以及，包胶后的等标识
                Boolean flag = this.ignoreCl(item.getCl());
                if (flag){
                    return false;
                }

                String pdfId = item.getPdfStorageId();
                String stpId = item.getDocStorageId();
                if (StringUtils.isNotBlank(pdfId) && StringUtils.isNotBlank(stpId)) {
                    return true;
                }

                return false;
            }).collect(Collectors.toList());
            erpTzInfos = new ArrayList<>(erpTzInfos.stream().collect(Collectors.toMap(ErpTzInfo::getYmt, item -> item, (existing, replacement) -> replacement)).values());
            if (erpTzInfos.isEmpty()){
                continue;
            }
            // 上面排除掉数据
            ErpTzInfo tempItem = erpTzInfos.get(0);
            String kh = tempItem.getKh();
            ZtKhBj ztKhBj = ztKhBjService.queryOrSave(fhKey,kh);
            if (ztKhBj == null) {
                continue;
            }
            String pid = ztKhBj.getId();

            // 获取当前分析中的数据 并且排除掉重复上传的
            List<TaskData> aiZipUploadList = Optional.ofNullable(ztLjbjService.getAiZipUploadList(pid)).orElse(new ArrayList<>()) ;
            Set<String> ymtSet = aiZipUploadList.stream().map(TaskData::getYmt).collect(Collectors.toSet());
            // 开始下载 erpTzInfos 中的文件并解析
            for (ErpTzInfo erpTzInfo : erpTzInfos) {
                // 查询一码通是否 存在如果存在就无需上传
                boolean bool = ymtSet.contains(erpTzInfo.getYmt());
                if (bool){
                    continue;
                }
                this.add(erpTzInfo,pid);
            }
        }

    }

    /**
     * 查找是否是忽略的材料
     * @param cl
     * @return
     */
    private Boolean ignoreCl(String cl) {
        // 如果材料是空 就直接忽略
        if (StringUtils.isBlank(cl)){
            return true;
        }
        // 如果包含 + 就认为是组合材料
        if (cl.contains("+")){
            return true;
        }

        String[] hsClList = StringUtils.split("虚拟原材料,绒布，标签，泡棉，硅胶皮,棒",",");
        if (StringUtils.isNotBlank(cl)){
            for (String hsCl : hsClList) {
                if (cl.contains(hsCl)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 填加一个
     * @param erpTzInfo
     * @param pid
     */
    private void add(ErpTzInfo erpTzInfo,String pid){
        String pdfId = erpTzInfo.getPdfStorageId();
        String stpId = erpTzInfo.getDocStorageId();
        if (StringUtils.isBlank(pdfId) || StringUtils.isBlank(stpId)) {
            return;
        }
        Boolean bool = ztLjbjService.checkCzByYmt(erpTzInfo.getYmt());
        if (bool){
            return;
        }
        File zipfile = getZip(pdfId, stpId, pid);
        // 文件绝对路径
        String absolutePath = zipfile.getAbsolutePath();
        TaskData taskData =new TaskData();
        // 等待识别
        taskData.setStatus(TaskEnum.DDSB.getValue());
        taskData.setAbsolutePath(absolutePath);
        taskData.setId(pid);
        // 将一码通 作为消息id
        taskData.setMsgId(erpTzInfo.getYmt());
        taskData.setYmt(erpTzInfo.getYmt());
        taskData.setName(zipfile.getName());
        ztLjbjService.addSbZipData(taskData);
        // 增加拉取记录
        ztFileUploadService.add(taskData);
    }



    /**
     * 通pdfId 和stpId 文件的id获取文件并且打成一个压缩包
     * @param pdfId
     * @param stpId
     * @param directoryPath
     * @return
     */
    private File getZip(String pdfId,String stpId,String directoryPath){
        String path = upLoadPath+File.separator+directoryPath+File.separator+"temp";
        QrResult<String> pdfResult = QrXtHttp.downloadFile(pdfId, path+File.separator);
        QrResult<String> stpResult = QrXtHttp.downloadFile(stpId, path+File.separator);
        File pdfFile = new File(pdfResult.getData());
        File stpFile = new File(stpResult.getData());
        List<File> fileList = new ArrayList<>();
        fileList.add(pdfFile);
        fileList.add(stpFile);
        String name = pdfFile.getName();
        // 找到最后一个点的位置（区分扩展名）
        int lastDotIndex = name.lastIndexOf(".");
        // 截取从开头到最后一个点之前的部分（无扩展名）
        name = lastDotIndex > 0 ? name.substring(0, lastDotIndex) : name;

        try {
            return  ShpFileUtil.zipFiles(fileList, name, directoryPath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }finally {
            // 删除path目录下的所有文件及目录本身
            deleteDir(new File(path));
        }
    }
    /**
     * 递归删除目录及目录下的所有文件
     * @param dir 要删除的目录
     * @return 删除成功返回true，否则返回false
     */
    private boolean deleteDir(File dir) {
        if (dir == null || !dir.exists()) {
            return true; // 目录不存在视为删除成功
        }
        // 如果是文件直接删除
        if (dir.isFile()) {
            return dir.delete();
        }
        // 递归删除子目录和文件
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                deleteDir(file);
            }
        }
        // 最后删除空目录
        return dir.delete();
    }

}
