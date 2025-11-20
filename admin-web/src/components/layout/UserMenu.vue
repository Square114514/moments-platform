<!--
  * @FileDescription: 顶部导航栏显示用户信息组件
  * @Author: 陈思宇
  * @Date: 2025-10-27 11:30:00
  * @LastEditors: 陈思宇
  * @LastEditTime: 2025-11-20 15:01:00 
-->
<template>
  <div class="user-menu">
    <img
      :src="user.avatarUrl"
      class="user-avatar"
      alt=""
    >
    <h3 class="user-name">
      {{ user.userName }}
    </h3>
  </div>
</template>

<script setup>
import { useUserStore } from '../../store/modules/user';

const user = useUserStore();
</script>

<style>
.user-menu{
    position: absolute;
    right:0;
    display: flex;
    align-items: center;
    gap:5px;
    height: 100%;
    padding: 0 5px;
    cursor: pointer;
}
.user-menu:hover{
    background-color: #cdcdcd;
}

.user-avatar{
    width: 30px;
    height: 30px;
    border-radius: 50%;
}

.user-name{
    font-size: 14px;
}
</style>
