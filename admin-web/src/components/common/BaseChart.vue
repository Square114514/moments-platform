<!--
  * @FileDescription: 可复用图标表组件
  * @Author: 陈思宇
  * @Date: 2025-11-6 20:30:00
  * @LastEditors: 陈思宇
  * @LastEditTime: 2025-11-10 19:30:00 
-->
<template>
  <div 
    ref="chartRef" 
    class="chart"
  >
  </div>
</template>
<script setup>
import { defineProps, ref, onMounted } from 'vue';
import * as echarts from 'echarts';
/**
 * @type {Object} chartOption
 * @description 图表配置项
 * @required true
 */
/**
 * @type {chartOption}
 */
const props = defineProps({
  option: {
    type: Object,
    required: true,
  },
});
const chartRef = ref(null);
let chart = null;
onMounted(() => {
  chart = echarts.init(chartRef.value);
  chart.setOption(props.option);
  window.addEventListener('resize', () => {
    chart.resize();
  });
});
</script>
<style scoped>
.chart{
  height: 100%;
  width: 100%;
  background-color: #fff;
  border-radius: 5px;
}
.chart:hover{
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}
</style>
