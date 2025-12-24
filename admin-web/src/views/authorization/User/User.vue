<template>
  <div>
    <el-card
      class="box-card"
      shadow="never"
      :body-style="{padding: '10px'}"
    >
      <div class="header-container">
        <h2 class="page-title">
          用户管理
        </h2>
        <div class="search-area">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索账号或昵称"
            class="search-input"
            clearable
            @keyup.enter="handleSearch"
            @clear="handleSearch"
          />
          <el-button
            type="primary"
            :icon="Search"
            @click="handleSearch"
          >
            搜索
          </el-button>
          <el-button
            class="refresh"
            :icon="Refresh"
            @click="handleReset"
          >
            重置
          </el-button>
        </div>
      </div>

      <div class="divider" />

      <div class="action-bar">
        <el-button
          type="danger"
          plain
          :disabled="isBatchBanDisabled"
          :loading="batchLoading"
          @click="handleBatchStatus(true)" 
        >
          批量封禁
        </el-button>
        
        <el-button
          type="success"
          plain
          :disabled="isBatchUnbanDisabled"
          :loading="batchLoading"
          @click="handleBatchStatus(false)"
        >
          批量解封
        </el-button> 

        <div class="total-info">
          共 {{ total }} 条
        </div>
      </div>

      <div class="divider" />

      <el-table
        v-loading="loading"
        :data="tableData"
        style="width: 100%"
        border
        :header-cell-style="{ background: '#f5f7fa', color: '#606266' }"
        @selection-change="handleSelectionChange"
      >
        <el-table-column
          type="selection"
          width="55"
          align="center"
        />
        <el-table-column
          type="index"
          label="序号"
          width="60"
          align="center"
        />
        <el-table-column
          prop="account"
          label="用户账号"
        />
        <el-table-column
          prop="nickname"
          label="用户昵称"
        />
        <el-table-column
          prop="registerTime"
          label="注册时间"
          width="180"
          sortable
        />
        
        <el-table-column
          label="封禁状态"
          width="100"
          align="center"
        >
          <template #default="scope">
            <el-tag :type="scope.row.isDisabled ? 'danger' : 'success'">
              {{ scope.row.isDisabled ? '已封禁' : '正常' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column
          label="操作"
          width="180"
          fixed="right"
        >
          <template #default="scope">
            <el-button
              type="primary"
              plain
              size="small"
              @click="handleDetail(scope.row)"
            >
              详情
            </el-button>
            <el-button
              :type="scope.row.isDisabled ? 'success' : 'danger'"
              plain
              size="small"
              @click="handleBan(scope.row)"
            >
              {{ scope.row.isDisabled ? '解封' : '封禁' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="divider" />
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>

      <UserDetail
        v-model="detailVisible" 
        :user-id="currentUserId" 
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { Search, Refresh } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { get, patch, post } from '../../../utils/api-utils/request';
import UserDetail from './UserDetail.vue'; 
import { useUserStore } from '../../../store/modules/user';
import { useRouter } from 'vue-router';
// --- 状态定义 ---
const router = useRouter();
const userStore = useUserStore();
const loading = ref(false);
const batchLoading = ref(false);
const searchKeyword = ref('');
const currentPage = ref(1);
const pageSize = ref(15);
const total = ref(0);
const tableData = ref([]);
const multipleSelection = ref([]);

const detailVisible = ref(false);
const currentUserId = ref(null);

// 1. 控制“批量封禁”按钮：未选择 OR 选中的包含已封禁用户 -> 禁用
const isBatchBanDisabled = computed(() => {
  if (multipleSelection.value.length === 0) return true;
  // 只要有一个用户已经是封禁状态(isDisabled === true)，就禁用按钮
  return multipleSelection.value.some(row => row.isDisabled === true);
});

// 2. 控制“批量解封”按钮：未选择 OR 选中的包含正常用户 -> 禁用
const isBatchUnbanDisabled = computed(() => {
  if (multipleSelection.value.length === 0) return true;
  // 只要有一个用户已经是正常状态(isDisabled === false)，就禁用按钮
  return multipleSelection.value.some(row => row.isDisabled === false);
});


// --- API 请求方法 ---
const fetchUserList = async () => {
  loading.value = true;
  try {
    const res = await get('/api/admin/users', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value || undefined,
        sort: 'time',
      },
    });
    if (res.data.code === 0) {
      const data = res.data.data;
      tableData.value = data.userList;
      total.value = data.total;
    } else if(res.data.code === 1002){
      userStore.logout();
      router.push('/login');
    } else {
      ElMessage.error(res.data.msg || '获取用户列表失败');
    }
  } catch (error) {
    console.error(error);
    ElMessage.error('网络请求异常');
    userStore.logout();
    router.push('/login');
  } finally {
    loading.value = false;
  }
};

// --- 事件处理 ---
onMounted(() => {
  fetchUserList();
});

const handleSearch = () => {
  currentPage.value = 1;
  fetchUserList();
};

const handleReset = () => {
  searchKeyword.value = '';
  currentPage.value = 1;
  pageSize.value = 10;
  fetchUserList();
  ElMessage.success('重置成功');
};

const handlePageChange = (page) => {
  currentPage.value = page;
  fetchUserList();
};

const handleSizeChange = (size) => {
  pageSize.value = size;
  currentPage.value = 1;
  fetchUserList();
};

const handleSelectionChange = (val) => {
  multipleSelection.value = val;
};


const handleBatchStatus = (targetIsDisabled) => {
  const ids = multipleSelection.value.map(item => item.userId);
  const actionText = targetIsDisabled ? '封禁' : '解封';
  const confirmType = targetIsDisabled ? 'warning' : 'info';

  ElMessageBox.confirm(
    `确定要批量${actionText}选中的 ${ids.length} 个用户吗?`, 
    '批量操作确认', 
    {
      confirmButtonText: `确定${actionText}`,
      cancelButtonText: '取消',
      type: confirmType,
    },
  ).then(async () => {
    batchLoading.value = true;
    try {
      const res = await post('/api/admin/users/batch-status', {
        userIds: ids,
        isDisabled: targetIsDisabled,
      });

      if (res.data && res.data.code === 0) {
        ElMessage.success(`批量${actionText}成功`);
        fetchUserList(); 
      } else {
        ElMessage.error(res.data?.msg || '操作失败');
      }
    } catch (error) {
      console.error(error);
      ElMessage.error('请求出错，请检查网络');
    } finally {
      batchLoading.value = false;
    }
  }).catch(() => {});
};

const handleDetail = (row) => {
  currentUserId.value = row.userId;
  detailVisible.value = true;
};

const handleBan = (row) => {
  const targetStatus = !row.isDisabled; 
  const actionText = targetStatus ? '封禁' : '解封';
  const confirmType = targetStatus ? 'warning' : 'info'; 

  ElMessageBox.confirm(
    `确定要${actionText}用户 "${row.nickname}" 吗?`, 
    '状态管理', 
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: confirmType,
    },
  ).then(async () => {
    try {
      const res = await patch(`/api/admin/users/${row.userId}/status`, {
        isDisabled: targetStatus, 
      });
      if (res.data && res.data.code === 0) {
        ElMessage.success(`${actionText}成功`);
        fetchUserList();
      } else {
        ElMessage.error(res.data?.msg || '操作失败');
      }
    } catch (error) {
      console.error(error);
      ElMessage.error('请求出错，请检查网络');
    }
  }).catch(() => {});
};
</script>

<style scoped>
.box-card { margin: 10px; }
.header-container { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.page-title { font-size: 18px; font-weight: bold; margin: 0; }
.search-area { display: flex; gap: 10px; }
.search-input { width: 240px; }
.divider { border-bottom: 1px dashed #e4e7ed; margin: 15px -10px; }
.action-bar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.action-bar .el-button + .el-button { margin-left: 12px; }
.total-info { font-size: 14px; color: #606266; margin-left: auto; }
.pagination-container { display: flex; justify-content: flex-end; margin-top: 20px; }
.refresh{ margin: 0; }
</style>
