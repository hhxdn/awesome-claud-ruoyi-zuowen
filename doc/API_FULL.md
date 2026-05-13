# 作文批改小程序 - 完整接口文档

## 基础信息

- **基础URL**: `http://localhost:8080` (开发环境) / `https://your-domain.com` (生产环境)
- **认证方式**: 匿名访问（所有接口无需token）
- **响应格式**: JSON
- **字符编码**: UTF-8

## 统一响应格式

### 成功响应
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {}
}
```

### 失败响应
```json
{
  "code": 500,
  "msg": "错误信息"
}
```

### 分页响应
```json
{
  "code": 200,
  "msg": "查询成功",
  "rows": [],
  "total": 100
}
```

---

## 一、作文批改接口

### 1.1 提交作文批改

**接口地址**: `POST /mini/api/composition/submit`

**接口说明**: 提交作文进行批改或原创写作

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|----|------|
| userId | Long | 是 | 用户ID |
| gradeType | String | 是 | 学段：小学低年级/小学高年级/初中/高中 |
| mode | String | 是 | 业务模式：批改打分润色/原创写作 |
| title | String | 否 | 作文题目 |
| originalContent | String | 是 | 作文内容（批改模式）或题目要求（原创模式） |
| requirements | String | 否 | 写作要求 |
| wordCount | Integer | 否 | 字数要求 |

**请求示例**:

```json
{
  "userId": 1,
  "gradeType": "小学高年级",
  "mode": "批改打分润色",
  "title": "快乐的一天",
  "originalContent": "今天我去公园玩，看到了很多花。花儿很漂亮，有红的、黄的、紫的。我和妈妈一起拍了很多照片。我们还喂了鸽子，鸽子吃东西的样子很可爱。下午我们在草地上野餐，吃了三明治和水果。这真是快乐的一天！"
}
```

**响应示例**:

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "compositionId": 1,
    "status": "success",
    "result": {
      "resultId": 1,
      "compositionId": 1,
      "score": 85,
      "errorAnnotations": "1. 第一句'花儿很漂亮'建议改为'花儿五彩缤纷'，用词更生动\n2. '吃东西的样子'可以具体描写，如'啄食的样子'\n3. 建议增加心理描写，表达内心感受",
    "polishedContent": "今天，我和妈妈一起去公园游玩。\n\n刚走进公园，我就被眼前的景象吸引住了。花坛里的花儿五彩缤纷，有火红的玫瑰，金黄的菊花，还有紫色的薰衣草。它们在阳光下竞相开放，美丽极了！我和妈妈拿出相机，记录下这美好的时刻。\n\n广场上，一群鸽子正在悠闲地散步。我从包里拿出面包屑，小心翼翼地撒在地上。鸽子们立刻围了过来，低着头专心地啄食，那认真的样子真是可爱极了！\n\n到了下午，我们在绿油油的草地上铺开野餐垫。妈妈准备的三明治和水果真好吃！微风轻轻吹过，带来阵阵花香，我的心情也变得格外舒畅。\n\n这真是快乐而充实的一天！",
      "suggestions": "1. 多使用形容词和比喻句，让描写更生动形象\n2. 注意段落划分，每个场景单独成段，结构更清晰\n3. 适当加入心理描写和感受，让作文更有感染力",
      "aiModel": "claude-sonnet-4-6",
      "tokensUsed": 1523,
      "processTime": 3245,
      "createTime": "2026-05-13 23:30:15"
    }
  }
}
```

**错误响应**:

```json
{
  "code": 500,
  "msg": "用户ID不能为空"
}
```

---

### 1.2 获取批改结果

**接口地址**: `GET /mini/api/composition/result/{compositionId}`
**接口说明**: 根据作文ID获取批改结果

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|
| compositionId | Long | 是 | 作文ID |

**请求示例**:

```
GET /mini/api/composition/result/1
```

