let weeklyActiveUsersOption = {
  title:{
    text: '每周活跃用户量',
  },
  xAxis: {
    type: 'category',
    data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
  },
  yAxis: {
    type: 'value',
  },
  tooltip:{
    trigger: 'axis',
    axisPointer: {
      type: 'shadow',
    },
  },
  series: [
    {
      data: [13253, 34235, 26321, 12340, 24643, 1322, 1324, 130],
      type: 'bar',
    },
  ],
};
export default weeklyActiveUsersOption;
