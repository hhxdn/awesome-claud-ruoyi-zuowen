import { getResult } from '../../api/composition'
import { formatDate, getScoreLevel, copyToClipboard, showLoading, hideLoading } from '../../utils/util'

Page({
  data: {
    compositionId: null,
    composition: null,
    result: null,
    loading: true,
    scoreColor: '',
    scoreLevel: ''
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ compositionId: options.id })
    this.loadData()
    }
  },

  // 加载数据
  async loadData() {
    showLoading('加载中...')

    try {
      const res = await getResult(this.data.compositionId)
      const { composition, result } = res.data

      // 格式化时间
      composition.createTime = formatDate(composition.createTime)

      // 获取分数等级
      let scoreColor = '#999999'
      let scoreLevel = ''
      if (result && result.score) {
        const level = getScoreLevel(result.score)
        scoreColor = level.color
        scoreLevel = level.level
      }

      this.setData({
        composition: composition,
        result: result,
        scoreColor: scoreColor,
        scoreLevel: scoreLevel,
        loading: false
      })

      hideLoading()
  } catch (err) {
      hideLoading()
      this.setData({ loading: false })
    }
  },

  // 复制内容
  copyContent() {
    if (this.data.result && this.data.result.polishedContent) {
      copyToClipboard(this.data.result.polishedContent)
    }
  },

  // 返回
  goBack() {
    wx.navigateBack()
  },

  // 再批改一篇
  submitAgain() {
    wx.redirectTo({
      url: '/pages/submit/submit'
    })
  }
})