**响应示例**:

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "composition": {
      "compositionId": 1,
      "userId": 1,
      "gradeType": "小学高年级",
      "mode": "批改打分润色",
      "title": "快乐的一天",
    "originalContent": "今天我去公园玩...",
      "requirements": null,
      "wordCount": null,
      "status": "2",
      "createTime": "2026-05-13 23:30:10",
      "updateTime": "2026-05-13 23:30:15",
      "remark": null
    },
    "result": {
      "resultId": 1,
      "compositionId": 1,
      "score": 85,
      "errorAnnotations": "...",
      "polishedContent": "...",
      "suggestions": "...",
      "aiModel": "claude-sonnet-4-6",
      "tokensUsed": 1523,
      "processTime": 3245,
      "createTime": "2026-05-13 23:30:15"
    }
  }
}
```

---

### 1.3 获取作文列表

**接口地址**: `GET /mini/api/composition/list/{userId}`

**接口说明**: 获取用户的作文列表，支持分页和筛选

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|
| userId | Long | 是 | 用户ID |

**查询参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|
| gradeType | String | 否 | 学段筛选 |
| mode | String | 否 | 模式筛选 |
| status | String | 否 | 状态筛选：0待处理/1处理中/2已完成/3失败 |
| pageNum | Integer | 否 | 页码，默认1 |
| pageSize | Integer | 否 | 每页数量，默认10 |

**请求示例**:

```
GET /mini/api/composition/list/1?gradeType=小学高年级&status=2&pageNum=1&pageSize=10
```

**响应示例**:

```json
{
  "code": 200,
  "msg": "查询成功",
  "rows": [
    {
      "compositionId": 1,
      "userId": 1,
      "gradeType": "小学高年级",
      "mode": "批改打分润色",
      "title": "快乐的一天",
      "originalContent": "今天我去公园玩...",
      "status": "2",
      "createTime": "2026-05-13 23:30:10",
      "updateTime": "2026-05-13 23:30:15"
    },
    {
      "compositionId": 2,
      "userId": 1,
    "gradeType": "小学高年级",
      "mode": "原创写作",
      "title": "我的梦想",
      "originalContent": "请以'我的梦想'为题...",
      "status": "2",
      "createTime": "2026-05-12 15:20:30",
      "updateTime": "2026-05-12 15:20:35"
    }
  ],
  "total": 2
}
```

---

### 1.4 获取作文详情

**接口地址**: `GET /mini/api/composition/{compositionId}`

**接口说明**: 获取单个作文的详细信息

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|
| compositionId | Long | 是 | 作文ID |

**请求示例**:

```
GET /mini/api/composition/1
```

**响应示例**:

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "compositionId": 1,
    "userId": 1,
    "gradeType": "小学高年级",
    "mode": "批改打分润色",
    "title": "快乐的一天",
    "originalContent": "今天我去公园玩...",
    "requirements": null,
    "wordCount": null,
    "status": "2",
    "createTime": "2026-05-13 23:30:10",
    "updateTime": "2026-05-13 23:30:15",
    "remark": null
  }
}
```

---

### 1.5 删除作文

**接口地址**: `DELETE /mini/api/composition/{compositionId}`

**接口说明**: 删除指定的作文记录（同时删除批改结果）

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| compositionId | Long | 是 | 作文ID |

**请求示例**:

```
DELETE /mini/api/composition/1
```

**响应示例**:

```json
{
  "code": 200,
  "msg": "操作成功"
}
```

---

### 1.6 健康检查

**接口地址**: `GET /mini/api/composition/health`

**接口说明**: 检查服务是否正常运行

**请求示例**:

```
GET /mini/api/composition/health
```

**响应示例**:

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": "服务正常"
}
```

---

## 二、用户管理接口

### 2.1 微信登录

**接口地址**: `POST /mini/api/user/wxlogin`

**接口说明**: 微信小程序登录（当前为Mock实现）

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|---|
| code | String | 是 | 微信登录code |

**请求示例**:

```json
{
  "code": "081xYz0w3VZxxx"
}
```

**响应示例**:

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "token": "mock-token-1715623815000",
    "userInfo": {
    "userId": 1,
      "nickname": "测试用户",
    "gradeType": "小学高年级"
    }
  }
}
```

---

### 2.2 获取用户信息

**接口地址**: `GET /mini/api/user/info/{userId}`

**接口说明**: 获取用户详细信息

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | 是 | 用户ID |

**请求示例**:

```
GET /mini/api/user/info/1
```

**响应示例**:

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "userId": 1,
    "nickname": "测试用户",
    "gradeType": "小学高年级",
    "avatar": ""
  }
}
```

---

### 2.3 更新用户信息

**接口地址**: `PUT /mini/api/user/update`

**接口说明**: 更新用户信息

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|-----|------|------|------|
| userId | Long | 是 | 用户ID |
| nickname | String | 否 | 昵称 |
| gradeType | String | 否 | 学段 |
| avatar | String | 否 | 头像URL |

**请求示例**:

```json
{
  "userId": 1,
  "nickname": "小明",
  "gradeType": "初中"
}
```

**响应示例**:

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": "更新成功"
}
```

---

## 三、数据统计接口

### 3.1 获取用户统计

**接口地址**: `GET /mini/api/stats/user/{userId}`

**接口说明**: 获取用户的作文统计数据

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | 是 | 用户ID |

**请求示例**:

```
GET /mini/api/stats/user/1
```

**响应示例**:

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "totalCompositions": 15,
    "averageScore": 82,
    "highestScore": 95,
    "weeklyCount": 3,
    "gradeDistribution": {
      "小学低年级": 2,
      "小学高年级": 8,
      "初中": 5,
      "高中": 0
    },
    "modeDistribution": {
      "批改打分润色": 10,
      "原创写作": 5
    },
    "weeklyTrend": [
      {
        "date": "05-07",
        "count": 1,
        "avgScore": 80
      },
      {
        "date": "05-08",
        "count": 0,
        "avgScore": 0
      },
      {
        "date": "05-09",
        "count": 2,
        "avgScore": 85
      },
      {
        "date": "05-10",
        "count": 1,
      "avgScore": 78
      },
      {
        "date": "05-11",
        "count": 0,
        "avgScore": 0
      },
      {
        "date": "05-12",
     "count": 1,
        "avgScore": 88
      },
      {
        "date": "05-13",
        "count": 2,
        "avgScore": 90
      }
    ]
  }
}
```

---

### 3.2 获取分数分布

**接口地址**: `GET /mini/api/stats/score-distribution/{userId}`

**接口说明**: 获取用户作文的分数分布统计

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | 是 | 用户ID |

**请求示例**:

```
GET /mini/api/stats/score-distribution/1
```

**响应示例**:

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "0-59": 1,
    "60-69": 2,
    "70-79": 4,
    "80-89": 6,
    "90-100": 2
  }
}
```

