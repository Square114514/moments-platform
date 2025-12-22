<template>
  <view
    class="nav-bar"
    :class="[customClass, { 'no-border': noBorder }]"
  >
    <!-- 左侧 -->
    <view class="nav-left">
      <slot name="left">
        <view
          v-if="showBack"
          class="nav-icon"
          @click="handleBack"
        >
          <uni-icons
            :type="backIconType"
            size="22"
            :color="backIconColor"
          />
        </view>
        <view
          v-else-if="leftIcon"
          class="nav-icon"
          @click="handleLeftClick"
        >
          <uni-icons
            :type="leftIcon"
            size="22"
            :color="leftIconColor"
          />
        </view>
        <view
          v-else
          class="nav-space"
        />
      </slot>
    </view>

    <!-- 中间标题 -->
    <text
      class="nav-title"
      :class="{ 'nav-title-centered': showBack || leftIcon }"
    >
      {{ title }}
    </text>

    <!-- 右侧 -->
    <view class="nav-right">
      <slot name="right">
        <view
          v-if="rightActions && rightActions.length > 0"
          class="nav-actions"
        >
          <view
            v-for="(action, index) in rightActions"
            :key="index"
            class="nav-action-item"
            @click="handleActionClick(action)"
          >
            <uni-icons
              v-if="action.icon"
              :type="action.icon"
              :size="action.size || 20"
              :color="action.color || '#111'"
            />
            <view
              v-if="action.custom"
              class="custom-action"
            >
              <slot :name="`action-${index}`" />
            </view>
          </view>
        </view>
        <view
          v-else
          class="nav-space"
        />
      </slot>
    </view>
  </view>
</template>

<script setup>
import { useNavStore } from '@/store/nav';

const props = defineProps({
  title: {
    type: String,
    required: true,
  },
  showBack: {
    type: Boolean,
    default: false,
  },
  backIconType: {
    type: String,
    default: 'back',
  },
  backIconColor: {
    type: String,
    default: '#111',
  },
  leftIcon: {
    type: String,
    default: '',
  },
  leftIconColor: {
    type: String,
    default: '#111',
  },
  rightActions: {
    type: Array,
    default: () => [],
  },
  noBorder: {
    type: Boolean,
    default: false,
  },
  customClass: {
    type: String,
    default: '',
  },
});

const emit = defineEmits(['back', 'left-click', 'action-click']);

const navStore = useNavStore();

const handleBack = () => {
  emit('back');
  // 如果外部没有处理back事件，则执行默认返回逻辑
  // 注意：如果外部监听了@back事件，应该阻止默认行为
};

const handleLeftClick = () => {
  emit('left-click');
};

const handleActionClick = (action) => {
  emit('action-click', action);
  if (action.onClick) {
    action.onClick();
  }
};
</script>

<style scoped>
.nav-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: #fff;
  position: relative;
}

.nav-bar.no-border {
  border-bottom: none;
}

.nav-left,
.nav-right {
  flex-shrink: 0;
  display: flex;
  align-items: center;
}

.nav-icon {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.nav-space {
  width: 40px;
  flex-shrink: 0;
}

.nav-title {
  font-size: 18px;
  font-weight: 600;
  color: #111;
  flex: 1;
  text-align: center;
}

.nav-title-centered {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  width: auto;
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.nav-action-item {
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.custom-action {
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>

