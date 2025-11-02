import js from '@eslint/js';
import pluginVue from 'eslint-plugin-vue';
import globals from 'globals';

export default [
  // 忽略
  { ignores: ['dist', 'node_modules', 'coverage', '.vite', '**/*.min.js'] },

  // JS 推荐规则
  js.configs.recommended,

  // Vue 推荐规则
  ...pluginVue.configs['flat/recommended'],

  // 通用规则（应用于所有文件）
  {
    languageOptions: {
      ecmaVersion: 'latest',
      sourceType: 'module',
    },
    rules: {
      // 质量基础
      'no-unused-vars': ['warn', { args: 'none', ignoreRestSiblings: true }],
      'no-console': ['warn', { allow: ['warn', 'error'] }],
      'no-debugger': 'warn',
      'vue/multi-word-component-names': 'off',

      // 最小风格（替代 Prettier 的常用项）
      quotes: ['error', 'single', { avoidEscape: true }],
      semi: ['error', 'always'],
      indent: ['error', 2, { SwitchCase: 1 }],
      'comma-dangle': ['error', 'always-multiline'],
      'object-curly-spacing': ['error', 'always'],
      'eol-last': ['error', 'always'],
    },
  },

  // 浏览器代码（包含 .vue）声明浏览器全局与 <script setup> 宏
  {
    files: ['src/**/*.{js,jsx,ts,tsx,vue}'],
    languageOptions: {
      globals: {
        ...globals.browser,
        defineProps: 'readonly',
        defineEmits: 'readonly',
        defineExpose: 'readonly',
        withDefaults: 'readonly',
      },
    },
  },

  // Node 侧配置/脚本声明 Node 全局
  {
    files: ['*.config.*', 'vite.config.*', 'scripts/**/*.*'],
    languageOptions: {
      globals: {
        ...globals.node,
      },
    },
  },
];

