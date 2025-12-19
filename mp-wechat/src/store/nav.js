import { defineStore } from 'pinia';
export const useNavStore = defineStore('nav', {
  state: () => ({
    fromPage: null,
    currentBlogId: null,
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
  },
});
