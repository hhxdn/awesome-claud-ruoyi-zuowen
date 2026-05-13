const app = getApp()
import { getCompositionList, getUserStats } from '../../api/composition'
import { formatDate, getRelativeTime } from '../../utils/util'

Page({
  data: {
    gradeType: '小学高年级',
    stats: {
      totalCompositions: 0,
      averageScore: 0,
      weeklyCount: 0
    },
    recentList: []
  },

  onLoad() {
    this.loadData()
  },

  onShow() {
    this.loadData()
  },

  // 加载数据
  async loadData() {
    const userId = app.getUserId()

    try {
      // 加载统计数据
      const statsRes = await getUserStats(userId)
      this.setData({
        stats: statsRes.data
      })

      // 加载最近作文
      const listRes = await getCompositionList(userId, {
     pageNum: 1,
        pageSize: 5
    })

      const list = listRes.rows.map(item => ({
        ...item,
        createTime: getRelativeTime(item.createTime)
      }))

      this.setData({
        recentList: list
      })

      // 获取用户信息
      const userInfo = wx.getStorageSync('userInfo')
   if (userInfo && userInfo.gradeType) {
        this.setData({
          gradeType: userInfo.gradeType
        })
      }
    } catch (err) {
      console.error('加载数据失败', err)
    }
  },

  // 去批改页面
  goSubmit() {
    wx.navigateTo({
      url: '/pages/submit/submit?mode=批改打分润色'
    })
  },

  // 去原创写作
  goWrite() {
    wx.navigateTo({
      url: '/pages/submit/submit?mode=原创写作'
    })
  },

  // 去历史记录
  goHistory() {
    wx.switchTab({
      url: '/pages/history/history'
    })
  },

  // 查看详情
  viewDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/result/result?id=${id}`
    })
  }
})
