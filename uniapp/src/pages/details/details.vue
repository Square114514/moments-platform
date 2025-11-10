<template>
  <view class="page">
    <text class="title">
      详情页
    </text>
    <view class="content">
      这里是一个示例详情页面。
    </view>
    <button @click="back">
      返回
    </button>
  </view>
</template>

<script>
export default {
  methods: {
    back() {
      if (getCurrentPages && getCurrentPages().length > 1) {
        uni.navigateBack();
      } else {
        uni.reLaunch({ url: '/pages/index/index' });
      }
    },
  },
};
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  gap: 16px;
}
.title { font-size: 20px; font-weight: 600; }
.content { color: #666; }
button { padding: 8px 16px; background: #007aff; color: #fff; border: none; border-radius: 4px; }
</style>

