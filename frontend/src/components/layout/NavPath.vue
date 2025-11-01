<!-- 
 * @FileDescription: 顶部导航栏展示访问路径组件
 * @Author: 陈思宇
 * @Date: 2025-10-27 11:30:00
 * @LastEditors: 陈思宇
 * @LastEditTime: 2025-11-01 10:14:00
-->
<template>
    <span 
        v-for="(value,index) in store.state.breadcrumb.pathArr" 
        :key="index"
    >
        /&nbsp;{{ value }}
    </span>
</template>

<script setup>
import { useStore } from 'vuex';

const store = useStore();
</script>

<style scoped>
span{
    margin-left: 8px;
    color: #9a9a9a;
    cursor: pointer;
}

span:first-child{
    color: #000;
}

span:hover{
    color: #409eff;
}
</style>
