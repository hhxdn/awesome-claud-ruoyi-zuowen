const app = getApp()
import { getCompositionList } from '../../api/composition'
import { getRelativeTime, getScoreLevel } from '../../utils/util'

Page({
  data: {
    modes: ['全部模式', '批改打分润色', '原创写作'],
  modeIndex: 0,
    statuses: ['全部状态', '已完成', '处理中', '待处理'],
    statusIndex: 0,
    list: [],
    pageNum: 1,
    pageSize: 10,
    hasMore: true,
    loadingMore: false
  },

  onLoad() {
    this.loadData()
  },

  onShow() {
    // 刷新列表
    this.setData({
      list: [],
      pageNum: 1,
      hasMore: true
    })
    this.loadData()
  },

  // 加载数据
  async loadData() {
    const userId = app.getUserId()
    const { modes, modeIndex, statuses, statusIndex, pageNum, pageSize } = this.data

    const params = {
    pageNum: pageNum,
      pageSize: pageSize
    }

    // 模式筛选
    if (modeIndex > 0) {
      params.mode = modes[modeIndex]
    }

    // 状态筛选
    if (statusIndex > 0) {
      const statusMap = { '已完成': '2', '处理中': '1', '待处理': '0' }
      params.status = statusMap[statuses[statusIndex]]
    }

    try {
      const res = await getCompositionList(userId, params)
      const list = res.rows.map(item => {
        const scoreInfo = item.score ? getScoreLevel(item.score) : null
      return {
       ...item,
          createTime: getRelativeTime(item.createTime),
          scoreColor: scoreInfo ? scoreInfo.color : ''
        }
      })

      this.setData({
        list: this.data.list.concat(list),
        hasMore: res.rows.length >= pageSize
      })
    } catch (err) {
      console.error('加载失败', err)
    }
  },

  // 模式筛选
  onModeChange(e) {
    this.setData({
      modeIndex: e.detail.value,
      list: [],
      pageNum: 1,
      hasMore: true
    })
    this.loadData()
  },

  // 状态筛选
  onStatusChange(e) {
    this.setData({
      statusIndex: e.detail.value,
   list: [],
      pageNum: 1,
      hasMore: true
    })
    this.loadData()
  },

  // 加载更多
  loadMore() {
    if (this.data.loadingMore || !this.data.hasMore) return

    this.setData({
      pageNum: this.data.pageNum + 1,
      loadingMore: true
    })

    this.loadData().then(() => {
      this.setData({ loadingMore: false })
    })
  },

  // 查看详情
  viewDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/result/result?id=${id}`
    })
  },

  // 去提交页
  goSubmit() {
    wx.switchTab({
      url: '/pages/submit/submit'
    })
  }
})
