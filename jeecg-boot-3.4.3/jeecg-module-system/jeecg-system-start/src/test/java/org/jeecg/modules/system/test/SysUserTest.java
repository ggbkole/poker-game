package org.jeecg.modules.system.test;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.JeecgSystemApplication;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.common.util.RestUtil;
import org.jeecg.modules.layerManage.entity.ZtLayer;
import org.jeecg.modules.layerManage.mapper.ZtLayerMapper;
import org.jeecg.modules.layerManage.service.IZtLayerService;
import org.jeecg.modules.system.entity.SysRole;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.ztSystem.entity.SysTag;
import org.jeecg.modules.ztSystem.mapper.CommonBaseMapper;
import org.jeecg.modules.ztSystem.mapper.SysTagMapper;
import org.jeecg.modules.ztSystem.service.ICommonLinkHandelService;
import org.jeecg.modules.ztSystem.service.ISysCommonLinkService;
import org.jeecg.modules.ztSystem.service.impl.CommonLinkHandel;
import org.jeecg.modules.config.LayerRoleVo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 系统用户单元测试
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,classes = JeecgSystemApplication.class)
@SuppressWarnings({"FieldCanBeLocal", "SpringJavaAutowiredMembersInspection"})
public class SysUserTest {
    /**
     * 测试地址：实际使用时替换成你自己的地址
     */
    private final String BASE_URL = "http://localhost:8080/jeecg-boot/sys/user/";
    //测试：用户名和密码
    private final String USERNAME = "admin";
    private final String PASSWORD = "123456";
    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private ICommonLinkHandelService<LayerRoleVo,ZtLayer,SysRole> roleLayerLinkHandel;

    @Autowired
    private ISysCommonLinkService sysCommonLinkService;

    @Autowired
    private IZtLayerService ztLayerService;

    @Autowired
    private ZtLayerMapper ztLayerMapper;

    @Autowired
    private SysTagMapper sysTagMapper;

    /**
     * 测试用例：查询记录
     */
    @Test
    public void testQuery() {
        // 请求地址
        String url = BASE_URL + "list";
        // 请求 Header （用于传递Token）
        HttpHeaders headers = this.getHeaders();
        // 请求方式是 GET 代表获取数据
        HttpMethod method = HttpMethod.GET;

        System.out.println("请求地址：" + url);
        System.out.println("请求方式：" + method);

        // 利用 RestUtil 请求该url
        ResponseEntity<JSONObject> result = RestUtil.request(url, method, headers, null, null, JSONObject.class);
        if (result != null && result.getBody() != null) {
            System.out.println("返回结果：" + result.getBody().toJSONString());
        } else {
            System.out.println("查询失败");
        }
    }

    /**
     * 测试用例：新增
     */
    @Test
    public void testAdd() {
        // 请求地址
        String url = BASE_URL + "add" ;
        // 请求 Header （用于传递Token）
        HttpHeaders headers = this.getHeaders();
        // 请求方式是 POST 代表提交新增数据
        HttpMethod method = HttpMethod.POST;

        System.out.println("请求地址：" + url);
        System.out.println("请求方式：" + method);

        JSONObject params = new JSONObject();
        params.put("username", "wangwuTest");
        params.put("password", "123456");
        params.put("confirmpassword","123456");
        params.put("realname", "单元测试");
        params.put("activitiSync", "1");
        params.put("userIdentity","1");
        params.put("workNo","0025");

        System.out.println("请求参数：" + params.toJSONString());

        // 利用 RestUtil 请求该url
        ResponseEntity<JSONObject> result = RestUtil.request(url, method, headers, null, params, JSONObject.class);
        if (result != null && result.getBody() != null) {
            System.out.println("返回结果：" + result.getBody().toJSONString());
        } else {
            System.out.println("查询失败");
        }
    }


    /**
     * 测试用例：修改
     */
    @Test
    public void testEdit() {
        // 数据Id
        String dataId = "1331795062924374018";
        // 请求地址
        String url = BASE_URL + "edit";
        // 请求 Header （用于传递Token）
        HttpHeaders headers = this.getHeaders();
        // 请求方式是 PUT 代表提交修改数据
        HttpMethod method = HttpMethod.PUT;

        System.out.println("请求地址：" + url);
        System.out.println("请求方式：" + method);

        JSONObject params = new JSONObject();
        params.put("username", "wangwuTest");
        params.put("realname", "单元测试1111");
        params.put("activitiSync", "1");
        params.put("userIdentity","1");
        params.put("workNo","0025");
        params.put("id",dataId);

        System.out.println("请求参数：" + params.toJSONString());

        // 利用 RestUtil 请求该url
        ResponseEntity<JSONObject> result = RestUtil.request(url, method, headers, null, params, JSONObject.class);
        if (result != null && result.getBody() != null) {
            System.out.println("返回结果：" + result.getBody().toJSONString());
        } else {
            System.out.println("查询失败");
        }
    }


