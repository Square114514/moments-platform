<template>
  <div class="login-container">
    <div class="login-left">
      <div class="logo-box">
        <div class="logo-placeholder"></div>
        <span class="system-name">后台管理系统</span>
      </div>
      <div class="welcome-section">
        <div class="main-image-placeholder">
          <img></img>
        </div>
        <h1 class="welcome-text">欢迎进入后台管理系统</h1>
      </div>
    </div>

    <div class="login-right">
      <div class="login-form">
        <h2 class="form-title">系统登录</h2>
        
        <div class="form-item">
          <label>账号</label>
          <div class="input-wrapper">
            <i class="icon-user"></i>
            <input type="text" placeholder="admin" />
          </div>
        </div>

        <div class="form-item">
          <label>密码</label>
          <div class="input-wrapper">
            <i class="icon-lock"></i>
            <input type="password" placeholder="请输入密码" />
            <i class="icon-eye"></i>
          </div>
        </div>

        <div class="form-options">
          <label class="checkbox-label">
            <input type="checkbox" /> 记住我
          </label>
        </div>

        <button class="login-btn">登 录</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-container {
  display: flex;
  height: 100vh;
  width: 100vw;
  overflow: hidden;
}

/* --- 左侧样式 --- */
.login-left {
  flex: 1.2; /* 稍微占宽一点 */
  background-color: #0b1a2a; /* 深蓝色背景 */
  display: flex;
  flex-direction: column;
  padding: 40px;
  position: relative;
  color: #fff;
}

.logo-box {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-placeholder {
  width: 32px;
  height: 32px;
  background-color: #409eff; /* 占位色 */
  border-radius: 4px;
}

.system-name {
  font-size: 18px;
  font-weight: bold;
}

.welcome-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.main-image-placeholder {
  width: 80%;
  height: 300px;
  background: rgba(255, 255, 255, 0.05); /* 图片占位背景 */
  border-radius: 8px;
  margin-bottom: 40px;
  /* 实际使用时添加: background-image: url(...) */
}

.welcome-text {
  font-size: 32px;
  letter-spacing: 2px;
}

/* --- 右侧样式 --- */
.login-right {
  flex: 1;
  background-color: #fff;
  display: flex;
  justify-content: center;
  align-items: center;
}

.login-form {
  width: 400px;
  padding: 20px;
}

.form-title {
  text-align: center;
  font-size: 24px;
  margin-bottom: 40px;
  color: #333;
}

.form-item {
  margin-bottom: 25px;
}

.form-item label {
  display: block;
  margin-bottom: 8px;
  color: #666;
  font-size: 14px;
}

.input-wrapper {
  display: flex;
  align-items: center;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 8px 12px;
}

.input-wrapper input {
  border: none;
  outline: none;
  flex: 1;
  padding: 0 10px;
  height: 24px;
}

.form-options {
  margin-bottom: 30px;
  font-size: 14px;
  color: #999;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
}

.login-btn {
  width: 100%;
  padding: 12px;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
  transition: opacity 0.3s;
}

.login-btn:hover {
  opacity: 0.8;
}

/* 图标占位 (实际项目中建议使用 Element Plus 图标或 Iconfont) */
.icon-user, .icon-lock, .icon-eye {
  color: #c0c4cc;
  width: 16px;
  text-align: center;
}
</style>