<template>
  <view class="register-container">
    <view class="register-header">
      <text>注册</text>
    </view>
    <view class="register-form">
      <view class="form-item">
        <input
          v-model="formData.account"
          class="input-field"
          placeholder="账号"
          placeholder-style="color: #999"
        >
      </view>
      <view class="form-item">
        <input
          v-model="formData.nickname"
          class="input-field"
          placeholder="昵称"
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
      <view class="form-item">
        <input
          v-model="formData.confirmPassword"
          class="input-field"
          type="password"
          placeholder="确认密码"
          placeholder-style="color: #999"
        >
      </view>
      <view class="form-item">
        <input
          v-model="formData.phone"
          class="input-field"
          type="number"
          placeholder="手机号"
          placeholder-style="color: #999"
        >
      </view>
      <button
        class="register-btn"
        @click="handleRegister"
      >
        注册
      </button>
      <view
        class="login-link"
        @click="navigateToLogin"
      >
        <text>已有账号?点我登录</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { post } from '@/utils/api-utils/request';

const formData = ref({
  account: '',
  nickname: '',
  password: '',
  confirmPassword: '',
  phone: '',
});

const isSubmitting = ref(false);

const handleRegister = async () => {
  // 表单验证
  if (!formData.value.account) {
    uni.showToast({
      title: '请输入账号',
      icon: 'none',
    });
    return;
  }
  if (!formData.value.nickname) {
    uni.showToast({
      title: '请输入昵称',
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
  if (formData.value.password !== formData.value.confirmPassword) {
    uni.showToast({
      title: '两次密码输入不一致',
      icon: 'none',
    });
    return;
  }
  if (!formData.value.phone) {
    uni.showToast({
      title: '请输入手机号',
      icon: 'none',
    });
    return;
  }
  // 简单的手机号验证
  const phoneReg = /^1[3-9]\d{9}$/;
  if (!phoneReg.test(formData.value.phone)) {
    uni.showToast({
      title: '请输入正确的手机号',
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
    // 调用注册API
    const response = await post('/api/auth/register', {
      account: formData.value.account,
      nickname: formData.value.nickname,
      password: formData.value.password,
      phoneNumber: formData.value.phone,
    });
    
    // 检查响应状态
    if (response.code === 0) {
      uni.showToast({
        title: '注册成功',
        icon: 'success',
        duration: 1000,
      });
      
      // 注册成功后跳转到登录页
      // 等待时间设置为2500ms，确保提示完全显示并有足够缓冲时间，避免网络延迟或设备性能差异导致用户看不到提示
      setTimeout(() => {
        uni.switchTab({
          url: '/pages/profile/profile',
        });
      }, 1000);
    } else {
      // 处理业务错误
      uni.showToast({
        title: response.msg || '注册失败，请稍后重试',
        icon: 'none',
        duration: 2000,
      });
    }
  } catch (error) {
    console.error('注册失败:', error);
    // 处理网络错误或其他异常
    let errorMessage = '注册失败，请稍后重试';
    if (error.response) {
      // 服务器返回了错误响应
      const responseData = error.response.data;
      if (responseData && responseData.msg) {
        errorMessage = responseData.msg;
      } else if (error.response.status === 400) {
        errorMessage = '请求参数错误';
      } else if (error.response.status === 409) {
        errorMessage = '账号或手机号已存在';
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

const navigateToLogin = () => {
  uni.switchTab({
    url: '/pages/profile/profile',
  });
};
</script>

<style scoped>
.register-header{
	font-size: 40rpx;
	font-weight: bold;
}
.register-container {
  min-height: 100vh;
  background-color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40rpx;
	flex-direction: column;
	gap: 40rpx;
}

.register-form {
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

.register-btn {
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

.register-btn:active {
  opacity: 0.8;
}

.login-link {
  margin-top: 40rpx;
  text-align: center;
}

.login-link text {
  color: #66CCFF;
  font-size: 28rpx;
}
</style>