    /**
     * 测试用例：删除
     */
    @Test
    public void testDelete() {
        // 数据Id
        String dataId = "1331795062924374018";
        // 请求地址
        String url = BASE_URL + "delete" + "?id=" + dataId;
        // 请求 Header （用于传递Token）
        HttpHeaders headers = this.getHeaders();
        // 请求方式是 DELETE 代表删除数据
        HttpMethod method = HttpMethod.DELETE;

        System.out.println("请求地址：" + url);
        System.out.println("请求方式：" + method);

        // 利用 RestUtil 请求该url
        ResponseEntity<JSONObject> result = RestUtil.request(url, method, headers, null, null, JSONObject.class);
        if (result != null && result.getBody() != null) {
            System.out.println("返回结果：" + result.getBody().toJSONString());
        } else {
            System.out.println("查询失败");
        }
    }


    private String getToken() {
        String token = JwtUtil.sign(USERNAME, PASSWORD);
        redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, token);
        redisUtil.expire(CommonConstant.PREFIX_USER_TOKEN + token, 60);
        return token;
    }

    private HttpHeaders getHeaders() {
        String token = this.getToken();
        System.out.println("请求Token：" + token);

        HttpHeaders headers = new HttpHeaders();
        String mediaType = MediaType.APPLICATION_JSON_VALUE;
        headers.setContentType(MediaType.parseMediaType(mediaType));
        headers.set("Accept", mediaType);
        headers.set("X-Access-Token", token);
        return headers;
    }


    @Test
    public void demoSave() {
        List<LayerRoleVo> list = new ArrayList<>();
        LayerRoleVo vo = new LayerRoleVo();
        vo.setLayerId("1684730177880641537");
        vo.setRoleId("1684104859074039809");
        vo.setIsOpen("图层给另一个角色1-角色1又加一个图层");
        list.add(vo);

        LayerRoleVo vo2 = new LayerRoleVo();
        vo2.setLayerId("1684730177880641537-2");
        vo2.setRoleId("1684104859074039809");
        vo2.setIsOpen("图层给另一个角色1-角色1又加一个图层");
        list.add(vo2);


        roleLayerLinkHandel.batchSaveObj(list);
    }

    @Test
    public void demoDelete() {
//        Boolean delete = userLayerLinkHandel.delete(item -> item.setLayerId("1684730177880641537"));
//        roleLayerLinkHandel.delete(item->item.setRoleId("1169504891467464705"));

//        sysCommonLinkService.removeAllByTableName("zt_layer","1684730177880641537");
//        ztLayerMapper.removeById("1716700769276231682");

        QueryWrapper<ZtLayer> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ZtLayer::getName,"测试租户2");
        ztLayerService.remove(queryWrapper);

    }

    @Test
    public void demoQuery(){
//        QueryWrapper<ZtLayer> queryWrapper = new QueryWrapper<>();
//        queryWrapper.lambda().eq(ZtLayer::getCreateBy,"1");
//        List<ZtLayer> ztLayers = roleLayerLinkHandel.queryListById(ZtLayer.class,item -> item.setRoleId("1169504891467464705"),null,queryWrapper);
//
//
//        List<SysRole> SysRoles = roleLayerLinkHandel.queryListById(SysRole.class,item -> item.setLayerId("1684730177880641537"));
//        System.out.println("ztLayers: "+ztLayers.toString());
//        System.out.println("SysRoles: "+SysRoles.toString());
//
//        ZtLayer ztLayer = roleLayerLinkHandel.queryOne(ZtLayer.class,item -> item.setRoleId("1169504891467464705"));
//        System.out.println("ztLayer: "+ztLayer);

        IPage<ZtLayer> page = new Page<ZtLayer>(1, 10);
        QueryWrapper<SysRole> roleWrapper = new QueryWrapper<>();
        roleWrapper.lambda().eq(SysRole::getRoleName,"第三方登录角色").select(SysRole::getRoleName);
        QueryWrapper<ZtLayer> layerWrapper = new QueryWrapper<>();
        layerWrapper.lambda().select(ZtLayer::getName);


        IPage<ZtLayer> sysRoleIPage = roleLayerLinkHandel.queryAllFieldPageListById(page, ZtLayer.class, item -> item.setRoleId("1169504891467464705"), roleWrapper, layerWrapper);
        System.out.println("sysRoleIPage: "+sysRoleIPage.getRecords());

        List<ZtLayer> ztLayers = roleLayerLinkHandel.queryVTargetListById(ZtLayer.class, item -> item.setRoleId("1169504891467464705"), null);
        List<SysRole> sysRoles = roleLayerLinkHandel.queryKTargetListById(SysRole.class, item -> item.setLayerId("1684730177880641537"), roleWrapper);
        System.out.println("sysRoles: "+sysRoles);


//        List<ZtLayer> userztLayers1 = userLayerLinkHandel.queryListById(item -> item.setUserId("1680764865509113858"), ZtLayer.class);
//        System.out.println("User: "+userztLayers1.toString());
    }
}
