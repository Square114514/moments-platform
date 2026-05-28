<template>
  <div class="login-container">
    <div class="login-left">
      <div class="logo-box">
        <div class="logo-placeholder" />
        <span class="system-name">后台管理系统</span>
      </div>
      <div class="welcome-section">
        <div class="main-image-placeholder">
          <img src="../../assets/images/login.png">
        </div>
        <h1 class="welcome-text">
          欢迎进入后台管理系统
        </h1>
      </div>
    </div>

    <div class="login-right">
      <div class="login-form">
        <h2 class="form-title">
          系统登录
        </h2>
        
        <div class="form-item">
          <label>账号</label>
          <div
            class="input-wrapper"
            :class="{ 'account-error': accountError }"
          >
            <el-icon class="icon-user">
              <component :is="User" />
            </el-icon>
            <input
              v-model="account"
              type="text"
              placeholder="admin"
            >
          </div>
        </div>

        <div class="form-item">
          <label>密码</label>
          <div
            class="input-wrapper"
            :class="{'password-error': passwordError}"
          >
            <el-icon class="icon-lock">
              <component :is="Lock" />
            </el-icon>
            <input
              v-model="password"
              type="password"
              placeholder="请输入密码"
            >
            <i class="icon-eye" />
          </div>
        </div>

        <div class="form-options">
          <label class="checkbox-label">
            <input type="checkbox"> 记住我
          </label>
        </div>
        
        <div class="error-hint">
          <span
            v-show="errorMessage"
            class="error-msg"
          >{{ errorMessage }}</span>
        </div>
        
        <button
          class="login-btn"
          @click="handleLogin"
        >
          登 录
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { User, Lock } from '@element-plus/icons-vue';
import { useUserStore } from '@/store/modules/user';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';

const router = useRouter();
const userStore = useUserStore();

// 表单数据
const account = ref('admin');
const password = ref('');
const isLoading = ref(false);

// 错误提示状态
// 这里定义的变量名是 errorMessage
const errorMessage = ref(''); 
const accountError = ref(false);
const passwordError = ref(false);

const clearErrors = () => {
  accountError.value = false;
  passwordError.value = false;
  errorMessage.value = '';
};

// 登录主逻辑
const handleLogin = async () => {
  // 1. 基础非空校验
  clearErrors();
  if (!account.value) {
    accountError.value = true;
    errorMessage.value = '账号不能为空';
    return;
  }
  if (!password.value) {
    passwordError.value = true;
    errorMessage.value = '密码不能为空';
    return;
  }

  // 2. 调用 Pinia Action 进行登录
  isLoading.value = true;

  try {
    const result = await userStore.login({
      account: account.value,
      password: password.value,
    });

    if (result.success) {
      ElMessage.success('登录成功');
      router.push('/home/analysis');
    } else {
      errorMessage.value = result.msg || '登录失败';
      passwordError.value = true;
    }
  } catch {
    errorMessage.value = '系统异常，请联系管理员';
  } finally {
    isLoading.value = false;
  }
};
</script>

<style scoped>
/* 样式保持不变，沿用你之前的代码即可 */
.login-container {
  display: flex;
  height: 100vh;
  width: 100vw;
  overflow: hidden;
}

/* --- 左侧样式 --- */
.login-left {
  flex: 1; 
  background-color: #0b1a2a; 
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
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-placeholder::before,
.logo-placeholder::after {
  content: '';
  position: absolute;
  width: 20px;
  height: 20px;
  border-radius: 4px;
  transform: rotate(45deg);
}

.logo-placeholder::before {
  background-color: rgba(64, 158, 255, 0.5); 
  left: 2px;
  top: 6px;
}

.logo-placeholder::after {
  background-color: #409eff;
  border: 2px solid #0b1a2a; 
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
