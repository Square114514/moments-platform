<template>
  <view class="comment-module">
    <input
      class="comment-input"
      placeholder="请输入"
    >
    <button class="comment-button">
      评论
    </button>
  </view>
</template>

<script>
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
	padding-bottom: 10px; /* 作为基础 padding */
	padding-bottom: calc(10px + constant(safe-area-inset-bottom)); 
	padding-bottom: calc(10px + env(safe-area-inset-bottom));   
	background-color: #ffffff; /* 确保评论框有背景色 */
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
