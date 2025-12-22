package cn.szu.app.model.dto.admin;

import java.util.List;

import lombok.Data;

@Data
public class AdminUserListResponseDTO {
    private List<User> userList;
    private Integer page;   // 当前页码
    private Integer size;    // 每页数量
    private Long total;     // 总数量

    @Data
    public static class User {
        private Long userId;    // 用户ID
        private String account; // 账号
        private String nickname; // 昵称
        private Boolean isDisabled; // 是否禁用
        private String registerTime; // 注册时间
    }
}
