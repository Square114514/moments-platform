<template>
  <view class="index">
    <text class="title">
      欢迎来到Uniapp应用首页
    </text>
    <button @click="navigateToDetails">
      查看详情
    </button>
  </view>
</template>

<script>
export default {
  data() {
    return {
      title: 'Uniapp 首页',
    };
  },
  methods: {
    navigateToDetails() {
      uni.navigateTo({
        url: '/pages/details/details',
      });
    },
  },
};
</script>

<style scoped>
.index {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100vh;
}

.title {
  font-size: 24px;
  margin-bottom: 20px;
}

button {
  padding: 10px 20px;
  background-color: #007AFF;
  color: white;
  border: none;
  border-radius: 5px;
}
</style>
