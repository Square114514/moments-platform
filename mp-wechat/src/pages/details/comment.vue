<template>
  <view class="comment-module">
    <input
      class="comment-input"
      placeholder="请输入"
			v-model="myComment"
    >
    <button class="comment-button" @click="submitComment">
      评论
    </button>
  </view>
</template>

<script setup>
	import { ref } from 'vue';
	import { post } from '../../utils/api-utils/request.js';
	const myComment = ref('');
	const emit = defineEmits(['comment']);
	async function submitComment() {
  if (myComment.value.trim() === '') {
    uni.showToast({
      title: '评论内容不能为空',
      icon: 'none'
    });
    return;
  }

  const newComment = {
    commentId: Date.now(),
    authorName: '我',
    authorAvatar: '/static/default-avatar.png',
    content: myComment.value,
    commentTime: new Date().toLocaleString(),
  };

  try {
    // 发送到后端
    await post(`/api/blogs/${blogId}/comments`, {
      content: myComment.value,
      parentId: 0
    });

    // 成功后 emit 给父组件
    emit('comment', newComment);

    // 清空输入框
    myComment.value = '';

    uni.showToast({ title: '评论成功', icon: 'success' });
  } catch (error) {
    console.error('发布评论失败:', error);
    uni.showToast({ title: '评论失败', icon: 'none' });
  }
}

</script>

<style>
.comment-module{
	display: flex;
	gap: 4px;
	justify-content: center;
	margin: 0 5px;
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	padding-bottom: constant(safe-area-inset-bottom); 
	padding-bottom: env(safe-area-inset-bottom); 
	padding-bottom: 10px; 
	padding-bottom: calc(10px + constant(safe-area-inset-bottom)); 
	padding-bottom: calc(10px + env(safe-area-inset-bottom));   
	background-color: #ffffff; 
	z-index: 999;
}
.comment-input{
	border: solid 1px #efefef;
	width: calc(100vw - 80px);
	height: 30px;
	border-radius: 6px;
	box-sizing: border-box;
}
.comment-button{
	display: flex;
	align-items: center;
	justify-content: center;
	color:#fff;
	width: 66px;
	height: 30px;
	background-color: #66ccff;
	border-radius: 6px;
	box-sizing: border-box;
	font-size: 10px;
}
</style>
