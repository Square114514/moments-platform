// 无依赖的共享 ESLint 片段（frontend 与 uniapp 共用）
// 仅提供忽略项、通用规则与 <script setup> 宏声明；
// 各项目自行组合 @eslint/js / eslint-plugin-vue / globals。
export default [
  // 忽略
  { ignores: ['dist', 'node_modules', 'coverage', '.vite', '**/*.min.js'] },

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

  // 浏览器代码（包含 .vue）声明 <script setup> 宏（不引入 browser 全局）
  {
    files: ['src/**/*.{js,jsx,ts,tsx,vue}'],
    languageOptions: {
      globals: {
        defineProps: 'readonly',
        defineEmits: 'readonly',
        defineExpose: 'readonly',
        withDefaults: 'readonly',
      },
    },
  },
];
