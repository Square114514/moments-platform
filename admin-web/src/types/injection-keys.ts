import type { InjectionKey, Ref } from 'vue';

export const isExpandSideBarKey: InjectionKey<Ref<boolean>> = Symbol('isExpandSideBar');
