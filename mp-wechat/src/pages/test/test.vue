<template>
  <view class="container">
    <button @click="testGet">
      测试 GET 请求
    </button>
    <button @click="testPost">
      测试 POST 请求
    </button>

    <view class="result">
      <text>响应结果：</text>
      <text>{{ result }}</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import http from '../../utils/api-utils/request';

const result = ref('');

// 测试 GET
const testGet = async () => {
  try {
    const res = await http.get('/api/user/me', { id: 123 });
    result.value = JSON.stringify(res);
    console.log('GET 成功：', res);
  } catch (err) {
    console.error('GET 失败：', err);
  }
};

// 测试 POST
const testPost = async () => {
  try {
    const res = await http.post('/test/postDemo', {
      name: 'yang',
      age: 20,
    });
    result.value = JSON.stringify(res);
    console.log('POST 成功：', res);
  } catch (err) {
    console.error('POST 失败：', err);
  }
};
</script>

<style>
.container {
  padding: 20rpx;
}
button {
  margin-bottom: 20rpx;
}
.result {
  margin-top: 30rpx;
  word-break: break-all;
}
</style>
