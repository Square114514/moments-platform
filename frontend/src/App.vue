<!-- 
 * @FileDescription: 根组件
 * @Author: 陈思宇
 * @Date: 2025-10-27 11:30:00
 * @LastEditors: 陈思宇
 * @LastEditTime: 2025-11-01 10:50:00
-->
<script setup>
import SideBar from './components//layout/SideBar.vue';
import NavBar from './components//layout/NavBar.vue';
import { provide, ref } from 'vue';

/**
 * @description 控制侧边栏展开/收起
 * @type {import('vue').Ref<boolean>}
 * @default true 初始为展开
 */
let isExpandSideBar = ref(true);

/**
 * @description 将变量提供给子组件
 * @param {string} 'isExpandSideBar' 通过inject此名获取变量
 * @param {import('vue').Ref<boolean>} isExpandSideBar 提供的变量
 */
provide('isExpandSideBar', isExpandSideBar);
</script>

<template>
  <SideBar />

  <div class="navbar-and-content">
    <NavBar />
    <router-view></router-view>
  </div>
</template>

<style scoped>
.navbar-and-content {
  flex: 1;
}
</style>
