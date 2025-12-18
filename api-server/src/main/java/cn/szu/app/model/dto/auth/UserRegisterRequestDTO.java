// 用户注册请求 DTO
// 该类用于接收用户注册请求数据
package cn.szu.app.model.dto.auth;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
public class UserRegisterRequestDTO {

    @NotBlank(message = "账号不能为空")
    @Size(min = 4, max = 20, message = "账号长度应在4到20之间")
    private String account; // 对应接口文档中的 account

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 15, message = "密码长度应在6到15之间")
    private String password; // 对应接口文档中的 password

    @NotBlank(message = "昵称不能为空")
    @Size(min = 2, max = 10, message = "昵称长度应在2到10之间")
    private String nickname; // 对应接口文档中的 nickname

    @NotBlank(message = "电话号码不能为空")
    private String phoneNumber;
}
