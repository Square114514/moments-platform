<!-- 
  * @FileDescription: 小程序单个评论项组件
  * @Author: 陈思宇
  * @Date: 2025-11-27 11:30:00
  * @LastEditors: 陈思宇
  * @LastEditTime: 2026-02-03 16:43:00
-->
<template>
  <view
    class="comment"
    @click="handleClick"
  >
    <view class="user-avatar">
      <img
        class="avatar"
        :src="props.data.authorAvatar"
      >
    </view>
    <view class="info">
      <view class="basic-info">
        <text class="user-nickname">
          {{ props.data.authorName }}
        </text>
        <text class="comment-date">
          {{ props.data.commentTime }}
        </text>
      </view>
      <text class="comment-content">
        {{ props.data.content }}
      </text>
    </view>
  </view>
</template>

<script setup>
import { defineProps, defineEmits } from 'vue';
import { useUserStore } from '@/store/user'; 

/**
 * 评论项组件
 * @props {Object} data - 评论数据对象
 * @props {number} data.commentId - 评论ID
 * @props {string} data.authorName - 作者昵称
 * @props {string} data.authorAvatar - 作者头像URL
 * @props {string} data.content - 评论内容
 * @props {string} data.commentTime - 评论时间
 */
const props = defineProps({
  data: {
    type: Object,
    default: () => ({}),
  },
});

const emit = defineEmits(['delete']);

const userStore = useUserStore();

/**
 * 处理点击事件，显示操作菜单
 */
const handleClick = () => {
  const currentUserId = userStore.userInfo?.userId ? String(userStore.userInfo.userId) : null;
  const authorId = props.data.authorId ? String(props.data.authorId) : null;

  if (currentUserId && authorId && currentUserId === authorId) {
    uni.showActionSheet({
      itemList: ['删除'],
      itemColor: '#ff0000', 
      success: (res) => {
        if (res.tapIndex === 0) {
          handleDeleteConfirm();
        }
      },
      fail: (res) => {
        console.log(res.errMsg);
      },
    });
  }
};

/**
 * 处理删除确认
 */
const handleDeleteConfirm = () => {
  uni.showModal({
    title: '提示',
    content: '确定要删除这条评论吗？',
    success: (res) => {
      if (res.confirm) {
        emit('delete',props.data.commentId);
      }
    },
  });
};
</script>

<style scoped>
.comment {
  padding: 9px 16px;
  display: flex;
  gap: 9px;
  border: solid #e5e7eb;
  border-width: 0 0 1px 0;
}
.comment:active {
  background-color: #f9fafb;
}

.user-avatar, .avatar {
  width: 40px;
  height: 40px;
}

.avatar {
  border-radius: 50%;
}

.comment-date {
  margin-left: 8px;
  font-size: 12px;
  color: #94a3b8;
  font-weight: 400;
}

.basic-info {
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}

.info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  flex: 1; 
}

.comment-content {
  font-weight: 400;
  color: #000;
  font-size: 14px;
  line-height: 1.65;
  word-wrap: break-word;
}

.user-nickname {
  font-weight: 600;
  color: #1a1a1a;
  font-size: 15px;
  line-height: 1.5;
}
</style>
