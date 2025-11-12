let monthlySalesOption = {
  title:{
    text: '月度销售额分析',
  },
  xAxis: {
    type: 'category',
    data: ['一月', '二月', '三月', '四月', '五月', '六月', '七月','八月','九月','十月','十一月','十二月'],
  },
  yAxis: {
    type: 'value',
  },
  legend: {
    data: ['预计', '实际'],
    top: '9%',
  },
  tooltip:{
    trigger: 'axis',
    axisPointer: {
      type: 'cross',
    },
  },
  series: [
    {
      name: '预计',
      data: [100, 120, 161, 134, 105, 160, 165, 114, 163, 185, 118, 123],
      type: 'line',
      smooth: true,
    },
    {
      name: '实际',
      data: [120, 82, 91, 154, 162, 140, 145, 250, 134, 56, 99, 123],
      type: 'line',
      smooth: true,
    },
  ],
};
export default monthlySalesOption;
