<template>
  <view class="page">
    <NavBar
      title="编辑资料"
      :show-back="true"
      back-icon-type="left"
      back-icon-color="#666"
      @back="handleBack"
    >
      <template #left>
        <view
          class="nav-icon"
          @click="handleBack"
        >
          <view class="back-icon-wrapper">
            <uni-icons
              type="left"
              size="20"
              color="#666"
            />
            <uni-icons
              type="flash"
              size="12"
              color="#66CCFF"
              class="flash-overlay"
            />
          </view>
        </view>
      </template>
    </NavBar>

    <view class="cover">
      <image
        class="cover-img"
        src="https://picsum.photos/800/260?blur=2"
        mode="aspectFill"
      />
    </view>

    <view class="profile-section">
      <view
        class="avatar-wrapper"
        @click="chooseAvatar"
      >
        <image
          v-if="form.avatar"
          class="avatar"
          :src="form.avatar"
          mode="aspectFill"
        />
        <view
          v-else
          class="avatar-placeholder"
        >
          <uni-icons
            type="compose"
            size="40"
            color="#666"
          />
        </view>
      </view>

      <view class="form-item">
        <text class="label">
          昵称
        </text>
        <input
          v-model="form.nickname"
          class="input"
          placeholder="请输入昵称"
          maxlength="30"
        >
      </view>

      <view class="form-item">
        <text class="label">
          个性签名
        </text>
        <textarea
          v-model="form.bio"
          class="input textarea"
          placeholder="修改个性签名"
          maxlength="100"
        />
      </view>

      <view class="form-item">
        <text class="label">
          性别
        </text>
        <picker
          mode="selector"
          :range="genderOptions"
          :value="form.gender"
          @change="onGenderChange"
        >
          <view class="select-field">
            <text class="select-text">
              {{ genderText }}
            </text>
            <uni-icons
              type="arrowdown"
              size="14"
              color="#999"
            />
          </view>
        </picker>
      </view>

      <view class="form-item">
        <text class="label">
          生日
        </text>
        <picker
          mode="date"
          :value="form.birthday"
          @change="onBirthdayChange"
        >
          <view class="date-field">
            {{ form.birthday || '请选择生日' }}
          </view>
        </picker>
      </view>
    </view>

    <view class="bottom-bar">
      <view
        class="action-btn cancel-btn"
        @click="handleBack"
      >
        <uni-icons
          type="flash"
          size="14"
          color="#66CCFF"
        />
        <text class="btn-text">
          取消
        </text>
      </view>
      <view
        class="action-btn save-btn"
        :class="{ disabled: saving }"
        @click="handleSave"
      >
        <uni-icons
          type="flash"
          size="14"
          color="#fff"
        />
        <text class="btn-text">
          保存
        </text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { put, get } from '@/utils/api-utils/request';
import { getToken } from '@/utils/storage';
import { useUserStore } from '@/store/user';
import NavBar from '@/components/NavBar.vue';

const API_BASE = (import.meta.env.VITE_MP_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '');

const userStore = useUserStore();
const form = ref({
  nickname: '',
  avatar: '',
  bio: '',
  gender: 0, // 0-未知，1-男，2-女
  birthday: '',
  birthdayYear: '',
  birthdayMonth: '',
  birthdayDay: '',
});
const saving = ref(false);
const genderOptions = ['未知', '男', '女'];

const genderText = computed(() => {
  return genderOptions[form.value.gender] || '未知';
});

onMounted(() => {
  loadUserInfo();
});

const loadUserInfo = async () => {
  try {
    const res = await get('/api/user/me');
    if (res.code === 0 && res.data) {
      form.value.nickname = res.data.nickname || '';
      form.value.avatar = res.data.avatar || '';
      form.value.bio = res.data.bio || '';
      form.value.gender = res.data.gender !== undefined ? res.data.gender : 0;
      if (res.data.birthday) {
        const date = new Date(res.data.birthday);
        form.value.birthdayYear = String(date.getFullYear());
        form.value.birthdayMonth = String(date.getMonth() + 1);
        form.value.birthdayDay = String(date.getDate());
        form.value.birthday = res.data.birthday;
      }
    }
  } catch (err) {
    console.error('加载用户信息失败', err);
  }
};

