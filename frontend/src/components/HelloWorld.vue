<template>
  <div>
    <h class="title">软工第六小组</h>
    <div class="ping">
      <h1>连通ping测试</h1>
      <div>{{ text1 }}</div>
    </div>
    <div class="echo">
      <h1>演示POST回显</h1>
      <div class="module1">
        <input ref="inputEcho" type="text" placeholder="请输入信息">
        <button @click="PostEcho">发送请求</button>
      </div>
      <div class="test">{{text2}}</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const text1 = ref('软工第六小组');

onMounted(() => {
  axios.get('/api/health/ping')
    .then(response => {
      text1.value = `ping成功:${response.data.message}`;
    },error => {
      text1.value='连通ping测试出错'
      console.error('连通ping测试出错:', error);
    })
    
})
const inputEcho=ref(null);
const text2=ref('');
function PostEcho(){
  const data=inputEcho.value.value;
  axios.post('api/health/echo',{'text':data})
    .then(response => {
      text2.value=`回显结果:${response.data.youSaid}`;
    },error => {
      text2.value='POST回显测试出错'
      console.error(error);
    })
}
</script>

<style scoped>
.title{
  font-size: 30px;
}
.ping{
  width: 400px;
  height: 100px;
  border:solid 3px;
  border-radius: 5px;
  margin-bottom: 10px;
}
.echo {
  width: 400px;
  height: 150px;
  border: solid 3px;
  border-radius: 5px;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.module1{
  display:flex;
}
input{
  width: 200px;
  height: 40px;
  box-sizing: border-box;
  outline: none;
  border-radius: 5px 0 0 5px;
  border: solid 1px;
  border-right:0;
}
button{
  width: 80px;
  padding: 0;
  border-radius: 0 5px 5px 0;
}
h1{
  font-size: 24px;
}
.test{
  margin-top: 10px;
}
</style>
