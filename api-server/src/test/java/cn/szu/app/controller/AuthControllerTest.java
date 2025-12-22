package cn.szu.app.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;

import cn.szu.app.common.ApiResponse;
import cn.szu.app.common.enums.ErrorCode;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.handler.GlobalExceptionHandler;
import cn.szu.app.model.dto.auth.UserLoginRequestDTO;
import cn.szu.app.model.dto.auth.UserLoginResponseDTO;
import cn.szu.app.model.dto.auth.UserRegisterRequestDTO;
import cn.szu.app.model.dto.auth.UserRegisterResponseDTO;
import cn.szu.app.service.auth.AuthService;

@ExtendWith(MockitoExtension.class)
@DisplayName("认证控制器测试（精简版）")
class AuthControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private AuthService authService;

    private UserRegisterRequestDTO registerRequest;
    private UserLoginRequestDTO loginRequest;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new AuthController(authService))
                // 假设 GlobalExceptionHandler 已经移除
                // @ResponseStatus(HttpStatus.BAD_REQUEST)，以遵循统一返回 200 的约定
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        registerRequest = new UserRegisterRequestDTO();
        registerRequest.setAccount("testuser");
        registerRequest.setPassword("password123");
        registerRequest.setNickname("测试用户");
        registerRequest.setPhoneNumber("13800138000");

        loginRequest = new UserLoginRequestDTO();
        loginRequest.setLoginIdentifier("testuser");
        loginRequest.setPassword("password123");
    }

    // ============ 注册测试 ============

    @Test
    @DisplayName("1. 注册 - 成功路径")
    void testRegisterSuccess() throws Exception {
        UserRegisterResponseDTO response = new UserRegisterResponseDTO();
        response.setUserId(1L);
        response.setAccount("testuser");

        when(authService.register(any())).thenReturn(response);

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andReturn();
        ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
        assertThat(apiResp.getCode()).isZero();
        assertThat(apiResp.getData()).isNotNull();
    }

    @Test
    @DisplayName("2. 注册 - 参数错误 (Validation)")
    void testRegisterParamInvalid() throws Exception {
        // 构造一个参数不合法的请求，例如用户名为空
        UserRegisterRequestDTO invalidRequest = new UserRegisterRequestDTO();
        invalidRequest.setPassword("password123");
        invalidRequest.setNickname("测试用户");
        invalidRequest.setPhoneNumber("13800138000");
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isOk()) // 期望 HTTP 状态码为 200
                .andReturn();

        ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
        // 预期返回参数不合法的业务错误码
        assertThat(apiResp.getCode()).isEqualTo(ErrorCode.PARAM_INVALID.getCode());
        assertThat(apiResp.getMsg()).isNotNull();
    }
    // ============ 登录测试 ============

    @Test
    @DisplayName("3. 登录 - 成功路径")
    void testLoginSuccess() throws Exception {

        UserLoginResponseDTO resp = new UserLoginResponseDTO();
        resp.setToken("abc-token");
        UserLoginResponseDTO.User obj = new UserLoginResponseDTO.User();
        obj.setUserId(1L);
        obj.setAccount("testuser");
        resp.setUser(obj);

        when(authService.login(any())).thenReturn(resp);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();
        ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
        assertThat(apiResp.getCode()).isZero();
        assertThat(apiResp.getData()).isNotNull();
    }
    // -------------------
    // 登录异常：账号不存在 (代表所有登录业务异常)
    // -------------------

    @Test
    @DisplayName("4. 登录 - 异常路径（账号不存在）")
    void testLoginAccountNotFound() throws Exception {

        when(authService.login(any()))
                .thenThrow(new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND));

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk()) // 期望 HTTP 状态码为 200
                .andReturn();
        ApiResponse<?> resp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
        // 验证业务错误码是否正确返回
        assertThat(resp.getCode()).isEqualTo(ErrorCode.ACCOUNT_NOT_FOUND.getCode());
    }

    // ============ 登出测试 ============
    @Test
    @DisplayName("5. 登出 - 成功路径")
    void testLogoutSuccess() throws Exception {
        final String validToken = "Bearer abc-token"; // 模拟客户端发送的 Header 值

        // Mock Service 调用，这里不需要返回值
        doNothing().when(authService).logout(any(String.class));

        MvcResult result = mockMvc.perform(post("/api/auth/logout")
                // 客户端应在 Header 中发送 Token
                .header("Authorization", validToken)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        ApiResponse<?> apiResp = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
        assertThat(apiResp.getCode()).isZero();
        assertThat(apiResp.getMsg()).isEqualTo("OK");

        // 验证 AuthService.logout 被调用，并且传入的参数是纯净的 Token
        verify(authService).logout("abc-token");
    }
}
