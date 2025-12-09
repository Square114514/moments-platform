<template>
  <view class="index">
    <uni-card 
      title="朋友圈动态" 
      class="welcome-card"
    >
      <text class="welcome-text">
        欢迎来到朋友圈
      </text>
    </uni-card>
    
    <view class="button-group">
      <button 
        class="action-btn" 
        @click="navigateToDetails"
      >
        <uni-icons 
          type="info" 
          size="20" 
          color="#fff" 
        />
        查看详情
      </button>
      <button 
        class="action-btn" 
        @click="navigateToPost"
      >
        <uni-icons
          type="plus" 
          size="20" 
          color="#fff" 
        />
        发布动态
      </button>
    </view>
  </view>
  <TabBar />
</template>

<script setup>
import TabBar from '../../components/TabBar.vue';
import request from '../../utils/api-utils/request';

request.get();

const navigateToDetails = () => {
  uni.navigateTo({
    url: '/pages/details/details',
  });
};

const navigateToPost = () => {
  uni.navigateTo({
    url: '/pages/post/post',
  });
};
</script>

<style scoped>
.index {
  padding: 20rpx;
}

.welcome-card {
  margin-bottom: 30rpx;
}

.welcome-text {
  font-size: 32rpx;
  color: #333;
}

.button-group {
  display: flex;
  gap: 20rpx;
}

.action-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  background-color: #66CCFF;
  color: white;
  border: none;
  border-radius: 12rpx;
  font-size: rpx;
}
</style>