const chooseAvatar = () => {
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: async (res) => {
      const tempPath = res.tempFilePaths[0];
      form.value.avatar = tempPath; // show preview

      // 上传到服务器
      const token = getToken();
      const headers = token ? { Authorization: `Bearer ${token}` } : {};
      uni.showLoading({ title: '上传头像...' });
      uni.uploadFile({
        url: `${API_BASE}/api/upload/image`,
        filePath: tempPath,
        name: 'file',
        header: headers,
        success: (uploadRes) => {
          try {
            const data = JSON.parse(uploadRes.data || '{}');
            if (data.code === 0 && data.data) {
              if (data.data.imageURL) {
                form.value.avatar = data.data.imageURL;
              } else if (data.data.url) {
                form.value.avatar = data.data.url;
              }
            } else {
              uni.showToast({ title: data.msg || '上传失败', icon: 'none' });
            }
          } catch (e) {
            console.error('上传响应解析失败', e);
            uni.showToast({ title: '上传失败', icon: 'none' });
          }
        },
        fail: (err) => {
          console.error('上传头像失败', err);
          uni.showToast({ title: '上传失败', icon: 'none' });
        },
        complete: () => {
          uni.hideLoading();
        },
      });
    },
  });
};

const handleBack = () => {
  uni.navigateBack();
};

const onGenderChange = (e) => {
  form.value.gender = e.detail.value;
};

const onBirthdayChange = (e) => {
  form.value.birthday = e.detail.value;
};

const handleSave = async () => {
  if (!form.value.nickname.trim()) {
    uni.showToast({ title: '请输入昵称', icon: 'none' });
    return;
  }

  saving.value = true;
  uni.showLoading({ title: '保存中...' });

  try {
    const res = await put('/api/user/me', {
      nickname: form.value.nickname.trim(),
      avatar: form.value.avatar,
      bio: form.value.bio,
      gender: form.value.gender,
      birthday: form.value.birthday || null,
    });

    if (res.code === 0) {
      // 更新store中的用户信息
      if (res.data) {
        userStore.setUserInfo({
          ...userStore.userInfo,
          nickname: res.data.nickname || form.value.nickname,
          avatar: res.data.avatar || form.value.avatar,
          bio: res.data.bio || form.value.bio,
          gender: res.data.gender !== undefined ? res.data.gender : form.value.gender,
          birthday: res.data.birthday || form.value.birthday,
        });
      }
      uni.showToast({ title: '保存成功', icon: 'success' });
      setTimeout(() => {
        uni.navigateBack();
      }, 800);
    } else {
      throw new Error(res.msg || '保存失败');
    }
  } catch (err) {
    uni.showToast({ title: err?.message || '保存失败', icon: 'none' });
  } finally {
    uni.hideLoading();
    saving.value = false;
  }
};
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #fff;
  padding-bottom: 80px;
}

.nav-icon {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.back-icon-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover {
  width: 100%;
  height: 220px;
  overflow: hidden;
}

.cover-img {
  width: 100%;
  height: 100%;
}

.profile-section {
  margin: -50px 16px 0;
  background: #fff;
  padding: 16px;
  position: relative;
}

.avatar-wrapper {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  overflow: hidden;
  background: #f0f0f0;
  border: 3px solid #fff;
  margin-bottom: 12px;
  position: relative;
}

.avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e5e7eb;
}

.name-section {
  display: none;
}

.name {
  font-size: 20px;
  font-weight: 700;
  color: #111;
}

.form-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 20px;
}

.label {
  font-size: 14px;
  color: #666;
}

.input {
  padding: 12px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  font-size: 16px;
  color: #111;
  background: #fafafa;
  width: 100%;
  box-sizing: border-box;
  display: block;
  min-height: 44px;
  line-height: 20px;
}

.textarea {
  min-height: 100px;
  resize: none;
}

.form-row {
  display: flex;
  gap: 16px;
}

.form-item-half {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.select-field {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  background: #fafafa;
}

.select-text {
  font-size: 16px;
  color: #111;
}

.birthday-row {
  display: flex;
  gap: 8px;
}

.date-field {
  flex: 1;
  padding: 12px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  background: #fafafa;
  font-size: 16px;
  color: #111;
  text-align: center;
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 12px 16px calc(env(safe-area-inset-bottom) + 12px);
  background: #fff;
  border-top: 1px solid #f0f0f0;
  display: flex;
  gap: 12px;
}

.action-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px 20px;
  border-radius: 20px;
  font-size: 14px;
}

.cancel-btn {
  background: #fff;
  color: #666;
}

.save-btn {
  background: #66CCFF;
  color: #fff;
}

.save-btn.disabled {
  opacity: 0.6;
}

.btn-text {
  font-size: 14px;
}
</style>

