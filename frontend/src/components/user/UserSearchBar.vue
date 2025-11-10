<template>
  <!-- 用户管理页：搜索栏 -->
  <el-form :inline="true">
    <el-form-item label="用户名">
      <el-input 
        v-model="keyword" 
        placeholder="请输入" 
        style="width: 240px" 
        clearable
      />
    </el-form-item>
    <el-form-item>
      <el-button 
        type="primary" 
        :icon="Search"
        @click="onSubmit"
      >
        查询
      </el-button>
      <el-button
        :icon="RefreshRight"
        @click="resetQuery"
      >
        重置
      </el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { ref } from 'vue';
import { Search, RefreshRight } from '@element-plus/icons-vue';
// TODO User.vue的ts逻辑拆分到这

</script>

<style scoped>
</style>
