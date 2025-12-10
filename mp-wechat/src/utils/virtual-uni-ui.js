// 虚拟模块：为 @dcloudio/uni-ui 提供 showToast 导出
// 因为 @dcloudio/uni-ui 不导出 showToast，而 showToast 是 uni-app 的全局 API
export const showToast = (options) => {
  uni.showToast(options);
};

// 导出其他可能需要的 uni-ui 组件（如果需要）
export default {};

