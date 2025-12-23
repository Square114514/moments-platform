import { defineStore } from 'pinia';
export const useNavStore = defineStore('nav', {
  state: () => ({
    fromPage: null,
    currentBlogId: null,
    editMode: false, // 是否编辑模式
    currentPage: null,
  }),
  actions: {
    myHandleBack() {
      if (this.fromPage) {
        uni.switchTab({
          url: this.fromPage,
        });
      }
    },
    setFromPage(page) {
      this.fromPage = page;
    },
    setCurrentBlogId(id) {
      this.currentBlogId = id;
    },
    setEditMode(mode) {
      this.editMode = mode;
    },
    setCurrentPage(page){
      this.currentPage = page;
    },
  },
});
