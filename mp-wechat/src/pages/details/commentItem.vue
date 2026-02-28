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
        :src="props.data.author?.avatar ? props.data.author.avatar : '../../static/default-avatar.png'"
      >
    </view>
    <view class="info">
      <view class="basic-info">
        <view class="basic-main">
          <text class="user-nickname">
            {{ props.data.author?.nickname }}
          </text>
          <text class="comment-date">
            {{ props.data.commentTime }}
          </text>
        </view>
        <text
          class="reply-btn"
          @click.stop="handleReplyClick"
        >
          回复
        </text>
      </view>
      <text class="comment-content">
        {{ props.data.content }}
      </text>

      <!-- 子回复预览（楼中楼） -->
      <view
        v-if="Array.isArray(props.data.replies) && props.data.replies.length > 0"
        class="reply-list"
      >
        <view
          v-for="reply in props.data.replies"
          :key="reply.commentId"
          class="reply-item"
        >
          <text class="reply-main">
            <text class="reply-author">
              {{ reply.author?.nickname }}
            </text>
            <text
              v-if="reply.replyToAuthor && reply.replyToAuthor.nickname"
              class="reply-to-author"
            >
              回复 {{ reply.replyToAuthor.nickname }}
            </text>
            <text class="reply-content">
              ：{{ reply.content }}
            </text>
          </text>
          <text class="reply-meta">
            <text class="reply-time">
              {{ reply.commentTime }}
            </text>
          </text>
        </view>

        <view
          v-if="Number(props.data.replyCount || 0) > props.data.replies.length"
          class="reply-more"
          @click.stop="handleLoadMoreReplies"
        >
          共 {{ props.data.replyCount }} 条回复，点击查看全部
        </view>
      </view>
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

const emit = defineEmits(['delete', 'reply', 'loadMoreReplies']);

const userStore = useUserStore();

/**
 * 处理点击事件，显示操作菜单
 */
const handleClick = () => {
  const currentUserId = userStore.userInfo?.userId ? String(userStore.userInfo.userId) : null;
  const authorId = props.data.author && props.data.author.userId
    ? String(props.data.author.userId)
    : null;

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
        console.error(res.errMsg);
      },
    });
  }
};

/**
 * 点击回复按钮
 */
const handleReplyClick = () => {
  emit('reply', props.data);
};

/**
 * 加载更多子回复（楼中楼）
 */
const handleLoadMoreReplies = () => {
  emit('loadMoreReplies', props.data);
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
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.basic-main {
  display: flex;
  align-items: baseline;
}

.reply-btn {
  font-size: 13px;
  color: #94a3b8;
}

.reply-btn:active {
  opacity: 0.7;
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

.reply-list {
  margin-top: 6px;
  padding: 6px 10px;
  border-radius: 6px;
  background-color: #f9fafb;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.reply-item {
  font-size: 13px;
  line-height: 1.5;
  color: #1f2933;
}

.reply-main {
  flex-wrap: wrap;
}

.reply-author {
  font-weight: 600;
  margin-right: 4px;
}

.reply-to-author {
  margin-right: 4px;
  color: #4b5563;
}

.reply-content {
  color: #111827;
}

.reply-meta {
  margin-top: 2px;
  font-size: 11px;
  color: #9ca3af;
}

.reply-time {
  margin-right: 8px;
}

.reply-more {
  margin-top: 4px;
  font-size: 12px;
  color: #3b82f6;
}

.reply-more:active {
  opacity: 0.7;
}
</style>
