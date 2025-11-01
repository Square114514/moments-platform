package cn.szu.app.service;

import cn.szu.app.model.dto.UserCreateDTO;
import cn.szu.app.model.dto.UserRespDTO;
import cn.szu.app.model.dto.UserUpdateDTO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

  // TODO: 注入 AppUserMapper（待建表完成后启用）
  // private final AppUserMapper appUserMapper;
  // public UserServiceImpl(AppUserMapper appUserMapper) { this.appUserMapper = appUserMapper; }

  // TODO: 如需写操作回滚，请在写方法上加 @Transactional
  // import org.springframework.transaction.annotation.Transactional;

  @Override
  public Long create(UserCreateDTO dto) {
    // TODO: 1) 参数由 Controller 校验；此处可补充业务校验（如昵称唯一）
    // TODO: 2) 使用 UserConverter.toCreateEntity(dto) -> insert -> 返回主键 ID
    // TODO: 3) 创建成功, 返回主键id
    return 0L; 
  }

  @Override
  public UserRespDTO update(UserUpdateDTO dto) {
    // TODO: 1) 根据 dto.getId() 查询实体，不存在则抛出业务异常（可结合 ErrorCode）
    // TODO: 2) 使用 UserConverter.mergeUpdate(entity, dto) 合并更新字段
    // TODO: 3) 调用 updateById(entity)；如使用乐观锁，确保有 @Version 字段
    // TODO: 4) 返回 UserConverter.toResp(entity)
    return null; 
  }

  @Override
  public UserRespDTO getById(Long id) {
    // TODO: 1) 调用 selectById(id) 获取实体，注意逻辑删除过滤
    // TODO: 2) 不存在时返回 null 或抛业务异常（看团队约定）
    // TODO: 3) 使用 UserConverter.toResp(entity) 返回
    return null; 
  }

  @Override
  public IPage<UserRespDTO> page(int pageNo, int pageSize, String keyword) {
    // TODO: 1) 使用 Page<AppUserEntity> 与 LambdaQueryWrapper<AppUserEntity>
    // TODO: 2) 根据 nickname/其他字段进行 like 条件（keyword 可为空）
    // TODO: 3) 查询后将记录列表映射为 UserRespDTO 列表
    // TODO: 4) 可自定义一个 Page<UserRespDTO> 作为返回（保持分页信息）
    return null; 
  }

  @Override
  public void deleteLogical(Long id) {
    // TODO: 若启用 @TableLogic，可直接 deleteById(id) 触发逻辑删除
    // TODO: 否则可改为更新 deleted=1；注意幂等性与不存在场景处理
  }
}
