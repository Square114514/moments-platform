<!--
  * @FileDescription: 侧边栏组件
  * @Author: 陈思宇
  * @Date: 2025-10-27 11:30:00
  * @LastEditors: 陈思宇
  * @LastEditTime: 2025-11-01 9:51:00 
-->
<template>
  <div class="SideBar" :class="{isExpandSideBar}">
    
    <AppBrand />

    <DropDown 
      :nav="'首页'" 
      :subNav="[
        {
          subNavName:'分析页',
          routeName:'analysis',
        },
        {
          subNavName:'工作台',
          routeName:'workplace'
        }
      ]"
      :iconType="'shouye'">
    </DropDown>
    <DropDown 
      :nav="'权限管理'" 
      :subNav="[
        {
          subNavName:'用户管理',
          routeName:'user'
        }
      ]"
      :iconType="'quanxianguanli'">
    </DropDown>

  </div>
</template>

<script setup>
import { inject } from 'vue';
import DropDown from '../common/DropDown.vue';
import AppBrand from './AppBrand.vue';

/**
 * @type {import('vue').Ref<boolean>}
 * 从父组件App.vue注入的响应式变量，用于控制侧边栏的展开/收起
 */
let isExpandSideBar = inject('isExpandSideBar');
</script>

<style scoped>
.SideBar.isExpandSideBar{
  width: 200px !important;
}

.SideBar{
  width: 64px;
  background-color: #222;
  height: 100%;
}
</style>
