import { defineStore } from 'pinia'
import { post } from '../../utils/api-utils/request' // 你的请求工具路径

export const useUserStore = defineStore('user', {
  // 1. 定义状态：对应接口返回的 data 结构
  state: () => ({
    token: '',
    userInfo: {
      userId: null,
      username: ''
    }
  }),

  // 2. 定义动作
  actions: {
    // 登录动作
    async login(loginForm) {
      try {
        // 根据 OpenAPI 文档，请求体需要 loginIdentifier 和 password
        const res = await post('/api/admin/login', {
          loginIdentifier: loginForm.account, // 前端字段映射到后端字段
          password: loginForm.password
        })
        console.log(res);
        // 假设你的 request 工具直接返回 axios 的 response，或者经过拦截器处理后的 data
        // 这里根据你提供的 API 文档结构 (code, msg, data) 进行判断
        // 注意：这里需要根据你 request 拦截器的实际返回进行微调
        const resData = res.data ? res.data : res; 

        if (resData.code === 0) {
          // 登录成功，更新状态
          this.token = resData.data.token
          this.userInfo = resData.data.adminInfo
          return { success: true }
        } else {
          // 业务逻辑错误 (如密码错误)
          return { success: false, msg: resData.msg || '登录失败' }
        }
      } catch (error) {
        console.error('登录请求异常:', error)
        return { success: false, msg: '网络异常，请稍后重试' }
      }
    },

    // 登出动作
    logout() {
      this.token = ''
      this.userInfo = {}
      // 如果需要，这里还可以调用后端的登出接口
      // localStorage 会被插件自动清除（如果配置了 null）或者被置空
    }
  },

  // 3. 配置持久化 (核心部分)
  persist: {
    key: 'admin-user-store', // 自定义在 localStorage 中的 key 名
    storage: localStorage,   // 存储位置，默认就是 localStorage
    paths: ['token', 'userInfo'], // 指定只持久化 token 和用户信息
  }
})