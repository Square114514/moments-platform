<template>
  <view class="tab-bar">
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
        <view 
          v-else 
          class="normal-item"
        >
          <view class="icon-wrapper">
            <uni-icons 
              :type="item.icon" 
              size="24" 
              :color="currentPage === item.pagePath ? '#66CCFF' : '#666'" 
            />
          </view>
          <text class="tab-text">
            {{ item.text }}
          </text>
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
import { onShow } from '@dcloudio/uni-app';
import { ref, onMounted } from 'vue';
import { useUserStore } from '@/store/user';
import { useNavStore } from '../store/nav';
import { goToUserProfile } from '@/utils/navigation.js';

const navStore = useNavStore();
const userStore = useUserStore();

// 要添加按钮在这增加即可
const tabList = ref([
  {
    pagePath: '/pages/index/index',
    icon: 'home',
    text: '首页',
  },
  {
    isSpecial: true,
    pagePath:'/pages/post/post',
    icon: 'plusempty',
    text: '',
  },
  {
    pagePath: '/pages/profile/profile',
    icon: 'person',
    text: '我的',
  },
]);

const emit = defineEmits(['tabChange', 'specialAction']);
const currentPage = ref('');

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
    if (!userStore.token) {
      // 未登录时点击中央按钮，跳到当前登录用户主页（并清理访客缓存）
      goToUserProfile();
      return;
    } else {
      uni.switchTab({
        url: '/pages/post/post',
      });
      emit('specialAction', item);
      return;
    }
  }

  // 点击「我的」tab：始终回到自己的主页，并清理访客模式
  if (item.pagePath === '/pages/profile/profile') {
    goToUserProfile();
    return;
  }

  if (item.pagePath === currentPage.value) {
    emit('tabChange', { type: 'refresh', item, index });
    return;
  }

  uni.switchTab({
    url: item.pagePath,
  });
};

const updateBadge = (pagePath, count) => {
  const tab = tabList.value.find(item => item.pagePath === pagePath);
  if (tab) {
    tab.badge = count;
  }
};

onShow(() => {
  updateCurrentPage();
});
defineExpose({ updateBadge, updateCurrentPage });
</script>

<style scoped>
.tab-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #f5f5f5;
  z-index: 999;
  height: 50px;
  
  /* 安全区域 */
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}

.tabbar-content {
  display: flex;
  height: 100%;
  align-items: center;
  justify-content: space-around;
  position: relative;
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

/* 特殊按钮 */
.tabbar-item.special-item {
  flex: 0 0 auto;
  width: auto;
  position: relative;
  z-index: 10;
}

.normal-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  width: 100%;
  height: 100%;
  position: relative;
}

.icon-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}


.tab-text {
  font-size: 12px;
  color: #666;
  line-height: 1;
}

.tabbar-item.active .tab-text {
  color: #66CCFF;
  font-weight: 500;
}

/* 特殊按钮样式 */
.special-btn {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: #66CCFF;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: -7px;
  box-shadow: 0 2px 8px rgba(102, 204, 255, 0.4);
}

/* 徽章样式 */
.tab-badge {
  position: absolute;
  top: 10rpx;
  right: 50%;
  transform: translateX(120%);
}
</style>
