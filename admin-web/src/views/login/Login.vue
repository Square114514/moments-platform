<template>
  <div class="login-container">
    <div class="login-left">
      <div class="logo-box">
        <div class="logo-placeholder"></div>
        <span class="system-name">后台管理系统</span>
      </div>
      <div class="welcome-section">
        <div class="main-image-placeholder">
          <img src="../../assets/images/login.png"></img>
        </div>
        <h1 class="welcome-text">欢迎进入后台管理系统</h1>
      </div>
    </div>

    <div class="login-right">
      <div class="login-form">
        <h2 class="form-title">系统登录</h2>
        
        <div class="form-item">
          <label>账号</label>
          <div class="input-wrapper" :class="{ 'account-error': accountError }">
            <el-icon
              class="icon-user">
              <component :is="User" />
            </el-icon>
            <input type="text" placeholder="admin" v-model="account"/>
          </div>
        </div>

        <div class="form-item">
          <label>密码</label>
          <div class="input-wrapper" :class="{'password-error': passwordError}">
            <el-icon
              class="icon-lock">
              <component :is="Lock" />
            </el-icon>
            <input type="password" placeholder="请输入密码" v-model="password"/>
            <i class="icon-eye"></i>
          </div>
        </div>

        <div class="form-options">
          <label class="checkbox-label">
            <input type="checkbox" /> 记住我
          </label>
        </div>
        <div class="error-hint">
          <span class="error-msg" v-show="accountError || passwordError">{{ error }}</span>
        </div>
        <button class="login-btn" @click="login">登 录</button>
      </div>
    </div>
  </div>
</template>
<script setup>
import { ref } from 'vue';
import { User, Lock } from '@element-plus/icons-vue';
import { useUserStore } from '../../store/modules/user';
import { useRouter } from 'vue-router';
import { post } from '../../utils/api-utils/request';
const router = useRouter();
const userStore = useUserStore();
const error = "账号或密码不能为空"
const accountError = ref(false);
const passwordError = ref(false);
const account = ref('');
const password = ref('');
const login = async () => {
  // 登录逻辑
  if(!account.value) {
    accountError.value = true;
    
  } else {
    accountError.value = false;
  }
  if(!password.value) {
    passwordError.value = true;  
  } else {
    passwordError.value = false;
  }
  try{
    const response = await post('/api/admin/login', {
      loginIdentifier: account.value,
      password: password.value,
    });
    console.log('返回结果', response);
    if(response.data.code === 0){
      userStore.updateUser({
        userName: response.data.adminInfo.username,
      });
      router.push('/home/analysis');
    }
  }catch (err) {
    console.error('登录失败:', err);
  }
}
</script>
<style scoped>
.login-container {
  display: flex;
  height: 100vh;
  width: 100vw;
  overflow: hidden;
}

/* --- 左侧样式 --- */
.login-left {
  flex: 1; /* 稍微占宽一点 */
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

/* --- CSS 科技感图标样式 --- */
.logo-placeholder {
  width: 32px;
  height: 32px;
  /* 移除原来的背景色 */
  /* background-color: #409eff; */
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 使用伪元素创建图标主体 */
.logo-placeholder::before,
.logo-placeholder::after {
  content: '';
  position: absolute;
  width: 20px;
  height: 20px;
  border-radius: 4px;
  transform: rotate(45deg);
}

/* 后面的图层，深一点或者半透明 */
.logo-placeholder::before {
  background-color: rgba(64, 158, 255, 0.5); /* 主题蓝色的半透明 */
  left: 2px;
  top: 6px;
}

/* 前面的图层，亮色主题蓝 */
.logo-placeholder::after {
  background-color: #409eff;
  border: 2px solid #0b1a2a; /* 用背景色描边，增加切割感 */
  left: 8px;
  top: 0px;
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
  transform: translateY(-5%);
}

.main-image-placeholder {
  width: 80%;
  height: 300px;
  border-radius: 8px;
  margin-bottom: 40px;
  /* 实际使用时添加: background-image: url(...) */
}
.main-image-placeholder img {
  width: 100%;
  height: 100%;
  object-fit: contain;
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
  margin-bottom: 15px;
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

.error-msg {
  color: #f56c6c;
  font-size: 14px;
  display: block;
  min-height: 16px;
  margin-bottom: 15px;
}

.input-wrapper.account-error {
  border-color: #f56c6c;
}

.input-wrapper.password-error {
  border-color: #f56c6c;
}
</style>