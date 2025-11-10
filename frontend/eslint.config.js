import base from '../eslint.config.base.mjs';
import js from '@eslint/js';
import pluginVue from 'eslint-plugin-vue';
import globals from 'globals';

// 组合推荐规则 + 共享基线，然后按需注入浏览器/Node 全局
export default [
  // 推荐规则（先应用）
  js.configs.recommended,
  ...pluginVue.configs['flat/recommended'],

  // 共享通用规则与宏
  ...base,

  // 浏览器代码（包含 .vue）
  {
    files: ['src/**/*.{js,jsx,ts,tsx,vue}'],
    languageOptions: {
      globals: {
        ...globals.browser,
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
