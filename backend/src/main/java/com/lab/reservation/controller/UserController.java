package com.lab.reservation.controller;

import com.lab.reservation.common.PageResult;
import com.lab.reservation.common.Result;
import com.lab.reservation.security.SecurityUtil;
import com.lab.reservation.service.CreditService;
import com.lab.reservation.service.UserService;
import com.lab.reservation.vo.CreditRecordVO;
import com.lab.reservation.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "用户管理", description = "用户列表查询、信息修改、密码修改、信用积分管理等接口")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final CreditService creditService;

    @Operation(summary = "获取用户列表", description = "分页查询用户列表，支持关键字搜索和角色筛选")
    @GetMapping
    public Result<PageResult<UserVO>> getUserList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "搜索关键字(用户名/真实姓名)") @RequestParam(required = false) String keyword,
            @Parameter(description = "角色筛选") @RequestParam(required = false) String role) {
        return Result.success(userService.getUserList(page, size, keyword, role));
    }

    @Operation(summary = "获取用户详情", description = "根据用户ID获取用户详细信息")
    @GetMapping("/{id}")
    public Result<UserVO> getUser(@Parameter(description = "用户ID") @PathVariable Long id) {
        return Result.success(userService.getUser(id));
    }

    @Operation(summary = "更新用户信息(管理员)", description = "管理员更新指定用户的信息，需要 ADMIN 角色")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<UserVO> updateUser(@Parameter(description = "用户ID") @PathVariable Long id,
                                     @RequestBody UserVO params) {
        return Result.success(userService.updateUser(id, params));
    }

    @Operation(summary = "更新个人资料", description = "当前登录用户更新自己的个人资料(真实姓名、邮箱、手机号)")
    @PutMapping("/profile")
    public Result<UserVO> updateProfile(@RequestBody Map<String, String> body) {
        Long userId = SecurityUtil.getCurrentUserId();
        return Result.success(userService.updateProfile(userId,
                body.get("realName"), body.get("email"), body.get("phone")));
    }

    @Operation(summary = "修改密码", description = "当前登录用户修改密码，需提供旧密码和新密码")
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody Map<String, String> body) {
        Long userId = SecurityUtil.getCurrentUserId();
        userService.changePassword(userId, body.get("oldPassword"), body.get("newPassword"));
        return Result.success();
    }

    @Operation(summary = "获取信用记录", description = "分页查询指定用户的信用积分变动记录")
    @GetMapping("/{userId}/credits")
    public Result<PageResult<CreditRecordVO>> getCreditRecords(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int size) {
        return Result.success(creditService.getCreditRecords(userId, page, size));
    }

    @Operation(summary = "调整信用积分(管理员)", description = "管理员调整指定用户的信用积分，需要 ADMIN 角色")
    @PostMapping("/{userId}/credits")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> adjustCredit(@Parameter(description = "用户ID") @PathVariable Long userId,
                                     @RequestBody Map<String, Object> body) {
        int change = ((Number) body.get("change")).intValue();
        String reason = (String) body.get("reason");
        creditService.adjustCredit(userId, change, reason);
        return Result.success();
    }
}
