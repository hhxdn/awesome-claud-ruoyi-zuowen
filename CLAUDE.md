# RuoYi-Vue 项目开发指南

> 本文档为 Claude AI 提供 RuoYi-Vue 框架的完整开发指南
> 将此文件放置在 RuoYi 项目根目录,Claude 将自动理解项目架构

## 项目概述

**RuoYi-Vue** 是基于 Spring Boot + Vue 的前后端分离快速开发框架

**技术栈:**
- 后端: Spring Boot 4.x, MyBatis, Spring Security, JWT, Redis, Quartz
- 前端: Vue 2.x, Vue Router, Element UI, Axios
- 数据库: MySQL + Druid
- Java: JDK 17+

---

## 后端架构

### 模块结构
```
ruoyi/
├── ruoyi-admin      # Web服务入口(RuoYiApplication.java)
├── ruoyi-framework  # 框架核心(安全、配置、拦截器)
├── ruoyi-system     # 系统业务(用户、角色、部门、菜单)
├── ruoyi-common     # 通用工具(注解、常量、BaseController)
├── ruoyi-generator  # 代码生成器(Velocity模板)
└── ruoyi-quartz     # 定时任务(Quartz调度)
```

### 核心配置
- **配置文件:** `ruoyi-admin/src/main/resources/application.yml`
- **端口:** 8080
- **Token过期:** 30分钟
- **Redis:** localhost:6379
- **Druid监控:** `/druid/*` (admin/123456)

### Controller 开发模式

```java
@RestController
@RequestMapping("/system/user")
public class SysUserController extends BaseController {
    
    @Autowired
    private ISysUserService userService;
    
  // 列表查询(带分页)
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysUser user) {
        startPage();  // 自动分页
        List<SysUser> list = userService.selectUserList(user);
        return getDataTable(list);
    }
    
    // 新增
    @Log(title = "用户管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:user:add')")
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysUser user) {
        return toAjax(userService.insertUser(user));
    }
    
    // 修改
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysUser user) {
        return toAjax(userService.updateUser(user));
    }
    
    // 删除
    @PreAuthorize("@ss.hasPermi('system:user:remove')")
    @DeleteMapping("/{userIds}")
    public AjaxResult remove(@PathVariable Long[] userIds) {
        return toAjax(userService.deleteUserByIds(userIds));
    }
}
```

**统一响应格式:**
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {...}
}
```

### Service 开发模式

```java
// 接口
public interface ISysUserService {
    List<SysUser> selectUserList(SysUser user);
    SysUser selectUserById(Long userId);
    int insertUser(SysUser user);
    int updateUser(SysUser user);
    int deleteUserByIds(Long[] userIds);
}

// 实现类
@Service
public class SysUserServiceImpl implements ISysUserService {
    
    @Autowired
    private SysUserMapper userMapper;
    
    @Override
    @DataScope(deptAlias = "d", userAlias = "u")  // 数据权限
    public List<SysUser> selectUserList(SysUser user) {
     return userMapper.selectUserList(user);
    }
    
