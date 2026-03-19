
# 初始化前端项目目录结构

## 技术选型

根据需求文档分析，本项目是**微信小程序**（口算星球），选用以下技术栈：

- **框架**: uni-app（支持微信小程序）
- **语言**: Vue 3 + TypeScript
- **状态管理**: Pinia
- **UI组件**: uni-ui
- **CSS预处理**: SCSS
- **包管理**: pnpm

## Proposed Changes

### 项目根配置文件

#### [NEW] frontend/package.json
uni-app 项目配置，包含依赖和脚本

#### [NEW] frontend/tsconfig.json
TypeScript 配置

#### [NEW] frontend/vite.config.ts
Vite 构建配置

#### [NEW] frontend/.env.development
开发环境配置

#### [NEW] frontend/.env.production
生产环境配置

---

### uni-app 配置文件

#### [NEW] frontend/src/manifest.json
小程序应用配置（appid、权限等）

#### [NEW] frontend/src/pages.json
页面路由配置（17个页面）

#### [NEW] frontend/src/App.vue
应用入口组件

#### [NEW] frontend/src/main.ts
应用入口文件

#### [NEW] frontend/src/uni.scss
全局样式变量

---

### 页面目录 (pages/)

根据 PRD 第三部分的 17 个页面：

#### [NEW] frontend/src/pages/index/index.vue
Page 1&2: 启动引导页 / 家长首页（根据用户状态切换）

#### [NEW] frontend/src/pages/child/index.vue
Page 3: 孩子模式首页（星球首页）

#### [NEW] frontend/src/pages/answer/index.vue
Page 4: 答题页

#### [NEW] frontend/src/pages/achievement/index.vue
Page 5: 成就页

#### [NEW] frontend/src/pages/result/index.vue
Page 6: 练习完成结算页

#### [NEW] frontend/src/pages/pdf/index.vue
Page 7: PDF下载页

#### [NEW] frontend/src/pages/settings/index.vue
Page 8: 练习设置页

#### [NEW] frontend/src/pages/paper/index.vue
Page 9: 纸质练习录入页

#### [NEW] frontend/src/pages/vip/index.vue
Page 10: 会员购买页

#### [NEW] frontend/src/pages/children/index.vue
Page 13: 多孩管理页

#### [NEW] frontend/src/pages/print/index.vue
Page 14: 云打印页

#### [NEW] frontend/src/pages/invite/index.vue
Page 15: 邀请好友页

#### [NEW] frontend/src/pages/privacy/index.vue
Page 16: 隐私政策页

#### [NEW] frontend/src/pages/agreement/index.vue
Page 17: 用户协议页

---

### 组件目录 (components/)

#### 通用组件
- [NEW] frontend/src/components/common/NavBar.vue - 导航栏
- [NEW] frontend/src/components/common/TabBar.vue - 底部导航
- [NEW] frontend/src/components/common/Loading.vue - 加载组件
- [NEW] frontend/src/components/common/Empty.vue - 空状态组件
- [NEW] frontend/src/components/common/Modal.vue - 弹窗组件
- [NEW] frontend/src/components/common/Toast.vue - 提示组件

