<template>
  <div class="user-menu-container">
    <el-dropdown
      trigger="hover"
      @command="handleCommand"
    >
      <div class="user-info-trigger">
        <img
          src="../../assets/corgi.jpg"
          class="user-avatar"
          alt="Avatar"
        >
        <span class="user-name">{{ user.userInfo?.username || user.userInfo?.account || 'Admin' }}</span>
        <el-icon class="el-icon--right">
          <caret-bottom />
        </el-icon>
      </div>

      <template #dropdown>
        <el-dropdown-menu>
          <el-dropdown-item command="profile">
            个人中心
          </el-dropdown-item>
          <el-dropdown-item
            divided
            command="logout"
          >
            <span style="display: flex; align-items: center;">
              <el-icon><SwitchButton /></el-icon> 退出登录
            </span>
          </el-dropdown-item>
        </el-dropdown-menu>
      </template>
    </el-dropdown>
  </div>
</template>

<script setup>
import { useUserStore } from '../../store/modules/user';
import { useRouter } from 'vue-router';
import { ElMessageBox, ElMessage } from 'element-plus';
import { CaretBottom, SwitchButton } from '@element-plus/icons-vue';

const user = useUserStore();
const router = useRouter();

const handleCommand = (command) => {
  if (command === 'logout') {
    handleLogout();
  } else if (command === 'profile') {
    ElMessage.info('个人中心功能开发中');
  }
};

/**
 * 登出逻辑
 * 1. 弹窗确认 (UI)
 * 2. 调用 Store 清理状态 (数据)
 * 3. 跳转路由 (UI)
 */
const handleLogout = () => {
  ElMessageBox.confirm('确定注销并退出系统吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    user.logout();
    router.push('/login');
    
    ElMessage.success('退出登录成功');
  }).catch(() => {
  });
};
</script>

<style scoped>
.user-menu-container {
  height: 100%;
  display: flex;
  align-items: center;
}
.user-info-trigger {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 0 8px;
  height: 50px;
  transition: background-color 0.3s;
}
.user-info-trigger:hover {
  background-color: rgba(0, 0, 0, 0.025);
}
.user-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  margin-right: 8px;
  object-fit: cover;
}
.user-name {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}
.el-icon--right {
  margin-left: 4px;
  font-size: 12px;
  color: #909399;
}
</style>
