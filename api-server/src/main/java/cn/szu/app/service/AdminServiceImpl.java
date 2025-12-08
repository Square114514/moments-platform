package cn.szu.app.service;

import cn.szu.app.common.auth.SessionInfo;
import cn.szu.app.common.auth.TokenManager;
import cn.szu.app.common.exception.BusinessException;
import cn.szu.app.common.utils.TokenGenerator;
import cn.szu.app.mapper.AdminMapper;
import cn.szu.app.model.dto.AdminLoginRequestDTO;
import cn.szu.app.model.entity.AdminEntity;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import static cn.szu.app.common.ErrorCode.*;

@Service
public class AdminServiceImpl implements AdminService {

    private final AdminMapper adminMapper;
    private final TokenManager tokenManager;
    private final TokenGenerator tokenGenerator;
    private final PasswordEncoder passwordEncoder;
    public AdminServiceImpl(AdminMapper adminMapper, TokenManager tokenManager, TokenGenerator tokenGenerator, PasswordEncoder passwordEncoder) {
        this.adminMapper = adminMapper;
        this.tokenManager = tokenManager;
        this.tokenGenerator = tokenGenerator;
        this.passwordEncoder = passwordEncoder;
    }

  /**
   *管理员登录业务
   *
   * @param dto 管理员登录请求体
   * @return token 生成的管理员token
   */
  @Override
  public String login(AdminLoginRequestDTO dto) {

//    if (dto.getLoginIdentifier() == null || dto.getPassword() == null) {
//      throw new BusinessException(PARAM_INVALID);
//    }

    //验证用户名和密码是否正确
    LambdaQueryWrapper<AdminEntity> queryWrapper = new LambdaQueryWrapper<AdminEntity>()
      .eq(AdminEntity::getAccount, dto.getLoginIdentifier());
    AdminEntity admin = adminMapper.selectOne(queryWrapper);

    if (admin == null) {
        throw new BusinessException(ACCOUNT_NOT_FOUND);
    }

    if (admin.getStatus().equals(0)) {
        throw new BusinessException(ACCOUNT_DISABLED);
    }

    if (!passwordEncoder.matches(dto.getPassword(), admin.getPasswordHash())) {
        throw new BusinessException(ACCOUNT_PASSWORD_ERROR);
    }

    //生成token并拼接前缀
    String token = tokenGenerator.generateToken();
    token = "Bearer " + token;
    tokenManager.storeAdminToken(token, admin.getAdminId());

    return token;
  }

  /**
   * 获取token对应的id
   *
   * @param token 管理员token
   * @return token对应的id
   */
  @Override
  public Long getAdminIdByToken(String token){

    if(!tokenManager.checkToken(token)){
        throw new BusinessException(UNAUTHORIZED);
    }

    SessionInfo sessionInfo = tokenManager.getSession(token);
    return sessionInfo.getSubjectId();
  }

  /**
   * 获取token对应的用户名
   *
   * @param token 管理员token
   * @return token对应的用户名
   */
  @Override
  public String getAccountByToken(String token){

    if(!tokenManager.checkToken(token)){
        throw new BusinessException(UNAUTHORIZED);
    }

    SessionInfo sessionInfo = tokenManager.getSession(token);
    AdminEntity admin = adminMapper.selectById(sessionInfo.getSubjectId());

    return admin.getAccount();
  }
}
