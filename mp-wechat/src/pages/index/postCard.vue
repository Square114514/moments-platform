<template>
  <view class="post-card">
    <view class="post-author">
      <view>
        <img 
          class="post-author-avatar" 
          :src="props.data.avatarUrl"
        >
      </view>
      <view class="post-info">
        <text 
          class="post-author-name"
        >
          {{ props.data.authorName }}
        </text>
        <text class="post-date">
          {{ props.data.publishTime.slice(0,10) }}
        </text>
      </view>
    </view>
    <view
      class="post-content"
      @click="goToDetail(props.data.postId)"
    >
      <view class="post-text">
        {{ props.data.text }}
      </view>
      <view
        class="post-images"
        :class="gridClass"
      >
        <img
          v-for="(item, index) in props.data.images.slice(0,3)"
          :key="index"
          class="post-image"
          :src="item"
        >
        <view
          v-if="props.data.images.length>3"
          class="image-overlay"
        >
          +{{ props.data.images.length-3 }}
        </view>
      </view>
    </view>
    <view
      class="post-actions"
      @click="goToDetail(props.data.postId)"
    >
      <view class="post-comment">
        <uni-icons
          type="chat"
          size="20"
          color="#6b7280"
        />
        <text class="comment-number">
          {{ props.data.commentCount }}
        </text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { defineProps, computed } from 'vue';
const props=defineProps({
  data:{
    type:Object,
    default: () => ({}),
  },
});

const gridClass = computed(() => {
  const len = props.data?.images.length || 0;
	
	
  if (len ===1 || len === 2) return 'grid-2';
	
  return 'grid-3';
});

function goToDetail(id){
  const initialData = {
	        images: props.data.images,
	        text: props.data.text,
	        authorName: props.data.authorName,
    postDate: props.data.publishTime,
    authorAvatar: props.data.avatarUrl,
  };
  const dataString = encodeURIComponent(JSON.stringify(initialData));
  uni.navigateTo({
    url: `/pages/details/details?id=${id}&initialData=${dataString}`,
  });
} 
</script>

<style scoped>
.post-author{
	padding-top:11px;
	margin-left:11px;
	display: flex;
	gap: 9px;
}
.post-card{
	background-color: #fff;
	width: 100%;
	margin-bottom: 8px;
	border-radius: 8px;
	box-shadow: 1px 1px 5px rgba(0,0,0,0.3);

}
.post-author-avatar{
	width: 44px;
	height: 44px;
	border-radius: 50%;
}
.post-info{
	display: flex;
	flex-direction: column;
	gap: 2px;
}
.post-author-name{
	font-size: 16px;
	color: #1f2937;
	font-weight: bold;
}
.post-date{
	font-size: 12px;
	color: #6b7280;
}
.post-text{
	margin-top: 14px;
	padding: 0 11px 0 11px;
	font-size: 16px;
}
.grid-1 .post-image{
	width: 100%;
}
.grid-2 .post-image{
	width: calc((100% - 4px)/2);
}
.grid-3 .post-image{
	width: calc((100% - 8px)/3);
}
.post-images{
	margin-top: 11px;
	display: flex;
	gap: 4px;
	padding-left: 11px;
	flex-wrap: wrap;
	padding: 0 11px 0 11px;
	position: relative;
}
.post-image{
	border-radius: 6px;
	aspect-ratio: 1 / 1;
	height: auto;
}
.post-actions{
	padding: 0 11px;
	margin-top: 14px;
	display: flex;
	align-items: center;
	border-top: solid 1px #efefef;
	height: 45px;
}
.post-comment{
	display: flex;
	align-items: center;
	gap:4px;
}
.image-overlay{
	display: flex;
	justify-content: center;
	align-items: center;
	width: 10%;
	height: 30%;
	font-size: 12px;
	color:#fff;
	border-radius: 4px;
	background-color: rgba(0,0,0,0.5);
	position: absolute;
	top: 70%;
	transform: translateX(-50%) translateY(-50%);
	right: 10px;
}
</style>
