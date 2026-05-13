# 作文批改小程序后端

基于RuoYi-Vue框架的中小学作文批改小程序后端服务，集成Claude AI实现智能作文批改和原创写作。
## 功能特性

- ✅ 作文批改打分润色（100分制评分）
- ✅ 逐句错误标注（错别字、病句、标点等）
- ✅ 全篇精修润色
- ✅ 提分建议生成
- ✅ 根据题目原创写作
- ✅ 多学段支持（小学/初中/高中）
- ✅ 历史记录管理
- ✅ RESTful API接口

## 技术栈

- **后端框架**: Spring Boot 4.x
- **数据库**: MySQL 8.0 + MyBatis
- **安全认证**: Spring Security + JWT
- **AI服务**: Claude API (Anthropic)
- **缓存**: Redis
- **构建工具**: Maven

## 快速开始

### 1. 环境要求

- JDK 17+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.6+

### 2. 一键部署

```bash
# 克隆项目
git clone <repository-url>
cd awesome-claud-ruoyi-zuowen

# 运行部署脚本
chmod +x deploy.sh
./deploy.sh
```

### 3. 手动部署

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

### 4. 验证部署

```bash
# 健康检查
curl http://localhost:8080/mini/api/composition/health

# 提交测试
curl -X POST http://localhost:80/mini/api/composition/submit \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "gradeType": "小学高年级",
    "mode": "批改打分润色",
    "originalContent": "今天我去公园玩..."
  }'
```

## 项目结构

```
awesome-claud-ruoyi-zuowen/
├── sql/                      # 数据库脚本
│   └── composition.sql         # 作文批改表结构
├── ruoyi-system/               # 系统模块
│   ├── domain/                   # 实体类
│   ├── mapper/                   # Mapper接口
│   ├── service/                # 服务层
│   └── resources/mapper/         # MyBatis XML
├── ruoyi-admin/          # Web服务
│   └── controller/mini/       # 小程序API
├── doc/                      # 文档
│   ├── API.md                    # 接口文档
│   └── README.md                 # 快速开始
├── deploy.sh                 # 一键部署脚本
└── CLAUDE.md            # 项目开发指南
```

## API接口

### 核心接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/mini/api/composition/submit` | POST | 提交作文批改 |
| `/mini/api/composition/result/{id}` | GET | 获取批改结果 |
| `/mini/api/composition/list/{userId}` | GET | 获取作文列表 |
| `/mini/api/composition/{id}` | GET | 获取作文详情 |
| `/mini/api/composition/{id}` | DELETE | 删除作文 |
| `/mini/api/composition/health` | GET | 健康检查 |

详细文档: [doc/API.md](doc/API.md)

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

## 小程序集成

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
    originalContent: '作文内容...'
  },
  success: (res) => {
    console.log(res.data)
  }
})
```

完整示例: [doc/README.md](doc/README.md)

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

### 添加新功能

1. 在 `domain` 包创建实体类
2. 在 `mapper` 包创建Mapper接口和XML
3. 在 `service` 包创建Service接口和实现
4. 在 `controller/mini` 包创建Controller
5. 在 `SecurityConfig` 中配置匿名访问

### 代码生成器

使用RuoYi代码生成器快速生成CRUD代码:
1. 登录后台 → 系统工具 → 代码生成
2. 导入表 → 编辑配置 → 生成代码

## 常见问题

### Q: Claude API调用失败?
A: 检查API Key配置和网络连接

### Q: 数据库连接失败?
A: 检查MySQL服务状态和配置信息

### Q: 小程序无法访问接口?
A: 确保使用HTTPS并在小程序后台配置域名白名单

### Q: 如何修改AI模型?
A: 在配置文件中修改 `claude.api.model`

## 生产部署

### 安全建议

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

## 性能优化

- Redis缓存热点数据
- 数据库连接池优化
- 异步处理AI请求
- CDN加速静态资源

## 监控告警

- 接口响应时间监控
- AI调用成功率统计
- 数据库性能监控
- 异常日志告警

## 路线图

- [ ] 用户登录认证
- [ ] 作文模板库
- [ ] 作文收藏功能
- [ ] 批量批改
- [ ] 数据统计分析
- [ ] 导出PDF报告
- [ ] 语音朗读
- [ ] 作文素材推荐

## 贡献指南

欢迎提交Issue和Pull Request

## 许可证

MIT License

## 联系方式

- 文档: [doc/](doc/)
- Issues: GitHub Issues
- 官网: http://www.ruoyi.vip

---

**基于 RuoYi-Vue 3.9.2 | Powered by Claude AI**
