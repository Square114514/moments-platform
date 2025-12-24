<template>
  <userInfo
    v-if="!!userStore.token"
    ref="userInfoRef"
  />
  <login v-else />
  <TabBar @tab-change="onTabChange" />
</template>

<script setup>
import { ref } from 'vue';
import { useUserStore } from '../../store/user';
import userInfo from './userInfo.vue';
import login from './login.vue';
import TabBar from '../../components/TabBar.vue';

const userStore = useUserStore();
const userInfoRef = ref(null);

const onTabChange = (payload) => {
  if (payload && payload.type === 'refresh') {
    userInfoRef.value?.refresh?.();
  }
};
</script>

<style>
</style>
