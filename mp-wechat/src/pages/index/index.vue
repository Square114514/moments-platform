<template>
  <Layout ref="layoutRef">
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
  </Layout>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import Layout from '@/components/Layout.vue';

const layoutRef = ref(null);

onMounted(() => {
  // 可以在这里更新消息角标
  layoutRef.value?.updateBadge('/pages/message/message', 3);
});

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
  margin-bottom: 40rpx;
}

.action-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  background-color: #007AFF;
  color: white;
  border: none;
  border-radius: 12rpx;
  padding: 20rpx;
  font-size: 28rpx;
}

.dynamic-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.dynamic-card {
  border-radius: 16rpx;
}

.action-bar {
  display: flex;
  gap: 40rpx;
  margin-top: 20rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #f0f0f0;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
  color: #666;
  font-size: 24rpx;
}
</style>
