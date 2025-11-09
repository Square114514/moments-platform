// src/plugins/echarts.js
import * as echarts from 'echarts';

export function initChart(dom, options = {}, autoResize = true) {
  if (!dom) return null;
  const chart = echarts.init(dom);
  chart.setOption(options);
  if (autoResize) {
    window.addEventListener('resize', () => chart.resize());
  }
  return chart;
}

export default echarts;

/**
使用示例：
<script setup>
import { ref, onMounted } from 'vue'
import { initChart } from '@/plugins/echarts.js'

const chartRef = ref(null)

onMounted(() => {
  initChart(chartRef.value, {
    title: { text: 'ECharts 示例' },
    tooltip: {},
    xAxis: { data: ['A', 'B', 'C'] },
    yAxis: {},
    series: [{ type: 'bar', data: [10, 20, 30] }]
  })
})
</script>

 */
