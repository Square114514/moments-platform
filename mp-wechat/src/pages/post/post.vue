<template>
  <view class="post-container">
    <!-- 文字输入 -->
    <uni-easyinput
      v-model="content"
      type="textarea"
      placeholder="这一刻的想法…"
      auto-height
      :maxlength="500"
      class="content-input"
    />

    <!-- 图片选择 -->
    <view class="section-title">
      图片(最多9张)
    </view>
    <uni-file-picker
      v-model="images"
      :limit="9"
      file-mediatype="image"
      mode="grid"
      @select="onSelectImg"
      @delete="onDeleteImg"
    />

    <!-- 功能列表（可点击） -->
    <uni-list>
      <uni-list-item
        title="可见范围"
        clickable
        :right-text="visibilityOptions[visibilityIndex]"
        @click="openVisibility"
      />
      <uni-list-item
        title="可见天数"
        clickable
        :right-text="daysOptions[daysIndex]"
        @click="openDays"
      />
      <uni-list-item
        title="话题标签"
        clickable
        :right-text="tags.length ? tags.join(' ') : '未添加'"
        @click="openTag"
      />
    </uni-list>

    <!-- 标签预览 -->
    <view 
      v-if="tags.length" 
      class="tag-wrap"
    >
      <uni-tag
        v-for="(tag, i) in tags"
        :key="tag + i"
        :text="tag"
        type="primary"
        inverted
        closable
        @close="removeTag(i)"
      />
    </view>

    <!-- 操作按钮 -->
    <view class="btn-wrap">
      <button 
        class="btn draft" 
        @click="handleSaveDraft"
      >
        保存草稿
      </button>
      <button 
        class="btn publish" 
        @click="handlePublish"
      >
        发布动态
      </button>
    </view>

    <!-- 可见范围 Popup -->
    <uni-popup 
      ref="visibilityPopup" 
      type="bottom" 
      :mask-click="true"
    >
      <view class="popup-box">
        <view 
          class="popup-title" 
        >
          选择可见范围
        </view>
        <view
          v-for="(item, idx) in visibilityOptions"
          :key="idx"
          class="popup-item"
          :class="{ active: visibilityIndex === idx }"
          @click="selectVisibility(idx)"
        >
          {{ item }}
        </view>
        <view 
          class="popup-cancel" 
          @click="closeVisibilityPopup"
        >
          取消
        </view>
      </view>
    </uni-popup>

    <!-- 可见天数 Popup -->
    <uni-popup 
      ref="daysPopup" 
      type="bottom" 
      :mask-click="true"
    >
      <view class="popup-box">
        <view class="popup-title">
          选择可见天数
        </view>
        <view
          v-for="(d, idx) in daysOptions"
          :key="idx"
          class="popup-item"
          :class="{ active: daysIndex === idx }"
          @click="selectDays(idx)"
        >
          {{ d }}
        </view>
        <view 
          class="popup-cancel" 
          @click="closeDaysPopup"
        >
          取消
        </view>
      </view>
    </uni-popup>

    <!-- 添加标签 Popup -->
    <uni-popup 
      ref="tagPopup" 
      type="center" 
      :mask-click="true"
    >
      <view class="tag-popup">
        <view class="tag-popup-title">
          添加标签
        </view>
        <uni-easyinput
          v-model="newTag"
          placeholder="输入标签，例如：#校园生活"
          @confirm="addTag"
        />
        <view class="tag-actions">
          <button 
            class="tag-add-btn" 
            :disabled="!newTag.trim()"
            @click="addTag"
          >
            添加
          </button>
          <button 
            class="tag-cancel-btn" 
            @click="closeTagPopup"
          >
            取消
          </button>
        </view>
      </view>
    </uni-popup>
  </view>
</template>

<script setup>
import { ref } from 'vue';

/* 文本内容 */
const content = ref('');

/* 图片数组 */
const images = ref([]);

/* 可见范围 */
const visibilityOptions = ['公开', '仅好友', '部分可见', '不给谁看'];
const visibilityIndex = ref(0);
const visibilityPopup = ref(null);

/* 可见天数 */
const daysOptions = ['3天', '7天', '30天', '永久'];
const daysIndex = ref(3);
const daysPopup = ref(null);

/* 标签 */
const tags = ref([]);
const tagPopup = ref(null);
const newTag = ref('');

/* 事件处理：图片 */
const onSelectImg = (e) => {
  console.log('选择图片:', e);
};

const onDeleteImg = (e) => {
  console.log('删除图片:', e);
};

/* 打开 popup 的方法 */
const openVisibility = () => {
  visibilityPopup.value.open();
};

const openDays = () => {
  daysPopup.value.open();
};

const openTag = () => {
  tagPopup.value.open();
};

/* 关闭 popup 的方法 */
const closeVisibilityPopup = () => {
  visibilityPopup.value.close();
};

const closeDaysPopup = () => {
  daysPopup.value.close();
};

const closeTagPopup = () => {
  tagPopup.value.close();
  newTag.value = '';
};

