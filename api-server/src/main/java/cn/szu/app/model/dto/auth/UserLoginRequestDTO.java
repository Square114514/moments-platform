// 用户登录请求 DTO
// 该类用于接收用户登录请求数据
package cn.szu.app.model.dto.auth;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class UserLoginRequestDTO {

    @NotBlank(message = "账号/电话号码不能为空")
    private String loginIdentifier; // 对应接口文档中的 loginIdentifier

    @NotBlank(message = "密码不能为空")
    private String password;
}