    @Override
    @Transactional  // 事务管理
    public int insertUser(SysUser user) {
      // 业务逻辑
     return userMapper.insertUser(user);
    }
}
```

### Mapper 开发模式

```java
// Mapper接口
public interface SysUserMapper {
    List<SysUser> selectUserList(SysUser user);
    SysUser selectUserById(Long userId);
    int insertUser(SysUser user);
    int updateUser(SysUser user);
    int deleteUserByIds(Long[] userIds);
}
```

```xml
<!-- Mapper XML -->
<mapper namespace="com.ruoyi.system.mapper.SysUserMapper">
    
    <resultMap type="SysUser" id="SysUserResult">
        <id property="userId" column="user_id"/>
        <result property="userName" column="user_name"/>
     <association property="dept" javaType="SysDept" resultMap="deptResult"/>
        <collection property="roles" javaType="java.util.List" resultMap="RoleResult"/>
    </resultMap>
    
    <sql id="selectUserVo">
        select u.user_id, u.user_name, u.nick_name, d.dept_name
        from sys_user u
        left join sys_dept d on u.dept_id = d.dept_id
    </sql>
    
    <select id="selectUserList" parameterType="SysUser" resultMap="SysUserResult">
        <include refid="selectUserVo"/>
        <where>
            <if test="userName != null and userName != ''">
                AND u.user_name like concat('%', #{userName}, '%')
            </if>
            <if test="status != null and status != ''">
                AND u.status = #{status}
            </if>
      <if test="params.beginTime != null and params.beginTime != ''">
                AND date_format(u.create_time,'%y%m%d') &gt;= date_format(#{params.beginTime},'%y%m%d')
            </if>
        </where>
    </select>
</mapper>
```

### 权限认证

**JWT认证流程:**
1. 登录 → 生成Token → 存入Redis
2. 请求拦截 → `JwtAuthenticationTokenFilter` 验证Token
3. 权限校验 → `@PreAuthorize` 注解

**权限注解:**
```java
// 权限字符串
@PreAuthorize("@ss.hasPermi('system:user:list')")

// 角色
@PreAuthorize("@ss.hasRole('admin')")

// 多个权限(OR)
@PreAuthorize("@ss.hasPermiOr('system:user:add,system:user:edit')")

// 多个权限(AND)
@PreAuthorize("@ss.hasPermiAnd('system:user:add,system:user:edit')")

// 匿名访问
@Anonymous
```

**数据权限:**
```java
@DataScope(deptAlias = "d", userAlias = "u")
```
- 全部数据权限 (dataScope = "1")
- 自定义数据权限 (dataScope = "2")
- 本部门数据权限 (dataScope = "3")
- 本部门及以下数据权限 (dataScope = "4")
- 仅本人数据权限 (dataScope = "5")

### 代码生成器使用

**步骤:**
1. 创建数据库表
2. 登录后台 → 系统工具 → 代码生成
3. 导入表 → 编辑配置
4. 生成代码 → 下载zip
5. 解压复制到项目对应目录

**生成内容:**
- Entity (domain)
- Mapper (interface + XML)
- Service (interface + impl)
- Controller
- Vue页面 (index.vue)
- API接口 (api.js)

---

## 前端架构

### 目录结构
```
ruoyi-ui/src/
├── api/          # API接口(按模块组织)
├── assets/       # 静态资源
├── components/   # 可复用组件
├── directive/    # 自定义指令
├── layout/       # 布局组件
├── plugins/      # 插件(auth, cache, modal)
├── router/       # 路由配置
├── store/        # Vuex状态管理
├── utils/        # 工具函数
├── views/     # 页面组件
├── App.vue
├── main.js
└── permission.js # 路由守卫
```

### API 调用

```javascript
// api/system/user.js
import request from '@/utils/request'

export function listUser(query) {
  return request({
    url: '/system/user/list',
    method: 'get',
    params: query
  })
}

export function addUser(data) {
  return request({
    url: '/system/user',
    method: 'post',
    data: data
  })
}
```

### 页面开发模式

```vue
<template>
  <div class="app-container">
    <!-- 查询表单 -->
    <el-form :model="queryParams" ref="queryForm" :inline="true">
      <el-form-item label="用户名称" prop="userName">
        <el-input v-model="queryParams.userName" placeholder="请输入用户名称"/>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 操作按钮 -->
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" icon="el-icon-plus" @click="handleAdd" 
          v-hasPermi="['system:user:add']">新增</el-button>
      </el-col>
    </el-row>

    <!-- 数据表格 -->
    <el-table v-loading="loading" :data="userList">
      <el-table-column label="用户编号" prop="userId"/>
      <el-table-column label="用户名称" prop="userName"/>
      <el-table-column label="操作" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" 
            @click="handleUpdate(scope.row)" v-hasPermi="['system:user:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" 
       @click="handleDelete(scope.row)" v-hasPermi="['system:user:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" 
      :limit.sync="queryParams.pageSize" @pagination="getList"/>

    <!-- 添加或修改对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="600px">
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户名称" prop="userName">
          <el-input v-model="form.userName" placeholder="请输入用户名称"/>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listUser, addUser, updateUser, delUser } from "@/api/system/user";

export default {
  name: "User",
  data() {
    return {
      loading: true,
      userList: [],
      total: 0,
    queryParams: {
        pageNum: 1,
        pageSize: 10,
        userName: undefined
      },
      form: {},
      rules: {
        userName: [{ required: true, message: "用户名称不能为空", trigger: "blur" }]
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    getList() {
      this.loading = true;
      listUser(this.queryParams).then(response => {
        this.userList = response.rows;
        this.total = response.total;
        this.loading = false;
   });
    },
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加用户";
    },
    handleUpdate(row) {
      this.reset();
      this.form = { ...row };
      this.open = true;
      this.title = "修改用户";
    },
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.userId != undefined) {
            updateUser(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
           this.getList();
          });
          } else {
            addUser(this.form).then(response => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
         });
          }
        }
      });
    },
    handleDelete(row) {
      this.$modal.confirm('是否确认删除用户编号为"' + row.userId + '"的数据项?').then(() => {
        return delUser(row.userId);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      });
    }
  }
};
</script>
```

### 权限指令

```vue
<!-- 按钮权限 -->
<el-button v-hasPermi="['system:user:add']">新增</el-button>

