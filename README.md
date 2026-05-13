# 作文批改小程序 - 完整解决方案

基于RuoYi-Vue + 微信小程序 + Claude AI的中小学作文批改系统。

## 项目简介

本项目提供完整的作文批改解决方案，包括：
- **后端服务**: 基于RuoYi-Vue框架的Spring Boot后端
- **小程序前端**: 微信小程序原生开发
- **AI服务**: 集成Claude API实现智能批改

## 功能特性

### 作文批改打分润色
- ✅ 100分制智能评分
- ✅ 逐句错误标注（错别字、病句、标点等）
- ✅ 全篇精修润色
- ✅ 3条提分建议

### 根据题目原创写作
- ✅ 自动识别题目和要求
- ✅ 匹配学段写作水平
- ✅ 符合考场作文风格

### 多学段支持
- 小学低年级
- 小学高年级
- 初中
- 高中

### 数据统计
- 作文数量统计
- 平均分/最高分
- 分数分布
- 常见错误分析

## 技术栈

### 后端
- Spring Boot 4.x
- MyBatis
- Spring Security + JWT
- MySQL 8.0
- Redis 6.0
- Claude API (Anthropic)

### 前端
- 微信小程序原生开发
- ES6+ JavaScript
- Promise异步处理

## 项目结构

```
awesome-claud-ruoyi-zuowen/
├── composition-miniapp/      # 微信小程序前端
│   ├── pages/               # 页面
│   ├── api/              # API接口
│   ├── utils/                # 工具函数
│   └── README.md               # 小程序文档
├── ruoyi-admin/              # 后端Web服务
│   └── controller/mini/        # 小程序API
├── ruoyi-system/             # 系统模块
│   ├── domain/               # 实体类
│   ├── mapper/                 # Mapper
│   └── service/                # 服务层
├── sql/                      # 数据库脚本
│   └── composition.sql         # 作文批改表结构
├── doc/                      # 文档
│   ├── API.md          # 接口文档
│   └── README.md           # 快速开始
├── deploy.sh             # 一键部署脚本
├── test-api.sh               # API测试脚本
└── README.md                 # 项目说明
```

## 快速开始

### 环境要求
**后端**:
- JDK 17+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.6+

**前端**:
- 微信开发者工具
- 微信小程序账号

### 一键部署后端

```bash
# 克隆项目
git clone https://gitee.com/hhxdn/awesome-claude-ruoyi-zuowen.git
cd awesome-claud-ruoyi-zuowen

# 运行部署脚本
chmod +x deploy.sh
./deploy.sh
```

### 手动部署后端

```bash
# 1. 初始化数据库
mysql -u root -p < sql/composition.sql

# 2. 配置Claude API Key
export CLAUDE_API_KEY=sk-ant-xxxxx

# 3. 修改数据库配置
vim ruoyi-admin/src/main/resources/application-druid.yml

# 4. 编译启动
mvn clean install
cd ruoyi-admin
mvn spring-boot:run
```

### 部署小程序

```bash
# 1. 修改后端地址
vim composition-miniapp/app.js
# 修改 baseUrl 为你的后端地址

# 2. 配置AppID
vim composition-miniapp/project.config.json
# 修改 appid 为你的小程序AppID

# 3. 导入项目
# 打开微信开发者工具
# 选择"导入项目"
# 选择 composition-miniapp 目录

# 4. 配置服务器域名
# 在微信小程序后台配置request合法域名
```

## 接口文档

### 后端API

| 接口 | 方法 | 说明 |
|------|------|------|
| `/mini/api/composition/submit` | POST | 提交作文批改 |
| `/mini/api/composition/result/{id}` | GET | 获取批改结果 |
| `/mini/api/composition/list/{userId}` | GET | 获取作文列表 |
| `/mini/api/composition/{id}` | GET | 获取作文详情 |
| `/mini/api/composition/{id}` | DELETE | 删除作文 |
| `/mini/api/stats/user/{userId}` | GET | 获取用户统计 |

