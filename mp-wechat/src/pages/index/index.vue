<template>
  <view class="home">
    <view class="user-card">
      <view class="background">
        <view class="ring" />
      </view>
      <view class="user-info">
        <text class="user-name">
          {{ me.nickname }}
        </text>
        <text class="user-id">
          微信号：{{ me.account }}
        </text>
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
  </view>
  <TabBar />
</template>

<script setup>
import { nextTick, onMounted, reactive, ref } from 'vue';
import { onReachBottom } from '@dcloudio/uni-app';
import TabBar from '../../components/TabBar.vue';
import postCard from './postCard.vue';
import { get } from '../../utils/api-utils/request.js';
// --- 状态定义 ---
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
const getMe = async () => {
	return new Promise((resolve) => {
		uni.request({
			url: "https://m1.apifoxmock.com/m1/7464482-7220060-default/api/user/me",
			method: 'GET',
			success: (res) => {
				if (res.statusCode === 200){
					Object.assign(me, res.data.data);
				}
			}
		})
	})
}

const fetchData = async () => {
  if (!hasMore.value) return [];
	
  return new Promise((resolve) => {
    uni.request({
      url: 'https://m1.apifoxmock.com/m1/7464482-7220060-default/api/blogs?size=10',
      method: 'GET',
      data: {
        page: page,
        pageSize: pageSize,
      },
      success: (res) => {
        if (res.statusCode === 200) {
          let rawList = [];
          const responseBody = res.data;
	
          if (responseBody && responseBody.data && Array.isArray(responseBody.data.blogList)) {
            rawList = responseBody.data.blogList;
          } else {
            if (Array.isArray(responseBody)) rawList = responseBody;
            else if (responseBody.data && Array.isArray(responseBody.data)) rawList = responseBody.data;
          }
          if (rawList.length === 0) {
            hasMore.value = false;
            resolve([]);
            return;
          }
	
          //把后端字段转成 PostCard 组件需要的字段
          const newItems = rawList.map(item => ({
            // 必须字段：用于瀑布流逻辑
            uniqueId: generateUniqueId(),
								
            postId: item.blogId,              
            authorName: item.author.nickname,
            avatarUrl: item.author.avatar,    
            text: item.content,               
            images: item.images || [],        
            date: item.publishTime,
            commentCount: item.commentCount,
            publishTime: item.publishTime,
          }));
	
          page++;
          resolve(newItems);
        } else {
          console.error('服务器返回错误:', res.statusCode);
          resolve([]);
        }
      },
      fail: (err) => {
        console.error('网络请求失败:', err);
        resolve([]);
      },
    });
  });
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
	getMe();
});

onReachBottom(() => {
  if (hasMore.value) {
    loadData();
  }
});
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
</style>
