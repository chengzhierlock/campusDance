# CampusDance 校园街舞社

一个基于 uni-app + Vue3 + Pinia 开发的校园街舞课程预约小程序。

## 项目简介

CampusDance 是一个专为大学生设计的街舞课程预约平台，风格年轻有活力，强调社区感而非商业化。

### 核心功能

- **用户体系**：模拟微信一键登录，无需手机号注册
- **课程浏览**：展示当周街舞课程卡片（Hip-hop、Jazz、Breaking、Popping、Locking 等）
- **课程预约**：每人每天限预约1节课，可取消预约
- **个人中心**：查看预约记录、统计信息

### 技术栈

- **框架**：uni-app (Vue3 Composition API)
- **状态管理**：Pinia
- **UI 组件**：原生 CSS 样式（轻量级）
- **数据**：前端 Mock 数据

## 项目结构

```
CampusDance/
├── pages/
│   ├── index/           # 首页/课程列表
│   └── user/            # 个人中心
├── components/
│   ├── CourseCard.vue   # 课程卡片组件
│   └── LoginModal.vue   # 登录弹窗组件
├── stores/
│   ├── user.js          # 用户状态管理
│   └── courses.js       # 课程状态管理
├── utils/
│   ├── mock.js          # Mock 数据
│   └── storage.js       # 本地存储封装
├── static/
│   └── images/          # 静态图片资源
├── App.vue              # 应用入口
├── main.js              # 主入口文件
├── manifest.json        # 应用配置
├── pages.json           # 页面路由配置
└── package.json         # 项目依赖
```

## 安装与运行

### 环境要求

- Node.js >= 16
- HBuilderX 或 VS Code + uni-app 插件

### 安装依赖

```bash
npm install
```

### 运行到微信小程序

```bash
npm run dev:mp-weixin
```

然后在微信开发者工具中导入 `dist/dev/mp-weixin` 目录。

### 运行到 H5

```bash
npm run dev:h5
```

## 设计规范

### 色彩方案

- **主色调**：#7C4DFF（紫色）
- **背景色**：#1a1a1a（深灰）、#0d0d0d（更深灰）
- **文字色**：#ffffff（白色）、rgba(255,255,255,0.6-0.8)（灰色文字）

### 舞种配色

| 舞种 | 颜色 |
|------|------|
| Hip-hop | #FF6B6B |
| Jazz | #FF8CC8 |
| Breaking | #4ECDC4 |
| Popping | #9B59B6 |
| Locking | #3498DB |

## 数据模型

### 课程数据结构

```javascript
{
  id: 1,
  type: "Hip-hop",
  title: "零基础律动入门",
  teacher: "大三社长-阿强",
  time: "周三 19:00",
  date: "2024-02-07",
  location: "活动中心302",
  max: 20,
  booked: 15,
  image: "...",
  description: "..."
}
```

## 核心逻辑

### 预约规则

1. 未登录用户只能浏览，不能预约
2. 每人每天只能预约 1 节课
3. 课程满员后无法预约
4. 已预约的课程可以取消

### 本地存储

- `campus_dance_token`：用户登录凭证
- `campus_dance_user`：用户信息
- `campus_dance_bookings`：预约记录
- `campus_dance_booking_date`：上次预约日期

## 开发计划

- [x] 项目架构搭建
- [x] Mock 数据与状态管理
- [x] 首页课程列表
- [x] 课程卡片组件
- [x] 登录功能
- [x] 预约/取消预约逻辑
- [x] 个人中心页面
- [ ] 课程详情页
- [ ] 消息通知
- [ ] 历史记录

## 贡献指南

欢迎提交 Issue 和 Pull Request！

## 许可证

MIT License
