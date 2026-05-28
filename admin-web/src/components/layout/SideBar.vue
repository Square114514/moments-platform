<template>
  <div
    class="SideBar"
    :class="{ isExpandSideBar }"
  >
    <AppBrand />

    <DropDown
      nav="首页"
      :sub-nav="[
        { subNavName: '分析页', routeName: 'analysis' },
        { subNavName: '工作台', routeName: 'workplace' },
      ]"
      icon-type="HomeFilled"
    />
    <DropDown
      nav="权限管理"
      :sub-nav="[
        { subNavName: '用户管理', routeName: 'user' },
        { subNavName: '动态管理', routeName: 'blog' },
      ]"
      icon-type="Lock"
    />
  </div>
</template>

<script setup lang="ts">
import { inject, type Ref } from 'vue';
import DropDown from '@/components/common/DropDown.vue';
import AppBrand from './AppBrand.vue';
import { isExpandSideBarKey } from '@/types/injection-keys';

const isExpandSideBar = inject<Ref<boolean>>(isExpandSideBarKey);
if (!isExpandSideBar) {
  throw new Error('SideBar 需要在提供 isExpandSideBar 的组件树下使用');
}
</script>

<style scoped>
.SideBar.isExpandSideBar {
  width: 200px !important;
}

.SideBar {
  width: 64px;
  background-color: #18222c;
  height: 100%;
  position: fixed;
  top: 0;
  z-index: 100;
}
</style>
