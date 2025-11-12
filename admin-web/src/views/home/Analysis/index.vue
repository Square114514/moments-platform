<!--
  * @FileDescription: 分析页页面
  * @Author: 陈思宇
  * @Date: 2025-11-4 20:30:00
  * @LastEditors: 陈思宇
  * @LastEditTime: 2025-11-10 19:30:00 
-->
<template>
  <div class="analysis">
    <ul class="data-card-list">
      <li class="data-card-item">
        <DataCard
          title="新增用户数"
          :value="102400"
          icon="User"
          color="#00BFA5"
        />
      </li>
      <li class="data-card-item">
        <DataCard
          title="未读消息"
          :value="81212"
          icon="ChatDotSquare"
          color="#409EFF"
        />
      </li>
      <li class="data-card-item">
        <DataCard
          title="成交金额"
          :value="9280"
          icon="Coin"
          color="#FF0088"
        />
      </li>
      <li class="data-card-item">
        <DataCard
          title="购物总量"
          :value="13600"
          icon="ShoppingCart"
          color="#009688"
        />
      </li>
    </ul>
    <ul class="chart-list">
      <li class="chart-item user-source-chart">
        <BaseChart
          :option="userSourceOption"
        />
      </li>
      <li class="chart-item weekly-active-users-chart">
        <BaseChart
          :option="weeklyActiveUsersOption"
        />
      </li>
      <li class="chart-item monthly-sales-chart">
        <BaseChart
          :option="monthlySalesOption"
        />
      </li>
    </ul>
  </div>
</template>
<script setup>
import BaseChart from '../../../components/common/BaseChart.vue';
import DataCard from '../../../components/common/DataCard.vue';
import userSourceOption from './chartOptions/userSourceOption.js';
import weeklyActiveUsersOption from './chartOptions/weeklyActiveUsersOption.js';
import monthlySalesOption from './chartOptions/monthlySalesOption.js';
</script>
<style scoped>
.data-card-list{
  display: flex;
  gap:20px;
  flex-wrap: wrap;
}
.analysis{
  padding:20px;
  width: 100%;
}
.data-card-item{
  flex:1 1 200px;
  height: 117px;
}
.chart-list{
  display: flex;
  gap:20px;
  flex-wrap: wrap;
  margin-top:20px;
}
.chart-item{
  flex:1 1 400px;
  height: 340px;
  width: 100%;
}
.weekly-active-users-chart{
  flex:2 1 500px;
}
.monthly-sales-chart{
  flex:2 1 800px;
  height: 390px;
}
</style>
