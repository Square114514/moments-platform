<!--
  * @FileDescription: 可复用数据卡片组件
  * @Author: 陈思宇
  * @Date: 2025-11-4 20:30:00
  * @LastEditors: 陈思宇
  * @LastEditTime: 2025-11-10 19:37:00 
-->
<template>
  <div class="data-card">
    <div class="data-card-panel">
      <div class="data-card-icon">
        <el-icon 
          :size="40" 
          :color="props.color"
        >
          <component :is="iconComponent" />
        </el-icon>
      </div>
      <div class="data-card-content">
        <span class="data-card-title">{{ props.title }}</span>                         
        <span class="data-card-value">{{ props.value.toLocaleString() }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';

interface DataCardProps {
  title: string;
  value: string | number;
  icon: string;
  color: string;
}

const props = defineProps<DataCardProps>();

const iconComponent = ref<string>(props.icon);
</script>

<style scoped>
.data-card {
    width: 100%;
    height: 100%;
    padding: 20px;
    background-color: #fff;
    border-radius: 5px;
    z-index: 1;
}
.data-card-content{
    flex-direction: column;
}
.data-card-icon{
    height: 77px;
    width: 72px;
    display: flex;
    justify-content: center;
    align-items: center;
}
.data-card-panel,.data-card-content{
    display: flex;
    justify-content: space-between;
}
.data-card-value{
    font-size: 20px;
    font-weight: bold;
}
.data-card:hover{
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}
</style>
