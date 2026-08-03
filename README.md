# Blog
博客系统 - 完整的前后端交互解决方案

## 项目简介
基于Spring Boot 3 + Vue 3 + MyBatis-Plus + JWT的完整博客系统，包含现代化的前后端分离架构。

## 技术栈

### 后端技术栈
- Spring Boot 3.2.0
- MyBatis-Plus 3.5.5
- MySQL 8.x
- JWT Token认证
- Maven构建
- 全局CORS跨域支持

### 前端技术栈
- Vue 3 (Composition API + `<script setup>`)
- Vite 构建工具
- Element Plus UI组件库
- Pinia 状态管理
- Vue Router 路由管理
- Axios HTTP客户端
- TypeScript

## 已完成功能

### 🔐 用户管理模块 ✅
- 用户注册/登录（JWT认证）
- 密码MD5加密存储
- 用户状态管理（启用/禁用）
- 角色权限控制（普通用户/管理员）
- 个人中心信息修改

### 📝 文章管理模块 ✅
- 文章的增删改查（CRUD）
- 支持Markdown格式内容
- 文章摘要、封面图设置
- 浏览量统计
- 文章状态管理（草稿/已发布）
- 支持置顶、允许评论等特性
- 文章搜索和分页

### 🏷️ 分类管理模块 ✅
- 分类的增删改查
- 分类图标支持
- 排序管理
- 名称重复性检查
- 软删除功能

### 🔖 标签管理模块 ✅
- 标签的增删改查
- 颜色自定义
- 排序管理
- 实时颜色预览
- 软删除功能

### 🎨 前端界面 ✅
- 现代化响应式设计
- 暗色/亮色主题支持
- 直观的管理后台布局
- 面包屑导航
- 表单验证和错误提示
- 加载状态和用户反馈

### 🔒 安全认证 ✅
- JWT Token认证机制
- 请求拦截器自动注入Token
- 响应拦截器统一错误处理
- 路由守卫保护页面访问
- 全局CORS跨域配置
- 自动登出和token刷新

### 📊 仪表板 ✅
- 数据统计展示
- 最近文章列表
- 快速操作入口
- 可视化图表支持

## API接口规范
所有接口返回统一的`Result<T>`格式：
```json
{
  "code": 200,
  "message": "成功",
  "data": null
}
```

## 前后端通信协议
- **RESTful JSON API** - 标准化的HTTP方法和状态码
- **JWT Token认证** - Bearer Token自动注入到请求头
- **全局CORS跨域** - 支持前端跨域访问
- **请求/响应拦截器** - 自动处理认证和错误
- **统一错误处理** - 友好的用户错误提示

## API接口规范
所有接口返回统一的`Result<T>`格式：
```json
{
  "code": 200,
  "message": "成功",
  "data": null
}
```

## 项目结构
```
/home/yaner/demo/Blog/
├── src/main/java/com/blog/
│   ├── BlogApplication.java           # 后端启动类
│   ├── config/
│   │   └── CorsConfig.java            # CORS跨域配置
│   ├── controller/                     # 后端控制器
│   ├── service/                        # 后端业务逻辑
│   ├── entity/                         # 后端实体类
│   ├── mapper/                         # 后端数据访问
│   ├── dto/                            # 后端数据传输对象
│   └── common/                         # 后端通用组件
├── src/main/resources/
│   ├── application.yml                 # 后端配置文件
│   └── mapper/                         # MyBatis映射文件
├── src/                               # 前端源码
│   ├── main.ts                        # 前端入口文件
│   ├── App.vue                        # 根组件
│   ├── components/                     # 公共组件
│   ├── views/                          # 页面组件
│   ├── api/                            # API接口
│   ├── stores/                         # Pinia状态管理
│   ├── router/                         # 路由配置
│   ├── types/                          # TypeScript类型
│   └── utils/                          # 工具函数
├── sql/                                # 数据库脚本
├── package.json                        # 前端依赖配置
├── vite.config.ts                      # Vite配置
└── README.md                           # 项目文档
```

## 运行指南

