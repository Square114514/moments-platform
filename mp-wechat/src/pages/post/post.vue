<template>
  <view class="page">
    <view class="nav">
      <view
        class="nav-icon"
        @click="handleBack"
      >
        <uni-icons
          type="back"
          size="22"
          color="#111"
        />
      </view>
      <text class="nav-title">
        发布动态
      </text>
      <view class="nav-actions">
        <uni-icons
          type="more"
          size="20"
          color="#111"
        />
        <view class="scope-dot" />
      </view>
    </view>

    <view class="editor">
      <textarea
        v-model="content"
        class="content-input"
        :maxlength="MAX_LEN"
        placeholder="说点什么..."
        placeholder-class="placeholder"
        @input="onContentInput"
      />
      <view class="counter">
        已输入 {{ textCount }} / {{ MAX_LEN }}字
      </view>
    </view>

    <view class="album">
      <view
        class="add-card"
        @click="chooseImages"
      >
        <view class="plus">
          <uni-icons
            type="plusempty"
            size="34"
            color="#8c95a3"
          />
        </view>
        <view
          v-if="images.length"
          class="badge"
        >
          {{ images.length }}
        </view>
      </view>
      <view class="thumb-list">
        <view
          v-for="(img, idx) in images"
          :key="img.localPath || img.remoteUrl || idx"
          class="thumb-item"
        >
          <image
            class="thumb-img"
            :src="img.localPath || img.remoteUrl"
            mode="aspectFill"
          />
          <view
            class="thumb-close"
            @click.stop="removeImage(idx)"
          >
            <uni-icons
              type="closeempty"
              size="16"
              color="#fff"
            />
          </view>
        </view>
      </view>
    </view>

    <view class="bottom-bar">
      <button
        class="publish-btn"
        :disabled="!canSubmit"
        @click="handlePublish"
      >
        <uni-icons
          type="paperplane"
          size="18"
          color="#fff"
        />
        <text class="btn-text">
          发表
        </text>
      </button>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue';
import { post } from '@/utils/api-utils/request';
import { getToken } from '@/utils/storage';
import { useNavStore } from '@/store/nav.js';

const navStore = useNavStore();
const MAX_LEN = 233;
const API_BASE = (import.meta.env.VITE_API_BASE_URL || '/api').replace(/\/$/, '');

const content = ref('');
const images = ref([]);
const submitting = ref(false);

const textCount = computed(() => Math.min(content.value.length, MAX_LEN));
const canSubmit = computed(() => {
  return !submitting.value && (content.value.trim().length > 0 || images.value.length > 0);
});

const onContentInput = () => {
  if (content.value.length > MAX_LEN) {
    content.value = content.value.slice(0, MAX_LEN);
  }
};

const handleBack = () => {
  navStore.myHandleBack();
};

const ensureLogin = () => {
  const token = getToken();
  if (!token) {
    uni.showToast({ title: '请先登录', icon: 'none' });
    setTimeout(() => {
      uni.navigateTo({ url: '/pages/login/login' });
    }, 600);
    return false;
  }
  return true;
};

const chooseImages = () => {
  if (!ensureLogin()) return;

  const remain = 9 - images.value.length;
  if (remain <= 0) {
    uni.showToast({ title: '最多选择9张图片', icon: 'none' });
    return;
  }

  uni.chooseImage({
    count: remain,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      const list = (res.tempFilePaths || []).map((path) => ({
        localPath: path,
        remoteUrl: '',
      }));
      images.value = images.value.concat(list);
    },
  });
};

const removeImage = (idx) => {
  images.value.splice(idx, 1);
};

