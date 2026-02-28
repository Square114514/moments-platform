package cn.szu.app.service.user.impl;

import cn.szu.app.common.enums.DeleteFlag;
import cn.szu.app.mapper.UserStatsMapper;
import cn.szu.app.model.dto.user.*;
import cn.szu.app.model.entity.BlogEntity;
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
import cn.szu.app.model.entity.UserEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserStatsMapper userStatsMapper;

    public UserServiceImpl(UserMapper userMapper, UserStatsMapper userStatsMapper) {
        this.userMapper = userMapper;
      this.userStatsMapper = userStatsMapper;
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


}