---

### 3.3 获取常见错误统计

**接口地址**: `GET /mini/api/stats/common-errors/{userId}`

**接口说明**: 获取用户作文中常见错误类型的统计

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | 是 | 用户ID |

**请求示例**:

```
GET /mini/api/stats/common-errors/1
```

**响应示例**:

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": [
    {
      "type": "错别字",
      "count": 12,
      "percentage": 30
    },
    {
      "type": "标点错误",
      "count": 8,
      "percentage": 20
    },
    {
      "type": "病句",
      "count": 10,
      "percentage": 25
    },
    {
      "type": "语序不当",
      "count": 6,
      "percentage": 15
    },
    {
      "type": "用词不当",
      "count": 4,
    "percentage": 10
    }
  ]
}
```

---

## 四、状态码说明

### 作文状态 (status)

| 状态码 | 说明 |
|--------|------|
| 0 | 待处理 |
| 1 | 处理中 |
| 2 | 已完成 |
| 3 | 失败 |

### 学段类型 (gradeType)

| 值 | 说明 |
|--------|------|
| 小学低年级 | 1-3年级 |
| 小学高年级 | 4-6年级 |
| 初中 | 7-9年级 |
| 高中 | 10-12年级 |

### 业务模式 (mode)

| 值 | 说明 |
|--------|------|
| 批改打分润色 | 对已有作文进行批改 |
| 原创写作 | 根据题目原创写作 |

---

## 五、错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 500 | 服务器内部错误 |
| 400 | 请求参数错误 |
| 401 | 未授权 |
| 403 | 禁止访问 |
| 404 | 资源不存在 |

---

## 六、调用示例

### cURL示例

```bash
# 1. 健康检查
curl http://localhost:8080/mini/api/composition/health

# 2. 提交作文批改
curl -X POST http://localhost:8080/mini/api/composition/submit \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "gradeType": "小学高年级",
    "mode": "批改打分润色",
    "title": "快乐的一天",
    "originalContent": "今天我去公园玩，看到了很多花。"
  }'

# 3. 获取批改结果
curl http://localhost:8080/mini/api/composition/result/1

# 4. 获取作文列表
curl "http://localhost:8080/mini/api/composition/list/1?pageNum=1&pageSize=10"

# 5. 获取用户统计
curl http://localhost:8080/mini/api/stats/user/1
```

### JavaScript示例

```javascript
// 封装请求函数
function request(url, method = 'GET', data = null) {
  return fetch(`http://localhost:8080${url}`, {
    method: method,
    headers: {
      'Content-Type': 'application/json'
    },
    body: data ? JSON.stringify(data) : null
  }).then(res => res.json())
}

// 提交作文批改
request('/mini/api/composition/submit', 'POST', {
  userId: 1,
  gradeType: '小学高年级',
  mode: '批改打分润色',
  title: '快乐的一天',
  originalContent: '今天我去公园玩...'
}).then(res => {
  console.log(res)
})

// 获取批改结果
request('/mini/api/composition/result/1')
  .then(res => {
    console.log(res.data)
  })
```

### 微信小程序示例

```javascript
// 提交作文批改
wx.request({
  url: 'https://your-domain.com/mini/api/composition/submit',
  method: 'POST',
  data: {
    userId: 1,
    gradeType: '小学高年级',
    mode: '批改打分润色',
    title: '快乐的一天',
    originalContent: '今天我去公园玩...'
  },
  success: (res) => {
    if (res.data.code === 200) {
      console.log('提交成功', res.data.data)
      // 跳转到结果页
    wx.navigateTo({
        url: `/pages/result/result?id=${res.data.data.compositionId}`
      })
    } else {
      wx.showToast({
        title: res.data.msg,
        icon: 'none'
      })
    }
  }
})
```

---

## 七、注意事项

1. **HTTPS要求**: 生产环境必须使用HTTPS协议
2. **域名配置**: 小程序需要在后台配置request合法域名
3. **超时设置**: 批改接口可能需要较长时间（3-10秒），建议设置合理的超时时间
4. **并发限制**: 建议对同一用户的提交进行频率限制
5. **数据缓存**: 批改结果可以缓存，避免重复请求
6. **错误处理**: 所有接口调用都应该有错误处理逻辑
7. **参数验证**: 前端应该先验证参数，再调用接口
8. **Token管理**: 当前为匿名访问，生产环境建议添加token认证

---

## 八、更新日志

### v1.0.0 (2026-05-13)
- 初始版本发布
- 提供12个接口
- 支持作文批改和原创写作
- 支持数据统计功能

---

**文档版本**: v1.0.0  
**最后更新**: 2026-05-13  
**维护者**: Claude AI