const uploadAllImages = async () => {
  const token = getToken();
  const headers = token ? { Authorization: `Bearer ${token}` } : {};
  const uploadUrl = `${API_BASE}/upload/image`;

  const tasks = images.value.map((img, index) => {
    if (img.remoteUrl) return Promise.resolve(img.remoteUrl);

    return new Promise((resolve, reject) => {
      uni.uploadFile({
        url: uploadUrl,
        filePath: img.localPath,
        name: 'file',
        header: headers,
        success: (res) => {
          try {
            const data = JSON.parse(res.data || '{}');
            if (data.code === 0 && data.data?.imageURL) {
              images.value[index].remoteUrl = data.data.imageURL;
              resolve(data.data.imageURL);
            } else {
              reject(new Error(data.msg || '上传失败'));
            }
          } catch (_err) {
            console.error('上传响应解析失败', _err);
            reject(new Error('上传响应解析失败'));
          }
        },
        fail: (err) => reject(err),
      });
    });
  });

  return Promise.all(tasks);
};

const handlePublish = async () => {
  if (!ensureLogin()) return;
  if (!canSubmit.value) {
    uni.showToast({ title: '写点内容或选择图片', icon: 'none' });
    return;
  }

  submitting.value = true;
  uni.showLoading({ title: '发布中...' });
  try {
    const imageUrls = await uploadAllImages();
    const resp = await post('/api/blogs', {
      content: content.value.trim(),
      images: imageUrls,
    });

    if (resp.code === 0) {
      uni.showToast({ title: '发布成功', icon: 'success' });
      content.value = '';
      images.value = [];
      setTimeout(() => uni.navigateBack(), 800);
    } else {
      throw new Error(resp.msg || '发布失败');
    }
  } catch (err) {
    uni.showToast({ title: err?.message || '发布失败', icon: 'none' });
  } finally {
    uni.hideLoading();
    submitting.value = false;
  }
};
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #ffffff;
  padding: 16px 16px 90px;
  box-sizing: border-box;
}

.nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.nav-icon {
  width: 40px;
  height: 40px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fb;
}

.nav-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #0f172a;
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.scope-dot {
  width: 32px;
  height: 32px;
  border-radius: 16px;
  border: 1px solid #e5e7eb;
}

.editor {
  background: #f8fafc;
  border-radius: 12px;
  padding: 12px;
}

.content-input {
  width: 100%;
  min-height: 220px;
  font-size: 30rpx;
  line-height: 1.6;
  color: #0f172a;
}

.placeholder {
  color: #94a3b8;
}

.counter {
  text-align: right;
  color: #6b7280;
  font-size: 24rpx;
  margin-top: 8px;
}

.album {
  margin-top: 30px;
}

.add-card {
  width: 160rpx;
  height: 160rpx;
  border: 1px dashed #d1d5db;
  border-radius: 12px;
  background: #f8fafc;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.plus {
  display: flex;
  align-items: center;
  justify-content: center;
}

.badge {
  position: absolute;
  right: -8px;
  top: -8px;
  min-width: 32rpx;
  padding: 0 8rpx;
  height: 32rpx;
  border-radius: 16rpx;
  background: #facc15;
  color: #0f172a;
  font-size: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.12);
}

.thumb-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 14px;
}

.thumb-item {
  position: relative;
  width: 160rpx;
  height: 160rpx;
  border-radius: 12px;
  overflow: hidden;
  background: #f1f5f9;
}

.thumb-img {
  width: 100%;
  height: 100%;
}

.thumb-close {
  position: absolute;
  top: 6px;
  right: 6px;
  width: 36rpx;
  height: 36rpx;
  border-radius: 18rpx;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 10px 16px calc(env(safe-area-inset-bottom) + 10px);
  background: #fff;
  box-shadow: 0 -4px 12px rgba(0, 0, 0, 0.05);
}

.publish-btn {
  width: 100%;
  height: 90rpx;
  border-radius: 12rpx;
  background: linear-gradient(90deg, #73c1ff, #66ccff);
  color: #fff;
  font-size: 32rpx;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
}

.publish-btn:disabled {
  opacity: 0.6;
}

.btn-text {
  margin-left: 6rpx;
}
</style>
