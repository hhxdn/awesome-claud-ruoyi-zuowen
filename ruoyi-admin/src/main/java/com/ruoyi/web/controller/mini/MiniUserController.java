package com.ruoyi.web.controller.mini;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 小程序用户API
 */
@RestController
@RequestMapping("/mini/api/user")
public class MiniUserController extends BaseController {

    /**
     * 微信登录
     */
    @Anonymous
    @PostMapping("/wxlogin")
    public AjaxResult wxLogin(@RequestBody Map<String, String> params) {
        String code = params.get("code");

        // TODO: 调用微信API获取openid
        // String openid = wechatService.code2Session(code);

        // TODO: 查询或创建用户
      // MiniUser user = miniUserService.getOrCreate(openid);

        // TODO: 生成token
        // String token = tokenService.createToken(user);

        Map<String, Object> result = new HashMap<>();
        result.put("token", "mock-token-" + System.currentTimeMillis());
        result.put("userInfo", Map.of(
            "userId", 1,
            "nickname", "测试用户",
          "gradeType", "小学高年级"
        ));

     return success(result);
    }

    /**
     * 获取用户信息
     */
    @Anonymous
    @GetMapping("/info/{userId}")
    public AjaxResult getUserInfo(@PathVariable Long userId) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("userId", userId);
        userInfo.put("nickname", "测试用户");
        userInfo.put("gradeType", "小学高年级");
        userInfo.put("avatar", "");

        return success(userInfo);
    }

    /**
     * 更新用户信息
     */
    @Anonymous
    @PutMapping("/update")
    public AjaxResult updateUser(@RequestBody Map<String, Object> params) {
        // TODO: 更新用户信息
        return success("更新成功");
    }
}
