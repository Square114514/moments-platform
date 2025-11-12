<!-- 
 * @FileDescription: 顶部导航栏组件
 * @Author: 陈思宇
 * @Date: 2025-10-27 11:30:00
 * @LastEditors: 陈思宇
 * @LastEditTime: 2025-11-01 10:10:00
-->
<template>
  <div class="nav-bar">
    <div
      class="expand-side-bar-button"
      @click="expandSideBar"
    >
      <svg
        class="expand-side-bar-icon"
        aria-hidden="true"
      >
        <use xlink:href="#icon-zhankai3" />
      </svg>
    </div>

    <div class="nav-path">
      <NavPath />
    </div>

    <UserMenu />
  </div>
</template>

<script setup>
import { inject } from 'vue';
import NavPath from './NavPath.vue';
import UserMenu from './UserMenu.vue';

/**
 * @type {import('vue').Ref<boolean>}
 * 从父组件App.vue注入的响应式变量，用于控制侧边栏的展开/收起
 */
let isExpandSideBar = inject('isExpandSideBar');


/**
 * @description: 切换侧边栏状态
 * @returns {void} 无返回值
 */
function expandSideBar(){
  isExpandSideBar.value = !isExpandSideBar.value;
  window.dispatchEvent(new Event('resize'));
}
</script>

<style scoped>
.nav-bar{
    background-color: #fff;
    height: 50px;
    display: flex;
    align-items: center;
    position: fixed;
    top:0;
}

.expand-side-bar-button{
    height: 100%;
    cursor: pointer;
    display: flex;
    align-items: center;
}
.expand-side-bar-button:hover{
    background-color: #bcbcbc;
}

.expand-side-bar-icon{
    width: 20px;
    height: 20px;
    display: flex;
    justify-content: center;
    align-items: center;
    fill:#000;
    margin: 0 10px;
}

.nav-path{
    margin-left: 10px;
    display: flex;
    align-items: center;
}

.nav-path, .nav-bar, .expand-side-bar-button{
    display: flex;
    align-items: center;
}

.home-icon{
    width: 20px;
    height: 20px;
    margin-right: 5px;
}
</style>
