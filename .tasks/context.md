# 项目核心约定（Agent每次执行前必读）

## 项目目录结构

### 根目录：
```
oral-star/
├── frontend/
├── backend/
├── docs/
└── .tasks/
```

### 前端目录：
```
frontend/src/
├── pages/
│   ├── index/        # 家长首页
│   ├── child/        # 孩子星球首页
│   ├── answer/       # 答题页
│   ├── achievement/  # 成就页
│   ├── result/       # 结算页
│   ├── pdf/          # PDF下载页
│   ├── settings/     # 设置页
│   ├── paper/        # 纸质录入页
│   ├── vip/          # 会员购买页
│   ├── children/     # 多孩管理页
│   └── invite/       # 邀请好友页
├── components/
├── api/
├── store/
└── utils/
```

### 后端目录：
```
backend/src/main/java/com/oralstar/
├── controller/
├── service/
├── service/impl/
├── mapper/
├── entity/
├── dto/
├── config/
└── utils/
```

## 文件命名规范

### 前端：
● 页面文件：frontend/src/pages/xxx/index.vue
● 公共组件：frontend/src/components/XxxYyy.vue
● API模块：frontend/src/api/xxx.js
● Store模块：frontend/src/store/xxx.js
● 工具函数：frontend/src/utils/xxx.js

### 后端：
● Controller：XxxController.java
● Service接口：XxxService.java
● Service实现：XxxServiceImpl.java
● Mapper：XxxMapper.java
● 实体类：Xxx.java
● 请求DTO：XxxRequest.java
● 响应DTO：XxxResponse.java

## 接口规范

**接口前缀：**/api/v1

**成功响应格式：**
```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

**错误响应格式：**
```json
{
  "code": 错误码,
  "message": "错误描述",
  "data": null
}
```

## 前后端协作规范

1. 后端接口必须先于前端页面实现
2. 后端接口完成后立即登记到 .tasks/api-registry.md
3. 前端实现前必须查阅 api-registry.md 确认接口已完成
4. 前端所有请求必须通过 api/ 目录的方法发起，禁止直接写URL

## 数据类型对齐规则

● 后端Long类型ID → 前端用String接收（避免精度丢失）
● 后端LocalDateTime → 前端用字符串接收，格式：yyyy-MM-dd HH:mm:ss

## 代码规范

### 前端：
● 组件名：PascalCase，如 StarCard.vue
● 变量/函数名：camelCase，如 getUserInfo()
● CSS类名：kebab-case，如 .star-card

### 后端：
● 类名：PascalCase，如 AnswerController
● 方法/变量名：camelCase，如 getAnswerById()
● 数据库表名：snake_case，如 answer_record
● Controller只做参数校验和调用Service，禁止写业务逻辑

## 🚨 红线规则（绝对不得违反）

● 禁止删除已有数据库字段
● 禁止修改已有接口的URL、入参结构、响应结构
● 禁止在Controller层写业务逻辑
● 禁止前端直接拼接请求URL
● 禁止未经确认引入新的第三方依赖
● 禁止需求不明确时自行假设，必须标记[需确认]

## 数据库配置说明

**当前状态：** 数据库尚未创建，使用 Mock 实现

**目标数据库：** MySQL

**Mock 策略：**
- 测试环境使用 H2 内存数据库模拟
- 所有数据库操作代码按 MySQL 语法编写
- Flyway 迁移脚本使用 MySQL 语法
- 用户提供 MySQL 连接信息后，需修改以下配置：

**MySQL 数据库就绪后需修改的文件：**
1. `backend/src/main/resources/application.yml` - 修改数据源配置
   - spring.datasource.url
   - spring.datasource.username
   - spring.datasource.password
   - spring.datasource.driver-class-name（改为 com.mysql.cj.jdbc.Driver）
2. `backend/src/main/resources/application-test.yml` - 如需连接真实测试库
3. 启用 Flyway：`spring.flyway.enabled: true`

**注意事项：**
- 当前 H2 测试数据库使用 `MODE=MySQL` 兼容模式
- 部分 MySQL 特有语法可能需要在切换后微调
- 建议切换前先在测试环境验证所有迁移脚本

## 架构决策记录

- [2026-03-13] 决策：数据库暂用 H2 Mock，原因：用户尚未创建 MySQL 数据库，后续提供连接信息后切换

格式：- [日期] 决策：xxx，原因：xxx

## 需求变更日志

（初始为空）

| 变更编号 | 日期 | 变更内容 | 影响任务 | 同步状态 |
|---------|------|---------|---------|---------|
