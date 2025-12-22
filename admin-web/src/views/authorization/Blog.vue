<template>
  <el-card
    class="box-card"
    shadow="never"
    :body-style="{ padding: '10px' }"
  >
    <!-- 头部 -->
    <div class="header-section">
      <h2 class="page-title">
        动态管理
      </h2>
      <div class="search-area">
        <el-input
          v-model="queryParams.publisher"
          placeholder="搜索发布者"
          class="search-input"
          clearable
        />
        <el-button
          type="primary"
          :icon="Search"
          @click="handleSearch"
        >
          查询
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

    <!-- 筛选 -->
    <div class="filter-section">
      <div class="filter-item">
        <span class="label">状态：</span>
        <el-radio-group v-model="queryParams.status">
          <el-radio label="">
            全部
          </el-radio>
          <el-radio label="published">
            已发布
          </el-radio>
          <el-radio label="disabled">
            禁用
          </el-radio>
          <el-radio label="deleted">
            已删除
          </el-radio>
        </el-radio-group>
      </div>

      <div class="filter-item">
        <span class="label">时间范围：</span>
        <el-date-picker
          v-model="queryParams.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width: 260px"
        />
      </div>
    </div>

    <div class="divider" />

    <!-- 批量操作 -->
    <div class="action-bar">
      <div>
        <el-button
          type="primary"
          plain
          @click="handleBatchEdit"
        >
          批量编辑
        </el-button>
        <el-button
          type="danger"
          plain
          @click="handleBatchDelete"
        >
          批量删除
        </el-button>
      </div>
      <div class="right-info">
        共 {{ total }} 条
      </div>
    </div>

    <div class="divider" />

    <!-- 表格 -->
    <el-table
      ref="multipleTableRef"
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
        prop="publisher"
        label="发布者"
        width="100"
      />
      <el-table-column
        prop="content"
        label="动态内容"
        min-width="200"
        show-overflow-tooltip
      />
      <el-table-column
        prop="publishTime"
        label="发布时间"
        width="180"
        sortable
      />
      <el-table-column
        prop="status"
        label="状态"
        width="100"
      >
        <template #default="scope">
          <span>{{ getStatusLabel(scope.row.status) }}</span>
        </template>
      </el-table-column>
      <el-table-column
        prop="likes"
        label="点赞数"
        width="80"
      />
      <el-table-column
        prop="comments"
        label="评论数"
        width="80"
      />

      <el-table-column
        label="操作"
        width="220"
        fixed="right"
      >
        <template #default="scope">
          <el-button
            type="primary"
            plain
            size="small"
            @click="handleEdit(scope.row)"
          >
            编辑
          </el-button>
          <el-button
            type="success"
            plain
            size="small"
            @click="handleDetail(scope.row)"
          >
            详情
          </el-button>
          <el-button
            type="danger"
            plain
            size="small"
            @click="handleDelete(scope.row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-section">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="prev, pager, next, jumper"
        background
        @current-change="handleCurrentChange"
      />
    </div>
  </el-card>
</template>

<script setup>
import { ref, reactive } from 'vue';
import { Search, Refresh } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';

const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(120);
const multipleSelection = ref([]);

const queryParams = reactive({
  publisher: '',
  status: '',
  dateRange: [],
});

const tableData = ref([
  { id: 1, publisher: '段勇', content: '今天拍到了绝美的日落！火烧云太...', publishTime: '2025-11-24 10:53:00', status: 'published', likes: 8, comments: 1 },
  { id: 2, publisher: '袁艳', content: '周末和朋友们去爬山了，看到了很...', publishTime: '2025-11-24 10:53:00', status: 'disabled', likes: 1, comments: 2 },
  { id: 3, publisher: '邹秀兰', content: '最近读了一本非常棒的书，叫做《...', publishTime: '2025-11-24 10:53:00', status: 'published', likes: 3, comments: 3 },
]);

const getStatusLabel = (status) => {
  const map = {
    published: '已发布',
    disabled: '禁用',
    deleted: '已删除',
  };
  return map[status] || status;
};

const handleSearch = () => {
  ElMessage.success('执行搜索操作');
};

const handleReset = () => {
  queryParams.publisher = '';
  queryParams.status = '';
  queryParams.dateRange = [];
};

const handleSelectionChange = (val) => {
  multipleSelection.value = val;
};

const handleBatchEdit = () => {
  if (!multipleSelection.value.length) {
    ElMessage.warning('请先选择数据');
    return;
  }
  ElMessage.info(`批量编辑 ${multipleSelection.value.length} 条数据`);
};

const handleBatchDelete = () => {
  if (!multipleSelection.value.length) {
    ElMessage.warning('请先选择数据');
    return;
  }
  ElMessageBox.confirm('确认批量删除选中的数据吗?', '提示', {
    type: 'warning',
  }).then(() => {
    ElMessage.success('删除成功');
  });
};

const handleEdit = (row) => {
  console.log('Edit', row);
};

const handleDetail = (row) => {
  console.log('Detail', row);
};

const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确认删除发布者 ${row.publisher} 的这条动态吗?`,
    '提示',
    { type: 'warning' },
  ).then(() => {
    ElMessage.success('删除成功');
  });
};

const handleCurrentChange = (val) => {
  console.log('当前页:', val);
};
</script>

<style scoped>
.box-card {
  margin: 10px;
}

/* header */
.header-section {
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

/* filter */
.filter-section {
  display: flex;
  flex-wrap: wrap;
  gap: 40px;
  margin-bottom: 10px;
}

.filter-item {
  display: flex;
  align-items: center;
}

.label {
  font-size: 14px;
  color: #606266;
  margin-right: 10px;
}

/* action bar */
.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.right-info {
  font-size: 14px;
  color: #606266;
}

/* divider */
.divider {
  border-bottom: 1px dashed #e4e7ed;
  margin: 10px -10px;
}

/* pagination */
.pagination-section {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
