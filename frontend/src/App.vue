<!-- 
 * @FileDescription: 根组件
 * @Author: 陈思宇
 * @Date: 2025-10-27 11:30:00
 * @LastEditors: 陈思宇
 * @LastEditTime: 2025-11-10 19:38:00
-->
<script setup>
import SideBar from './components//layout/SideBar.vue';
import NavBar from './components//layout/NavBar.vue';
import { provide, ref, computed } from 'vue';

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
/**
 * @computed sideBarWidth 侧边栏宽度
 * @description 根据侧边栏展开/收起状态计算宽度
 * @returns {number} 侧边栏宽度，展开时200px，收起时64px
 */
const sideBarWidth = computed(() => isExpandSideBar.value ? 200 : 64);
/**
 * @computed contentStyle 主内容区样式
 * @description 根据侧边栏宽度动态设置主内容区的margin-left和width
 * @returns {Object} 主内容区样式对象
 */
const contentStyle = computed(() => ({
  marginLeft: `${sideBarWidth.value}px`,
  width: `calc(100vw - ${sideBarWidth.value}px)`,
}));
/**
 * @computed navBarStyle 导航栏样式
 * @description 根据侧边栏宽度动态设置导航栏的left和width
 * @returns {Object} 导航栏样式对象
 */
const navBarStyle = computed(() => ({
  left: `${sideBarWidth.value}px`,
  width: `calc(100vw - ${sideBarWidth.value}px)`,
}));
</script>

<template>
  <SideBar />
  <div class="navbar-and-content">
    <NavBar 
      :style="navBarStyle"
    />
    <router-view 
      class="content" 
      :style="contentStyle" 
    />
  </div>
</template>

<style scoped>
.navbar-and-content {
  flex: 1;
  height: 100vh;
}
.content{
  margin-top: 50px;
  overflow-y: auto;
  height: calc(100vh - 50px);
}
</style>
