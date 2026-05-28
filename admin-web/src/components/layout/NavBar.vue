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

<script setup lang="ts">
import { inject, type Ref } from 'vue';
import { Fold, Expand } from '@element-plus/icons-vue';
import NavPath from './NavPath.vue';
import UserMenu from './UserMenu.vue';
import { isExpandSideBarKey } from '@/types/injection-keys';

const isExpandSideBar = inject<Ref<boolean>>(isExpandSideBarKey);
if (!isExpandSideBar) {
  throw new Error('NavBar 需要在提供 isExpandSideBar 的组件树下使用');
}

function toggleSideBar() {
  isExpandSideBar.value = !isExpandSideBar.value;

  setTimeout(() => {
    window.dispatchEvent(new Event('resize'));
  }, 300);
}
</script>

<style scoped>
.nav-bar {
  position: fixed;
  top: 0;
  right: 0;
  z-index: 999;
  left: 64px;
  width: calc(100% - 64px);
  height: 50px;
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  align-items: center;
  transition: left 0.3s cubic-bezier(0.2, 0, 0, 1), width 0.3s cubic-bezier(0.2, 0, 0, 1);
}

.nav-bar.isExpandSideBar {
  left: 220px;
  width: calc(100% - 220px);
}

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

.breadcrumb-container {
  flex: 1;
  margin-left: 10px;
  display: flex;
  align-items: center;
}

.right-menu {
  margin-right: 20px;
  display: flex;
  align-items: center;
}
</style>
