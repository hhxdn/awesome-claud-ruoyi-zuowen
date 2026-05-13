App({
  globalData: {
    userInfo: null,
    userId: null,
    baseUrl: 'https://your-domain.com', // 生产环境域名
    // baseUrl: 'http://localhost:8080', // 开发环境
    token: null
  },

  onLaunch() {
    // 检查登录状态
    const token = wx.getStorageSync('token')
    const userId = wx.getStorageSync('userId')

    if (token && userId) {
    this.globalData.token = token
      this.globalData.userId = userId
    } else {
      // 自动登录
      this.login()
    }
  },

  // 微信登录
  login() {
    wx.login({
    success: (res) => {
        if (res.code) {
          // 调用后端登录接口
          wx.request({
            url: `${this.globalData.baseUrl}/mini/api/user/wxlogin`,
            method: 'POST',
            data: { code: res.code },
            success: (result) => {
          if (result.data.code === 200) {
                const { token, userInfo } = result.data.data
                this.globalData.token = token
                this.globalData.userId = userInfo.userId
                this.globalData.userInfo = userInfo

              wx.setStorageSync('token', token)
                wx.setStorageSync('userId', userInfo.userId)
            wx.setStorageSync('userInfo', userInfo)
              }
            }
        })
        }
      }
    })
  },

  // 获取用户ID
  getUserId() {
    return this.globalData.userId || wx.getStorageSync('userId') || 1
  }
})
