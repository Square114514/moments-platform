<template>
  <view class="layout">
    <!-- 页面内容 -->
    <view 
      class="content" 
      :style="{ paddingBottom: '100rpx' }"
    >
      <slot />
    </view>
    
    <!-- 底部导航 -->
    <NavBar 
      ref="navBarRef"
      :tab-list="finalTabList"
      @special-action="onSpecialAction"
      @tab-change="ontabchange"
    />
  </view>
</template>

<script setup>
import { ref, computed } from 'vue';
import NavBar from './NavBar.vue';

const props = defineProps({
  tabList: {
    type: Array,
    default: null,
  },
});

const navBarRef = ref(null);

const defaultTabs = [
  { pagePath: '/pages/index/index', icon: 'home', text: '首页' },
  { isSpecial: true, icon: 'plus', text: '发布' },
  { pagePath: '/pages/message/message', icon: 'chat', text: '消息', badge: 0 },
  { pagePath: '/pages/profile/profile', icon: 'person', text: '我的' },
];

const finalTabList = computed(() => {
  return props.tabList || defaultTabs;
});

const onTabChange = (data) => {
  // 标签切换处理
};

const onSpecialAction = (item) => {
  if (item.text === '发布') {
    uni.navigateTo({ url: '/pages/post/post' });
  }
};

const updateBadge = (pagePath, count) => {
  navBarRef.value?.updateBadge(pagePath, count);
};
  
defineExpose({ updateBadge });
</script>

<style scoped>
.layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.content {
  flex: 1;
  overflow: hidden;
}
</style>
