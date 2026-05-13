const app = getApp()
import { submitComposition } from '../../api/composition'
import { showLoading, hideLoading, showError, showSuccess } from '../../utils/util'

Page({
  data: {
    mode: '批改打分润色',
    gradeTypes: ['小学低年级', '小学高年级', '初中', '高中'],
    gradeTypeIndex: 1,
    title: '',
    content: '',
    requirements: '',
    wordCount: '',
    submitting: false
  },

  onLoad(options) {
    if (options.mode) {
   this.setData({ mode: options.mode })
    }

    // 获取用户默认学段
    const userInfo = wx.getStorageSync('userInfo')
    if (userInfo && userInfo.gradeType) {
      const index = this.data.gradeTypes.indexOf(userInfo.gradeType)
      if (index >= 0) {
        this.setData({ gradeTypeIndex: index })
      }
    }
  },

  // 选择模式
  selectMode(e) {
    const mode = e.currentTarget.dataset.mode
    this.setData({
      mode: mode,
      title: '',
      content: '',
      requirements: '',
      wordCount: ''
    })
  },

  // 学段变化
  onGradeChange(e) {
    this.setData({
      gradeTypeIndex: e.detail.value
    })
  },

  // 输入事件
  onTitleInput(e) {
    this.setData({ title: e.detail.value })
  },

  onContentInput(e) {
    this.setData({ content: e.detail.value })
  },

  onRequirementsInput(e) {
    this.setData({ requirements: e.detail.value })
  },

  onWordCountInput(e) {
    this.setData({ wordCount: e.detail.value })
  },

  // 拍照识别
  chooseImage() {
    wx.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['camera', 'album'],
      success: (res) => {
        showLoading('识别中...')

        // TODO: 调用OCR识别接口
        // 这里使用模拟数据
        setTimeout(() => {
          hideLoading()
          this.setData({
            content: '今天我去公园玩，看到了很多花。花儿很漂亮，有红的、黄的、紫的。我和妈妈一起拍了很多照片。'
          })
       showSuccess('识别成功')
        }, 1500)
    }
    })
  },

  // 提交
  async submit() {
    const { mode, gradeTypes, gradeTypeIndex, title, content, requirements, wordCount } = this.data

    // 验证
    if (mode === '批改打分润色') {
      if (!content.trim()) {
        showError('请输入作文内容')
        return
      }
  } else {
      if (!title.trim()) {
        showError('请输入作文题目')
        return
      }
    }

    this.setData({ submitting: true })
    showLoading('提交中...')

    try {
      const userId = app.getUserId()
      const data = {
        userId: userId,
        gradeType: gradeTypes[gradeTypeIndex],
        mode: mode,
        title: title,
        originalContent: mode === '批改打分润色' ? content : title,
        requirements: requirements,
        wordCount: wordCount ? parseInt(wordCount) : null
      }

      const res = await submitComposition(data)
      hideLoading()

      if (res.data.status === 'success') {
        showSuccess('提交成功')
        // 跳转到结果页
        setTimeout(() => {
          wx.redirectTo({
            url: `/pages/result/result?id=${res.data.compositionId}`
          })
     }, 1000)
      } else {
        showError(res.data.message || '提交失败')
        this.setData({ submitting: false })
      }
    } catch (err) {
      hideLoading()
      showError('提交失败，请重试')
      this.setData({ submitting: false })
    }
  }
})
