<template>
  <div 
    class="nav-bar" 
    :class="{ isExpandSideBar }"
  >
    <div
      class="hamburger-container"
      @click="toggleSideBar"
    >
      <el-icon
        class="hamburger-icon"
        :size="20"
      >
        <Fold v-if="isExpandSideBar" />
        <Expand v-else />
      </el-icon>
    </div>

    <div class="breadcrumb-container">
      <NavPath />
    </div>

    <div class="right-menu">
      <UserMenu />
    </div>
  </div>
</template>

<script setup>
import { inject } from 'vue';
// 引入 Element Plus 图标
import { Fold, Expand } from '@element-plus/icons-vue';
// 引入你的子组件
import NavPath from './NavPath.vue';
import UserMenu from './UserMenu.vue';

/**
 * 从父组件注入响应式变量
 */
let isExpandSideBar = inject('isExpandSideBar');

/**
 * @description: 切换侧边栏状态
 */
function toggleSideBar() {
  isExpandSideBar.value = !isExpandSideBar.value;
  
  // 触发 resize 事件，防止 echarts 等图表组件因为宽度变化显示异常
  setTimeout(() => {
    window.dispatchEvent(new Event('resize'));
  }, 300);
}
</script>

<style scoped>
.nav-bar {
  /* 固定定位 */
  position: fixed;
  top: 0;
  right: 0;
  z-index: 999; /* 比侧边栏(1000)低一层，或者根据需求调整 */
  
  /* 关键：宽度和位置的过渡动画，需与 SideBar 的 transition 保持一致 */
  /* 默认状态（收起时）: 左边距 64px */
  left: 64px; 
  width: calc(100% - 64px);
  height: 50px;
  
  background-color: #fff;
  /* 底部阴影，增加层次感 */
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  
  display: flex;
  align-items: center;
  transition: left 0.3s cubic-bezier(0.2, 0, 0, 1), width 0.3s cubic-bezier(0.2, 0, 0, 1);
}

/* 侧边栏展开时的状态 */
.nav-bar.isExpandSideBar {
  /* 展开时: 左边距 220px (对应 SideBar 的宽度) */
  left: 220px;
  width: calc(100% - 220px);
}

/* 折叠按钮容器 */
.hamburger-container {
  height: 100%;
  padding: 0 15px;
  cursor: pointer;
  display: flex;
  align-items: center;
  transition: background .3s;
  -webkit-tap-highlight-color: transparent;
}

.hamburger-container:hover {
  background: rgba(0, 0, 0, .025);
}

.hamburger-icon {
  color: #303133;
  vertical-align: middle;
}

/* 面包屑区域 */
.breadcrumb-container {
  flex: 1; /* 占据剩余空间 */
  margin-left: 10px;
  display: flex;
  align-items: center;
}

/* 右侧菜单区域 */
.right-menu {
  margin-right: 20px;
  display: flex;
  align-items: center;
}
</style>
