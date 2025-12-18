<template>
  <view class="comment-module">
    <input
      v-model="myComment"
      class="comment-input"
      placeholder="请输入"
    >
    <button
      class="comment-button"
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
const props = defineProps({
  blogId: {
    type: Number,
    required: true,
  },
});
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
      parentId: 0,
    });
    let newComment = {};
    if(responseBody.code === 0){
      newComment = {
        commentId: responseBody.data.commentId,
        authorName: responseBody.data.author.nickname,
        authorAvatar: responseBody.data.author.avatar?responseBody.data.author.avatar:'../../static/default-avatar.png',
        content: responseBody.data.content,
        commentTime: responseBody.data.commentTime,
      };
    }      
    emit('comment', newComment);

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
