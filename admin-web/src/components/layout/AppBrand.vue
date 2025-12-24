<!-- 
  * @FileDescription: 页面左上角logo组件
  * @Author: 陈思宇
  * @Date: 2025-10-27 11:30:00
  * @LastEditors: 陈思宇
  * @LastEditTime: 2025-11-01 10:04:00
-->
<template>
  <div class="app-brand">
    <div class="logo-placeholder" />
    <h3
      v-show="isExpandSideBar"
      class="brand"
    >
      后台管理系统
    </h3>
  </div>
</template>

<script setup>
import { inject } from 'vue';
/**
 * @type {import('vue').Ref<boolean>}
 * 从父组件App.vue注入的响应式变量，用于控制侧边栏的展开/收起
 */
let isExpandSideBar = inject('isExpandSideBar');
</script>

<style>
.logo {
    height: 40px;
    width: 40px;
}

.app-brand {
    height: 50px;
    width: 100%;
    display: flex;
    align-items: center;
    padding-left: 8px;
}

.brand {
    color: #fff;
    margin-left: 10px;
    font-size: 16px;
    font-weight: bold;
    font-weight: 600;
    font-family: Avenir, 'Helvetica Neue', Arial, Helvetica, sans-serif;
    flex-shrink: 0;
}
.logo-placeholder {
  width: 32px;
  height: 32px;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-placeholder::before,
.logo-placeholder::after {
  content: '';
  position: absolute;
  width: 20px;
  height: 20px;
  border-radius: 4px;
  transform: rotate(45deg);
}

.logo-placeholder::before {
  background-color: rgba(64, 158, 255, 0.5); 
  left: 2px;
  top: 6px;
}

.logo-placeholder::after {
  background-color: #409eff;
  border: 2px solid #0b1a2a; 
  left: 8px;
  top: 0px;
}
</style>
