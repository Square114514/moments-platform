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
  />
</template>
<script setup lang="ts">
import { ref, onMounted } from 'vue';
import * as echarts from 'echarts';
import type { EChartsOption } from 'echarts';

interface BaseChartProps {
  option: EChartsOption;
}

const props = defineProps<BaseChartProps>();

const chartRef = ref<HTMLDivElement | null>(null);

let chart: echarts.ECharts | null = null;

onMounted(() => {
  if (!chartRef.value) return;

  chart = echarts.init(chartRef.value);
  chart.setOption(props.option);

  window.addEventListener('resize', () => {
    chart?.resize();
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
