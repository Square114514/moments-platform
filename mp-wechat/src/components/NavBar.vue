<template>
  <view class="nav-bar">
    <view class="tabbar-content">
      <view
        v-for="(item, index) in tabList"
        :key="item.pagePath || item.text"
        class="tabbar-item"
        :class="{ 
          active: currentPage === item.pagePath,
          'special-item': item.isSpecial
        }"
        @click="handleTabClick(item, index)"
      >
        <!-- 特殊按钮 -->
        <view 
          v-if="item.isSpecial" 
          class="special-btn"
        >
          <uni-icons 
            :type="item.icon" 
            size="28" 
            color="#fff" 
          />
        </view>
        
        <!-- 普通项 -->
        <view v-else class="normal-item">
          <uni-icons 
            :type="item.icon" 
            size="24" 
            :color="currentPage === item.pagePath ? '#007AFF' : '#666'" 
          />
          <text class="tab-text">{{ item.text }}</text>
          <uni-badge 
            v-if="item.badge && item.badge > 0" 
            :text="item.badge > 99 ? '99+' : item.badge" 
            type="error" 
            size="small"
            class="tab-badge"
          />
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';

// 要添加按钮在这增加即可
const tabList = ref([
  {
    pagePath: '/pages/index/index',
    icon: 'home',
    text: '首页',
  },
  {
    pagePath: '/pages/message/message',
    icon: 'chat',
    text: '消息',
    badge: 0,
  },
  {
    pagePath: '/pages/profile/profile',
    icon: 'person',
    text: '我的',
  },
]);

const emit = defineEmits(['tabChange', 'specialAction']);
const currentPage = ref('');

// 计算普通导航项的数量（排除特殊按钮）
const normalTabCount = computed(() => {
  return tabList.value.filter(item => !item.isSpecial).length;
});

onMounted(() => {
  updateCurrentPage();
});

const updateCurrentPage = () => {
  const pages = getCurrentPages();
  if (pages.length > 0) {
    const current = pages[pages.length - 1];
    currentPage.value = '/' + current.route;
  }
};

const handleTabClick = (item, index) => {
  if (item.isSpecial) {
    uni.navigateTo({
      url: '/pages/post/post',
    });
    emit('specialAction', item);
    return;
  }

  if (item.pagePath === currentPage.value) {
    emit('tabChange', { type: 'refresh', item, index });
    return;
  }

  uni.navigateTo({
    url: item.pagePath,
    success: () => {
      currentPage.value = item.pagePath;
      emit('tabChange', { type: 'switch', item, index });
    },
  });
};

const updateBadge = (pagePath, count) => {
  const tab = tabList.value.find(item => item.pagePath === pagePath);
  if (tab) {
    tab.badge = count;
  }
};

defineExpose({ updateBadge, updateCurrentPage });
</script>

<style scoped>
.nav-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  border-top: 1rpx solid #f0f0f0;
  z-index: 999;
  height: 100rpx;
  /* 安全区域适配 */
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}

.tabbar-content {
  display: flex;
  height: 100%;
  align-items: center;
  justify-content: space-around;
}

.tabbar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  position: relative;
  flex: 1;
}

/* 特殊按钮项的特殊处理 */
.tabbar-item.special-item {
  flex: 0 0 auto;
  width: 120rpx;
}

.normal-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
  width: 100%;
  height: 100%;
}

.tab-text {
  font-size: 20rpx;
  color: #666;
  line-height: 1;
}

.tabbar-item.active .tab-text {
  color: #007AFF;
  font-weight: 500;
}

/* 特殊按钮样式 */
.special-btn {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #007AFF, #5E9EFF);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: -20rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 122, 255, 0.3);
}

/* 徽章样式 */
.tab-badge {
  position: absolute;
  top: 10rpx;
  right: 50%;
  transform: translateX(120%);
}

/* 激活状态指示器 */
.tabbar-item.active::before {
  content: '';
  position: absolute;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60rpx;
  height: 4rpx;
  background: #007AFF;
  border-radius: 0 0 4rpx 4rpx;
}

/* 特殊按钮不需要激活指示器 */
.tabbar-item.special-item.active::before {
  display: none;
}
</style>
