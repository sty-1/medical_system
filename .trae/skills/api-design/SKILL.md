---
name: "api-design"
description: "RESTful API 设计规范 - 适用于全栈工程师前后端接口开发。自动生成规范化的API接口、类型定义和文档。用于创建、设计或审查API接口时调用。"
---

# API 设计规范 Skill

本技能为全栈工程师提供标准化的 RESTful API 设计指南，确保前后端接口对接的准确性和一致性。

## 1. 基础规范

### 1.1 URL 设计原则

| 规则 | 示例 |
|------|------|
| 使用小写字母 | `/api/users` ❌ `/api/Users` |
| 用连字符分隔单词 | `/user-profiles` ❌ `/userProfiles` |
| 使用复数名词 | `/users` ❌ `/user` |
| 层级结构清晰 | `/users/{userId}/orders` |
| 避免动词 | 使用 HTTP 方法表达动作 |

### 1.2 HTTP 方法规范

| 方法 | 用途 | 幂等 |
|------|------|------|
| `GET` | 获取资源 | ✅ |
| `POST` | 创建资源 | ❌ |
| `PUT` | 完整更新资源 | ✅ |
| `PATCH` | 部分更新资源 | ❌ |
| `DELETE` | 删除资源 | ✅ |

### 1.3 状态码使用

| 状态码 | 含义 | 使用场景 |
|--------|------|----------|
| `200` | OK | 成功获取/更新资源 |
| `201` | Created | 成功创建资源 |
| `204` | No Content | 成功删除，无返回内容 |
| `400` | Bad Request | 请求参数错误 |
| `401` | Unauthorized | 未认证 |
| `403` | Forbidden | 无权限 |
| `404` | Not Found | 资源不存在 |
| `422` | Unprocessable Entity | 业务逻辑错误 |
| `500` | Internal Server Error | 服务器错误 |

---

## 2. 请求格式规范

### 2.1 Query 参数 (GET)

```typescript
// 获取用户列表，分页查询
GET /api/users?page=1&pageSize=20&sortBy=createdAt&order=desc&status=active

interface ListQueryParams {
  page: number;           // 页码，从1开始
  pageSize: number;       // 每页数量，默认20
  sortBy?: string;        // 排序字段
  order?: 'asc' | 'desc'; // 排序方向
  [key: string]: any;     // 其他筛选条件
}
```

### 2.2 请求体 (POST/PUT/PATCH)

```typescript
// Content-Type: application/json

// 创建用户
POST /api/users
{
  "username": "zhangsan",
  "email": "zhangsan@example.com",
  "password": "password123",
  "role": "user"
}

// 更新用户信息
PATCH /api/users/123
{
  "nickname": "张三",
  "avatar": "https://..."
}
```

---

## 3. 响应格式规范

### 3.1 成功响应

```typescript
// 标准响应包装
interface ApiResponse<T> {
  code: number;      // 业务状态码，0表示成功
  message: string;   // 提示信息
  data: T;          // 响应数据
  timestamp: number; // 时间戳
  requestId: string; // 请求ID，用于追踪
}

// 列表响应
interface ListResponse<T> {
  items: T[];           // 数据列表
  total: number;        // 总数
  page: number;        // 当前页码
  pageSize: number;    // 每页数量
  totalPages: number;  // 总页数
}

// 分页元信息
interface PaginationMeta {
  currentPage: number;
  perPage: number;
  total: number;
  totalPages: number;
  hasNextPage: boolean;
  hasPrevPage: boolean;
}
```

### 3.2 响应示例

```json
// 获取单个资源 - 200 OK
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 123,
    "username": "zhangsan",
    "email": "zhangsan@example.com",
    "createdAt": "2024-01-15T10:30:00Z"
  },
  "timestamp": 1705312200000,
  "requestId": "req_abc123"
}

// 获取资源列表 - 200 OK
{
  "code": 0,
  "message": "success",
  "data": {
    "items": [
      { "id": 1, "name": "用户1" },
      { "id": 2, "name": "用户2" }
    ],
    "total": 100,
    "page": 1,
    "pageSize": 20,
    "totalPages": 5
  },
  "timestamp": 1705312200000,
  "requestId": "req_abc123"
}

// 创建成功 - 201 Created
{
  "code": 0,
  "message": "创建成功",
  "data": {
    "id": 456,
    "username": "newuser",
    "createdAt": "2024-01-15T10:30:00Z"
  },
  "timestamp": 1705312200000,
  "requestId": "req_abc123"
}
```

---

## 4. 错误响应规范

### 4.1 错误响应格式

```typescript
interface ErrorResponse {
  code: number;           // 错误码（非0）
  message: string;         // 错误信息（给用户看）
  details?: string;       // 详细错误信息（可选，开发调试用）
  errors?: ValidationError[]; // 字段级错误列表
  timestamp: number;
  requestId: string;
}

interface ValidationError {
  field: string;     // 错误字段
  message: string;  // 字段错误信息
  value?: any;      // 错误的值
}
```

### 4.2 错误响应示例

