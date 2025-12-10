package cn.szu.app.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
import cn.szu.app.common.ErrorCode;
import cn.szu.app.handler.GlobalExceptionHandler;
import cn.szu.app.model.dto.UserInfoDTO;
import cn.szu.app.service.UserService;

@ExtendWith(MockitoExtension.class)
@DisplayName("用户控制器测试")
class UserControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private final String VALID_TOKEN = "valid-user-token";
    private final String VALID_AUTH_HEADER = "Bearer " + VALID_TOKEN;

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
        mockUserInfo.setUserId(1L);
        mockUserInfo.setAccount("testuser");
        mockUserInfo.setNickname("测试用户");

        when(userService.getUserInfoByToken(VALID_TOKEN)).thenReturn(mockUserInfo);

        MvcResult result = mockMvc.perform(get("/api/user/me")
                .header("Authorization", VALID_AUTH_HEADER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);

        assertThat(apiResp.getCode()).isZero();
        assertThat(apiResp.getData()).isNotNull();
        assertThat(((java.util.LinkedHashMap<?, ?>) apiResp.getData()).get("account")).isEqualTo("testuser");
    }

    @Test
    @DisplayName("2. 获取用户信息 - Token解析失败/Token格式错误")
    void testGetUserInfoTokenResolveFailure() throws Exception {
        // 传入一个无法解析为 Bearer Token 的 Header
        final String invalidAuthHeader = "InvalidTokenFormat"; 

        MvcResult result = mockMvc.perform(get("/api/user/me")
                .header("Authorization", invalidAuthHeader)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) 
                .andReturn();
        
        ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
        // 验证业务错误码为 UNAUTHORIZED (1002)
        assertThat(apiResp.getCode()).isEqualTo(ErrorCode.UNAUTHORIZED.getCode());
        assertThat(apiResp.getMsg()).isEqualTo(ErrorCode.UNAUTHORIZED.getMsg());
    }
    
    @Test
    @DisplayName("3. 获取用户信息 - Token无效/过期 (Service返回null)")
    void testGetUserInfoTokenInvalid() throws Exception {
        when(userService.getUserInfoByToken(VALID_TOKEN)).thenReturn(null);

        MvcResult result = mockMvc.perform(get("/api/user/me")
                .header("Authorization", VALID_AUTH_HEADER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);

        // 验证返回未授权错误 (1002)
        assertThat(apiResp.getCode()).isEqualTo(ErrorCode.UNAUTHORIZED.getCode());
    }

    @Test
    @DisplayName("4. 获取用户信息 - 缺少Authorization Header")
    void testGetUserInfoMissingHeader() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/user/me")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) 
                .andReturn();

        ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);

        // **已修复的断言:** // 既然 GlobalExceptionHandler 现在明确捕获 MissingRequestHeaderException 并返回 PARAM_INVALID (1001)，
        // 我们将预期值改回 1001。
        assertThat(apiResp.getCode()).isEqualTo(ErrorCode.PARAM_INVALID.getCode()); // 改回 1001
    }
}