### 🚀 快速启动（推荐）

#### 1. 环境准备
确保已安装：
- **Java 17+** （后端运行环境）
- **Node.js 18+** （前端运行环境）
- **MySQL 8.x** （数据库）
- **Maven** （Java项目构建）

#### 2. 数据库配置
检查并修改数据库连接配置：

```bash
# 编辑后端配置文件
vim /home/yaner/demo/Blog/src/main/resources/application.yml
```

确认MySQL连接信息：
```yaml
spring:
  datasource:
    url: jdbc:mysql://172.25.240.1:3306/blog_system?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: root
    password: 12345678
```

#### 3. 初始化数据库
```bash
# 登录MySQL
mysql -h 172.25.240.1 -u root -p12345678

# 执行建表脚本
source /home/yaner/demo/Blog/sql/schema.sql

# 可选：插入测试数据
# source /home/yaner/demo/Blog/sql/test-data.sql
```

#### 4. 启动后端服务
```bash
cd /home/yaner/demo/Blog

# 方式一：使用Maven命令
mvn spring-boot:run

# 方式二：运行主类
mvn exec:java -Dexec.mainClass="com.blog.BlogApplication"
```

服务启动后：
- **端口**：8080
- **API基础路径**：http://localhost:8080
- **健康检查**：http://localhost:8080/actuator/health

#### 5. 启动前端服务
```bash
cd /home/yaner/demo/Blog

# 安装依赖（首次运行）
npm install

# 开发模式运行
npm run dev

# 或构建生产版本
npm run build
```

前端服务启动后：
- **端口**：3000
- **访问地址**：http://localhost:3000
- **API代理**：自动转发到 http://localhost:8080

### 📱 访问应用
1. 打开浏览器访问：**http://localhost:3000**
2. 首次访问会跳转到登录页面
3. 使用测试账号登录：
   - 用户名：`admin`
   - 密码：`123456`
4. 登录成功后进入管理后台

### 🔧 开发模式
- **后端热重载**：代码修改后自动重启（需开启Spring Boot DevTools）
- **前端热重载**：代码修改后浏览器自动刷新
- **API联调**：前端代理自动处理跨域问题

### 📦 生产部署

#### 后端部署
```bash
# 打包
mvn clean package -DskipTests

# 运行
java -jar target/blog-server-1.0.0-SNAPSHOT.jar --spring.profiles.active=prod
```

#### 前端部署
```bash
# 构建生产版本
npm run build

# 部署dist目录到Web服务器（Nginx/Apache等）
```

## API接口测试

### 用户注册
```bash
curl -X POST http://localhost:8080/user/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"123456","nickname":"测试用户"}'
```

### 用户登录
```bash
curl -X POST http://localhost:8080/user/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"123456"}'
```

### 前端API调用示例
前端会自动处理Token注入，无需手动添加Authorization头：

```javascript
// 登录示例
const login = async () => {
  const response = await fetch('/api/user/login', {
    method: 'POST',
    headers: {'Content-Type': 'application/json'},
    body: JSON.stringify({username: 'testuser', password: '123456'})
  })
  const result = await response.json()
  // Token会自动存储在localStorage并被后续请求自动使用
}

// 获取文章列表（自动携带Token）
const getPosts = async () => {
  const response = await fetch('/api/post/list')
  return await response.json()
}
```

## 🔍 故障排除

### 常见问题

1. **前端无法访问后端API**
   - 检查后端服务是否启动（端口8080）
   - 检查浏览器控制台是否有CORS错误
   - 确认Vite代理配置正确

2. **登录后页面跳转异常**
   - 检查浏览器LocalStorage中是否有token
   - 确认路由守卫配置正确
   - 查看浏览器Network面板API调用情况

3. **数据库连接失败**
   - 确认MySQL服务运行状态
   - 检查application.yml中的数据库配置
   - 确认数据库用户权限

4. **依赖安装失败**
   - 检查网络连接
   - 尝试使用国内镜像：npm config set registry https://registry.npmmirror.com
   - 清理npm缓存：npm cache clean --force
