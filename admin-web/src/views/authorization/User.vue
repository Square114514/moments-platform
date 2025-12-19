<template>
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
          placeholder="搜索用户"
          class="search-input"
          clearable
        />
        <el-button
          type="primary"
          :icon="Search"
          @click="handleSearch"
        >
          搜索
        </el-button>
        <el-button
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
        @click="handleBatchBan"
      >
        批量封禁
      </el-button>
      <div class="total-info">
        共 {{ total }} 条
      </div>
    </div>

    <div class="divider" />

    <el-table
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
        prop="phone"
        label="用户手机号"
        width="140"
      />
      <el-table-column
        prop="regTime"
        label="注册时间"
        width="180"
      />
      
      <el-table-column
        label="封禁状态"
        width="100"
      >
        <template>
          <span>未封禁</span>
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
            size="small"
            @click="handleDetail(scope.row)"
          >
            详情
          </el-button>
          <el-button
            type="danger"
            size="small"
            @click="handleBan(scope.row)"
          >
            封禁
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
        layout="prev, pager, next, jumper, slot"
        background
        @current-change="handlePageChange"
      >
        <span class="jump-suffix">页</span>
      </el-pagination>
    </div>
  </el-card>
</template>

<script setup>
import { ref, computed } from 'vue';
import { Search, Refresh } from '@element-plus/icons-vue'; // 记得安装图标库
import { ElMessage, ElMessageBox } from 'element-plus';
import 'element-plus/theme-chalk/el-message.css';
// --- 数据定义 ---
const searchKeyword = ref('');
const currentPage = ref(1);
const pageSize = ref(10);


// 模拟表格数据（还原图片内容）
const tableData = ref([
  { id: 1, account: 'Linda', nickname: '卢磊', phone: '137****134', regTime: '2025-12-01 16:37:21' },
  { id: 2, account: 'Laura', nickname: '薛敏', phone: '137****231', regTime: '2025-12-01 15:23:25' },
  { id: 3, account: 'Eric', nickname: '彭秀英', phone: '137****365', regTime: '2025-12-01 15:12:31' },
  { id: 4, account: 'Daniel', nickname: '吴伟', phone: '139****217', regTime: '2025-12-01 15:07:02' },
  { id: 5, account: 'Anthony', nickname: '范平', phone: '138****641', regTime: '2025-12-01 15:05:32' },
  { id: 6, account: 'George', nickname: '汤娟', phone: '135****294', regTime: '2025-12-01 15:00:01' },
  { id: 7, account: 'Sharon', nickname: '曾磊', phone: '137****195', regTime: '2025-12-01 14:56:25' },
  { id: 8, account: 'Robert', nickname: '宋刚', phone: '138****209', regTime: '2025-12-01 14:53:13' },
  { id: 9, account: 'Jessica', nickname: '雷洋', phone: '137****167', regTime: '2025-12-01 14:53:03' },
  { id: 10, account: 'William', nickname: '高明', phone: '135****113', regTime: '2025-12-01 14:52:57' },
  { id: 11, account: 'Ruth', nickname: '乔洋', phone: '139****924', regTime: '2025-12-01 13:21:32' },
  { id: 12, account: 'Edith', nickname: '杯糕', phone: '135****942', regTime: '2025-12-01 13:05:12' },
  { id: 13, account: 'Puthie', nickname: '施柔儿', phone: '189****321', regTime: '2025-12-01 12:00:05' },
  { id: 14, account: 'Edith', nickname: '杯糕', phone: '135****942', regTime: '2025-12-01 13:05:12' },
  { id: 15, account: 'Puthie', nickname: '施柔儿', phone: '189****321', regTime: '2025-12-01 12:00:05' },
]);

const total = computed(() => {
  return tableData.value.length;
}); // 模拟图片中的总数

const multipleSelection = ref([]);

// --- 方法定义 ---

// 搜索
const handleSearch = () => {
  ElMessage.success(`搜索内容: ${searchKeyword.value}`);
};

// 重置
const handleReset = () => {
  searchKeyword.value = '';
  ElMessage.info('重置成功');
};

// 多选变化
const handleSelectionChange = (val) => {
  multipleSelection.value = val;
};

// 批量封禁
const handleBatchBan = () => {
  if (multipleSelection.value.length === 0) {
    ElMessage.warning('请先选择用户');
    return;
  }
  ElMessage.warning(`正在批量封禁 ${multipleSelection.value.length} 个用户`);
};

// 单个详情
const handleDetail = (row) => {
  console.log('查看详情', row);
};

// 单个封禁
const handleBan = (row) => {
  ElMessageBox.confirm(`确定要封禁用户 ${row.nickname} 吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(() => {
      ElMessage.success('封禁成功');
    })
    .catch(() => {});
};

// 分页变化
const handlePageChange = (page) => {
  console.log(`当前页: ${page}`);
  // 这里调用后端接口刷新数据
};
</script>

<style scoped>
/* 调整卡片内边距，使其更紧凑 */
.box-card {
  margin: 10px;
}

/* 顶部 Header */
.header-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  margin: 0;
}

.search-area {
  display: flex;
  gap: 10px;
}

.search-input {
  width: 240px;
}

/* 虚线分割线 - 还原图片特征 */
.divider {
  border-bottom: 1px dashed #e4e7ed;
  margin: 10px -10px 10px -10px; /* 负边距让线撑满整个卡片宽度 */
}

/* 操作栏 */
.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.total-info {
  font-size: 14px;
  color: #606266;
}

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: center; /* Element Plus 分页默认居左，这里改为居中 */
  margin-top: 25px;
}

/* 补充样式：微调分页器右侧的 "页" 字 */
.jump-suffix {
  margin-left: 5px;
  font-size: 14px;
  color: #606266;
  line-height: 32px; /* 与分页器高度对齐 */
}
</style>
