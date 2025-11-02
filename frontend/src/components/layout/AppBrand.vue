<!-- 
  * @FileDescription: 页面左上角logo组件
  * @Author: 陈思宇
  * @Date: 2025-10-27 11:30:00
  * @LastEditors: 陈思宇
  * @LastEditTime: 2025-11-01 10:04:00
-->
<template>
  <div class="app-brand">
    <img
      src="../../assets/images/logo.png"
      class="logo"
      alt=""
    >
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
import { useStore } from 'vuex';
const store = useStore();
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
    font-size: 18px;
    font-weight: bold;
    flex-shrink: 0;
}
</style>
