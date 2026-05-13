/**
 * 格式化日期
 */
export function formatDate(date, format = 'YYYY-MM-DD HH:mm:ss') {
  if (!date) return ''

  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hour = String(d.getHours()).padStart(2, '0')
  const minute = String(d.getMinutes()).padStart(2, '0')
  const second = String(d.getSeconds()).padStart(2, '0')

  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hour)
    .replace('mm', minute)
    .replace('ss', second)
}

/**
 * 获取相对时间
 */
export function getRelativeTime(date) {
  if (!date) return ''

  const now = new Date()
  const target = new Date(date)
  const diff = now - target

  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour

  if (diff < minute) {
    return '刚刚'
  } else if (diff < hour) {
    return `${Math.floor(diff / minute)}分钟前`
  } else if (diff < day) {
    return `${Math.floor(diff / hour)}小时前`
  } else if (diff < 7 * day) {
    return `${Math.floor(diff / day)}天前`
  } else {
    return formatDate(date, 'YYYY-MM-DD')
  }
}

/**
 * 获取分数等级
 */
export function getScoreLevel(score) {
  if (score >= 90) return { level: '优秀', color: '#52C41A' }
  if (score >= 80) return { level: '良好', color: '#1890FF' }
  if (score >= 70) return { level: '中等', color: '#FA8C16' }
  if (score >= 60) return { level: '及格', color: '#FAAD14' }
  return { level: '不及格', color: '#F5222D' }
}

/**
 * 防抖函数
 */
export function debounce(fn, delay = 500) {
  let timer = null
  return function(...args) {
    if (timer) clearTimeout(timer)
  timer = setTimeout(() => {
      fn.apply(this, args)
    }, delay)
  }
}

/**
 * 节流函数
 */
export function throttle(fn, delay = 500) {
  let lastTime = 0
  return function(...args) {
    const now = Date.now()
  if (now - lastTime >= delay) {
      fn.apply(this, args)
      lastTime = now
    }
  }
}

/**
 * 复制到剪贴板
 */
export function copyToClipboard(text) {
  return new Promise((resolve, reject) => {
    wx.setClipboardData({
      data: text,
      success: () => {
      wx.showToast({
          title: '已复制',
          icon: 'success'
        })
        resolve()
      },
      fail: reject
    })
  })
}

/**
 * 显示加载提示
 */
export function showLoading(title = '加载中...') {
  wx.showLoading({
    title: title,
    mask: true
  })
}

/**
 * 隐藏加载提示
 */
export function hideLoading() {
  wx.hideLoading()
}

/**
 * 显示成功提示
 */
export function showSuccess(title = '操作成功') {
  wx.showToast({
    title: title,
    icon: 'success'
  })
}

/**
 * 显示错误提示
 */
export function showError(title = '操作失败') {
  wx.showToast({
    title: title,
    icon: 'none'
  })
}

/**
 * 确认对话框
 */
export function showConfirm(content, title = '提示') {
  return new Promise((resolve, reject) => {
    wx.showModal({
      title: title,
      content: content,
      success: (res) => {
        if (res.confirm) {
          resolve()
        } else {
       reject()
        }
      }
    })
  })
}
