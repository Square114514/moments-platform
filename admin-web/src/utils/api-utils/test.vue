<script setup lang="ts">
import request from '@/utils/api-utils/request';
import { isApiSuccess } from '@/types/api/common';

async function testPing() {
  try {
    const res = await request.get<{ message: string }>('/health/ping');
    console.log('Ping Result:', isApiSuccess(res) ? res.data : res);
  } catch (err) {
    console.error('Ping Error:', err);
  }
}

async function testEcho() {
  try {
    const res = await request.post<{ text: string }>('/health/echo', { text: 'hello fronted' });
    console.log('Echo Result:', isApiSuccess(res) ? res.data : res);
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
</template>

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
