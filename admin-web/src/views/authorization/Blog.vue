<template>
  <el-card
    class="box-card"
    shadow="never"
    :body-style="{ padding: '10px' }"
  >
    <div class="header-section">
      <h2 class="page-title">
        动态管理
      </h2>
      <div class="search-area">
        <el-input
          v-model="queryParams.publisher"
          placeholder="搜索发布者昵称或账号"
          class="search-input"
          clearable
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        />
        <el-button
          type="primary"
          :icon="Search"
          @click="handleSearch"
          :loading="loading"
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

    <div class="filter-section">
      <div class="filter-item">
        <span class="label">状态：</span>
        <el-radio-group v-model="queryParams.status" @change="handleSearch">
          <el-radio label="">全部</el-radio>
          <el-radio label="PUBLISHED">已发布</el-radio>
          <el-radio label="DISABLED">禁用</el-radio>
          <el-radio label="DELETED">已删除</el-radio>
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
          value-format="YYYY-MM-DD"
          @change="handleSearch"
        />
      </div>
    </div>

    <div class="divider" />

    <div class="action-bar">
      <div>
        <el-button
          type="primary"
          plain
          @click="handleBatchEdit"
          :disabled="!multipleSelection.length"
        >
          批量编辑
        </el-button>
        <el-button
          type="danger"
          plain
          @click="handleBatchDelete"
          :disabled="!multipleSelection.length"
        >
          批量删除
        </el-button>
      </div>
      <div class="right-info">
        共 {{ total }} 条
      </div>
    </div>

    <div class="divider" />

    <el-table
      ref="multipleTableRef"
      :data="tableData"
      style="width: 100%"
      border
      v-loading="loading"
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
      >
        <template #default="scope">
          {{ (currentPage - 1) * pageSize + scope.$index + 1 }}
        </template>
      </el-table-column>
      
      <el-table-column
        label="发布者"
        width="150"
      >
        <template #default="scope">
          <div>{{ scope.row.publisher?.nickname }}</div>
          <div style="font-size: 12px; color: #999;">{{ scope.row.publisher?.account }}</div>
        </template>
      </el-table-column>

      <el-table-column
        prop="contentPreview"
        label="动态内容"
        min-width="200"
        show-overflow-tooltip
      />

      <el-table-column
        prop="publishTime"
        label="发布时间"
        width="180"
        sortable="custom" 
      />

      <el-table-column
        prop="status"
        label="状态"
        width="100"
      >
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusLabel(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column
        prop="likeCount"
        label="点赞数"
        width="80"
        align="center"
      />
      
      <el-table-column
        prop="commentCount"
        label="评论数"
        width="80"
        align="center"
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

    <div class="pagination-section">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { Search, Refresh } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { get } from '../../utils/api-utils/request'; // 假设你的 get 工具路径

// --- 状态定义 ---
const loading = ref(false);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const multipleSelection = ref([]);
const tableData = ref([]);

// 查询参数
const queryParams = reactive({
  publisher: '', // 对应 API publisherKeyword
  status: '',    // 对应 API status
  dateRange: [], // 临时存放日期范围
});

// --- API 交互逻辑 ---

// 获取表格数据
const fetchTableData = async () => {
  loading.value = true;
  try {
    // 构造 API 参数
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      // 如果为空字符串，则不传该字段(或者后端允许传空)
      publisherKeyword: queryParams.publisher || undefined,
      status: queryParams.status || undefined,
      startTime: queryParams.dateRange?.[0] || undefined,
      endTime: queryParams.dateRange?.[1] || undefined,
      sort: 'time' // 默认时间倒序
    };

    const res = await get('/api/admin/blogs', params);

    // 假设 res.data 是后端返回的 Result 对象 { code, msg, data }
    if (res.data && res.data.code === 0) {
      const respData = res.data.data;
      tableData.value = respData.blogList;
      total.value = respData.total;
      // 也可以同步更新当前的 page/size 以防后端纠正
      currentPage.value = respData.page;
    } else {
      ElMessage.error(res.data?.msg || '获取数据失败');
    }
  } catch (error) {
    console.error('Fetch Error:', error);
    ElMessage.error('网络异常，请稍后重试');
  } finally {
    loading.value = false;
  }
};

// --- 工具函数 ---

const getStatusLabel = (status) => {
  const map = {
    PUBLISHED: '已发布',
    DISABLED: '禁用',
    DELETED: '已删除',
  };
  return map[status] || status;
};

const getStatusType = (status) => {
  const map = {
    PUBLISHED: 'success',
    DISABLED: 'warning',
    DELETED: 'danger',
  };
  return map[status] || 'info';
};

// --- 事件处理 ---

const handleSearch = () => {
  currentPage.value = 1; // 搜索时重置回第一页
  fetchTableData();
};

const handleReset = () => {
  queryParams.publisher = '';
  queryParams.status = '';
  queryParams.dateRange = [];
  handleSearch();
};

const handleSelectionChange = (val) => {
  multipleSelection.value = val;
};

const handleCurrentChange = (val) => {
  currentPage.value = val;
  fetchTableData();
};

const handleSizeChange = (val) => {
  pageSize.value = val;
  currentPage.value = 1; // 改变页容量时通常回到第一页
  fetchTableData();
};

// --- 占位操作 (需后续对接删除/编辑接口) ---

const handleBatchEdit = () => {
  ElMessage.info(`批量编辑 ${multipleSelection.value.length} 条数据 - 接口开发中`);
};

const handleBatchDelete = () => {
  ElMessageBox.confirm('确认批量删除选中的数据吗?', '提示', {
    type: 'warning',
  }).then(() => {
    ElMessage.success('批量删除模拟成功');
    // TODO: 调用批量删除接口，成功后 fetchTableData()
  });
};

const handleEdit = (row) => {
  console.log('Edit', row);
  ElMessage.info(`编辑动态 ID: ${row.blogId}`);
};

const handleDetail = (row) => {
  console.log('Detail', row);
  // router.push(...)
};

const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确认删除用户 ${row.publisher?.nickname} 的这条动态吗?`,
    '警告',
    { type: 'warning', confirmButtonText: '确定删除', cancelButtonText: '取消' },
  ).then(() => {
    ElMessage.success('删除模拟成功');
    // TODO: 调用单条删除接口，成功后 fetchTableData()
  });
};

// --- 生命周期 ---
onMounted(() => {
  fetchTableData();
});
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