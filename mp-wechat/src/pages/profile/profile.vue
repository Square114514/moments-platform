<template>
  <userInfo v-if="!!userStore.token" />
  <login v-else />
  <TarBar />
</template>

<script setup>
import { useUserStore } from '../../store/user';
import userInfo from './userInfo.vue';
import login from './login.vue';
import TarBar from '../../components/TabBar.vue';

const userStore = useUserStore();
</script>

<style>
</style>
