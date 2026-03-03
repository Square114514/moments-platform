package cn.szu.app.model.dto.blog;

import lombok.Data;

import java.util.List;

@Data
public class BlogLikeListResponseDTO {
  private List<UserInfoDTO> userList;
  private Long total;

  @Data
  public static class UserInfoDTO {
    private Long userId;
    private String nickname;
    private String avatar;
  }
}
