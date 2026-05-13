const app = getApp()
import { getUserStats } from '../../api/composition'
import { showConfirm } from '../../utils/util'

Page({
  data: {
    userInfo: {},
    stats: {
      totalCompositions: 0,
      averageScore: 0,
      highestScore: 0
    }
  },

  onLoad() {
    this.loadData()
  },

  onShow() {
    this.loadData()
  },

  // 加载数据
  async loadData() {
    // 获取用户信息
    const userInfo = wx.getStorageSync('userInfo') || {}
    this.setData({ userInfo: userInfo })

    // 获取统计数据
    try {
      const userId = app.getUserId()
      const res = await getUserStats(userId)
      this.setData({
        stats: res.data
      })
    } catch (err) {
      console.error('加载统计失败', err)
    }
  },

  // 编辑学段
  editGrade() {
    const gradeTypes = ['小学低年级', '小学高年级', '初中', '高中']
    const currentIndex = gradeTypes.indexOf(this.data.userInfo.gradeType || '小学高年级')

    wx.showActionSheet({
      itemList: gradeTypes,
    success: (res) => {
      const gradeType = gradeTypes[res.tapIndex]
        const userInfo = { ...this.data.userInfo, gradeType: gradeType }

     this.setData({ userInfo: userInfo })
        wx.setStorageSync('userInfo', userInfo)
        app.globalData.userInfo = userInfo
        wx.showToast({
          title: '设置成功',
          icon: 'success'
        })
      }
    })
  },

  // 查看统计
  viewStats() {
  wx.showToast({
      title: '功能开发中',
      icon: 'none'
    })
  },

  // 关于我们
  about() {
    wx.showModal({
      title: '关于我们',
      content: '作文批改助手 v1.0.0\n\n基于AI技术的智能作文批改工具，帮助学生提升写作水平。',
      showCancel: false
    })
  },

  // 意见反馈
  feedback() {
    wx.showToast({
      title: '功能开发中',
      icon: 'none'
    })
  },

  // 退出登录
  async logout() {
    try {
      await showConfirm('确定要退出登录吗？')

      wx.clearStorageSync()
      app.globalData.token = null
      app.globalData.userId = null
      app.globalData.userInfo = null

      wx.showToast({
        title: '已退出',
        icon: 'success'
      })

      // 重新登录
      setTimeout(() => {
        app.login()
        this.loadData()
      }, 1000)
    } catch (err) {
      // 用户取消
    }
  }
})
