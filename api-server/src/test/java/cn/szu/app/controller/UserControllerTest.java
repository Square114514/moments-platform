package cn.szu.app.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put; // 导入 put
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import cn.szu.app.common.ApiResponse;
import cn.szu.app.handler.GlobalExceptionHandler;
import cn.szu.app.model.dto.user.UserInfoDTO;
import cn.szu.app.model.dto.user.UserUpdateRequestDTO;
import cn.szu.app.model.dto.user.UserUpdateResponseDTO;
import cn.szu.app.service.user.UserService;

@ExtendWith(MockitoExtension.class)
@DisplayName("用户控制器测试")
class UserControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private final Long VALID_USER_ID = 1L;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // ============ 获取用户信息测试 ============

    @Test
    @DisplayName("1. 获取用户信息 - 成功路径")
    void testGetUserInfoSuccess() throws Exception {
        UserInfoDTO mockUserInfo = new UserInfoDTO();
        mockUserInfo.setUserId(VALID_USER_ID);
        mockUserInfo.setAccount("testuser");
        mockUserInfo.setNickname("测试用户");

        when(userService.getUserInfoById(VALID_USER_ID)).thenReturn(mockUserInfo);

        MvcResult result = mockMvc.perform(get("/api/user/me")
                .requestAttr("currUserId", VALID_USER_ID)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);

        assertThat(apiResp.getCode()).isZero();
        assertThat(apiResp.getData()).isNotNull();
        assertThat(((java.util.LinkedHashMap<?, ?>) apiResp.getData()).get("account")).isEqualTo("testuser");
        
        // 验证 UserService 的方法被正确调用
        verify(userService).getUserInfoById(VALID_USER_ID);
    }
    
    // ============ 更新用户信息测试 ============

    @Test
    @DisplayName("2. 更新用户信息 - 成功路径")
    void testUpdateUserInfoSuccess() throws Exception {
        // 准备请求体 DTO
        UserUpdateRequestDTO updateRequestDTO = new UserUpdateRequestDTO();
        updateRequestDTO.setNickname("新测试昵称");

        // 准备 Service 层返回的 DTO
        UserUpdateResponseDTO mockResponseDTO = new UserUpdateResponseDTO();
        mockResponseDTO.setUserId(VALID_USER_ID);
        mockResponseDTO.setNickname(updateRequestDTO.getNickname());
        
        // Mock Service 方法
        when(userService.updateUserInfoById(eq(VALID_USER_ID), any(UserUpdateRequestDTO.class)))
                .thenReturn(mockResponseDTO);

        // 执行 PUT 请求
        MvcResult result = mockMvc.perform(put("/api/user/me")
                .requestAttr("currUserId", VALID_USER_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequestDTO)))
                .andExpect(status().isOk())
                .andReturn();

        ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);

        // 验证结果
        assertThat(apiResp.getCode()).isZero(); // 成功返回 0
        assertThat(apiResp.getData()).isNotNull();
        assertThat(((java.util.LinkedHashMap<?, ?>) apiResp.getData()).get("nickname"))
            .isEqualTo(updateRequestDTO.getNickname());
        
        // 验证 Service 被正确调用
        verify(userService).updateUserInfoById(eq(VALID_USER_ID), any(UserUpdateRequestDTO.class));
    }
}
