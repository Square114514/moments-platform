package cn.szu.app.service.user.impl;

import cn.szu.app.common.enums.BlogStatus;
import cn.szu.app.common.enums.CommentStatus;
import cn.szu.app.common.utils.DateFormatUtils;
import cn.szu.app.mapper.FollowMapper;
import cn.szu.app.mapper.UserStatsMapper;
import cn.szu.app.model.dto.admin.AdminBlogPageResponseDTO;
import cn.szu.app.model.dto.user.*;
import cn.szu.app.model.entity.*;
import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.mapper.UserStatsMapper;
import cn.szu.app.model.dto.user.*;
import cn.szu.app.model.entity.UserStatsEntity;
import cn.szu.app.service.user.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.mapper.UserMapper;
import cn.szu.app.model.converter.user.UserConverter;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static cn.szu.app.common.enums.ErrorCode.PARAM_INVALID;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserStatsMapper userStatsMapper;
    private final FollowMapper followMapper;

    public UserServiceImpl(UserMapper userMapper, UserStatsMapper userStatsMapper, FollowMapper followMapper) {
        this.userMapper = userMapper;
      this.userStatsMapper = userStatsMapper;
        this.followMapper = followMapper;
    }

    /**
     * 获取用户信息
     * 
     * 功能：
     * 通过用户的Token获取对应的用户信息
     * 方法：
     * getUserInfoByToken(String token): 根据Token获取用户信息DTO
     */
    @Override
    public UserInfoDTO getUserInfoById(Long userId) {
        UserEntity userEntity = userMapper.selectById(userId);
        if (userEntity == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }
        return UserConverter.toInfoDto(userEntity);
    }

    /**
     * 更新用户信息
     * 
     * 功能：
     * 通过用户的Token更新对应的用户信息
     * 方法：
     * 根据Token和更新请求DTO更新用户信息并返回更新后的用户信息DTO
     */
    @Override
    public UserUpdateResponseDTO updateUserInfoById(Long userId, UserUpdateRequestDTO userUpdateRequestDTO) {
        UserEntity userEntity = userMapper.selectById(userId);
        if (userEntity == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }

        // 更新用户信息
        if (userUpdateRequestDTO.getNickname() != null) {
            userEntity.setNickname(userUpdateRequestDTO.getNickname());
        }
        if(userUpdateRequestDTO.getGender() != null) {
            userEntity.setGender(userUpdateRequestDTO.getGender());
        }
        if(userUpdateRequestDTO.getBirthday() != null) {
            userEntity.setBirthday(userUpdateRequestDTO.getBirthday());
        }
        if (userUpdateRequestDTO.getAvatar() != null) {
            userEntity.setAvatar(userUpdateRequestDTO.getAvatar());
        }
        if(userUpdateRequestDTO.getPhoneNumber() != null) {
            userEntity.setPhoneNumber(userUpdateRequestDTO.getPhoneNumber());
        }
        if(userUpdateRequestDTO.getBio() != null) {
            userEntity.setBio(userUpdateRequestDTO.getBio());
        }

        userMapper.updateById(userEntity);
        return UserConverter.toUpdateResponseDto(userEntity);
    }

    @Override
    public UserSearchResponseDTO searchUsers(UserSearchRequestDTO dto) {

      int page = dto.getPage();
      int size = dto.getSize();
      String keyword = dto.getKeyword();

      // 分页参数校验
      if (page < 1) {
        log.warn("分页参数page={}不合法，已修正为1", page);
        page = 1;
      }
      if (size < 1 || size > 100) {
        log.warn("分页参数size={}不合法（范围1-100），已修正为10", size);
        size = 10;
      }

      // 构建分页对象
      Page<UserEntity> userPage = new Page<>(page, size);
      log.info("开始查询用户主数据，当前页：{}，每页条数：{}", page, size);

      // 构建用户查询条件
      LambdaQueryWrapper<UserEntity> userWrapper = new LambdaQueryWrapper<>();
      // 关键词模糊查询昵称
      if (StringUtils.hasText(keyword)) {
        userWrapper.like(UserEntity::getNickname, keyword);
      }
      // 过滤未删除用户
      userWrapper.eq(UserEntity::getIsDeleted, DeleteFlag.NOT_DELETED.getCode());
      // 先按用户ID临时排序
      userWrapper.orderByDesc(UserEntity::getUserId);

      // 执行用户分页查询
      IPage<UserEntity> userResultPage = userMapper.selectPage(userPage, userWrapper);
      List<UserEntity> userList = userResultPage.getRecords();
      log.info("用户主数据查询完成，总条数：{}，当前页条数：{}", userResultPage.getTotal(), userList.size());

      // 如果当前页无数据，直接返回空结果
      if (CollectionUtils.isEmpty(userList)) {
        UserSearchResponseDTO emptyResponse = new UserSearchResponseDTO();
        emptyResponse.setUserList(Collections.emptyList());
        emptyResponse.setPage(page);
        emptyResponse.setSize(size);
        emptyResponse.setTotal(0L);
        return emptyResponse;
      }

      // 提取用户ID集合
      Set<Long> userIds = userList.stream().map(UserEntity::getUserId).collect(Collectors.toSet());
      log.info("开始批量查询用户统计数据，用户ID列表：{}", userIds);

      // 构建统计数据查询条件（LambdaQueryWrapper）
      LambdaQueryWrapper<UserStatsEntity> statsWrapper = new LambdaQueryWrapper<>();
      statsWrapper.in(UserStatsEntity::getUserId, userIds);

      // 批量查询统计数据
      List<UserStatsEntity> statsList = userStatsMapper.selectList(statsWrapper);
      // 转换为Map（key=用户ID，value=统计数据），方便快速匹配
      Map<Long, UserStatsEntity> statsMap = statsList.stream()
        .collect(Collectors.toMap(UserStatsEntity::getUserId, stats -> stats));
      log.info("用户统计数据查询完成，共查询到{}条统计记录", statsList.size());

      //  组装用户主数据+统计数据到DTO
      List<UserSearchResponseDTO.UserInfoDTO> dtoList = userList.stream().map(user -> {
        UserSearchResponseDTO.UserInfoDTO userInfoDTO = new UserSearchResponseDTO.UserInfoDTO();
        // 设置用户主数据
        userInfoDTO.setUserId(user.getUserId());
        userInfoDTO.setNickname(user.getNickname());
        userInfoDTO.setAvatar(user.getAvatar());

        // 设置统计数据
        UserStatsEntity stats = statsMap.get(user.getUserId());
        userInfoDTO.setFansCount(stats != null ? stats.getFansCount() : 0);
        userInfoDTO.setBlogCount(stats != null ? stats.getBlogCount() : 0);

        return userInfoDTO;
      }).collect(Collectors.toList());

      if(dto.getSort().equals("fans")){
        //按粉丝数从高到低排序
        dtoList.sort((dto1, dto2) -> {
          // 粉丝数降序，粉丝数相同则按动态数降序
          int fanCompare = Integer.compare(dto2.getFansCount(), dto1.getFansCount());
          return fanCompare != 0 ? fanCompare : Integer.compare(dto2.getBlogCount(), dto1.getBlogCount());
        });
      }

      UserSearchResponseDTO finalResponse = new UserSearchResponseDTO();
      finalResponse.setUserList(dtoList);
      finalResponse.setPage(page);
      finalResponse.setSize(size);
      finalResponse.setTotal(userResultPage.getTotal());

      log.info("用户搜索结果组装完成，最终返回：总条数={}，当前页条数={}",
        finalResponse.getTotal(), finalResponse.getUserList().size());

      return finalResponse;
    }


  @Override
    public UserStatisticsResponseDTO getUserStatistics(Long userId) {

      if(userId == null) {
        throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
      }

      UserStatsEntity userStatsEntity = userStatsMapper.selectById(userId);

      if(userStatsEntity == null) {
        throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
      }

      UserStatisticsResponseDTO dto = new UserStatisticsResponseDTO();
      dto.setBlogCount(userStatsEntity.getBlogCount());
      dto.setLikeCount(userStatsEntity.getLikeReceivedCount());
      dto.setFollowCount(userStatsEntity.getFollowingCount());
      dto.setFansCount(userStatsEntity.getFansCount());

      return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void followUser(Long userId, UserFollowRequestDTO dto) {

      Long targetUserId = dto.getTargetUserId();
      String action = dto.getAction();

      if(targetUserId == null) {
        throw new BusinessException(ErrorCode.PARAM_INVALID, "目标id不能为空");
      }

      if (action == null || (!action.equals("follow") && !action.equals("unfollow"))) {
        throw new BusinessException(ErrorCode.PARAM_INVALID, "操作类型非法");
      }

      if (userId.equals(targetUserId)) {
        throw new BusinessException(ErrorCode.PARAM_INVALID, "禁止关注/取消关注自己");
      }
      if ("follow".equals(action)) {
        // 检查是否已关注（防止重复关注）
        FollowEntity existFollow = followMapper.selectByFollowerAndFollowing(userId, targetUserId);
        if (existFollow != null) {
          throw new BusinessException(ErrorCode.PARAM_INVALID, "已关注该用户，无需重复操作");
        }

        // 插入关注关系
        FollowEntity followEntity = new FollowEntity();
        followEntity.setFollowerId(userId);
        followEntity.setFollowingId(targetUserId);
        followEntity.setCreateTime(LocalDateTime.now());
        followMapper.insert(followEntity);

        // 更新关注者的关注数
        UserStatsEntity followerStats = userStatsMapper.selectById(userId);
        if (followerStats == null) {
          followerStats = new UserStatsEntity();
          followerStats.setUserId(userId);
          followerStats.setFollowingCount(1); // 初始化关注数为1
          followerStats.setFansCount(0);
          userStatsMapper.insert(followerStats);
        } else {
          followerStats.setFollowingCount(followerStats.getFollowingCount() + 1);
          userStatsMapper.updateById(followerStats);
        }

        // 更新被关注者的粉丝数
        UserStatsEntity followingStats = userStatsMapper.selectById(targetUserId);
        if (followingStats == null) {
          followingStats = new UserStatsEntity();
          followingStats.setUserId(targetUserId);
          followingStats.setFansCount(1); // 初始化粉丝数为1
          followingStats.setFollowingCount(0);
          userStatsMapper.insert(followingStats);
        } else {
          followingStats.setFansCount(followingStats.getFansCount() + 1);
          userStatsMapper.updateById(followingStats);
        }

      } else if ("unfollow".equals(action)) {
        // 检查是否已关注
        FollowEntity existFollow = followMapper.selectByFollowerAndFollowing(userId, targetUserId);
        if (existFollow == null) {
          throw new BusinessException(ErrorCode.PARAM_INVALID, "未关注该用户，无需取消");
        }

        // 删除关注关系
        followMapper.deleteByFollowerAndFollowing(userId, targetUserId);

        // 更新关注者的关注数
        UserStatsEntity followerStats = userStatsMapper.selectById(userId);
        if (followerStats != null && followerStats.getFollowingCount() > 0) {
          followerStats.setFollowingCount(followerStats.getFollowingCount() - 1);
          userStatsMapper.updateById(followerStats);
        }

        // 更新被关注者的粉丝数
        UserStatsEntity followingStats = userStatsMapper.selectById(targetUserId);
        if (followingStats != null && followingStats.getFansCount() > 0) {
          followingStats.setFansCount(followingStats.getFansCount() - 1);
          userStatsMapper.updateById(followingStats);
        }
      }
    }

    @Override
    public UserGetFansOrFollowingResponseDTO getFans(int page, int size, Long userId) {

      // 分页参数校验
      if (page < 1) {
        log.warn("分页参数page={}不合法，已修正为1", page);
        page = 1;
      }
      if (size < 1 || size > 100) {
        log.warn("分页参数size={}不合法（范围1-100），已修正为10", size);
        size = 10;
      }

      if (userId == null) {
        throw new BusinessException(ErrorCode.PARAM_INVALID, "用户id不能为空");
      }

      // 构建分页对象
      Page<FollowEntity> mpPage = new Page<>(page, size);
      log.info("分页对象构建完成，当前页：{}，每页条数：{}", mpPage.getCurrent(), mpPage.getSize());

      // 构建查询条件
      LambdaQueryWrapper<FollowEntity> wrapper = new LambdaQueryWrapper<>();

      wrapper.eq(FollowEntity::getFollowingId, userId);

      // 执行分页查询
      Page<FollowEntity> resultPage = followMapper.selectPage(mpPage, wrapper);
      List<FollowEntity> follows = resultPage.getRecords();

      if (follows.isEmpty()) {
        log.info("当前查询条件下无数据");
        UserGetFansOrFollowingResponseDTO dto = new UserGetFansOrFollowingResponseDTO();
        dto.setUserList(List.of());
        dto.setPage(page);
        dto.setSize(size);
        dto.setTotal(0L);
        return dto;
      }

      // 获取用户信息
      Set<Long> userIds = follows.stream().map(FollowEntity::getFollowerId).collect(Collectors.toSet());
      log.info("开始查询粉丝用户信息，userId列表：{}", userIds);
      List<UserEntity> users = userMapper.selectBatchIds(userIds);
      Map<Long, UserEntity> userMap = users.stream()
        .collect(Collectors.toMap(UserEntity::getUserId, u -> u));
      log.info("粉丝信息查询完成，共查询到{}个用户", users.size());

      // 转换为响应DTO
      List<AuthorInfoDTO> authorItems = follows.stream().map(follow -> {
        AuthorInfoDTO item = new AuthorInfoDTO();
        item.setUserId(follow.getFollowerId());

        // 设置粉丝信息
        UserEntity user = userMap.get(follow.getFollowerId());
        if (user != null) {
          item.setNickname(user.getNickname());
          item.setAvatar(user.getAvatar());
        }

        return item;
      }).collect(Collectors.toList());

      // 构建并返回分页结果
      UserGetFansOrFollowingResponseDTO responseDTO = new UserGetFansOrFollowingResponseDTO();
      responseDTO.setUserList(authorItems);
      responseDTO.setPage(page);
      responseDTO.setSize(size);
      responseDTO.setTotal(resultPage.getTotal());

      log.info("分页数据查询完成，最终返回：总条数={}，当前页数据条数={}",
        responseDTO.getTotal(), responseDTO.getUserList().size());

      return responseDTO;
    }

    @Override
    public UserGetFansOrFollowingResponseDTO getFollowing(int page, int size, Long userId) {
      // 分页参数校验
      if (page < 1) {
        log.warn("分页参数page={}不合法，已修正为1", page);
        page = 1;
      }
      if (size < 1 || size > 100) {
        log.warn("分页参数size={}不合法（范围1-100），已修正为10", size);
        size = 10;
      }

      if (userId == null) {
        throw new BusinessException(ErrorCode.PARAM_INVALID, "用户id不能为空");
      }

      // 构建分页对象
      Page<FollowEntity> mpPage = new Page<>(page, size);
      log.info("分页对象构建完成，当前页：{}，每页条数：{}", mpPage.getCurrent(), mpPage.getSize());

      // 构建查询条件
      LambdaQueryWrapper<FollowEntity> wrapper = new LambdaQueryWrapper<>();

      wrapper.eq(FollowEntity::getFollowerId, userId);

      // 执行分页查询
      Page<FollowEntity> resultPage = followMapper.selectPage(mpPage, wrapper);
      List<FollowEntity> follows = resultPage.getRecords();

      if (follows.isEmpty()) {
        log.info("当前查询条件下无数据");
        UserGetFansOrFollowingResponseDTO dto = new UserGetFansOrFollowingResponseDTO();
        dto.setUserList(List.of());
        dto.setPage(page);
        dto.setSize(size);
        dto.setTotal(0L);
        return dto;
      }

      // 获取用户信息
      Set<Long> userIds = follows.stream().map(FollowEntity::getFollowingId).collect(Collectors.toSet());
      log.info("开始查询粉丝用户信息，userId列表：{}", userIds);
      List<UserEntity> users = userMapper.selectBatchIds(userIds);
      Map<Long, UserEntity> userMap = users.stream()
        .collect(Collectors.toMap(UserEntity::getUserId, u -> u));
      log.info("粉丝信息查询完成，共查询到{}个用户", users.size());

      // 转换为响应DTO
      List<AuthorInfoDTO> authorItems = follows.stream().map(follow -> {
        AuthorInfoDTO item = new AuthorInfoDTO();
        item.setUserId(follow.getFollowingId());

        // 设置被关注者信息
        UserEntity user = userMap.get(follow.getFollowingId());
        if (user != null) {
          item.setNickname(user.getNickname());
          item.setAvatar(user.getAvatar());
        }

        return item;
      }).collect(Collectors.toList());

      // 构建并返回分页结果
      UserGetFansOrFollowingResponseDTO responseDTO = new UserGetFansOrFollowingResponseDTO();
      responseDTO.setUserList(authorItems);
      responseDTO.setPage(page);
      responseDTO.setSize(size);
      responseDTO.setTotal(resultPage.getTotal());

      log.info("分页数据查询完成，最终返回：总条数={}，当前页数据条数={}",
        responseDTO.getTotal(), responseDTO.getUserList().size());

      return responseDTO;
    }

}
