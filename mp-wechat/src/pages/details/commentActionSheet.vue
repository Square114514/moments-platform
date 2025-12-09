<template>
  <view 
    v-if="visible" 
    class="action-mask" 
    @click="$emit('close')"
  >
    <view 
      class="action-menu" 
      :class="{ 'slide-in': visible, 'slide-out': !visible }"
      @click.stop
    >
      <view
        class="menu-item delete-btn"
        @click="$emit('delete')"
      >
        删除
      </view>
      <view
        class="menu-item cancel-btn"
        @click="$emit('close')"
      >
        取消
      </view>
    </view>
  </view>
</template>

<script setup>
import { defineProps, defineEmits } from 'vue';
	
defineProps({
	  visible: {
	    type: Boolean,
	    default: false,
	  },
});
	
defineEmits(['close', 'delete']);
</script>

<style scoped>
	.action-mask {
	  position: fixed;
	  top: 0;
	  left: 0;
	  right: 0;
	  bottom: 0;
	  background-color: rgba(0, 0, 0, 0.4); 
	  z-index: 999;
	}
	

	.action-menu {
	  position: absolute;
	  bottom: 0;
	  left: 0;
	  right: 0;
	  background-color: #f8f8f8;
	  padding: 10px 10px 30px 10px; 
	  transform: translateY(100%); 
	  transition: transform 0.3s ease-out;
	  border-radius: 12px 12px 0 0;
	}
	
	.slide-in {
	  transform: translateY(0); 
	}
	
	.menu-item {
	  height: 50px;
	  line-height: 50px;
	  text-align: center;
	  font-size: 17px;
	  background-color: #fff;
	  border-radius: 8px;
	  margin-top: 10px;
	}
	
	.delete-btn {
	  color: #ff4d4f; 
	  font-weight: 600;
	}
	
	.cancel-btn {
	  color: #666;
	}
</style>
