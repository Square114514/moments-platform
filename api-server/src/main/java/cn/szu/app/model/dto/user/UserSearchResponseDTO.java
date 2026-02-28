package cn.szu.app.model.dto.user;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
public class UserSearchResponseDTO {
  private List<UserInfoDTO> userList;
  private int page;
  private int size;
  private Long total;

  @Getter
  @Setter
  public static class UserInfoDTO {
    private Long userId;
    private String nickname;
    private String avatar;
    private int blogCount;
    private int fansCount;
  }

}
