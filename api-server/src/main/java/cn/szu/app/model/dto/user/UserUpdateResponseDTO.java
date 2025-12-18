package cn.szu.app.model.dto.user;

import lombok.Data;

@Data
public class UserUpdateResponseDTO {
    private Long userId;
    private String nickname;
    private String avatar;
    private String phoneNumber;
    private String registrationDate;
    private String updateTime;
}