#### 业务组件
- [NEW] frontend/src/components/child/ChildSwitcher.vue - 孩子切换器
- [NEW] frontend/src/components/child/ChildCard.vue - 孩子卡片
- [NEW] frontend/src/components/child/ChildEditor.vue - 孩子编辑器
- [NEW] frontend/src/components/home/TodayCard.vue - 今日概览卡片
- [NEW] frontend/src/components/home/WeekCard.vue - 本周数据卡片
- [NEW] frontend/src/components/practice/QuestionCard.vue - 题目卡片
- [NEW] frontend/src/components/practice/AnswerInput.vue - 答案输入
- [NEW] frontend/src/components/practice/AnswerFeedback.vue - 答题反馈
- [NEW] frontend/src/components/practice/ProgressBar.vue - 进度条
- [NEW] frontend/src/components/result/LevelUpEffect.vue - 升级动画
- [NEW] frontend/src/components/result/AchievementUnlock.vue - 勋章解锁
- [NEW] frontend/src/components/achievement/AchievementGrid.vue - 勋章网格
- [NEW] frontend/src/components/achievement/AchievementDetail.vue - 勋章详情
- [NEW] frontend/src/components/wrong/WrongQuestionModal.vue - 错题弹窗
- [NEW] frontend/src/components/wrong/WrongQuestionList.vue - 错题列表
- [NEW] frontend/src/components/report/WeeklyReportModal.vue - 周报弹窗
- [NEW] frontend/src/components/vip/VipBenefits.vue - 会员权益
- [NEW] frontend/src/components/vip/PayButton.vue - 支付按钮
- [NEW] frontend/src/components/invite/SharePoster.vue - 分享海报
- [NEW] frontend/src/components/settings/DifficultySelector.vue - 难度选择
- [NEW] frontend/src/components/settings/DailyTargetSlider.vue - 目标设置
- [NEW] frontend/src/components/password/PasswordModal.vue - 密码弹窗

---

### API 接口目录 (api/)

#### [NEW] frontend/src/api/request.ts
请求封装（拦截器、token处理）

#### [NEW] frontend/src/api/user.ts
用户相关接口（登录、信息）

#### [NEW] frontend/src/api/child.ts
孩子档案接口（CRUD、切换）

#### [NEW] frontend/src/api/question.ts
题目相关接口（生成、提交答案）

#### [NEW] frontend/src/api/practice.ts
练习相关接口（结算、纸质录入）

#### [NEW] frontend/src/api/home.ts
首页数据接口（家长首页、孩子首页）

#### [NEW] frontend/src/api/achievement.ts
成就相关接口

#### [NEW] frontend/src/api/wrong.ts
错题相关接口

#### [NEW] frontend/src/api/report.ts
报告相关接口（周报）

#### [NEW] frontend/src/api/payment.ts
支付相关接口

#### [NEW] frontend/src/api/invite.ts
邀请相关接口

#### [NEW] frontend/src/api/pdf.ts
PDF相关接口

#### [NEW] frontend/src/api/checkin.ts
打卡相关接口（补签卡）

---

### 状态管理目录 (store/)

#### [NEW] frontend/src/store/index.ts
Pinia 入口

#### [NEW] frontend/src/store/user.ts
用户状态（登录信息、VIP状态、试用期）

#### [NEW] frontend/src/store/child.ts
孩子状态（当前孩子、孩子列表）

#### [NEW] frontend/src/store/practice.ts
练习状态（当前练习、题目缓存）

#### [NEW] frontend/src/store/app.ts
应用状态（模式切换、全局配置）

---

### 工具函数目录 (utils/)

#### [NEW] frontend/src/utils/storage.ts
本地存储封装

#### [NEW] frontend/src/utils/auth.ts
认证相关（token管理）

#### [NEW] frontend/src/utils/format.ts
格式化工具（日期、数字）

#### [NEW] frontend/src/utils/validate.ts
校验工具

#### [NEW] frontend/src/utils/wx.ts
微信API封装（登录、支付、分享）

#### [NEW] frontend/src/utils/poster.ts
海报生成工具（Canvas）

#### [NEW] frontend/src/utils/offline.ts
离线缓存工具

---

### 类型定义目录 (types/)

#### [NEW] frontend/src/types/user.ts
用户相关类型

#### [NEW] frontend/src/types/child.ts
孩子相关类型

#### [NEW] frontend/src/types/question.ts
题目相关类型

#### [NEW] frontend/src/types/practice.ts
练习相关类型

#### [NEW] frontend/src/types/achievement.ts
成就相关类型

#### [NEW] frontend/src/types/api.ts
API响应类型

---

### 静态资源目录 (static/)

#### [NEW] frontend/src/static/images/
图片资源目录