<!-- 角色权限 -->
<div v-hasRole="['admin']">管理员可见</div>
```

---

## 开发新功能指南

### 方案一: 使用代码生成器(推荐)

**适用场景:** 标准CRUD功能

**步骤:**
1. 设计数据库表
```sql
CREATE TABLE biz_product (
  product_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
  product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
  price DECIMAL(10,2) COMMENT '价格',
  stock INT COMMENT '库存',
  status CHAR(1) DEFAULT '0' COMMENT '状态',
  create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
  create_time DATETIME COMMENT '创建时间',
  update_by VARCHAR(64) DEFAULT '' COMMENT '更新者',
  update_time DATETIME COMMENT '更新时间',
  remark VARCHAR(500) COMMENT '备注'
) COMMENT='商品表';
```

2. 代码生成器导入表
   - 系统工具 → 代码生成 → 导入
   - 编辑配置: 模块名(biz)、业务名(product)、功能名(商品管理)

3. 生成代码并复制到项目
   - 后端: `ruoyi-admin/src/main/java/com/ruoyi/biz/`
   - Mapper: `ruoyi-admin/src/main/resources/mapper/biz/`
   - 前端: `ruoyi-ui/src/views/biz/product/`
   - API: `ruoyi-ui/src/api/biz/product.js`

4. 添加菜单
   - 系统管理 → 菜单管理 → 新增
   - 路由地址: `/biz/product`
   - 组件路径: `biz/product/index`
   - 权限标识: `biz:product:list`

### 方案二: 手动开发

**适用场景:** 复杂业务逻辑

**后端开发:**
1. 创建Entity (继承BaseEntity)
2. 创建Mapper接口和XML
3. 创建Service接口和实现类
4. 创建Controller (继承BaseController)
5. 配置权限字符串

**前端开发:**
1. 创建API接口文件
2. 创建Vue页面组件
3. 配置路由(如需静态路由)

### 方案三: 开发小程序API

**适用场景:** 小程序/移动端后端

```java
@RestController
@RequestMapping("/mini/api")
public class MiniApiController {
    
    @Autowired
    private IProductService productService;
    
    // 商品列表(无需登录)
    @Anonymous
    @GetMapping("/products")
    public AjaxResult getProducts(@RequestParam(required = false) String category) {
        List<Product> list = productService.selectProductList(category);
        return success(list);
    }
    
    // 创建订单(需登录)
    @PostMapping("/order")
    public AjaxResult createOrder(@RequestBody OrderDTO order) {
        Long userId = SecurityUtils.getUserId();
        return success(orderService.create(userId, order));
    }
    
    // 微信登录
    @PostMapping("/wxlogin")
    public AjaxResult wxLogin(@RequestBody WxLoginDTO dto) {
        String openid = wechatService.code2Session(dto.getCode());
        MiniUser user = miniUserService.getOrCreate(openid);
        String token = tokenService.createToken(user);
        return success(Map.of("token", token, "userInfo", user));
    }
}
```
**配置匿名访问:**
```java
// SecurityConfig.java
.antMatchers("/mini/api/**").anonymous()
```

---

## 常用工具类

### BaseController
```java
// 分页
startPage();

// 响应
success()
success(data)
error()
error(msg)
toAjax(rows)
getDataTable(list)

// 用户信息
getLoginUser()
getUserId()
getUsername()
getDeptId()
```

### SecurityUtils
```java
SecurityUtils.getLoginUser()      // 获取登录用户
SecurityUtils.getUserId()       // 获取用户ID
SecurityUtils.getUsername()       // 获取用户名
SecurityUtils.isAdmin(userId)     // 是否管理员
SecurityUtils.encryptPassword(password)  // 密码加密
```

### RedisCache
```java
@Autowired
private RedisCache redisCache;

redisCache.setCacheObject("key", value);
redisCache.setCacheObject("key", value, 30, TimeUnit.MINUTES);
redisCache.getCacheObject("key");
redisCache.deleteObject("key");
redisCache.setCacheList("key", list);
redisCache.getCacheList("key");
```

### 文件上传
```java
@PostMapping("/upload")
public AjaxResult upload(MultipartFile file) {
    String url = FileUploadUtils.upload(file);
    return success(Map.of("url", url, "fileName", file.getOriginalFilename()));
}
```

### Excel导入导出
```java
// 导出
@PostMapping("/export")
public void export(HttpServletResponse response, SysUser user) {
    List<SysUser> list = userService.selectUserList(user);
    ExcelUtil<SysUser> util = new ExcelUtil<>(SysUser.class);
    util.exportExcel(response, list, "用户数据");
}

