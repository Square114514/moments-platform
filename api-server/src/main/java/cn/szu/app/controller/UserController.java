package cn.szu.app.controller;

import cn.szu.app.model.dto.user.*;
import org.springframework.web.bind.annotation.*;
import cn.szu.app.common.auth.PublicApi;
import cn.szu.app.model.dto.user.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.szu.app.common.ApiResponse;
import cn.szu.app.model.dto.user.UserInfoDTO;
import cn.szu.app.model.dto.user.UserUpdateRequestDTO;
import cn.szu.app.model.dto.user.UserUpdateResponseDTO;
import cn.szu.app.service.user.UserService;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 获取用户信息
     * 
     * @param authHeader 用户的请求头中的Authorization字段
     * @return 统一响应格式，包含用户信息
     */
    @GetMapping("me")
    public ApiResponse<UserInfoDTO> getUserInfo(@RequestAttribute("currUserId") Long currUserId) {
        UserInfoDTO userInfo = userService.getUserInfoById(currUserId);
        return ApiResponse.ok(userInfo);
    }

    @PutMapping("me")
    public ApiResponse<UserUpdateResponseDTO> updateUserInfo(
            @RequestAttribute("currUserId") Long currUserId,
            @RequestBody UserUpdateRequestDTO userUpdateRequestDTO) {
        UserUpdateResponseDTO response = userService.updateUserInfoById(currUserId, userUpdateRequestDTO);
        return ApiResponse.ok(response);
    }

    @GetMapping("statistics")
    public ApiResponse<UserStatisticsResponseDTO> getUserStatistics(@RequestParam Long userId) {

      return ApiResponse.ok(userService.getUserStatistics(userId));
    }

    @PostMapping("follow/operate")
    public ApiResponse followUser(@RequestAttribute("currUserId") Long currUserId, @RequestBody UserFollowRequestDTO dto) {

      userService.followUser(currUserId, dto);

      return ApiResponse.ok();
    }


    @PublicApi
    @GetMapping("/user-search")
    public ApiResponse<UserSearchResponseDTO> searchUsers(UserSearchRequestDTO dto) {
      return ApiResponse.ok(userService.searchUsers(dto));
    }

    /**
    * 获取粉丝列表
    */
    @GetMapping("follow/fans")
    public ApiResponse<UserGetFansOrFollowingResponseDTO> getFans(@RequestParam int page,
                                                                  @RequestParam int size,
                                                                  @RequestParam Long userId) {
      return ApiResponse.ok(userService.getFans(page, size, userId));
    }

    @GetMapping("follow/following")
    public ApiResponse<UserGetFansOrFollowingResponseDTO> getFollowing(@RequestParam int page,
                                                                       @RequestParam int size,
                                                                       @RequestParam Long userId) {
      return ApiResponse.ok(userService.getFollowing(page, size, userId));
    }

}
