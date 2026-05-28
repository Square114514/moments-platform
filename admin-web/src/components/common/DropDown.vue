<template>
  <div
    class="nav"
    :class="{ expanded, isExpandSideBar: !isExpandSideBar }"
  >
    <div
      class="nav-box" 
      :class="{ highlight }"  
      @click="expandSubNav" 
      @mouseenter="showSubNav" 
      @mouseleave="hideSubNav"
    > 
      <el-icon 
        :size="18" 
        class="icon"
      >
        <component :is="iconComponent" />
      </el-icon>
      
      <h2
        v-show="isExpandSideBar"
        class="nav-title"
      >
        {{ nav }}
      </h2>

      <el-icon 
        v-if="isExpandSideBar && subNav && subNav.length" 
        class="arrow-icon" 
        :class="{ 'is-rotated': expanded }"
      >
        <ArrowRight />
      </el-icon>
    </div>

    <ul
      v-show="isShow" 
      class="sub-nav-list"  
      :class="{ isExpandSideBar: !isExpandSideBar }"  
      @mouseenter="showSubNav"  
      @mouseleave="hideSubNav"
    >
      <li
        v-for="(value, index) in subNav"
        :key="index"
      >
        <router-link
          class="sub-nav"
          active-class="active"  
          :to="{ name: value.routeName }"
        >
          {{ value.subNavName }}
        </router-link>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { inject, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import { ArrowRight } from '@element-plus/icons-vue';
import { isExpandSideBarKey } from '@/types/injection-keys';

/** 子菜单项，与 SideBar 中 :sub-nav 传入结构一致 */
export interface SubNavItem {
  subNavName: string;
  routeName: string;
}

interface DropDownProps {
  subNav?: SubNavItem[] | null;
  nav: string;
  iconType: string;
}

const props = withDefaults(defineProps<DropDownProps>(), {
  subNav: null,
});

const route = useRoute();

const iconComponent = ref<string>(props.iconType);
const expanded = ref(false);
const highlight = ref(false);
const isShow = ref(true);

const isExpandSideBar = inject(isExpandSideBarKey);
if (!isExpandSideBar) {
  throw new Error('DropDown 需要在提供 isExpandSideBar 的组件树下使用');
}

let timer: ReturnType<typeof setTimeout> | null = null;

function expandSubNav() {
  if (isExpandSideBar.value) {
    expanded.value = !expanded.value;
  }
}

function checkNavHighlight() {
  if (!isExpandSideBar.value) {
    highlight.value = props.subNav?.some(
      (sub) => sub.routeName === route.name,
    ) ?? false;
  } else {
    highlight.value = false;
  }
}

watch(() => route.name, () => checkNavHighlight(), { immediate: true });

watch(isExpandSideBar, (val) => {
  checkNavHighlight();
  if (!val) expanded.value = false;
}, { immediate: true });

function showSubNav() {
  if (!isExpandSideBar.value) {
    if (timer) clearTimeout(timer);
    timer = setTimeout(() => {
      isShow.value = true;
    }, 100);
  }
}

function hideSubNav() {
  if (!isExpandSideBar.value) {
    if (timer) clearTimeout(timer);
    timer = setTimeout(() => {
      isShow.value = false;
    }, 100);
  }
}

watch(isExpandSideBar, () => {
  isShow.value = !!isExpandSideBar.value;
});
</script>

<style scoped>
/* 定义 CSS 变量方便统一调整 */
.nav {
  --nav-height: 50px;
  --text-color: #bfcbd9;       /* 默认文字颜色 */
  --text-hover: #ffffff;       /* 悬停文字颜色 */
  --bg-hover: #263445;         /* 悬停背景颜色 */
  --active-color: #409eff;     /* 选中高亮颜色 (原 Cyan 改为 Element Blue) */
  --submenu-bg: #1f2d3d;       /* 子菜单背景色 */
  --floating-bg: #304156;      /* 浮动菜单背景色 */

  width: 100%;
  /* 默认高度为标题栏高度，溢出隐藏实现手风琴效果 */
  height: var(--nav-height); 
  overflow: hidden;
  cursor: pointer;
  position: relative;
  transition: height 0.3s ease-in-out; /* 添加高度过渡 */
}

/* 展开状态：高度自适应 */
.nav.expanded {
  height: auto;
  background-color: var(--submenu-bg); /* 展开后整体背景变深一点 */
}

/* 侧边栏收起模式：允许溢出显示浮动菜单 */
.nav.isExpandSideBar {
  overflow: visible;
}

/* --- 父级菜单项 (.nav-box) --- */
.nav-box {
  width: 100%;
  height: var(--nav-height);
  padding: 0 20px;
  display: flex;
  align-items: center;
  color: var(--text-color);
  transition: background-color 0.3s, color 0.3s;
  position: relative;
}

.nav-box:hover {
  background-color: var(--bg-hover);
  color: var(--text-hover);
}

.nav-title {
  font-size: 14px;
  font-weight: 500;
  margin: 0;
  flex: 1; /* 撑开中间空间 */
  white-space: nowrap;
}

.icon {
  margin-right: 12px;
  color: inherit; /* 图标颜色跟随文字 */
  transition: color 0.3s;
}

/* 右侧箭头图标样式 */
.arrow-icon {
  font-size: 12px;
  color: #909399;
  transition: transform 0.3s;
}

.arrow-icon.is-rotated {
  transform: rotate(90deg);
}

/* 侧边栏收起时的父级高亮样式 (左侧光标条) */
.nav-box.highlight {
  color: var(--active-color);
}
.nav-box.highlight .icon {
  color: var(--active-color);
}
/* 侧边栏收起时高亮不改变背景，而是变色 */
.nav.isExpandSideBar .nav-box.highlight {
  background-color: transparent; 
}

/* --- 子菜单列表 (.sub-nav-list) --- */
.sub-nav-list {
  display: flex;
  flex-direction: column;
  padding: 0;
  margin: 0;
  list-style: none;
}

/* --- 子菜单项 (.sub-nav) --- */
.sub-nav {
  height: 50px;
  width: 100%;
  padding-left: 50px; /* 缩进 */
  padding-right: 20px;
  display: flex;
  align-items: center;
  color: var(--text-color);
  text-decoration: none;
  font-size: 13px;
  transition: all 0.3s;
  background-color: transparent; /* 默认透明 */
}

.sub-nav:hover {
  color: var(--text-hover);
  background-color: #001528;
}

/* 子菜单激活状态 */
.sub-nav.active {
  color: #fff;
  background-color: var(--active-color) !important;
}

/* --- 侧边栏收起时的浮动菜单样式 --- */
.sub-nav-list.isExpandSideBar {
  position: absolute;
  left: 64px; /* 紧贴侧边栏右侧 */
  top: 0;
  width: 140px;
  background-color: var(--floating-bg);
  box-shadow: 2px 2px 10px rgba(0,0,0,0.3);
  z-index: 2000;
}

/* 浮动模式下的子菜单项调整 */
.sub-nav-list.isExpandSideBar .sub-nav {
  padding-left: 20px; /* 减少缩进 */
  height: 40px;
}
</style>
