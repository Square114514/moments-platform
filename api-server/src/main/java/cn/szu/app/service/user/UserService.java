package cn.szu.app.service.user;

import cn.szu.app.model.dto.user.*;

public interface UserService {
    /**
     * 获取用户信息
     * @param userId 用户的ID
     * @return 用户信息DTO
     */
    UserInfoDTO getUserInfoById(Long userId);

    /**
     * 更新用户信息
     * @param userId 用户的ID
     * @param userUpdateRequestDTO 包含更新信息的用户信息DTO
     * @return 更新后的用户信息DTO
     */
    UserUpdateResponseDTO updateUserInfoById(Long userId, UserUpdateRequestDTO userUpdateRequestDTO);

    /*获取用户发帖数等关键数据*/
    UserStatisticsResponseDTO getUserStatistics(Long userId);

    /*关注/取关用户*/
    void followUser(Long userId, UserFollowRequestDTO dto);

    /*模糊搜索用户*/
    UserSearchResponseDTO searchUsers(UserSearchRequestDTO dto);

    /*获取粉丝列表*/
    UserGetFansOrFollowingResponseDTO getFans(int page, int size, Long userId);

    /*获取关注列表*/
    UserGetFansOrFollowingResponseDTO getFollowing(int page, int size, Long userId);
}
