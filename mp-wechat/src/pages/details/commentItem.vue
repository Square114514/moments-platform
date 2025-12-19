<template>
  <view class="comment">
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
import { defineProps } from 'vue';
const props = defineProps({
  data:{
    type: Object,
    default: () => ({}),
  },
});
</script>

<style scoped>
.comment{
	padding: 9px 16px;	
	display: flex;
	gap: 9px;
	border: solid #e5e7eb;
	border-width: 0 0 1px 0;
}
.user-avatar,.avatar{
	width: 40px;
	height: 40px;
}
.avatar{
	border-radius: 50%;
}
.comment-date{
	margin-left: 8px;
	font-size: 12px;
	color: #94a3b8;
	font-weight: 400;
}
.basic-info{
	font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif, "Apple Color Emoji", "Segoe UI Emoji", "Segoe UI Symbol";;
}
.info{
	display: flex;
	flex-direction: column;
	gap:2px;
}
.comment-content{
	font-weight: 400;
	color: #000;
	font-size: 14px;
	line-height: 1.65;
	word-wrap: break-word;
}
.user-nickname{
	font-weight: 600;
	color: #1a1a1a;
	font-size: 15px;
	line-height: 1.5;
}
</style>