详细文档: [doc/API.md](doc/API.md)

### 小程序页面

- **首页**: 统计数据、快速操作、最近作文
- **提交批改**: 模式选择、学段选择、内容输入
- **批改结果**: 分数展示、错误标注、润色作文
- **历史记录**: 列表展示、筛选功能
- **我的**: 用户信息、数据统计、设置

## 配置说明

### Claude API配置

在 `application-druid.yml` 中配置:

```yaml
claude:
  api:
    key: sk-ant-xxxxx
    url: https://api.anthropic.com/v1/messages
    model: claude-sonnet-4-6
```

或使用环境变量:
```bash
export CLAUDE_API_KEY=sk-ant-xxxxx
```

### 数据库配置

```yaml
spring:
  datasource:
    druid:
      master:
        url: jdbc:mysql://localhost:3306/ry-vue
        username: root
        password: your-password
```

### 小程序配置

```javascript
// app.js
globalData: {
  baseUrl: 'https://your-domain.com'
}
```

## 测试

### 后端测试

```bash
# 健康检查
curl http://localhost:8080/mini/api/composition/health

# 运行测试脚本
./test-api.sh
```

### 小程序测试

在微信开发者工具中点击"编译"按钮预览。

## 数据库表结构

### mini_composition (作文记录表)
- composition_id: 作文ID
- user_id: 用户ID
- grade_type: 学段
- mode: 业务模式
- original_content: 原文内容
- status: 状态

### mini_composition_result (批改结果表)
- result_id: 结果ID
- composition_id: 作文ID
- score: 分数
- error_annotations: 错误标注
- polished_content: 润色后作文
- suggestions: 提分建议

### mini_user (用户表)
- user_id: 用户ID
- openid: 微信openid
- nickname: 昵称
- grade_type: 默认学段

## 开发指南

详细开发文档: [CLAUDE.md](CLAUDE.md)

### 后端开发

1. 在 `domain` 包创建实体类
2. 在 `mapper` 包创建Mapper接口和XML
3. 在 `service` 包创建Service接口和实现
4. 在 `controller/mini` 包创建Controller

### 小程序开发

1. 在 `pages` 目录创建页面
2. 在 `api` 目录添加接口
3. 在 `utils` 目录添加工具函数
4. 在 `app.json` 中注册页面

## 部署建议

### 生产环境

1. ✅ 使用HTTPS协议
2. ✅ 配置域名白名单
3. ✅ API Key使用环境变量
4. ✅ 添加用户认证
5. ✅ 配置接口限流
6. ✅ 启用日志监控

### Docker部署

```bash
# 构建镜像
docker build -t composition-api .

# 运行容器
docker run -d -p 8080:8080 \
  -e CLAUDE_API_KEY=sk-ant-xxxxx \
  -e MYSQL_HOST=localhost \
  composition-api
```

## 常见问题

### Q: Claude API调用失败?
A: 检查API Key配置和网络连接

### Q: 数据库连接失败?
A: 检查MySQL服务状态和配置信息

### Q: 小程序无法访问接口?
A: 确保使用HTTPS并在小程序后台配置域名白名单

### Q: 如何修改AI模型?
A: 在配置文件中修改 `claude.api.model`

## 更新日志

查看 [CHANGELOG.md](CHANGELOG.md)

## 路线图

- [ ] 用户登录认证
- [ ] OCR拍照识别
- [ ] 作文收藏功能
- [ ] 作文模板库
- [ ] 批量批改
- [ ] 数据统计图表
- [ ] 导出PDF报告
- [ ] 语音朗读

## 贡献指南

欢迎提交Issue和Pull Request

## 许可证

MIT License

## 联系方式

- Gitee: https://gitee.com/hhxdn/awesome-claude-ruoyi-zuowen
- 文档: [doc/](doc/)
- Issues: Gitee Issues

---

**基于 RuoYi-Vue 3.9.2 | Powered by Claude AI | Version 1.0.0**
