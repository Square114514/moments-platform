<script setup>
import request from './request';

async function testPing() {
  try {
    const res = await request.get('/health/ping');//使用示例
    console.log('Ping Result:', res);
  } catch (err) {
    console.error('Ping Error:', err);
  }
}

async function testEcho() {
  try {
    const res = await request.post('/health/echo', { text:'hello fronted' });//使用示例
    console.log('Echo Result:', res);
  } catch (err) {
    console.error('Echo Error:', err);
  }
}
</script>

<template>
  <div>
    <button @click="testPing">
      Test Ping
    </button>
    <button @click="testEcho">
      Test Echo
    </button>
  </div>
</template>1

<style scoped>
button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 10px 18px;
  min-width: 96px;
  height: 40px;
  background-color: yellowgreen;
  color:black;
}

button:hover {
  background-color: #76b852;
  color: white;
}
</style>
