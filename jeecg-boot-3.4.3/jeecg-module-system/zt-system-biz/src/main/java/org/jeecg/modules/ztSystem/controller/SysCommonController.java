package org.jeecg.modules.ztSystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.service.ISysUserService;
import org.jeecg.modules.ztSystem.configvo.CheckGetTokenVo;
import org.jeecg.modules.ztSystem.util.VariableRecordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author 13603
 */
@Api(tags="角色分类菜单关联表")
@RestController
@RequestMapping("/ztApi")
@Slf4j
public class SysCommonController {
    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    VariableRecordUtil variableRecordUtil;


    /**
     * 别的平台获取用户token
     * @param userName
     * @param linkPassword
     * @param ptCode
     * @return
     */
    @ApiOperation(value = "获取对应用户的token", notes = "")
    @PostMapping(value = "/login/getTokenByName")
    public Result<?> getTokenByName(@RequestParam(name="userName",required=true) String userName,
                                    @RequestParam(name="linkPassword",required=true) String linkPassword,
                                    @RequestParam(name="ptCode",required=true) String ptCode) {
        SysUser user = this.getPtUserByUserNameAndLinkPassword(userName, linkPassword, ptCode);
        if (user==null){
            return Result.error("不存在该用户 或者连接密码错误");
        }
        String tokenByUser = this.createTokenByUser(user);
        return Result.ok(tokenByUser);
    }


    /**
     * 根据一个用户生成一个token
     * @return
     */
    private String createTokenByUser(SysUser sysUser){
        // 生成token
        String token = JwtUtil.sign(sysUser.getUsername(), sysUser.getPassword());
        // 设置token缓存有效时间
        redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, token);
        redisUtil.expire(CommonConstant.PREFIX_USER_TOKEN + token, JwtUtil.EXPIRE_TIME * 2 / 1000);
        return token;
    }

    /**
     * 检查连接的密码
     * @param linkPassword
     * @return
     */
    private SysUser getPtUserByUserNameAndLinkPassword(String userName,String linkPassword,String ptCode){
        String password = "Gd@zt222803";
        if (!password.equals(linkPassword)){
            return null;
        }
        CheckGetTokenVo config = variableRecordUtil.getVariableByCode(ptCode, CheckGetTokenVo.class);
        if (config==null || !config.getOpen() || StringUtils.isBlank(config.getMenuId())){
            return null;
        }
        SysUser user =sysUserService.getUserByName(userName);
        // 如果都找不到 就直接是平台权限
        if (user==null || !config.getMenuId().equals(user.getMenuId())){
            user= sysUserService.getUserByName(ptCode);
        }
        return user;
    }
}
