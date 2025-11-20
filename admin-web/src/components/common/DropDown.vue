<!--
  * @FileDescription: 可复用下拉式导航栏组件
  * @Author: 陈思宇
  * @Date: 2025-10-27 11:30:00
  * @LastEditors: 陈思宇
  * @LastEditTime: 2025-11-10 19:57:00 
-->
<template>
  <div
    class="nav"
    :class="{expanded,isExpandSideBar:!isExpandSideBar}"
  >
    <div
      class="nav-box" 
      :class="{highlight}"  
      @click="expandSubNav" 
      @mouseenter="showSubNav" 
      @mouseleave="hideSubNav"
    > 
      <el-icon 
        color="#fff" 
        :size="22" 
        class="icon"
      >
        <component 
          :is="iconComponent" 
        />
      </el-icon>
      <h2
        v-show="isExpandSideBar"
        class="nav-title"
      >
        {{ nav }}
      </h2>
    </div>

    <ul
      v-show="isShow" 
      class="sub-nav-list"  
      :class="{isExpandSideBar:!isExpandSideBar}"  
      @mouseenter="showSubNav"  
      @mouseleave="hideSubNav"
    >
      <li
        v-for="(value,index) in subNav"
        :key="index"
      >
        <router-link
          class="sub-nav"
          active-class="active"  
          :to="{name:value.routeName}"
        >
          {{ value.subNavName }}
        </router-link>
      </li>
    </ul>
  </div>
</template>

<script setup>
import { inject, ref, watch } from 'vue';
import { useRoute } from 'vue-router';

const route = useRoute();

/**
 * @typedef {Object} SubNavItem
 * @property {string} subNavName - 子导航名
 * @property {string} routeName - 子导航对应路由名
 */
/**
 * @typedef {Object} DropDownProps
 * @property {SubNavItem[]} [subNav] - 可选的子导航数组
 * @property {string} nav - 必选父导航名
 * @property {string} iconType - 必选图标类型
 */
/**
 * @type {DropDownProps}
 */
const props = defineProps({
  subNav: { type: Array, default: null }, 
  nav: { type: String, required: true }, 
  iconType: { type: String, required:true },
});

const iconComponent=ref(props.iconType);
const expanded = ref(false);

/**
 * @description 切换子导航展开/收起
 * @returns {void} 无返回值
 */
function expandSubNav(){
  expanded.value = !expanded.value;
}

/**
 * @type {import('vue').Ref<boolean>}
 * @description 从父组件App.vue注入的响应式变量，用于控制侧边栏的展开/收起
 */
let isExpandSideBar = inject('isExpandSideBar');

let highlight = ref(false);


/**
 * @description 侧边栏收起时，判断父导航高亮/不高亮
 * 高亮条件: 子导航中有路由与当前路由匹配
 * @returns {void} 无返回值
 */
function checkNavHighlight(){
  if(!isExpandSideBar.value)
    highlight.value = props.subNav.some(sub => sub.routeName === route.name);
  else
    highlight.value = false;
}

watch(()=>route.name, () => checkNavHighlight(), { immediate:true });

watch(isExpandSideBar, () => checkNavHighlight(), { immediate:true });

let isShow = ref(true);
let timer = null;

/**
 * @description 鼠标悬停时显示子导航（侧边栏收起时）
 * @returns {void} 无返回值
 */
function showSubNav(){
  if(!isExpandSideBar.value){
    if(timer) clearTimeout(timer);
    timer = setTimeout(() => {
      isShow.value = true;
    }, 100); 
  }
}

/**
 * @description 鼠标移开时隐藏子导航（侧边栏收起时）
 * @returns {void} 无返回值
 */
function hideSubNav(){
  if(!isExpandSideBar.value){
    if(timer) clearTimeout(timer); 
    timer = setTimeout(() => {
      isShow.value = false;
    }, 100);
  }
}

watch(isExpandSideBar, ()=>{
  isShow.value = isExpandSideBar.value ? true : false;
});
</script>

<style scoped>
.nav{
  width: 100%;
  height: 56px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
}
.nav.expanded{
  height: auto;
}

.nav-title{
  font-size: 16px;
}

.nav.isExpandSideBar{
  overflow: visible;
}

.sub-nav{
  height: 50px;
  width: 100%;
  padding-left: 40px;
  padding-right: 20px;
  display: flex;
  background-color: #333;
  white-space: nowrap;
}

.sub-nav.active{
  background-color: #00bcd4;
}

.nav-title,.sub-nav{
  color:#fff;
}

.nav-box.highlight{
  background-color: #00bcd4;
}

.nav-box,.sub-nav{
  display: flex;
  align-items: center;
}

.nav-box{
  width: 100%;
  height: 56px;
  padding-left: 20px;
  padding-right: 44px;
}

.icon{
  width: 20px;
  height: 20px;
  margin-right: 5px;
  fill:#fff;
  flex-shrink: 0;
}

.sub-nav-list{
  display: flex;
  flex-direction: column;
}

.sub-nav-list.isExpandSideBar{
  position: absolute;
  left:110%;
  top:10%;
  width: 150px;
}
</style>
