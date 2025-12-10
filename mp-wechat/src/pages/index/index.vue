<template>
  <view class="home">
    <view class="user-card">
      <view class="background">
        <view class="ring" />
      </view>
      <view class="user-info">
				<view class="logged-in" v-if="isLoggin">
          <text class="user-name">
            {{ userStore.userInfo?.nickname }}
          </text>
          <text class="user-id">
            账号：{{ userStore.userInfo?.account }}
          </text>
				</view>
				<view class="guest" v-if="!isLoggin">
					登录享有更多功能!
				</view>
      </view>
    </view>

    <view 
      class="waterfall"
    >
      <view class="column">
        <postCard 
          :data="{
            uniqueId: generateUniqueId(),
            postId: 1, 
            authorName: '低调的黑客',
            avatarUrl: `https://i.pravatar.cc/150?img=${Math.floor(Math.random() * 70) + 1}`,
            text: '这是一个测试',
            images: item.images || [],
            commentCount: 100,
            publishTime: '2024-06-01',
          }" 
        />
        <postCard 
          v-for="(item) in leftColumn" 
          :key="item.uniqueId" 
          :data="item" 
        />
      </view>
      <view class="column">
        <postCard 
          v-for="(item) in rightColumn" 
          :key="item.uniqueId" 
          :data="item" 
        />
      </view>
    </view>

    <view style="position:absolute;left:-9999px;top:-9999px;opacity:0;pointer-events:none;">
      <postCard 
        v-for="item in measureList" 
        :id="'post-' + item.uniqueId" 
        :key="item.uniqueId" 
        :data="item" 
      />
    </view>

    <view class="bottom">
      我也是有底线的~
    </view>
    <view
      class="toPost"
      @click="goToPost"
      v-if="!!userStore.token"
    >
      <uni-icons
        type="plusempty"
        size="30"
        color="#fff"
      />
    </view>
  </view>
  <TabBar />
</template>

<script setup>
import { nextTick, onMounted, reactive, ref, computed } from 'vue';
import { onReachBottom } from '@dcloudio/uni-app';
import TabBar from '../../components/TabBar.vue';
import postCard from './postCard.vue';
import { get, post } from '../../utils/api-utils/request.js';
import { useUserStore } from '../../store/user.js';

const userStore = useUserStore();
let isLoggin = computed(() => {
	return !!userStore.token;
}) 
let is=true;
let leftColumn = ref([]);
let rightColumn = ref([]);
let leftHeight = 0;
let rightHeight = 0;
const measureList = ref([]);
let me=reactive({});
// 分页控制
let page = 1;
const pageSize = 10;
let hasMore = ref(true);

// 工具函数 
const generateUniqueId = () => {
  return Date.now() + Math.random().toString(36).substr(2, 9);
};

// 测量元素高度
const getRect = (selector) => {
  return new Promise((resolve) => {
    uni.createSelectorQuery().select(selector).boundingClientRect((data) => {
      resolve(data ? data.height : 0);
    }).exec();
  });
};

const fetchData = async () => {
  if (!hasMore.value) return [];
  try {
    const responseBody = await get('/api/blogs', {
      params: {
        page: page,
        size: pageSize,
        sort: 'time',
      },
    });

    if (responseBody && responseBody.code === 0) {
      let rawList = responseBody.blogList;

      if (rawList.length === 0) {
        hasMore.value = false;
        return [];
      }
            
      const newItems = rawList.map(item => ({
        uniqueId: generateUniqueId(),
        postId: item.blogId, 
        authorName: item.author.nickname,
        avatarUrl: item.author.avatar,
        text: item.content,
        images: item.images || [],
        commentCount: item.commentCount,
        publishTime: item.publishTime,
      }));
            
      page++;
      return newItems;
            
    } 
  } catch (error) {
    console.error('获取博客列表请求失败，返回空列表:', error.message);
    return [];
  }
};
// 将数据分配到左右两列
const appendToWaterfall = async (list) => {
  if (!list || list.length === 0) return;
  measureList.value = list;
  await nextTick();

  for (let i = 0; i < list.length; i++) {
    const item = list[i];
    const height = await getRect('#post-' + item.uniqueId);
    if (height === 0) continue;
    if (leftHeight <= rightHeight) {
      leftColumn.value.push(item);
      leftHeight += height;
    } else {
      rightColumn.value.push(item);
      rightHeight += height;
    }
  }
  measureList.value = [];
};

const loadData = async () => {
  const newList = await fetchData();
  if (newList.length > 0) {
    await appendToWaterfall(newList);
  }
};

onMounted(() => {
  loadData();
});

onReachBottom(() => {
  if (hasMore.value) {
    loadData();
  }
});
function goToPost(){
  uni.navigateTo({
    url:'/pages/post/post',
  });
}
</script>

<style scoped>
	.home {
		margin: 0 16px;
		padding-bottom: 75px;
		background-color: #fff;
	}

	.user-card {
		height: 222px;
		border-radius: 0px 0px 8px 8px;
		box-shadow: 1px 1px 10px rgba(0, 0, 0, 0.3);
		background-color: #fff;
	}
  .guest{
		font-size: 20px;
		font-weight: bold;
	}

	.background {
		height: 132px;
		background: linear-gradient(to right, #DCFCE7, #DBEAFE);
		position: relative;
	}

	.ring {
		position: absolute;
		width: 84px;
		height: 84px;
		border: 5px solid #fff;
		border-radius: 50%;
		bottom: 0;
		transform: translateY(30%);
		left: 18px;
	}

	.user-info {
		margin: 31px 0 0 18px;
	}

	.user-name,
	.user-id {
		display: block;
	}

	.user-name {
		color: #000;
		font-weight: bold;
		margin-bottom: 4px;
	}

	.waterfall {
		display: flex;
		gap: 8px;
		background-color: #fff;
		margin-top: 3px;
	}

	.column {
		flex: 1;
		min-width: 0;
	}

	.bottom {
		text-align: center;
		padding: 10px 0;
		color: #999;
		font-size: 12px;
	}
	.toPost{
    position:fixed;
		width: 60px;
		height: 60px;
		background-color: #66ccff;
    right:24px;
    bottom: 60px;
    border-radius: 50%;
    display: flex;
    justify-content: center;
    align-items: center;
    color:#fff;
	}
</style>
