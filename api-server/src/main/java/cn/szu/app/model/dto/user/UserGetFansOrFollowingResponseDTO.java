package cn.szu.app.model.dto.user;

import lombok.Data;

import java.util.List;

@Data
public class UserGetFansOrFollowingResponseDTO {
  private List<AuthorInfoDTO> userList;
  private int page;
  private int size;
  private Long total;
}
