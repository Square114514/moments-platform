<template>
  <SideBar />
  <div class="navbar-and-content">
    <NavBar :style="navBarStyle" />
    <router-view
      class="content"
      :style="contentStyle"
    />
  </div>
</template>

<script setup lang="ts">
import SideBar from './SideBar.vue';
import NavBar from './NavBar.vue';
import { provide, ref, computed } from 'vue';
import { isExpandSideBarKey } from '@/types/injection-keys';

const isExpandSideBar = ref(true);

provide(isExpandSideBarKey, isExpandSideBar);

const sideBarWidth = computed(() => (isExpandSideBar.value ? 200 : 64));

const contentStyle = computed(() => ({
  marginLeft: `${sideBarWidth.value}px`,
  width: `calc(100vw - ${sideBarWidth.value}px)`,
}));

const navBarStyle = computed(() => ({
  left: `${sideBarWidth.value}px`,
  width: `calc(100vw - ${sideBarWidth.value}px)`,
}));
</script>

<style scoped>
.navbar-and-content {
  flex: 1;
  height: 100vh;
}

.content {
  margin-top: 50px;
  overflow-y: auto;
  height: calc(100vh - 50px);
}
</style>