// 导入
@PostMapping("/importData")
public AjaxResult importData(MultipartFile file) throws Exception {
    ExcelUtil<SysUser> util = new ExcelUtil<>(SysUser.class);
    List<SysUser> userList = util.importExcel(file.getInputStream());
    String message = userService.importUser(userList);
    return success(message);
}
```

---

## 数据库设计规范

**表命名:**
- 系统表: `sys_` 前缀
- 业务表: `biz_` 前缀
- 小程序表: `mini_` 前缀

**必备字段:**
```sql
create_by VARCHAR(64) DEFAULT '' COMMENT '创建者',
create_time DATETIME COMMENT '创建时间',
update_by VARCHAR(64) DEFAULT '' COMMENT '更新者',
update_time DATETIME COMMENT '更新时间',
remark VARCHAR(500) COMMENT '备注'
```

**软删除:**
```sql
del_flag CHAR(1) DEFAULT '0' COMMENT '删除标志(0存在 2删除)'
```

**状态字段:**
```sql
status CHAR(1) DEFAULT '0' COMMENT '状态(0正常 1停用)'
```

---

## 定时任务

**创建任务类:**
```java
@Component("myTask")
public class MyTask {
    
    public void execute() {
        // 任务逻辑
        System.out.println("定时任务执行");
    }
    public void executeWithParams(String params) {
        // 带参数的任务
        System.out.println("参数: " + params);
    }
}
```

**后台配置:**
- 系统监控 → 定时任务 → 新增
- 任务名称: myTask.execute
- Cron表达式: `0 0 1 * * ?` (每天凌晨1点)

---

## 部署说明

**开发环境:**
```bash
# 后端
cd ruoyi-admin
mvn spring-boot:run

# 前端
cd ruoyi-ui
npm install
npm run dev
```

**生产部署:**
```bash
# 后端打包
mvn clean package

# 运行
java -jar ruoyi-admin/target/ruoyi-admin.jar

# 前端打包
cd ruoyi-ui
npm run build:prod

# Nginx配置
location / {
    root /usr/share/nginx/html/dist;
    try_files $uri $uri/ /index.html;
}

location /prod-api/ {
    proxy_pass http://localhost:8080/;
}
```

---

## 关键文件位置

**后端:**
- 启动类: `ruoyi-admin/src/main/java/com/ruoyi/RuoYiApplication.java`
- 配置文件: `ruoyi-admin/src/main/resources/application.yml`
- 安全配置: `ruoyi-framework/src/main/java/com/ruoyi/framework/config/SecurityConfig.java`
- Token服务: `ruoyi-framework/src/main/java/com/ruoyi/framework/web/service/TokenService.java`
- 基础Controller: `ruoyi-common/src/main/java/com/ruoyi/common/core/controller/BaseController.java`

**前端:**
- 入口文件: `ruoyi-ui/src/main.js`
- 路由配置: `ruoyi-ui/src/router/index.js`
- 路由守卫: `ruoyi-ui/src/permission.js`
- 请求封装: `ruoyi-ui/src/utils/request.js`
- Vuex Store: `ruoyi-ui/src/store/index.js`

**数据库:**
- 初始化脚本: `sql/ry_20260417.sql`
- Quartz表: `sql/quartz.sql`

---

## 开发建议

1. **优先使用代码生成器** - 提升80%开发效率
2. **遵循命名规范** - 表名、字段名、权限字符串
3. **合理使用缓存** - Redis缓存热点数据
4. **数据权限设计** - 使用@DataScope注解
5. **异步任务处理** - 定时任务处理订单超时等
6. **小程序API独立** - 避免与后台管理耦合
7. **日志记录** - 使用@Log注解记录操作
8. **参数验证** - 使用@Validated注解
9. **事务管理** - 使用@Transactional注解
10. **异常处理** - 统一异常处理器已配置

---

## 常见问题

**Q: 如何添加新的权限字符串?**
A: 系统管理 → 菜单管理 → 新增按钮 → 设置权限标识

**Q: 如何配置数据权限?**
A: 系统管理 → 角色管理 → 编辑角色 → 设置数据范围

**Q: 如何自定义Token过期时间?**
A: 修改 `application.yml` 中的 `token.expireTime`

**Q: 如何配置跨域?**
A: 已在 `CorsConfig.java` 中配置,默认允许所有跨域

**Q: 如何添加新的字典类型?**
A: 系统管理 → 字典管理 → 新增字典类型

---

## Claude 开发指令

当用户要求开发新功能时:

1. **询问需求** - 确认功能类型(CRUD/复杂业务/小程序API)
2. **设计数据库** - 创建表结构(包含必备字段)
3. **选择方案** - 代码生成器 or 手动开发
4. **生成代码** - 按照模板生成完整代码
5. **配置权限** - 添加菜单和权限字符串
6. **测试验证** - 提供测试步骤

**代码生成器优先级:**
- 标准CRUD → 使用代码生成器
- 复杂业务 → 手动开发
- 小程序API → 独立Controller

**代码规范:**
- Controller继承BaseController
- Entity继承BaseEntity
- Service使用接口+实现类
- Mapper使用MyBatis XML
- 前端使用Vue单文件组件

---

*本文档由 Claude AI 生成,用于指导 RuoYi-Vue 项目开发*