/* popup 选择项的回调 */
const selectVisibility = (idx) => {
  visibilityIndex.value = idx;
  closeVisibilityPopup();
};

const selectDays = (idx) => {
  daysIndex.value = idx;
  closeDaysPopup();
};

/* 标签管理 */
const addTag = () => {
  const raw = (newTag.value || '').trim();
  if (!raw) return;
  
  // 以 # 开头为优先，如果用户没输 #，自动加
  const t = raw.startsWith('#') ? raw : '#' + raw;
  if (!tags.value.includes(t)) {
    tags.value.push(t);
  }
  newTag.value = '';
  closeTagPopup();
};

const removeTag = (index) => {
  tags.value.splice(index, 1);
};

/* 发布与保存草稿 */
const handlePublish = async () => {
  // 校验
  if (!content.value.trim() && images.value.length === 0) {
    uni.showToast({ title: '请输入内容或选择图片', icon: 'none' });
    return;
  }

  uni.showLoading({ title: '发布中...' });

  try {
    // 处理 images：将 file-picker 的 items 规范化为 url/path 数组
    const imageUrls = images.value.map((it) => {
      return it.url || it.path || it.preview || it.filePath || '';
    }).filter(Boolean);

    // 模拟发布成功
    setTimeout(() => {
      uni.hideLoading();
      uni.showToast({ title: '发布成功', icon: 'success' });
      
      // 清空表单
      content.value = '';
      images.value = [];
      tags.value = [];
      
      // 返回上一页
      setTimeout(() => {
        uni.navigateBack();
      }, 1500);
    }, 2000);
  } catch (err) {
    uni.hideLoading();
    uni.showToast({ title: '发布失败', icon: 'none' });
  }
};

const handleSaveDraft = () => {
  const draft = {
    content: content.value,
    images: images.value,
    visibility: visibilityOptions[visibilityIndex.value],
    visibleDays: daysIndex.value === 3 ? 0 : [3, 7, 30][daysIndex.value],
    tags: tags.value,
    savedAt: new Date().toISOString(),
  };
  
  // 本地存储草稿示例
  const listJson = uni.getStorageSync('local_drafts') || '[]';
  const list = JSON.parse(listJson);
  list.unshift(draft);
  uni.setStorageSync('local_drafts', JSON.stringify(list));
  uni.showToast({ title: '草稿已保存', icon: 'success' });
};
</script>

<style scoped>
.post-container {
  padding: 20rpx;
  background: #f7f7f8;
  min-height: 100vh;
}

.content-input {
  margin-bottom: 20rpx;
  background: #fff;
  border-radius: 12rpx;
}

.section-title {
  margin-top: 30rpx;
  margin-bottom: 10rpx;
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
}

.tag-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin: 20rpx 0;
  padding: 20rpx;
  background: #fff;
  border-radius: 12rpx;
}

.btn-wrap {
  display: flex;
  justify-content: flex-end;
  gap: 20rpx;
  margin-top: 40rpx;
  padding: 0 20rpx;
}

.btn {
  padding: 20rpx 40rpx;
  border-radius: 12rpx;
  font-size: 28rpx;
  border: none;
}

.btn.publish {
  background: #1a73e8;
  color: #fff;
}

.btn.draft {
  background: #999;
  color: #fff;
}

/* Popup 样式 */
.popup-box {
  background: #fff;
  border-radius: 24rpx 24rpx 0 0;
  padding-bottom: env(safe-area-inset-bottom);
}

.popup-title {
  padding: 30rpx 0;
  text-align: center;
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
  border-bottom: 1rpx solid #f0f0f0;
}

.popup-item {
  padding: 30rpx 0;
  text-align: center;
  border-bottom: 1rpx solid #f0f0f0;
  font-size: 30rpx;
  color: #333;
}

.popup-item.active {
  color: #1a73e8;
  font-weight: 500;
}

.popup-item:last-child {
  border-bottom: none;
}

.popup-cancel {
  padding: 30rpx 0;
  text-align: center;
  font-size: 30rpx;
  color: #666;
  background: #f8f8f8;
  margin-top: 20rpx;
}

/* 标签弹窗样式 */
.tag-popup {
  background: white;
  padding: 40rpx;
  width: 600rpx;
  border-radius: 20rpx;
  margin: 0 20rpx;
}

.tag-popup-title {
  font-size: 32rpx;
  font-weight: 600;
  text-align: center;
  margin-bottom: 30rpx;
  color: #333;
}

.tag-actions {
  display: flex;
  gap: 20rpx;
  margin-top: 30rpx;
}

.tag-add-btn {
  flex: 1;
  background: #1a73e8;
  color: white;
  padding: 20rpx 0;
  border-radius: 8rpx;
  font-size: 28rpx;
  border: none;
}

.tag-add-btn:disabled {
  background: #ccc;
}

.tag-cancel-btn {
  flex: 1;
  background: #f0f0f0;
  color: #333;
  padding: 20rpx 0;
  border-radius: 8rpx;
  font-size: 28rpx;
  border: none;
}
</style>
