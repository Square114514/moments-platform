<template>
  <div>
    <!-- 页面标题 -->
    <h1 class="title">软工第六小组</h1>

    <!-- 连通 ping 测试区域 -->
    <div class="ping">
      <h1>连通ping测试</h1>
      <!-- 显示 ping 返回结果 -->
      <div>{{ text1 }}</div>
    </div>

    <!-- POST 回显测试区域 -->
    <div class="echo">
      <h1>演示POST回显</h1>

      <!-- 输入框和发送按钮 -->
      <div class="module1">
        <!-- ref 用于获取输入框 DOM -->
        <input ref="inputEcho" type="text" placeholder="请输入信息">
        <button @click="PostEcho">发送请求</button>
      </div>

      <!-- 显示 POST 回显结果 -->
      <div class="test">{{text2}}</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

// ping 测试显示内容
const text1 = ref('软工第六小组');

// 页面挂载后立即发送 GET 请求测试连通性
onMounted(() => {
  axios.get('/api/health/ping')
    .then(response => {
      // 成功时显示后端返回的消息
      text1.value = `ping成功:${response.data.message}`;
    }).catch(error => {
      // 出错时提示
      text1.value = '连通ping测试出错';
      console.error('连通ping测试出错:', error);
    })
})

// POST 回显相关
const inputEcho = ref(null); // ref 获取输入框 DOM
const text2 = ref('');       // 存储回显结果

// 发送 POST 请求回显用户输入
function PostEcho() {
  const text = inputEcho.value.value; // 获取输入框内容
  axios.post('api/health/echo', { text })
    .then(response => {
      // 成功时显示回显结果
      text2.value = `回显结果:${response.data.youSaid}`;
    }).catch(error => {
      // 出错时提示
      text2.value = 'POST回显测试出错';
      console.error(error);
    })
}
</script>

<style scoped>
/* 页面标题样式 */
.title{
  font-size: 30px;
}

/* ping 测试区域样式 */
.ping{
  width: 400px;
  height: 100px;
  border: solid 3px;
  border-radius: 5px;
  margin-bottom: 10px;
}

/* POST 回显区域样式 */
.echo {
  width: 400px;
  height: 150px;
  border: solid 3px;
  border-radius: 5px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

/* 输入框和按钮容器 */
.module1{
  display:flex;
}

/* 输入框样式 */
input{
  width: 200px;
  height: 40px;
  box-sizing: border-box;
  outline: none;
  border-radius: 5px 0 0 5px;
  border: solid 1px;
  border-right:0;
}

/* 按钮样式 */
button{
  width: 80px;
  padding: 0;
  border-radius: 0 5px 5px 0;
}

/* h1 统一标题样式 */
h1{
  font-size: 24px;
}

/* 回显结果样式 */
.test{
  margin-top: 10px;
}
</style>
