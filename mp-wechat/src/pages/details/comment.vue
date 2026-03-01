<!-- 
  * @FileDescription: 小程序发送评论组件
  * @Author: 陈思宇
  * @Date: 2025-11-27 11:30:00
  * @LastEditors: 陈思宇
  * @LastEditTime: 2026-02-03 16:54:00
-->
<template>
  <view class="comment-module">
    <input
      v-model="myComment"
      class="comment-input"
      :placeholder="props.placeholder || '说点好听的吧...'"
      placeholder-class="comment-placeholder"
      :cursor-spacing="20"
    >
    <button
      class="comment-button"
      :class="{ 'active': myComment.trim().length > 0 }"
      @click="submitComment"
    >
      评论
    </button>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { post } from '../../utils/api-utils/request.js';
const myComment = ref('');
const emit = defineEmits(['comment']);

/**
 * 组件属性
 * @prop {number} blogId - 文章ID
 * @prop {number} parentId - 被回复的评论ID（0 表示直接评论帖子）
 * @prop {string} placeholder - 输入框占位文案（支持回复模式）
 */
const props = defineProps({
  blogId: {
    type: Number,
    required: true,
  },
  parentId: {
    type: Number,
    default: 0,
  },
  placeholder: {
    type: String,
    default: '说点好听的吧...',
  },
});

defineExpose({
  clear() {
    myComment.value = '';
  },
});

/**
 * 提交评论
 */
async function submitComment() {
  if (myComment.value.trim() === '') {
    uni.showToast({
      title: '评论内容不能为空',
      icon: 'none',
    });
    return;
  }

  try {
    const responseBody = await post(`/api/blogs/${props.blogId}/comments`, {
      content: myComment.value,
      parentId: props.parentId || 0,
    });

    if (responseBody && responseBody.code === 0 && responseBody.data) {
      emit('comment', responseBody.data);

      myComment.value = '';

      uni.showToast({ title: '评论成功', icon: 'success' });
    } else {
      uni.showToast({ title: '评论失败', icon: 'none' });
    }
  } catch (error) {
    console.error('发布评论失败:', error);
    uni.showToast({ title: '评论失败', icon: 'none' });
  }
}
</script>

<style>
.comment-module {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 16px;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #ffffff;
  border-top: 1rpx solid #f1f5f9;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.04);
  padding-bottom: calc(10px + env(safe-area-inset-bottom));
  z-index: 999;
}
.comment-input {
  flex: 1; 
  height: 38px;
  background-color: #f5f7fb; 
  border-radius: 20px; 
  padding: 0 16px;
  font-size: 28rpx;
  color: #1e293b;
  border: none; 
}
.comment-placeholder {
  font-size: 28rpx;
  color: #94a3b8;
}
.comment-button {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 60px;
  height: 34px;
  font-size: 28rpx;
  font-weight: 600;
  color: #94a3b8;
  background-color: transparent;
  padding: 0;
  margin: 0;
  line-height: 1;
  transition: all 0.3s;
}
.comment-button::after {
  border: none;
}
.comment-button.active {
  color: #38bdf8; 
}
.comment-button:active {
  transform: scale(0.9);
  opacity: 0.8;
}
</style>
