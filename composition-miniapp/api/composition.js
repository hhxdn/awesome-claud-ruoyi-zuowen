const app = getApp()

/**
 * 网络请求封装
 */
function request(options) {
  return new Promise((resolve, reject) => {
    wx.request({
      url: `${app.globalData.baseUrl}${options.url}`,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        'Authorization': app.globalData.token || ''
      },
      success: (res) => {
      if (res.data.code === 200) {
          resolve(res.data)
        } else {
          wx.showToast({
          title: res.data.msg || '请求失败',
         icon: 'none'
          })
          reject(res.data)
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '网络请求失败',
       icon: 'none'
        })
        reject(err)
      }
    })
  })
}

/**
 * 提交作文批改
 */
export function submitComposition(data) {
  return request({
    url: '/mini/api/composition/submit',
    method: 'POST',
    data: data
  })
}

/**
 * 获取批改结果
 */
export function getResult(compositionId) {
  return request({
  url: `/mini/api/composition/result/${compositionId}`,
    method: 'GET'
  })
}

/**
 * 获取作文列表
 */
export function getCompositionList(userId, params) {
  return request({
    url: `/mini/api/composition/list/${userId}`,
    method: 'GET',
    data: params
  })
}

/**
 * 获取作文详情
 */
export function getCompositionDetail(compositionId) {
  return request({
    url: `/mini/api/composition/${compositionId}`,
    method: 'GET'
  })
}

/**
 * 删除作文
 */
export function deleteComposition(compositionId) {
  return request({
    url: `/mini/api/composition/${compositionId}`,
    method: 'DELETE'
  })
}

/**
 * 获取用户统计
 */
export function getUserStats(userId) {
  return request({
    url: `/mini/api/stats/user/${userId}`,
    method: 'GET'
  })
}

/**
 * 获取分数分布
 */
export function getScoreDistribution(userId) {
  return request({
    url: `/mini/api/stats/score-distribution/${userId}`,
    method: 'GET'
  })
}

/**
 * 获取常见错误
 */
export function getCommonErrors(userId) {
  return request({
    url: `/mini/api/stats/common-errors/${userId}`,
    method: 'GET'
  })
}
