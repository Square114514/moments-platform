import { defineStore } from 'pinia';
import { routeMap } from '@/store/map';

interface BreadcrumbState {
  pathArr: string[];
}

export const useBreadCrumbStore = defineStore('breadcrumb', {
  state: (): BreadcrumbState => ({
    pathArr: [],
  }),

  actions: {
    changePath(path: string) {
      const arr = path.split('/').slice(1);
      this.pathArr = arr.map((str) => routeMap.get(str) ?? str);
    },
  },
});
