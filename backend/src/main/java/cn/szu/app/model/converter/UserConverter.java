package cn.szu.app.model.converter;

import cn.szu.app.model.dto.UserCreateDTO;
import cn.szu.app.model.dto.UserRespDTO;
import cn.szu.app.model.dto.UserUpdateDTO;
import cn.szu.app.model.entity.AppUserEntity;

public final class UserConverter {
  private UserConverter() {}

  public static AppUserEntity toCreateEntity(UserCreateDTO dto) {
    AppUserEntity e = new AppUserEntity();
    e.setNickname(dto.getNickname());
    e.setAvatarUrl(dto.getAvatarUrl());
    return e;
  }

  public static void mergeUpdate(AppUserEntity e, UserUpdateDTO dto) {
    if (dto.getNickname()  != null) e.setNickname(dto.getNickname());
    if (dto.getAvatarUrl() != null) e.setAvatarUrl(dto.getAvatarUrl());
  }

  public static UserRespDTO toResp(AppUserEntity e) {
    UserRespDTO r = new UserRespDTO();
    r.setId(e.getId());
    r.setNickname(e.getNickname());
    r.setAvatarUrl(e.getAvatarUrl());
    r.setCreatedAt(e.getCreateTime());
    r.setUpdatedAt(e.getUpdateTime());
    return r;
  }
}
