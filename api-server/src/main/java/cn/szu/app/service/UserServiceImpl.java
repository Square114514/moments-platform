package cn.szu.app.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import cn.szu.app.common.ErrorCode;
import cn.szu.app.mapper.AppUserMapper;
import cn.szu.app.model.converter.UserConverter;
import cn.szu.app.model.dto.UserCreateDTO;
import cn.szu.app.model.dto.UserRespDTO;
import cn.szu.app.model.dto.UserUpdateDTO;
import cn.szu.app.model.entity.AppUserEntity;
import io.micrometer.common.util.StringUtils;

@Service
public class UserServiceImpl implements UserService {

  // 注入 AppUserMapper（待建表完成后启用）
  private final AppUserMapper appUserMapper;
  public UserServiceImpl(AppUserMapper appUserMapper) { this.appUserMapper = appUserMapper; }

  // 如需写操作回滚，请在写方法上加 @Transactional
  // import org.springframework.transaction.annotation.Transactional;

  @Override
  public Long create(UserCreateDTO dto) {
    // 参数由 Controller 校验；此处可补充业务校验（如昵称唯一）
    LambdaQueryWrapper<AppUserEntity> query = new LambdaQueryWrapper<>();
    query.eq(AppUserEntity::getNickname, dto.getNickname());
    if (appUserMapper.selectCount(query) > 0) {
//        throw new IllegalArgumentException(ErrorCode.DUPLICATE_NICKNAME.getMsg());
    }
    // 使用 UserConverter.toCreateEntity(dto) -> insert -> 返回主键 ID
    AppUserEntity entity = UserConverter.toCreateEntity(dto);
    appUserMapper.insert(entity);
    // 创建成功, 返回主键id
    return entity.getId(); 
  }

  @Override
  @Transactional
  public UserRespDTO update(UserUpdateDTO dto) {
    // 根据 dto.getId() 查询实体，不存在则抛出业务异常（结合 ErrorCode）
    AppUserEntity entity = appUserMapper.selectById(dto.getId());
    if (entity == null) {
//        throw new IllegalArgumentException(ErrorCode.USER_NOT_FOUND.getMsg());
    }
    // 使用 UserConverter.mergeUpdate(entity, dto) 合并更新字段
    UserConverter.mergeUpdate(entity, dto);
    // 调用 updateById(entity)；如使用乐观锁，确保有 @Version 字段
    appUserMapper.updateById(entity);
    // 返回 UserConverter.toResp(entity)
    return UserConverter.toResp(entity); 
  }

  @Override
  public UserRespDTO getById(Long id) {
    // 调用 selectById(id) 获取实体，注意逻辑删除过滤
    AppUserEntity entity = appUserMapper.selectById(id);
    // 不存在时返回 null 或抛业务异常（看团队约定）
    if (entity == null) {
        return null;
    }
    // 使用 UserConverter.toResp(entity) 返回
    return UserConverter.toResp(entity); 
  }

  @Override
  public IPage<UserRespDTO> page(int pageNo, int pageSize, String keyword) {
    // 使用 Page<AppUserEntity> 与 LambdaQueryWrapper<AppUserEntity>
    Page <AppUserEntity> page = new Page<>(pageNo, pageSize);
    LambdaQueryWrapper<AppUserEntity> wrapper = new LambdaQueryWrapper<>();

    // 根据 nickname/其他字段进行 like 条件（keyword 可为空）
    if (StringUtils.isNotBlank(keyword)) {
      wrapper.like(AppUserEntity::getNickname, keyword);
    }
    IPage<AppUserEntity> entityPage = appUserMapper.selectPage(page, wrapper);
    // 查询后将记录列表映射为 UserRespDTO 列表
    List<UserRespDTO> dtoList = entityPage.getRecords().stream()
        .map(UserConverter::toResp)
        .toList();
    // 可自定义一个 Page<UserRespDTO> 作为返回（保持分页信息）
    Page<UserRespDTO> dtoPage = new Page<>(pageNo, pageSize, entityPage.getTotal());
    dtoPage.setRecords(dtoList);
    return dtoPage; 
  }

  @Override
  @Transactional
  public void deleteLogical(Long id) {
    // 若启用 @TableLogic，可直接 deleteById(id) 触发逻辑删除
    AppUserEntity entity = appUserMapper.selectById(id);
    if (entity == null) {
//        throw new IllegalArgumentException(ErrorCode.USER_NOT_FOUND.getMsg());
    }
    appUserMapper.deleteById(id);
    // 否则可改为更新 deleted=1；注意幂等性与不存在场景处理
  }
}
