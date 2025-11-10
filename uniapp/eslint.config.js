import base from '../eslint.config.base.mjs';
import js from '@eslint/js';
import pluginVue from 'eslint-plugin-vue';
import globals from 'globals';

// 组合推荐规则 + 共享基线，然后追加 uni 全局
export default [
  // 推荐规则（先应用）
  js.configs.recommended,
  ...pluginVue.configs['flat/recommended'],

  // 共享通用规则与宏
  ...base,

  // 浏览器代码（包含 .vue）+ uni 全局
  {
    files: ['src/**/*.{js,jsx,ts,tsx,vue}'],
    languageOptions: {
      globals: {
        ...globals.browser,
        uni: 'readonly',
        // 小程序端常见全局（按需追加，避免 no-undef）
        wx: 'readonly',
        getApp: 'readonly',
        getCurrentPages: 'readonly',
        App: 'readonly',
        Page: 'readonly',
        Component: 'readonly',
      },
    },
  },

  // Node 侧配置/脚本
  {
    files: ['*.config.*', 'vite.config.*', 'scripts/**/*.*'],
    languageOptions: {
      globals: {
        ...globals.node,
      },
    },
  },
];
