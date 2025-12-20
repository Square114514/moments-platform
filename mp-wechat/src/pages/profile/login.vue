<template>
  <view class="login-container">
    <view class="login-header">
      <text>登录</text>
    </view>
    <view class="login-form">
      <view class="form-item">
        <input
          v-model="formData.account"
          class="input-field"
          placeholder="账号/手机号"
          placeholder-style="color: #999"
        >
      </view>
      <view class="form-item">
        <input
          v-model="formData.password"
          class="input-field"
          type="password"
          placeholder="密码"
          placeholder-style="color: #999"
        >
      </view>
      <button
        class="login-btn"
        @click="handleLogin"
      >
        登录
      </button>
      <view
        class="register-link"
        @click="navigateToRegister"
      >
        <text>没有账号?点我注册</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { post } from '@/utils/api-utils/request';
import { setToken, setUserInfo } from '@/utils/storage';
import { useUserStore } from '@/store/user';

const userStore = useUserStore();

const formData = ref({
  account: '',
  password: '',
});

const isSubmitting = ref(false);

const handleLogin = async () => {
  // 表单验证
  if (!formData.value.account) {
    uni.showToast({
      title: '请输入账号/手机号',
      icon: 'none',
    });
    return;
  }
  if (!formData.value.password) {
    uni.showToast({
      title: '请输入密码',
      icon: 'none',
    });
    return;
  }
  
  // 防止重复提交
  if (isSubmitting.value) {
    return;
  }
  
  isSubmitting.value = true;
  
  try {
    // 调用登录API
    const response = await post('/api/auth/login', {
      loginIdentifier: formData.value.account,
      password: formData.value.password,
    });
    // 检查响应状态
    if (response.code === 0 && response.data) {
      // 保存token和用户信息
      if (response.data.token) {
        setToken(response.data.token);
      }
      if (response.data.user) {
        setUserInfo(response.data.user);
      }
      userStore.setUserInfo(response.data.user);
      userStore.setToken(response.data.token);
      uni.showToast({
        title: '登录成功',
        icon: 'success',
        duration: 1500,
      });
      
      // 登录成功后自动跳转
      setTimeout(() => {
        // 获取页面栈，检查是否有来源页面
        const pages = getCurrentPages();
        if (pages.length > 1) {
          // 如果有上一页，返回上一页
          uni.navigateBack();
        } else {
          // 否则跳转到首页
          uni.switchTab({
            url: '/pages/index/index',
          });
        }
      }, 1500);
      
    } else {
      // 处理业务错误
      uni.showToast({
        title: response.msg || '登录失败，请稍后重试',
        icon: 'none',
        duration: 2000,
      });
    }
  } catch (error) {
    console.error('登录失败:', error);
    // 处理网络错误或其他异常
    let errorMessage = '登录失败，请稍后重试';
    if (error.response) {
      // 服务器返回了错误响应
      const responseData = error.response.data;
      if (responseData && responseData.msg) {
        errorMessage = responseData.msg;
      } else if (error.response.status === 400) {
        errorMessage = '请求参数错误';
      } else if (error.response.status === 401) {
        errorMessage = '账号或密码错误';
      } else if (error.response.status >= 500) {
        errorMessage = '服务器错误，请稍后重试';
      }
    } else if (error.message) {
      // 网络错误或其他错误
      if (error.message.includes('timeout')) {
        errorMessage = '请求超时，请检查网络连接';
      } else if (error.message.includes('Network Error')) {
        errorMessage = '网络错误，请检查网络连接';
      }
    }
    
    uni.showToast({
      title: errorMessage,
      icon: 'none',
      duration: 2000,
    });
  } finally {
    isSubmitting.value = false;
  }
};

const navigateToRegister = () => {
  uni.switchTab({
    url: '/pages/register/register',
  });
};
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  background-color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40rpx;
	flex-direction: column;
	gap: 40rpx;
}
.login-header{
	font-size: 40rpx;
	font-weight: bold;
}
.login-form {
  width: 100%;
  max-width: 600rpx;
}

.form-item {
  margin-bottom: 30rpx;
}

.input-field {
  width: 100%;
  height: 88rpx;
  padding: 0 30rpx;
  background-color: #fff;
  border: 2rpx solid #e5e5e5;
  border-radius: 12rpx;
  font-size: 32rpx;
  color: #333;
  box-sizing: border-box;
}

.input-field:focus {
  border-color: #66CCFF;
}

.login-btn {
  width: 100%;
  height: 88rpx;
  background-color: #66CCFF;
  color: #fff;
  border: none;
  border-radius: 12rpx;
  font-size: 36rpx;
  font-weight: bold;
  margin-top: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-btn:active {
  opacity: 0.8;
}

.register-link {
  margin-top: 40rpx;
  text-align: center;
}

.register-link text {
  color: #66CCFF;
  font-size: 28rpx;
}
</style>