#### [NEW] frontend/src/static/icons/
图标资源目录

#### [NEW] frontend/src/static/avatars/
头像资源目录（12个预设头像）

---

### 样式目录 (styles/)

#### [NEW] frontend/src/styles/variables.scss
SCSS变量（颜色、字体、间距）

#### [NEW] frontend/src/styles/mixins.scss
SCSS混入

#### [NEW] frontend/src/styles/common.scss
通用样式

#### [NEW] frontend/src/styles/animation.scss
动画样式

---

## 目录结构总览

```
frontend/
├── package.json
├── tsconfig.json
├── vite.config.ts
├── .env.development
├── .env.production
└── src/
    ├── manifest.json          # 小程序配置
    ├── pages.json             # 页面路由
    ├── App.vue                # 应用入口
    ├── main.ts                # 入口文件
    ├── uni.scss               # 全局样式
    │
    ├── pages/                 # 页面目录（14个页面）
    │   ├── index/             # 首页（引导/家长）
    │   ├── child/             # 孩子星球
    │   ├── answer/            # 答题页
    │   ├── achievement/       # 成就页
    │   ├── result/            # 结算页
    │   ├── pdf/               # PDF下载
    │   ├── settings/          # 设置页
    │   ├── paper/             # 纸质录入
    │   ├── vip/               # 会员购买
    │   ├── children/          # 多孩管理
    │   ├── print/             # 云打印
    │   ├── invite/            # 邀请好友
    │   ├── privacy/           # 隐私政策
    │   └── agreement/         # 用户协议
    │
    ├── components/            # 组件目录
    │   ├── common/            # 通用组件
    │   ├── child/             # 孩子相关
    │   ├── home/              # 首页相关
    │   ├── practice/          # 练习相关
    │   ├── result/            # 结算相关
    │   ├── achievement/       # 成就相关
    │   ├── wrong/             # 错题相关
    │   ├── report/            # 报告相关
    │   ├── vip/               # 会员相关
    │   ├── invite/            # 邀请相关
    │   ├── settings/          # 设置相关
    │   └── password/          # 密码相关
    │
    ├── api/                   # API接口
    │   ├── request.ts         # 请求封装
    │   ├── user.ts
    │   ├── child.ts
    │   ├── question.ts
    │   ├── practice.ts
    │   ├── home.ts
    │   ├── achievement.ts
    │   ├── wrong.ts
    │   ├── report.ts
    │   ├── payment.ts
    │   ├── invite.ts
    │   ├── pdf.ts
    │   └── checkin.ts
    │
    ├── store/                 # 状态管理
    │   ├── index.ts
    │   ├── user.ts
    │   ├── child.ts
    │   ├── practice.ts
    │   └── app.ts
    │
    ├── utils/                 # 工具函数
    │   ├── storage.ts
    │   ├── auth.ts
    │   ├── format.ts
    │   ├── validate.ts
    │   ├── wx.ts
    │   ├── poster.ts
    │   └── offline.ts
    │
    ├── types/                 # 类型定义
    │   ├── user.ts
    │   ├── child.ts
    │   ├── question.ts
    │   ├── practice.ts
    │   ├── achievement.ts
    │   └── api.ts
    │
    ├── static/                # 静态资源
    │   ├── images/
    │   ├── icons/
    │   └── avatars/
    │
    └── styles/                # 样式文件
        ├── variables.scss
        ├── mixins.scss
        ├── common.scss
        └── animation.scss
```

## Verification Plan

### 自动化验证
1. 运行 `pnpm install` 确保依赖安装成功
2. 运行 `pnpm dev:mp-weixin` 确保项目能正常启动
3. 使用微信开发者工具打开 `dist/dev/mp-weixin` 目录验证

### 手动验证
1. 检查所有目录和文件是否正确创建
2. 验证 pages.json 中的页面路由配置正确
3. 验证 manifest.json 中的小程序配置正确


---
生成时间: 2026/3/16 14:07:25
planId: 
plan_status: review