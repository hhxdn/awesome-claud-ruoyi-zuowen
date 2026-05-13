# 作文批改小程序接口文档

## 基础信息
- 基础URL: `http://localhost:8080`
- 所有接口均允许匿名访问
- 响应格式: JSON

## 接口列表

### 1. 提交作文批改
**接口**: `POST /mini/api/composition/submit`

**请求体**:
```json
{
  "userId": 1,
  "gradeType": "小学高年级",
  "mode": "批改打分润色",
  "originalContent": "今天我去公园玩...",
  "title": "快乐的一天",
  "requirements": "不少于400字",
  "wordCount": 400
}
```

**参数说明**:
- `userId`: 用户ID (必填)
- `gradeType`: 学段 (必填) - 可选值: `小学低年级`/`小学高年级`/`初中`/`高中`
- `mode`: 业务模式 (必填) - 可选值: `批改打分润色`/`原创写作`
- `originalContent`: 作文内容 (必填)
- `title`: 作文题目 (选填)
- `requirements`: 写作要求 (选填)
- `wordCount`: 字数要求 (选填)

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
      "score": 85,
      "errorAnnotations": "错误标注JSON",
      "polishedContent": "润色后的完整作文...",
      "suggestions": "提分建议...",
      "aiModel": "claude-sonnet-4-6",
      "tokensUsed": 1500,
    "processTime": 3200
    }
  }
}
```

---

### 2. 获取批改结果
**接口**: `GET /mini/api/composition/result/{compositionId}`
**路径参数**:
- `compositionId`: 作文ID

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
      "status": "2",
      "createTime": "2026-05-13 22:00:00"
    },
    "result": {
      "resultId": 1,
      "score": 85,
      "errorAnnotations": "...",
      "polishedContent": "...",
      "suggestions": "...",
      "createTime": "2026-05-13 22:00:05"
    }
  }
}
```

---

### 3. 获取用户作文列表
**接口**: `GET /mini/api/composition/list/{userId}`

**路径参数**:
- `userId`: 用户ID

**查询参数** (可选):
- `gradeType`: 学段筛选
- `mode`: 模式筛选
- `status`: 状态筛选 (0待处理/1处理中/2已完成/3失败)
- `pageNum`: 页码 (默认1)
- `pageSize`: 每页数量 (默认10)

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
      "status": "2",
      "createTime": "2026-05-13 22:00:00"
    }
  ],
  "total": 1
}
```

---

### 4. 获取作文详情
**接口**: `GET /mini/api/composition/{compositionId}`

**路径参数**:
- `compositionId`: 作文ID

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
    "status": "2",
    "createTime": "2026-05-13 22:00:00"
  }
}
```

---

### 5. 删除作文记录
**接口**: `DELETE /mini/api/composition/{compositionId}`

**路径参数**:
- `compositionId`: 作文ID

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功"
}
```

---

### 6. 健康检查
**接口**: `GET /mini/api/composition/health`

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": "服务正常"
}
```

---

## 状态码说明
- `0`: 待处理
- `1`: 处理中
- `2`: 已完成
- `3`: 失败
## 错误响应
```json
{
  "code": 500,
  "msg": "错误信息"
}
```

## 配置说明

### 1. 数据库配置
执行SQL脚本: `sql/composition.sql`

### 2. Claude API配置
在 `application-druid.yml` 中配置:
```yaml
claude:
  api:
    key: your-claude-api-key
```

或设置环境变量:
```bash
export CLAUDE_API_KEY=your-claude-api-key
```

### 3. 启动项目
```bash
cd ruoyi-admin
mvn spring-boot:run
```

## 测试示例

### cURL测试
```bash
# 提交作文批改
curl -X POST http://localhost:8080/mini/api/composition/submit \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "gradeType": "小学高年级",
    "mode": "批改打分润色",
    "originalContent": "今天我去公园玩，看到了很多花。"
  }'

# 获取结果
curl http://localhost:8080/mini/api/composition/result/1

# 获取列表
curl http://localhost:8080/mini/api/composition/list/1?pageNum=1&pageSize=10
```
