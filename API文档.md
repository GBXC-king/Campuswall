# 校园事物墙系统 API 接口文档

## 基础信息
- 基础URL: `http://localhost:8080`
- 数据格式: JSON
- 认证方式: Header 中携带 `Authorization: Bearer <token>`

---

## 1. 认证模块 (/api/auth)

### 1.1 注册
- **POST** `/api/auth/register`
- 参数 (Query):
  - `account`: string (纯数字)
  - `password`: string (数字+字母组合，至少6位)
- 响应:
```json
{ "code": 200, "message": "注册成功", "data": "注册成功" }
```

### 1.2 登录
- **POST** `/api/auth/login`
- 参数 (Query):
  - `account`: string
  - `password`: string
- 响应:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "xxx",
    "userId": 1,
    "nickname": "昵称",
    "avatar": "/uploads/avatars/xxx.jpg"
  }
}
```

---

## 2. 用户模块 (/api/user) 【需登录】

### 2.1 获取当前用户信息
- **GET** `/api/user/info`
- 响应:
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "account": "123456",
    "nickname": "昵称",
    "avatar": "/uploads/avatars/xxx.jpg",
    "createTime": "2024-01-01T00:00:00"
  }
}
```

### 2.2 修改昵称
- **PUT** `/api/user/nickname`
- 参数 (Query): `nickname`
- 响应: `{ "code": 200, "message": "昵称修改成功" }`

### 2.3 上传头像
- **POST** `/api/user/avatar`
- 参数 (FormData): `file` (图片，不大于1MB)
- 响应:
```json
{ "code": 200, "data": "/uploads/avatars/xxx.jpg" }
```

---

## 3. 帖子模块 (/api/post) 【需登录】

### 3.1 发布帖子
- **POST** `/api/post/publish`
- 请求体:
```json
{ "title": "标题", "content": "内容" }
```
- 响应: `{ "code": 200, "message": "发布成功" }`

### 3.2 获取最新帖子
- **GET** `/api/post/latest`
- 响应:
```json
{
  "code": 200,
  "data": [
    { "id": 1, "userId": 1, "title": "...", "content": "...", "viewCount": 0, "collectCount": 0, "createTime": "..." }
  ]
}
```

### 3.3 获取最热帖子
- **GET** `/api/post/hottest`
- 响应格式同上

### 3.4 获取我的帖子
- **GET** `/api/post/my-posts`
- 响应格式同上

### 3.5 获取我的收藏
- **GET** `/api/post/my-favorites`
- 响应格式同上

### 3.6 收藏/取消收藏
- **POST** `/api/post/{postId}/favorite`
- 响应:
```json
{ "code": 200, "message": "收藏成功" }
或
{ "code": 200, "message": "取消收藏成功" }
```

---

## 4. 评论模块 (/api/comment) 【需登录】

### 4.1 发布评论
- **POST** `/api/comment`
- 请求体:
```json
{ "postId": 1, "content": "评论内容" }
```
- 响应: `{ "code": 200, "message": "评论成功" }`

### 4.2 获取帖子评论列表
- **GET** `/api/comment/post/{postId}`
- 响应:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "postId": 1,
      "content": "评论内容",
      "createTime": "...",
      "userId": 1,
      "nickname": "最新昵称",
      "avatar": "最新头像"
    }
  ]
}
```

---

## 状态码说明
| code | 含义 |
|------|------|
| 200  | 成功 |
| 400  | 业务错误（参数校验失败等）|
| 401  | 未登录或Token无效 |
