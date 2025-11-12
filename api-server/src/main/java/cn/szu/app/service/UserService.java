package cn.szu.app.service;


import cn.szu.app.model.dto.UserCreateDTO;
import cn.szu.app.model.dto.UserRespDTO;
import cn.szu.app.model.dto.UserUpdateDTO;
import com.baomidou.mybatisplus.core.metadata.IPage;

public interface UserService {
  Long create(UserCreateDTO dto);
  UserRespDTO update(UserUpdateDTO dto);
  UserRespDTO getById(Long id);
  IPage<UserRespDTO> page(int pageNo, int pageSize, String keyword);
  void deleteLogical(Long id);
}