```json
// 400 - 请求参数错误
{
  "code": 400,
  "message": "请求参数验证失败",
  "errors": [
    { "field": "email", "message": "邮箱格式不正确", "value": "invalid-email" },
    { "field": "password", "message": "密码长度不能少于6位" }
  ],
  "timestamp": 1705312200000,
  "requestId": "req_abc123"
}

// 401 - 未认证
{
  "code": 401,
  "message": "请先登录",
  "timestamp": 1705312200000,
  "requestId": "req_abc123"
}

// 403 - 无权限
{
  "code": 403,
  "message": "您没有权限访问该资源",
  "timestamp": 1705312200000,
  "requestId": "req_abc123"
}

// 404 - 资源不存在
{
  "code": 404,
  "message": "用户不存在",
  "timestamp": 1705312200000,
  "requestId": "req_abc123"
}

// 422 - 业务逻辑错误
{
  "code": 422,
  "message": "用户名已被注册",
  "details": "username: zhangsan already exists",
  "timestamp": 1705312200000,
  "requestId": "req_abc123"
}

// 500 - 服务器错误
{
  "code": 500,
  "message": "服务器内部错误",
  "details": "Database connection failed",
  "timestamp": 1705312200000,
  "requestId": "req_abc123"
}
```

---

## 5. 常用业务错误码

| 错误码 | 含义 |
|--------|------|
| `0` | 成功 |
| `400` | 请求参数错误 |
| `401` | 未登录 |
| `403` | 无权限 |
| `404` | 资源不存在 |
| `422` | 业务逻辑错误 |
| `429` | 请求过于频繁 |
| `500` | 服务器错误 |
| `1001` | 用户名或密码错误 |
| `1002` | Token已过期 |
| `1003` | 刷新Token失效 |
| `2001` | 资源ID不存在 |
| `2002` | 资源已被删除 |
| `3001` | 权限不足 |

---

## 6. TypeScript 类型定义

### 6.1 通用类型

```typescript
// 用户相关类型
interface User {
  id: number;
  username: string;
  email: string;
  nickname?: string;
  avatar?: string;
  role: 'admin' | 'user' | 'guest';
  status: 'active' | 'inactive' | 'banned';
  createdAt: string;
  updatedAt: string;
}

interface CreateUserDTO {
  username: string;
  email: string;
  password: string;
  role?: 'admin' | 'user' | 'guest';
}

interface UpdateUserDTO {
  nickname?: string;
  avatar?: string;
  status?: 'active' | 'inactive' | 'banned';
}
```

### 6.2 API 客户端类型

```typescript
// 统一的 API 调用方法
interface ApiClient {
  get<T>(url: string, params?: object): Promise<ApiResponse<T>>;
  post<T>(url: string, data?: object): Promise<ApiResponse<T>>;
  put<T>(url: string, data?: object): Promise<ApiResponse<T>>;
  patch<T>(url: string, data?: object): Promise<ApiResponse<T>>;
  delete<T>(url: string): Promise<ApiResponse<T>>;
}

// 使用示例
const api: ApiClient = createApiClient();

const result = await api.get<User>('/users/123');
if (result.code === 0) {
  console.log(result.data.username);
}
```

---

## 7. OpenAPI/Swagger 注释规范

### 7.1 Java (Spring Boot)

```java
/**
 * 获取用户列表
 *
 * @param page 页码，默认1
 * @param pageSize 每页数量，默认20
 * @param keyword 搜索关键词（可选）
 * @return 用户列表
 */
@GetMapping("/users")
public ApiResponse<ListResponse<User>> getUsers(
    @RequestParam(defaultValue = "1") int page,
    @RequestParam(defaultValue = "20") int pageSize,
    @RequestParam(required = false) String keyword
) {
    // ...
}

/**
 * 创建用户
 *
 * @param dto 用户创建参数
 * @return 创建的用户信息
 */
@PostMapping("/users")
public ApiResponse<User> createUser(@Valid @RequestBody CreateUserDTO dto) {
    // ...
}
```

### 7.2 Python (FastAPI)

```python
from pydantic import BaseModel, EmailStr
from typing import Optional

class CreateUserDTO(BaseModel):
    username: str
    email: EmailStr
    password: str
    role: Optional[str] = "user"

class UserResponse(BaseModel):
    id: int
    username: str
    email: str
    role: str
    created_at: datetime

@app.get("/users", response_model=ApiResponse[ListResponse[UserResponse]]])
async def get_users(
    page: int = 1,
    page_size: int = 20,
    keyword: Optional[str] = None
):
    """获取用户列表"""
    pass

@app.post("/users", response_model=ApiResponse[UserResponse], status_code=201)
async def create_user(user: CreateUserDTO):
    """创建用户"""
    pass
```

---

## 8. 前后端对接 Checklist

### 后端开发完成后

- [ ] API 符合 RESTful 规范
- [ ] 响应格式统一（code/message/data/timestamp/requestId）
- [ ] 错误码和错误信息清晰
- [ ] 分页接口返回完整的分页元信息
- [ ] 关键接口有业务校验和错误提示
- [ ] 接口文档完整（参数、返回值、错误码）

### 前端调用接口时

- [ ] 统一的请求拦截器（添加 Token）
- [ ] 统一的错误处理（展示错误信息）
- [ ] Loading 状态管理
- [ ] 接口类型定义完整
- [ ] 错误边界处理

---

## 9. 常用工具推荐

| 工具 | 用途 |
|------|------|
| Swagger/OpenAPI | API 文档自动生成 |
| Postman/Apifox | API 测试 |
| JSONPlaceholder | Mock 数据 |
| Mock.js | 前端 Mock 数据生成 |

---

## 使用场景

当进行以下操作时，自动应用此 Skill：

1. **创建新 API 接口** - 设计 URL、请求参数、响应格式
2. **编写 API 文档** - 生成标准的接口文档
3. **定义数据类型** - 生成 TypeScript/Java 类型定义
4. **审查 API 代码** - 检查是否符合规范
5. **前后端对接** - 确保接口格式一致

