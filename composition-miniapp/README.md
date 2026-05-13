# 作文批改小程序

基于微信小程序的作文批改助手前端代码。

## 功能特性

- ✅ 作文批改打分润色
- ✅ 根据题目原创写作
- ✅ 历史记录管理
- ✅ 数据统计分析
- ✅ 多学段支持
- ✅ OCR拍照识别（待接入）

## 技术栈

- 微信小程序原生开发
- ES6+ JavaScript
- WXML + WXSS
- Promise异步处理

## 目录结构

```
composition-miniapp/
├── pages/           # 页面
│   ├── index/            # 首页
│   ├── submit/         # 提交批改
│   ├── result/           # 批改结果
│   ├── history/          # 历史记录
│   └── mine/             # 我的
├── api/              # API接口
│   └── composition.js    # 作文相关接口
├── utils/          # 工具函数
│   └── util.js           # 通用工具
├── images/         # 图片资源
├── app.js              # 小程序入口
├── app.json            # 小程序配置
├── app.wxss            # 全局样式
└── project.config.json # 项目配置
```

## 快速开始

### 1. 配置后端地址

编辑 `app.js`，修改 `baseUrl`:

```javascript
globalData: {
  baseUrl: 'https://your-domain.com', // 生产环境
  // baseUrl: 'http://localhost:8080', // 开发环境
}
```

### 2. 配置小程序AppID

编辑 `project.config.json`，修改 `appid`:

```json
{
  "appid": "your-appid"
}
```

### 3. 导入项目

1. 打开微信开发者工具
2. 选择"导入项目"
3. 选择 `composition-miniapp` 目录
4. 填入AppID
5. 点击"导入"

### 4. 配置服务器域名

在微信小程序后台配置以下域名：

**request合法域名**:
- `https://your-domain.com`

**uploadFile合法域名**:
- `https://your-domain.com`

**downloadFile合法域名**:
- `https://your-domain.com`

### 5. 编译运行

点击"编译"按钮即可在模拟器中预览。

## 页面说明

### 首页 (index)
- 显示用户统计数据
- 快速操作入口
- 最近作文列表

### 提交批改 (submit)
- 模式选择（批改/原创）
- 学段选择
- 作文内容输入
- OCR拍照识别

### 批改结果 (result)
- 分数展示
- 错误标注
- 润色后作文
- 提分建议

### 历史记录 (history)
- 作文列表
- 筛选功能
- 分页加载

### 我的 (mine)
- 用户信息
- 数据统计
- 学段设置
- 关于/反馈

## API接口

所有接口封装在 `api/composition.js` 中：

```javascript
// 提交作文批改
submitComposition(data)

// 获取批改结果
getResult(compositionId)

// 获取作文列表
getCompositionList(userId, params)

// 获取用户统计
getUserStats(userId)
```

## 工具函数
`utils/util.js` 提供常用工具函数：

```javascript
// 日期格式化
formatDate(date, format)

// 相对时间
getRelativeTime(date)

// 分数等级
getScoreLevel(score)

// 复制到剪贴板
copyToClipboard(text)

// 加载提示
showLoading(title)
hideLoading()

// 成功/错误提示
showSuccess(title)
showError(title)

// 确认对话框
showConfirm(content, title)
```

## 样式规范

### 颜色
- 主色: `#4A90E2`
- 成功: `#52C41A`
- 警告: `#FA8C16`
- 错误: `#F5222D`
- 文字: `#333333` / `#6666` / `#999999`
- 背景: `#F5F7FA`

### 圆角
- 小: `8rpx`
- 中: `12rpx`
- 大: `16rpx`

### 间距
- 小: `20rpx`
- 中: `30rpx`
- 大: `40rpx`

## 开发建议

1. **接口调用**: 所有接口调用都经过统一封装，自动处理token和错误
2. **加载状态**: 使用 `showLoading/hideLoading` 显示加载状态
3. **错误处理**: 使用 `try/catch` 捕获异常，使用 `showError` 提示用户
4. **数据缓存**: 使用 `wx.setStorageSync/getStorageSync` 缓存用户信息
5. **页面刷新**: 在 `onShow` 中刷新数据，确保数据最新

## 待开发功能

- [ ] OCR拍照识别接入
- [ ] 作文收藏功能
- [ ] 作文分享功能
- [ ] 语音朗读
- [ ] 数据统计图表
- [ ] 消息推送
- [ ] 支付功能

## 注意事项

1. **域名配置**: 生产环境必须使用HTTPS
2. **AppID配置**: 需要在微信公众平台注册小程序
3. **权限申请**: 需要申请相机、相册等权限
4. **体验版测试**: 发布前先发布体验版测试
5. **审核规范**: 遵守微信小程序审核规范

## 发布流程

1. 修改版本号
2. 编译代码
3. 上传代码
4. 提交审核
5. 发布上线

## 联系方式

- 文档: [../doc/](../doc/)
- 后端仓库: [Gitee](https://gitee.com/hhxdn/awesome-claude-ruoyi-zuowen)

---

**Version: 1.0.0**
