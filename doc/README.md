# 作文批改小程序 - 快速开始

## 1. 数据库初始化

```bash
# 连接MySQL数据库
mysql -u root -p

# 创建数据库(如果使用现有RuoYi数据库可跳过)
CREATE DATABASE IF NOT EXISTS ry DEFAULT CHARACTER SET utf8mb4;
USE ry;

# 执行作文批改表结构
source sql/composition.sql;
```

## 2. 配置Claude API

编辑 `ruoyi-admin/src/main/resources/application-druid.yml`，添加:

```yaml
# Claude API配置
claude:
  api:
    key: sk-ant-xxxxx  # 替换为你的Claude API Key
    url: https://api.anthropic.com/v1/messages
    model: claude-sonnet-4-6
```

或使用环境变量:
```bash
export CLAUDE_API_KEY=sk-ant-xxxxx
```

## 3. 启动项目

```bash
# 后端启动
cd ruoyi-admin
mvn clean install
mvn spring-boot:run

# 或使用启动脚本
./ry.sh
```

## 4. 测试接口

### 健康检查
```bash
curl http://localhost:8080/mini/api/composition/health
```

### 提交作文批改
```bash
curl -X POST http://localhost:8080/mini/api/composition/submit \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "gradeType": "小学高年级",
    "mode": "批改打分润色",
    "originalContent": "今天我去公园玩，看到了很多花。花儿很漂亮，有红的、黄的、紫的。我和妈妈一起拍了很多照片。我们还喂了鸽子，鸽子吃东西的样子很可爱。下午我们在草地上野餐，吃了三明治和水果。这真是快乐的一天！",
    "title": "快乐的一天"
  }'
```

### 原创写作
```bash
curl -X POST http://localhost:8080/mini/api/composition/submit \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "gradeType": "初中",
    "mode": "原创写作",
    "originalContent": "请以'成长的烦恼'为题，写一篇不少于600字的作文",
    "title": "成长的烦恼",
    "requirements": "记叙文，不少于600字，要有真情实感"
  }'
```

## 5. 小程序集成示例

### 微信小程序调用示例

```javascript
// api/composition.js
const BASE_URL = 'http://your-domain.com'

// 提交作文批改
export function submitComposition(data) {
  return wx.request({
    url: `${BASE_URL}/mini/api/composition/submit`,
    method: 'POST',
    data: data
  })
}

// 获取批改结果
export function getResult(compositionId) {
  return wx.request({
    url: `${BASE_URL}/mini/api/composition/result/${compositionId}`,
    method: 'GET'
  })
}

// 获取作文列表
export function getList(userId, params) {
  return wx.request({
    url: `${BASE_URL}/mini/api/composition/list/${userId}`,
    method: 'GET',
    data: params
  })
}

// pages/submit/submit.js
import { submitComposition, getResult } from '../../api/composition'

Page({
  data: {
    gradeType: '小学高年级',
    mode: '批改打分润色',
    content: ''
  },

  // 提交批改
  async handleSubmit() {
    wx.showLoading({ title: '批改中...' })
    
    try {
      const res = await submitComposition({
        userId: wx.getStorageSync('userId'),
        gradeType: this.data.gradeType,
        mode: this.data.mode,
        originalContent: this.data.content
      })
      
      if (res.data.code === 200) {
        const result = res.data.data.result
        wx.hideLoading()
        
        // 跳转到结果页
        wx.navigateTo({
          url: `/pages/result/result?id=${res.data.data.compositionId}`
        })
      }
    } catch (err) {
      wx.hideLoading()
      wx.showToast({ title: '批改失败', icon: 'none' })
    }
  }
})
```

## 6. 项目结构

```
ruoyi-zuowen/
├── sql/
│   └── composition.sql              # 数据库表结构
├── ruoyi-system/
│   └── src/main/java/com/ruoyi/system/
│       ├── domain/                # 实体类
│       │   ├── MiniComposition.java
│       │   └── MiniCompositionResult.java
│       ├── mapper/           # Mapper接口
│       │   ├── MiniCompositionMapper.java
│       │   └── MiniCompositionResultMapper.java
│       ├── service/                 # Service接口
│       │   └── IMiniCompositionService.java
│       └── service/impl/            # Service实现
│        ├── MiniCompositionServiceImpl.java
│           └── ClaudeAIService.java
├── ruoyi-admin/
│   └── src/main/java/com/ruoyi/web/controller/mini/
│       └── MiniCompositionController.java  # 小程序API
└── doc/
    ├── API.md                     # 接口文档
    └── README.md              # 快速开始
```

## 7. 常见问题

### Q: Claude API调用失败?
A: 检查API Key是否正确配置，网络是否能访问api.anthropic.com

### Q: 数据库连接失败?
A: 检查application-druid.yml中的数据库配置

### Q: 小程序无法访问接口?
A: 
1. 检查服务器域名是否在小程序后台配置
2. 确保使用HTTPS协议
3. 检查SecurityConfig中是否已添加/mini/api/**匿名访问

### Q: 如何修改AI模型?
A: 在application.yml中修改claude.api.model配置

## 8. 生产部署建议

1. **使用HTTPS**: 小程序要求后端必须使用HTTPS
2. **配置域名白名单**: 在微信小程序后台配置服务器域名
3. **API Key安全**: 不要将API Key提交到代码仓库
4. **添加用户认证**: 生产环境建议添加用户登录验证
5. **限流保护**: 添加接口限流防止滥用
6. **日志监控**: 配置日志收集和监控告警

## 9. 下一步

- [ ] 添加用户登录功能
- [ ] 实现微信小程序前端
- [ ] 添加作文模板库
- [ ] 实现作文收藏功能
- [ ] 添加历史记录查询
- [ ] 实现批量批改
- [ ] 添加数据统计分析
