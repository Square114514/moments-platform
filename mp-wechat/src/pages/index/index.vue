<template>
  <view class="home">
    <view
      class="user-card"
      @click="toProfile"
    >
      <view class="background">
        <view class="ring" />
      </view>
      <view class="user-info">
        <view
          v-if="isLoggin"
          class="logged-in"
        >
          <text class="user-name">
            {{ userStore.userInfo?.nickname }}
          </text>
          <text class="user-id">
            账号：{{ userStore.userInfo?.account }}
          </text>
        </view>
        <view
          v-if="!isLoggin"
          class="guest"
        >
          登录享有更多功能!
        </view>
      </view>
    </view>

    <view 
      class="waterfall"
    >
      <view class="column">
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
      v-if="!!userStore.token"
      class="toPost"
      @click="goToPost"
    >
      <uni-icons
        type="plusempty"
        size="30"
        color="#fff"
      />
    </view>
  </view>
  <TabBar @tab-change="onTabChange" />
</template>

<script setup>
import { nextTick, ref, computed } from 'vue';
import { onReachBottom, onShow } from '@dcloudio/uni-app';
import TabBar from '../../components/TabBar.vue';
import postCard from './postCard.vue';
import { get } from '../../utils/api-utils/request.js';
import { useUserStore } from '../../store/user.js';
import { useNavStore } from '../../store/nav.js';

const navStore = useNavStore();
const userStore = useUserStore();
let isLoggin = computed(() => {
  return !!userStore.token;
}); 
let leftColumn = ref([]);
let rightColumn = ref([]);
let leftHeight = 0;
let rightHeight = 0;
const measureList = ref([]);
const isLoading = ref(false);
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
    const responseBody = await get('api/blogs', {
      params: {
        page: page,
        size: pageSize,
        sort: 'time',
      },
    });
    if (responseBody && responseBody.code === 0) {
      let rawList = responseBody.data.blogList;

      if (rawList.length === 0) {
        hasMore.value = false;
        return [];
      }
            
      const newItems = rawList.map(item => ({
        uniqueId: generateUniqueId(),
        postId: item.blogId, 
        authorName: item.author.nickname,
        avatarUrl: item.author.avatar? item.author.avatar : '../../static/default-avatar.png',
        text: item.content,
        images: (item.images || []).map(img => {
          return 'http://localhost:8080/uploads/' + img;
        }), 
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
  if(isLoading.value) return;
  isLoading.value = true;
  const newList = await fetchData();
  if ( newList && newList.length > 0) {
    await appendToWaterfall(newList);
  }
  isLoading.value = false;
};  

onShow(() => {
  if(leftColumn.value.length === 0 && rightColumn.value.length === 0){
    loadData();
  }
});

onReachBottom(() => {
  if (hasMore.value) {
    loadData();
  }
});
function goToPost(){
  navStore.setFromPage('/pages/index/index');
  uni.switchTab({
    url: '/pages/post/post',
  });
}

function toProfile(){
  uni.switchTab({
    url:'/pages/profile/profile',
  });
}

const onTabChange = async (e) => {
  if(e.type === 'refresh' && e.item.pagePath === '/pages/index/index'){
    if(isLoading.value) return;
    // 重置分页
    page = 1;
    hasMore.value = true;
    leftColumn.value = [];
    rightColumn.value = [];
    leftHeight = 0;
    rightHeight = 0;
    uni.pageScrollTo({
      scrollTop: 0,
      duration: 300,
    });
    uni.showLoading({
      title: '正在刷新...',
    });
    await loadData();
    uni.hideLoading();
    uni.showToast({
      title: '刷新完成',
      duration: 1000,
    });
  }
};
</script>

<style scoped>
	.home {
		padding: 0 4px;
		padding-bottom: 75px;
		background-color: #fcfcfc;
	}

	.user-card {
		height: 222px;
		border-radius: 0px 0px 8px 8px;
		background-color: #fff;
    box-shadow: 0 2px 6px rgba(0,0,0,0.04);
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
		gap: 4px;
		background-color: #fcfcfc;
		margin-top: 4px;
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
    position: fixed;
    right: 22px;
    bottom: 100px;
    width: 64px;
    height: 64px;
    border-radius: 50%;
    background: linear-gradient(120deg, #73c1ff, #66ccff);
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 10px 24px rgba(102, 204, 255, 0);
	}
</style>
