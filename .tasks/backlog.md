# 任务待办清单

---

## 一、数据库变更任务

---

### Task-001 [已完成] ✅

**类型：** 数据库变更

**描述：** 创建用户表(user)，存储微信用户基础信息

**需求原文（从PRD直接复制，禁止改写）：**
```
用户身份体系：
● 一个微信账号 = 一个家长账号
● 一个家长账号可以创建最多3个孩子档案
● 每个孩子档案独立记录：练习数据、错题库、成就、等级

用户表核心字段：
├── openid（微信openid，主键）
├── unionid（可选，用于跨产品识别）
├── is_vip（是否付费用户）
├── vip_time（付费时间）
├── trial_started（是否已开始试用）
├── trial_start_time（试用开始时间，首次完成练习时记录）
├── trial_expired（试用是否已过期）
├── invite_code（用户专属邀请码，6位字母数字）
├── invited_by（邀请人的invite_code）
├── created_at（注册时间）
└── last_login_at（最后登录时间）
```

**正常流程验收标准：**
- [x] 执行SQL创建user表，包含所有字段
- [x] openid为VARCHAR(64)主键
- [x] unionid为VARCHAR(64)可空
- [x] is_vip为TINYINT默认0
- [x] vip_time为DATETIME可空
- [x] trial_started为TINYINT默认0
- [x] trial_start_time为DATETIME可空
- [x] trial_expired为TINYINT默认0
- [x] invite_code为VARCHAR(6)唯一索引
- [x] invited_by为VARCHAR(6)可空
- [x] created_at为DATETIME默认CURRENT_TIMESTAMP
- [x] last_login_at为DATETIME可空

**异常流程验收标准：**
- [x] 重复执行SQL不报错（使用IF NOT EXISTS）

**边界条件验收标准：**
- [x] invite_code唯一性约束生效

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** 无

**涉及文件：**
● 新建：backend/src/main/resources/db/migration/V1__create_user_table.sql

---

### Task-002 [已完成] ✅

**类型：** 数据库变更

**描述：** 创建孩子档案表(child)，存储孩子信息和练习配置

**需求原文（从PRD直接复制，禁止改写）：**
```
孩子档案表核心字段：
├── id（自增主键）
├── user_openid（关联用户表）
├── name（孩子姓名，最多8个字符）
├── grade（年级：1-5）
├── avatar_id（头像编号：1-12）
├── difficulty（当前难度）
├── is_active（是否为当前激活孩子）
├── is_frozen（是否被冻结，试用期结束后第2+个孩子）
├── daily_target（每日目标题数，默认20）
├── created_at（创建时间）
└── theme_color（主题色，用于多孩区分）

孩子姓名修改规则：
├── 最多8个字符
├── 不允许特殊符号（仅中文、英文、数字）
└── 修改后立即生效，所有页面同步更新

年级修改规则：
├── 修改年级后弹窗提示：
│   「年级已更新为{X}年级，题目难度将自动调整 😊」
├── 难度自动切换到该年级默认难度
└── 历史练习数据保留，不受影响

头像修改规则：
├── 提供12个预设头像（6男6女风格）
├── 点击头像直接切换，无需确认
└── 头像编号1-12，存储编号而非图片URL
```

**正常流程验收标准：**
- [x] 执行SQL创建child表，包含所有字段
- [x] id为BIGINT自增主键
- [x] user_openid为VARCHAR(64)外键关联user表
- [x] name为VARCHAR(24)不可空
- [x] grade为TINYINT(1-5)不可空
- [x] avatar_id为TINYINT(1-12)默认1
- [x] difficulty为VARCHAR(20)
- [x] is_active为TINYINT默认0
- [x] is_frozen为TINYINT默认0
- [x] daily_target为INT默认20
- [x] created_at为DATETIME默认CURRENT_TIMESTAMP
- [x] theme_color为VARCHAR(10)可空
- [x] 创建user_openid索引

**异常流程验收标准：**
- [x] 重复执行SQL不报错（使用IF NOT EXISTS）

**边界条件验收标准：**
- [x] 同一用户最多3个孩子档案（应用层校验）

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-001

**涉及文件：**
● 新建：backend/src/main/resources/db/migration/V2__create_child_table.sql

---

### Task-003 [已完成] ✅

**类型：** 数据库变更

**描述：** 创建练习记录表(practice_record)，存储每次练习的完整数据

**需求原文（从PRD直接复制，禁止改写）：**
```
练习记录表核心字段：
├── id（自增主键）
├── child_id（关联孩子表）
├── practice_date（练习日期，用于打卡统计）
├── total_questions（本次练习总题数）
├── correct_count（正确题数）
├── wrong_count（错误题数）
├── accuracy（正确率，百分比）
├── duration_seconds（用时秒数）
├── exp_earned（获得经验值）
├── difficulty（练习难度）
├── question_types（题型JSON数组）
├── is_completed（是否完成，中途退出为false）
├── source（来源：online在线/paper纸质录入）
└── created_at（创建时间）
```

**正常流程验收标准：**
- [x] 执行SQL创建practice_record表
- [x] id为BIGINT自增主键
- [x] child_id为BIGINT外键关联child表
- [x] practice_date为DATE不可空
- [x] total_questions为INT不可空
- [x] correct_count为INT默认0
- [x] wrong_count为INT默认0
- [x] accuracy为DECIMAL(5,2)
- [x] duration_seconds为INT默认0
- [x] exp_earned为INT默认0
- [x] difficulty为VARCHAR(20)
- [x] question_types为JSON
- [x] is_completed为TINYINT默认0
- [x] source为VARCHAR(10)默认'online'
- [x] created_at为DATETIME默认CURRENT_TIMESTAMP
- [x] 创建(child_id, practice_date)联合索引

**异常流程验收标准：**
- [x] 重复执行SQL不报错

**边界条件验收标准：**
- [x] 同一天可以有多条练习记录

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-002

**涉及文件：**
● 新建：backend/src/main/resources/db/migration/V3__create_practice_record_table.sql

---

### Task-004 [已完成] ✅

**类型：** 数据库变更

**描述：** 创建错题表(wrong_question)，存储孩子的错题记录

**需求原文（从PRD直接复制，禁止改写）：**
```
错题表核心字段：
├── id（自增主键）
├── child_id（关联孩子表）
├── question_content（题目内容，如"5+3=?"）
├── correct_answer（正确答案）
├── user_answer（用户错误答案）
├── question_type（题型：add/sub/mul/div/decimal_add等）
├── difficulty（题目难度）
├── wrong_count（累计错误次数）
├── last_wrong_time（最近一次答错时间）
├── last_correct_time（最近一次答对时间，用于判断是否移出）
├── is_archived（是否已归档）
├── archived_reason（归档原因：mastered已掌握/overflow超出上限）
└── created_at（首次答错时间）

错题库规则：
├── 活跃错题上限：50道
├── 超出时自动归档最早的错题
├── 连续答对2次的错题自动移出活跃库
├── 归档错题保留数据但不再出现在复习中
└── 错题类型包括：add/sub/mul/div/mixed/decimal_add/decimal_sub/fraction_add/fraction_sub
```

**正常流程验收标准：**
- [x] 执行SQL创建wrong_question表
- [x] id为BIGINT自增主键
- [x] child_id为BIGINT外键关联child表
- [x] question_content为VARCHAR(100)不可空
- [x] correct_answer为VARCHAR(20)不可空
- [x] user_answer为VARCHAR(20)
- [x] question_type为VARCHAR(20)不可空
- [x] difficulty为VARCHAR(20)
- [x] wrong_count为INT默认1
- [x] last_wrong_time为DATETIME
- [x] last_correct_time为DATETIME可空
- [x] is_archived为TINYINT默认0
- [x] archived_reason为VARCHAR(20)可空
- [x] created_at为DATETIME默认CURRENT_TIMESTAMP
- [x] 创建(child_id, is_archived)联合索引

**异常流程验收标准：**
- [x] 重复执行SQL不报错

**边界条件验收标准：**
- [x] 活跃错题上限50道（应用层校验）

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-002

**涉及文件：**
● 新建：backend/src/main/resources/db/migration/V4__create_wrong_question_table.sql

---

### Task-005 [已完成] ✅

**类型：** 数据库变更

**描述：** 创建成就勋章表(achievement)，存储孩子获得的勋章

**需求原文（从PRD直接复制，禁止改写）：**
```
勋章系统（共12个勋章）：

正确率勋章（4个）：
├── 小小数学家：单次练习正确率≥80%
├── 数学小达人：单次练习正确率≥90%
├── 数学小天才：单次练习正确率100%（≥10题）
└── 零失误大师：累计10次100%正确率

数量勋章（4个）：
├── 百题斩：累计完成100题
├── 千题斩：累计完成1000题
├── 万题斩：累计完成10000题
└── 题海无涯：累计完成50000题

坚持勋章（4个）：
├── 初露锋芒：连续打卡3天
├── 小有成就：连续打卡7天
├── 持之以恒：连续打卡30天
└── 学霸养成：连续打卡100天

成就表核心字段：
├── id（自增主键）
├── child_id（关联孩子表）
├── achievement_code（勋章代码）
├── achievement_name（勋章名称）
├── unlocked_at（解锁时间）
└── is_new（是否新获得，用于展示动画）
```

**正常流程验收标准：**
- [x] 执行SQL创建achievement表
- [x] id为BIGINT自增主键
- [x] child_id为BIGINT外键关联child表
- [x] achievement_code为VARCHAR(30)不可空
- [x] achievement_name为VARCHAR(50)不可空
- [x] unlocked_at为DATETIME默认CURRENT_TIMESTAMP
- [x] is_new为TINYINT默认1
- [x] 创建(child_id, achievement_code)唯一索引

**异常流程验收标准：**
- [x] 重复执行SQL不报错

**边界条件验收标准：**
- [x] 同一勋章不能重复获得（唯一索引保证）

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-002

**涉及文件：**
● 新建：backend/src/main/resources/db/migration/V5__create_achievement_table.sql

---

### Task-006 [已完成] ✅

**类型：** 数据库变更

**描述：** 创建打卡记录表(checkin_record)，存储每日打卡数据

**需求原文（从PRD直接复制，禁止改写）：**
```
打卡记录表核心字段：
├── id（自增主键）
├── child_id（关联孩子表）
├── checkin_date（打卡日期）
├── questions_completed（当日完成题数）
├── is_target_reached（是否达成目标）
├── is_補签（是否为补签）
└── created_at（记录创建时间）

打卡规则：
├── 每日目标：完成daily_target道题即算打卡成功
├── 打卡时间：以服务器北京时间为准
├── 连续打卡：中断后从1重新计算
└── 补签规则：付费用户每月1日获得1张补签卡，仅能补签昨天，48小时内有效
```

**正常流程验收标准：**
- [x] 执行SQL创建checkin_record表
- [x] id为BIGINT自增主键
- [x] child_id为BIGINT外键关联child表
- [x] checkin_date为DATE不可空
- [x] questions_completed为INT默认0
- [x] is_target_reached为TINYINT默认0
- [x] is_makeup为TINYINT默认0
- [x] created_at为DATETIME默认CURRENT_TIMESTAMP
- [x] 创建(child_id, checkin_date)唯一索引

**异常流程验收标准：**
- [x] 重复执行SQL不报错

**边界条件验收标准：**
- [x] 同一天只能有一条打卡记录（唯一索引保证）

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-002

**涉及文件：**
● 新建：backend/src/main/resources/db/migration/V6__create_checkin_record_table.sql

---

### Task-007 [已完成] ✅

**类型：** 数据库变更

**描述：** 创建补签卡表(makeup_card)，存储用户的补签卡

**需求原文（从PRD直接复制，禁止改写）：**
```
补签卡规则：
├── 发放规则：付费用户每月1日自动获得1张
├── 使用规则：仅能补签昨天的打卡
├── 有效期：获得后48小时内有效
├── 数量限制：同时最多持有1张（不累积）
└── 使用条件：昨天未打卡 + 持有有效补签卡

补签卡表核心字段：
├── id（自增主键）
├── user_openid（关联用户表）
├── issued_at（发放时间）
├── expires_at（过期时间，issued_at + 48小时）
├── is_used（是否已使用）
├── used_at（使用时间）
└── used_for_date（补签的日期）
```

**正常流程验收标准：**
- [ ] 执行SQL创建makeup_card表
- [ ] id为BIGINT自增主键
- [ ] user_openid为VARCHAR(64)外键关联user表
- [ ] issued_at为DATETIME不可空
- [ ] expires_at为DATETIME不可空
- [ ] is_used为TINYINT默认0
- [ ] used_at为DATETIME可空
- [ ] used_for_date为DATE可空
- [ ] 创建user_openid索引

**异常流程验收标准：**
- [ ] 重复执行SQL不报错

**边界条件验收标准：**
- [ ] 48小时有效期正确计算

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-001

**涉及文件：**
● 新建：backend/src/main/resources/db/migration/V7__create_makeup_card_table.sql

---

### Task-008 [已完成] ✅

**类型：** 数据库变更

**描述：** 创建邀请记录表(invite_record)，存储邀请关系和奖励

**需求原文（从PRD直接复制，禁止改写）：**
```
邀请好友规则：
├── 邀请码：用户专属6位字母数字组合
├── 奖励规则：
│   ├── 邀请人：被邀请人付费后，邀请人获得7天VIP延长
│   └── 被邀请人：首次付费享受额外7天VIP
├── 防刷规则：
│   ├── 同一设备只能被邀请一次
│   ├── 同一微信号只能被邀请一次
│   └── 自己不能邀请自己

邀请记录表核心字段：
├── id（自增主键）
├── inviter_openid（邀请人openid）
├── invitee_openid（被邀请人openid）
├── invitee_device_id（被邀请人设备ID）
├── invite_code（使用的邀请码）
├── invitee_paid（被邀请人是否已付费）
├── reward_issued（奖励是否已发放）
├── reward_issued_at（奖励发放时间）
└── created_at（邀请时间）
```

**正常流程验收标准：**
- [ ] 执行SQL创建invite_record表
- [ ] id为BIGINT自增主键
- [ ] inviter_openid为VARCHAR(64)不可空
- [ ] invitee_openid为VARCHAR(64)不可空
- [ ] invitee_device_id为VARCHAR(64)
- [ ] invite_code为VARCHAR(6)不可空
- [ ] invitee_paid为TINYINT默认0
- [ ] reward_issued为TINYINT默认0
- [ ] reward_issued_at为DATETIME可空
- [ ] created_at为DATETIME默认CURRENT_TIMESTAMP
- [ ] 创建invitee_openid唯一索引
- [ ] 创建inviter_openid索引

**异常流程验收标准：**
- [ ] 重复执行SQL不报错

**边界条件验收标准：**
- [ ] 同一被邀请人只能有一条记录（唯一索引保证）

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-001

**涉及文件：**
● 新建：backend/src/main/resources/db/migration/V8__create_invite_record_table.sql

---

### Task-009 [已完成] ✅

**类型：** 数据库变更

**描述：** 创建订单表(payment_order)，存储支付订单信息

**需求原文（从PRD直接复制，禁止改写）：**
```
支付相关：
├── 商品：永久会员，一次性买断39.9元
├── 支付方式：微信支付
├── 订单状态：pending待支付/paid已支付/cancelled已取消/refunded已退款

订单表核心字段：
├── id（自增主键）
├── order_no（订单号，唯一）
├── user_openid（关联用户表）
├── amount（订单金额，单位分）
├── product_type（商品类型：vip_permanent）
├── status（订单状态）
├── wx_prepay_id（微信预支付ID）
├── wx_transaction_id（微信支付交易号）
├── paid_at（支付时间）
├── created_at（创建时间）
└── updated_at（更新时间）
```

**正常流程验收标准：**
- [ ] 执行SQL创建payment_order表
- [ ] id为BIGINT自增主键
- [ ] order_no为VARCHAR(32)唯一索引
- [ ] user_openid为VARCHAR(64)外键关联user表
- [ ] amount为INT不可空（单位分）
- [ ] product_type为VARCHAR(20)默认'vip_permanent'
- [ ] status为VARCHAR(20)默认'pending'
- [ ] wx_prepay_id为VARCHAR(64)可空
- [ ] wx_transaction_id为VARCHAR(64)可空
- [ ] paid_at为DATETIME可空
- [ ] created_at为DATETIME默认CURRENT_TIMESTAMP
- [ ] updated_at为DATETIME ON UPDATE CURRENT_TIMESTAMP

**异常流程验收标准：**
- [ ] 重复执行SQL不报错

**边界条件验收标准：**
- [ ] 订单号唯一性保证

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-001

**涉及文件：**
● 新建：backend/src/main/resources/db/migration/V9__create_payment_order_table.sql

---

### Task-010 [已完成] ✅

**类型：** 数据库变更

**描述：** 创建通知记录表(notification_record)的 Flyway 迁移脚本

**需求原文（从PRD直接复制，禁止改写）：**
```
微信订阅消息推送场景：
├── 练习完成通知（推送给家长）
├── 打卡提醒（每日19:00，未完成当日目标时）
├── 连续打卡里程碑通知（7天/30天/100天）
├── 试用期到期提醒（到期前1天 + 到期当天）
└── 周报通知（每周日20:00）

通知记录表核心字段：
├── id（自增主键）
├── user_openid（关联用户表）
├── notification_type（通知类型）
├── template_id（微信模板ID）
├── content（通知内容JSON）
├── status（发送状态：pending/sent/failed）
├── sent_at（发送时间）
├── error_message（失败原因）
└── created_at（创建时间）
```

**正常流程验收标准：**
- [ ] 执行SQL创建notification_record表
- [ ] id为BIGINT自增主键
- [ ] user_openid为VARCHAR(64)外键关联user表
- [ ] notification_type为VARCHAR(30)不可空
- [ ] template_id为VARCHAR(64)
- [ ] content为JSON
- [ ] status为VARCHAR(20)默认'pending'
- [ ] sent_at为DATETIME可空
- [ ] error_message为VARCHAR(500)可空
- [ ] created_at为DATETIME默认CURRENT_TIMESTAMP
- [ ] 创建(user_openid, notification_type, created_at)索引

**异常流程验收标准：**
- [ ] 重复执行SQL不报错

**边界条件验收标准：**
- [ ] 无

**公共模块影响：** 无

**澄清记录：**
- [2026-03-13] ⚠️歧义：微信订阅消息模板ID暂按微信官方标准模板实现，后续如需自定义模板再变更。详见 risk.md

**变更记录：** 
- [2026-03-13] 完成Flyway迁移脚本编写及测试

**依赖任务：** Task-001

**涉及文件：**
● 新建：backend/src/main/resources/db/migration/V10__create_notification_record_table.sql

---

## 二、后端接口任务

---

### Task-011 [已完成] ✅

**类型：** 后端接口

**描述：** 实现微信登录接口，路径 POST /api/v1/user/login

**需求原文（从PRD直接复制，禁止改写）：**
```
用户打开小程序
↓
wx.login 获取code
↓
POST /api/user/login（code）
↓
服务端：
├── 调用微信接口换取openid和session_key
├── 查询用户是否存在
├── 不存在则创建用户记录，生成6位邀请码
├── 生成JWT token
└── 返回用户信息和token

返回字段：
├── is_new_user（是否新用户）
├── token（JWT令牌）
├── user_info（用户基础信息）
└── has_child（是否已创建孩子档案）
```

**正常流程验收标准：**
- [ ] POST /api/v1/user/login 接口可访问
- [ ] 入参：code(String)必填
- [ ] 返回200，响应体包含：code=200, message="success", data包含is_new_user/token/user_info/has_child
- [ ] 新用户自动创建记录并生成6位邀请码
- [ ] 老用户返回已有信息
- [ ] JWT token有效期7天

**异常流程验收标准：**
- [ ] code为空 → 400, code=400, message="code不能为空"
- [ ] code无效（微信接口返回错误） → 400, code=400, message="微信登录失败"
- [ ] 微信接口超时 → 500, code=500, message="服务暂时不可用，请重试"

**边界条件验收标准：**
- [ ] 邀请码生成保证唯一性（冲突时重新生成）

**公共模块影响：** 需创建JWT工具类、微信API调用工具类

**变更记录：** （初始为空）

**依赖任务：** Task-001

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/entity/User.java
● 新建：backend/src/main/java/com/oralstar/dto/LoginRequest.java
● 新建：backend/src/main/java/com/oralstar/dto/LoginResponse.java
● 新建：backend/src/main/java/com/oralstar/mapper/UserMapper.java
● 新建：backend/src/main/java/com/oralstar/service/UserService.java
● 新建：backend/src/main/java/com/oralstar/service/impl/UserServiceImpl.java
● 新建：backend/src/main/java/com/oralstar/controller/UserController.java
● 新建：backend/src/main/java/com/oralstar/utils/JwtUtil.java
● 新建：backend/src/main/java/com/oralstar/utils/WxApiUtil.java

---

### Task-012 [已完成] ✅

**类型：** 后端接口

**描述：** 实现创建孩子档案接口，路径 POST /api/v1/child/create

**需求原文（从PRD直接复制，禁止改写）：**
```
用户输入孩子姓名 + 选择年级
↓
完成3题摸底测试
↓
POST /api/user/child/create（name, grade, quiz_results）
↓
服务端：
├── 校验孩子数量不超过3个
├── 创建child记录
├── 根据摸底测试结果计算推荐难度
├── 设置为当前激活孩子
└── 返回孩子信息

孩子姓名规则：
├── 最多8个字符
├── 不允许特殊符号（仅中文、英文、数字）

摸底测试规则：
├── 3道题，根据年级出题
├── 全对 → 推荐较高难度
├── 2对 → 推荐标准难度
├── 1对或全错 → 推荐较低难度
```

**正常流程验收标准：**
- [ ] POST /api/v1/child/create 接口可访问
- [ ] 入参：name(String)必填, grade(Integer 1-5)必填, quizResults(Array)必填
- [ ] 返回200，响应体包含：code=200, data包含child_id/name/grade/difficulty/avatar_id
- [ ] 新孩子自动设为激活状态
- [ ] 根据摸底结果正确计算难度

**异常流程验收标准：**
- [ ] 未登录 → 401, code=401, message="请先登录"
- [ ] name为空 → 400, code=400, message="孩子姓名不能为空"
- [ ] name超过8字符 → 400, code=400, message="孩子姓名最多8个字符"
- [ ] name包含特殊符号 → 400, code=400, message="姓名只能包含中文、英文、数字"
- [ ] grade不在1-5范围 → 400, code=400, message="年级必须在1-5之间"
- [ ] 已有3个孩子 → 400, code=400, message="最多只能创建3个孩子档案"

**边界条件验收标准：**
- [ ] 第一个孩子自动激活
- [ ] 试用期用户可创建多个孩子，但试用期结束后第2+个孩子冻结

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-002, Task-011

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/entity/Child.java
● 新建：backend/src/main/java/com/oralstar/dto/CreateChildRequest.java
● 新建：backend/src/main/java/com/oralstar/dto/ChildResponse.java
● 新建：backend/src/main/java/com/oralstar/mapper/ChildMapper.java
● 新建：backend/src/main/java/com/oralstar/service/ChildService.java
● 新建：backend/src/main/java/com/oralstar/service/impl/ChildServiceImpl.java
● 新建：backend/src/main/java/com/oralstar/controller/ChildController.java

---

### Task-013 [已完成] ✅

**类型：** 后端接口

**描述：** 实现获取孩子列表接口，路径 GET /api/v1/child/list

**需求原文（从PRD直接复制，禁止改写）：**
```
多孩管理：
├── 一个家长账号最多3个孩子档案
├── 每个孩子数据完全独立
├── 可随时切换当前激活孩子
├── 试用期结束后，第2+个孩子档案冻结（付费后解冻）

返回字段：
├── children（孩子列表数组）
│   ├── child_id
│   ├── name
│   ├── grade
│   ├── avatar_id
│   ├── is_active（是否当前激活）
│   ├── is_frozen（是否冻结）
│   ├── level（当前等级）
│   ├── exp（当前经验值）
│   └── theme_color
└── max_children（最大孩子数量，固定3）
```

**正常流程验收标准：**
- [ ] GET /api/v1/child/list 接口可访问
- [ ] 无需入参（从token获取用户信息）
- [ ] 返回200，响应体包含children数组和max_children=3
- [ ] 每个孩子包含完整字段

**异常流程验收标准：**
- [ ] 未登录 → 401, code=401, message="请先登录"

**边界条件验收标准：**
- [ ] 无孩子时返回空数组
- [ ] 冻结状态正确标记

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-012

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/ChildListResponse.java
● 修改：backend/src/main/java/com/oralstar/controller/ChildController.java
● 修改：backend/src/main/java/com/oralstar/service/ChildService.java
● 修改：backend/src/main/java/com/oralstar/service/impl/ChildServiceImpl.java

---

### Task-014 [已完成] ✅

**类型：** 后端接口

**描述：** 实现切换激活孩子接口，路径 POST /api/v1/child/switch

**需求原文（从PRD直接复制，禁止改写）：**
```
切换孩子规则：
├── 点击其他孩子头像即切换
├── 切换后所有数据展示切换到新孩子
├── 被冻结的孩子无法切换（点击提示付费解锁）
└── 切换时主题色同步变化（如果设置了不同主题色）
```

**正常流程验收标准：**
- [ ] POST /api/v1/child/switch 接口可访问
- [ ] 入参：childId(Long)必填
- [ ] 返回200，响应体包含切换后的孩子信息
- [ ] 原激活孩子的is_active改为false
- [ ] 新孩子的is_active改为true

**异常流程验收标准：**
- [ ] 未登录 → 401, code=401, message="请先登录"
- [ ] childId不存在 → 404, code=404, message="孩子档案不存在"
- [ ] childId不属于当前用户 → 403, code=403, message="无权操作此档案"
- [ ] 孩子被冻结 → 400, code=400, message="该档案已冻结，请升级会员解锁"

**边界条件验收标准：**
- [ ] 切换到已激活的孩子无副作用

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-013

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/SwitchChildRequest.java
● 修改：backend/src/main/java/com/oralstar/controller/ChildController.java
● 修改：backend/src/main/java/com/oralstar/service/ChildService.java
● 修改：backend/src/main/java/com/oralstar/service/impl/ChildServiceImpl.java

---

### Task-015 [已完成] ✅

**类型：** 后端接口

**描述：** 实现更新孩子信息接口，路径 PUT /api/v1/child/update

**需求原文（从PRD直接复制，禁止改写）：**
```
孩子姓名修改规则：
├── 最多8个字符
├── 不允许特殊符号（仅中文、英文、数字）
└── 修改后立即生效，所有页面同步更新

年级修改规则：
├── 修改年级后弹窗提示：
│   「年级已更新为{X}年级，题目难度将自动调整 😊」
├── 难度自动切换到该年级默认难度
└── 历史练习数据保留，不受影响

头像修改规则：
├── 提供12个预设头像（6男6女风格）
├── 点击头像直接切换，无需确认
└── 头像编号1-12，存储编号而非图片URL

每日目标修改：
├── 范围：10-100题
├── 步进：5题
└── 默认：20题
```

**正常流程验收标准：**
- [x] PUT /api/v1/child/update 接口可访问
- [x] 入参：childId(Long)必填, name(String)可选, grade(Integer)可选, avatarId(Integer)可选, dailyTarget(Integer)可选
- [x] 返回200，响应体包含更新后的孩子信息
- [x] 修改年级时自动调整difficulty
- [x] 返回grade_changed标记是否修改了年级

**异常流程验收标准：**
- [x] 未登录 → 401, code=401, message="请先登录"
- [x] childId不存在 → 404, code=404, message="孩子档案不存在"
- [x] name超过8字符 → 400, code=400, message="孩子姓名最多8个字符"
- [x] name包含特殊符号 → 400, code=400, message="姓名只能包含中文、英文、数字"
- [x] grade不在1-5范围 → 400, code=400, message="年级必须在1-5之间"
- [x] avatarId不在1-12范围 → 400, code=400, message="头像编号必须在1-12之间"
- [x] dailyTarget不在10-100范围 → 400, code=400, message="每日目标必须在10-100之间"
- [x] dailyTarget不是5的倍数 → 400, code=400, message="每日目标必须是5的倍数"

**边界条件验收标准：**
- [x] 只传部分字段时只更新传入的字段

**公共模块影响：** 无

**变更记录：** 
- [2026-03-13] 完成实现，测试通过

**依赖任务：** Task-013

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/UpdateChildRequest.java
● 新建：backend/src/main/java/com/oralstar/dto/UpdateChildResponse.java
● 修改：backend/src/main/java/com/oralstar/controller/ChildController.java
● 修改：backend/src/main/java/com/oralstar/service/ChildService.java
● 修改：backend/src/main/java/com/oralstar/service/impl/ChildServiceImpl.java

---

### Task-016 [已完成] ✅

**类型：** 后端接口

**描述：** 实现生成练习题接口，路径 POST /api/v1/question/generate

**需求原文（从PRD直接复制，禁止改写）：**
```
题目生成规则：
├── 每次请求生成20道题
├── 根据孩子当前难度和年级生成
├── 题型比例：
│   ├── 70%新题（根据设置的题型）
│   ├── 20%错题复习（从错题库抽取）
│   └── 10%薄弱点强化（错误率>25%的题型）
├── 答案不在响应中返回（防作弊）
└── 返回题目ID用于后续答案校验

题目难度对应：
├── 一年级：10以内加减法
├── 二年级：100以内加减法、表内乘除法
├── 三年级：万以内加减法、多位数乘除法
├── 四年级：小数加减法、四则混合运算
└── 五年级：分数加减法、小数乘除法

题目格式：
├── 整数：5 + 3 = ?
├── 小数：1.25 + 2.36 = ?
├── 分数：1/4 + 2/4 = ?（斜杠格式）
```

**正常流程验收标准：**
- [x] POST /api/v1/question/generate 接口可访问
- [x] 入参：childId(Long)必填, count(Integer)默认20, questionTypes(Array)可选
- [x] 返回200，响应体包含questions数组
- [x] 每个question包含：id, content, type, difficulty
- [x] 不返回正确答案
- [x] 按70%新题+20%错题+10%薄弱点比例生成

**异常流程验收标准：**
- [x] 未登录 → 401, code=401, message="请先登录"
- [x] childId不存在 → 404, code=404, message="孩子档案不存在"
- [x] count超过100 → 400, code=400, message="单次最多生成100道题"

**边界条件验收标准：**
- [x] 错题库为空时100%新题
- [x] 无薄弱点时80%新题+20%错题
- [x] 同一练习内题目不重复（需去重）

**公共模块影响：** 需创建题目生成服务

**澄清记录：**
- [2026-03-13] 确认需要去重：同一练习内不允许出现重复题目，需要维护已生成题目的集合进行校验

**变更记录：**
- [2026-03-13] 完成实现，编译测试通过

**依赖任务：** Task-004, Task-012

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/GenerateQuestionRequest.java
● 新建：backend/src/main/java/com/oralstar/dto/QuestionResponse.java
● 新建：backend/src/main/java/com/oralstar/entity/Question.java
● 新建：backend/src/main/java/com/oralstar/entity/WrongQuestion.java
● 新建：backend/src/main/java/com/oralstar/mapper/WrongQuestionMapper.java
● 新建：backend/src/main/java/com/oralstar/service/QuestionService.java
● 新建：backend/src/main/java/com/oralstar/service/impl/QuestionServiceImpl.java
● 新建：backend/src/main/java/com/oralstar/controller/QuestionController.java
● 新建：backend/src/main/java/com/oralstar/utils/MathQuestionGenerator.java

---

### Task-017 [已完成] ✅

**类型：** 后端接口

**描述：** 实现提交答案接口，路径 POST /api/v1/question/answer

**需求原文（从PRD直接复制，禁止改写）：**
```
答案提交规则：
├── 每道题单独提交
├── 服务端校验答案正确性
├── 返回是否正确 + 正确答案
├── 错误时记录到错题库
├── 正确时检查是否从错题库移出

答案格式：
├── 整数：直接数字，如"8"
├── 小数：带小数点，如"3.75"
├── 分数：斜杠格式，如"1/2"
├── 分数比较：约分后比较（2/4等于1/2）
└── 整数结果：接受整数格式（1而非2/2）

错题处理：
├── 答错：加入错题库或增加错误次数
├── 答对：
│   ├── 非错题：无特殊处理
│   └── 错题：记录答对，连续2次答对则移出活跃库
```

**正常流程验收标准：**
- [ ] POST /api/v1/question/answer 接口可访问
- [ ] 入参：questionId(Long)必填, answer(String)必填, childId(Long)必填, timeSpent(Integer)用时秒数
- [ ] 返回200，响应体包含：is_correct, correct_answer, exp_earned
- [ ] 答错时正确记录到错题库
- [ ] 分数答案正确进行约分比较

**异常流程验收标准：**
- [ ] 未登录 → 401, code=401, message="请先登录"
- [ ] questionId不存在 → 404, code=404, message="题目不存在"
- [ ] answer为空 → 400, code=400, message="答案不能为空"

**边界条件验收标准：**
- [ ] 分数"2/4"与"1/2"判定为相等
- [ ] 整数"1"与分数"2/2"判定为相等

**公共模块影响：** 需创建答案比较工具类

**变更记录：** （初始为空）

**依赖任务：** Task-016

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/SubmitAnswerRequest.java
● 新建：backend/src/main/java/com/oralstar/dto/AnswerResultResponse.java
● 新建：backend/src/main/java/com/oralstar/utils/AnswerComparator.java
● 修改：backend/src/main/java/com/oralstar/controller/QuestionController.java
● 修改：backend/src/main/java/com/oralstar/service/QuestionService.java
● 修改：backend/src/main/java/com/oralstar/service/impl/QuestionServiceImpl.java

---

### Task-018 [已完成] ✅

**类型：** 后端接口

**描述：** 实现结算练习接口，路径 POST /api/v1/practice/complete

**需求原文（从PRD直接复制，禁止改写）：**
```
练习完成时服务端处理：
├── 计算经验值（基础+加成）
├── 检查是否升级
├── 检查新解锁勋章
├── 更新连续打卡记录
├── 检查打卡里程碑
├── 更新错题库（标记答对题，新增错题）
├── 更新薄弱点分析（异步）
├── 如是首次完成练习，记录试用期开始时间
└── 触发家长微信订阅消息推送

经验值计算：
├── 基础经验：答对1题 = 10经验
├── 正确率加成：
│   ├── ≥90%：+20%
│   ├── ≥80%：+10%
│   └── <80%：无加成
├── 连续打卡加成：
│   ├── 连续7天：+5%
│   ├── 连续30天：+10%
│   └── 连续100天：+15%
└── 首次完成当日练习：额外+50经验

等级系统：
├── 1级：0-100经验
├── 2级：101-300经验
├── 3级：301-600经验
├── ...（每级所需经验递增）
└── 满级：99级
```

**正常流程验收标准：**
- [ ] POST /api/v1/practice/complete 接口可访问
- [ ] 入参：childId(Long)必填, practiceId(Long)必填, answers(Array)答题记录
- [ ] 返回200，响应体包含：exp_earned, level_up, new_level, new_achievements, streak_days
- [ ] 正确计算经验值（基础+正确率加成+连续打卡加成）
- [ ] 正确判断是否升级
- [ ] 正确检测新解锁勋章
- [ ] 更新打卡记录
- [ ] 首次练习时记录试用期开始时间

**异常流程验收标准：**
- [ ] 未登录 → 401, code=401, message="请先登录"
- [ ] childId不存在 → 404, code=404, message="孩子档案不存在"
- [ ] practiceId不存在 → 404, code=404, message="练习记录不存在"

**边界条件验收标准：**
- [ ] 当天重复完成练习不重复计算打卡
- [ ] 经验值溢出时正确处理升级

**公共模块影响：** 需创建经验值计算服务、勋章检测服务

**变更记录：** （初始为空）

**依赖任务：** Task-003, Task-005, Task-006, Task-017

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/CompletePracticeRequest.java
● 新建：backend/src/main/java/com/oralstar/dto/PracticeResultResponse.java
● 新建：backend/src/main/java/com/oralstar/service/PracticeService.java
● 新建：backend/src/main/java/com/oralstar/service/impl/PracticeServiceImpl.java
● 新建：backend/src/main/java/com/oralstar/service/ExpService.java
● 新建：backend/src/main/java/com/oralstar/service/impl/ExpServiceImpl.java
● 新建：backend/src/main/java/com/oralstar/service/AchievementService.java
● 新建：backend/src/main/java/com/oralstar/service/impl/AchievementServiceImpl.java
● 新建：backend/src/main/java/com/oralstar/controller/PracticeController.java

---

### Task-019 [已完成] ✅

**类型：** 后端接口

**描述：** 实现获取家长首页数据接口，路径 GET /api/v1/home/parent

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 2：家长模式首页
顶部区域：
├── 孩子头像（点击可切换孩子/进入多孩管理）
├── 孩子姓名 + 年级标签
├── 当前等级 + 经验进度条
└── 设置入口（齿轮图标）

今日概览卡片：
├── 今日已完成题数 / 目标题数
├── 今日正确率
├── 连续打卡天数
└── 「交给孩子」按钮（进入孩子模式）

本周数据卡片：
├── 本周完成总题数
├── 本周平均正确率
├── 本周练习天数
└── 「查看周报」按钮（弹出周报弹窗）

快捷功能区：
├── 生成PDF练习题
├── 错题本（显示错题数量角标）
├── 成就墙
└── 练习设置
```

**正常流程验收标准：**
- [ ] GET /api/v1/home/parent 接口可访问
- [ ] 入参：childId(Long)可选，不传则使用当前激活孩子
- [ ] 返回200，响应体包含：child_info, today_stats, week_stats, wrong_count
- [ ] today_stats包含：completed, target, accuracy, streak_days
- [ ] week_stats包含：total_questions, avg_accuracy, practice_days

**异常流程验收标准：**
- [ ] 未登录 → 401, code=401, message="请先登录"
- [ ] 无孩子档案 → 返回空数据，has_child=false

**边界条件验收标准：**
- [ ] 今日无练习时返回0
- [ ] 本周无练习时返回0

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-013, Task-018

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/ParentHomeResponse.java
● 新建：backend/src/main/java/com/oralstar/service/HomeService.java
● 新建：backend/src/main/java/com/oralstar/service/impl/HomeServiceImpl.java
● 新建：backend/src/main/java/com/oralstar/controller/HomeController.java

---

### Task-020 [已完成] ✅

**类型：** 后端接口

**描述：** 实现获取孩子首页数据接口，路径 GET /api/v1/home/child

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 3：孩子模式首页（星球首页）
星球主视觉：
├── 中央：孩子头像 + 等级光环
├── 环绕：已解锁勋章（最多展示6个最新）
└── 背景：根据等级变化的星空场景

今日任务卡片：
├── 「开始今日练习」主按钮
├── 今日进度：已完成X题 / 目标Y题
├── 进度条动画
└── 达成目标后显示「✓ 今日目标已达成」

数据展示：
├── 连续打卡天数（火焰图标）
├── 累计答对题数
└── 当前等级 + 升级进度

底部导航：
├── 星球（当前页）
├── 成就
└── 返回家长模式（需要密码验证）
```

**正常流程验收标准：**
- [ ] GET /api/v1/home/child 接口可访问
- [ ] 入参：childId(Long)可选
- [ ] 返回200，响应体包含：child_info, today_progress, achievements_preview, stats
- [ ] today_progress包含：completed, target, is_target_reached
- [ ] achievements_preview包含最新6个勋章
- [ ] stats包含：streak_days, total_correct, level, exp, exp_to_next_level

**异常流程验收标准：**
- [ ] 未登录 → 401, code=401, message="请先登录"

**边界条件验收标准：**
- [ ] 无勋章时返回空数组
- [ ] 今日无练习时completed=0

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-019

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/ChildHomeResponse.java
● 修改：backend/src/main/java/com/oralstar/controller/HomeController.java
● 修改：backend/src/main/java/com/oralstar/service/HomeService.java
● 修改：backend/src/main/java/com/oralstar/service/impl/HomeServiceImpl.java

---

### Task-021 [已完成] ✅

**类型：** 后端接口

**描述：** 实现获取成就列表接口 GET /api/v1/achievement/list

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 5：成就页
勋章墙：
├── 3x4网格展示12个勋章位
├── 已解锁：彩色 + 解锁日期
├── 未解锁：灰色 + 解锁条件
└── 点击勋章显示详情弹窗

勋章详情弹窗：
├── 勋章大图
├── 勋章名称
├── 解锁条件描述
├── 解锁状态（已解锁显示日期，未解锁显示进度）
└── 分享按钮（已解锁时显示）

统计区域：
├── 已解锁勋章数 / 总勋章数
├── 最近解锁的勋章
└── 距离下一个勋章的进度
```

**正常流程验收标准：**
- [ ] GET /api/v1/achievement/list 接口可访问
- [ ] 入参：childId(Long)可选
- [ ] 返回200，响应体包含：achievements数组, unlocked_count, total_count, next_achievement
- [ ] 每个achievement包含：code, name, description, condition, is_unlocked, unlocked_at, progress

**异常流程验收标准：**
- [ ] 未登录 → 401, code=401, message="请先登录"

**边界条件验收标准：**
- [ ] 全部解锁时next_achievement为null
- [ ] 无解锁时unlocked_count=0

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-005, Task-018

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/AchievementListResponse.java
● 新建：backend/src/main/java/com/oralstar/controller/AchievementController.java
● 修改：backend/src/main/java/com/oralstar/service/AchievementService.java
● 修改：backend/src/main/java/com/oralstar/service/impl/AchievementServiceImpl.java

---

### Task-022 [已完成] ✅

**类型：** 后端接口

**描述：** 实现获取错题列表接口 GET /api/v1/wrong-question/list，支持按题型筛选、分页查询，返回错题列表和统计信息

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 11：错题查看弹窗
错题列表：
├── 按题型分组展示
├── 每道题显示：题目内容、正确答案、错误次数
├── 支持筛选：全部/加法/减法/乘法/除法/混合
└── 付费功能：查看详细错误记录

错题统计：
├── 总错题数
├── 各题型错题占比
└── 最近7天错题趋势

错题库规则：
├── 活跃错题上限：50道
├── 超出时自动归档最早的错题
├── 连续答对2次的错题自动移出活跃库
└── 归档错题保留数据但不再出现在复习中
```

**正常流程验收标准：**
- [ ] GET /api/v1/wrong-question/list 接口可访问
- [ ] 入参：childId(Long)可选, questionType(String)可选筛选题型, page(Integer)默认1, pageSize(Integer)默认20
- [ ] 返回200，响应体包含：wrong_questions数组, total, type_stats
- [ ] 每个wrong_question包含：id, content, correct_answer, wrong_count, question_type, last_wrong_time

**异常流程验收标准：**
- [ ] 未登录 → 401, code=401, message="请先登录"

**边界条件验收标准：**
- [ ] 无错题时返回空数组
- [ ] 分页参数越界时返回空数组

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-004, Task-017

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/WrongQuestionListResponse.java
● 新建：backend/src/main/java/com/oralstar/service/WrongQuestionService.java
● 新建：backend/src/main/java/com/oralstar/service/impl/WrongQuestionServiceImpl.java
● 新建：backend/src/main/java/com/oralstar/controller/WrongQuestionController.java
● 新建：backend/src/main/java/com/oralstar/mapper/WrongQuestionMapper.java

---

### Task-023 [已完成] ✅

**类型：** 后端接口

**描述：** 实现生成PDF接口，路径 POST /api/v1/pdf/generate

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 7：PDF下载页
PDF设置：
├── 题目数量：20/50/100题（单选）
├── 题型选择：加减乘除（多选，至少选1个）
├── 难度选择：跟随当前设置 / 手动选择
├── 是否包含答案页：是/否
└── 纸张方向：竖版/横版

生成规则：
├── 免费版：每天限制3次，仅基础设置
├── 付费版：无限制，支持自定义设置
└── 生成时间：< 5秒（超3秒显示进度提示）

PDF内容：
├── 标题：口算练习题 + 日期
├── 孩子姓名（可选显示）
├── 题目区域（根据数量自动分页）
├── 答案页（如果选择包含）
└── 页脚：第X页/共Y页
```

**正常流程验收标准：**
- [ ] POST /api/v1/pdf/generate 接口可访问
- [ ] 入参：childId(Long)必填, questionCount(Integer)必填, questionTypes(Array)必填, difficulty(String)可选, includeAnswer(Boolean)默认true, orientation(String)默认vertical
- [ ] 返回200，响应体包含：pdf_url, expires_at
- [ ] PDF正确生成并可下载

**异常流程验收标准：**
- [ ] 未登录 → 401, code=401, message="请先登录"
- [ ] 免费用户超过每日限制 → 400, code=400, message="今日PDF生成次数已用完，升级会员无限制"
- [ ] questionTypes为空 → 400, code=400, message="请至少选择一种题型"

**边界条件验收标准：**
- [ ] 100题时正确分页
- [ ] 生成超时时返回友好提示
- [ ] 付费版PDF在姓名旁边展示孩子的等级和称号

**公共模块影响：** 需创建PDF生成服务

**澄清记录：**
- [2026-03-13] 确认PDF样式：使用固定模板，题目按行排列；付费版支持在PDF的姓名旁边展示孩子的等级和称号

**变更记录：** （初始为空）

**依赖任务：** Task-016

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/GeneratePdfRequest.java
● 新建：backend/src/main/java/com/oralstar/dto/PdfResponse.java
● 新建：backend/src/main/java/com/oralstar/service/PdfService.java
● 新建：backend/src/main/java/com/oralstar/service/impl/PdfServiceImpl.java
● 新建：backend/src/main/java/com/oralstar/controller/PdfController.java

---

### Task-024 [已完成] ✅

**类型：** 后端接口

**描述：** 实现纸质练习录入接口，路径 POST /api/v1/practice/paper

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 9：纸质练习录入页
录入方式：
├── 输入总题数
├── 输入正确题数
├── 选择题型（可多选）
└── 选择错题类型（如果有错题）

录入规则：
├── 每天只能录入1次纸质练习
├── 录入后计入当日打卡
├── 经验值按正确题数计算
└── 不生成具体错题记录（无法知道具体哪道题错）

防作弊校验：
├── 正确数不能大于总题数
├── 总题数超过150题时弹窗确认
├── 正确率100%时弹窗确认
└── 录入后不可修改
```

**正常流程验收标准：**
- [ ] POST /api/v1/practice/paper 接口可访问
- [ ] 入参：childId(Long)必填, totalQuestions(Integer)必填, correctCount(Integer)必填, questionTypes(Array)必填
- [ ] 返回200，响应体包含：exp_earned, streak_days, is_target_reached
- [ ] 正确计入当日打卡

**异常流程验收标准：**
- [ ] 未登录 → 401, code=401, message="请先登录"
- [ ] 今日已录入 → 400, code=400, message="今日已录入纸质练习"
- [ ] correctCount > totalQuestions → 400, code=400, message="正确题数不能大于总题数"
- [ ] totalQuestions <= 0 → 400, code=400, message="总题数必须大于0"

**边界条件验收标准：**
- [ ] totalQuestions=150时需要前端确认
- [ ] correctCount=totalQuestions时需要前端确认

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-018

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/PaperSubmitRequest.java
● 新建：backend/src/main/java/com/oralstar/dto/PaperSubmitResponse.java
● 新建：backend/src/main/java/com/oralstar/controller/PaperController.java
● 修改：backend/src/main/java/com/oralstar/service/PracticeService.java
● 修改：backend/src/main/java/com/oralstar/service/impl/PracticeServiceImpl.java

---

### Task-025 [已完成] ✅

**类型：** 后端接口

**描述：** 实现创建支付订单接口，路径 POST /api/v1/payment/create

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 10：会员购买页
商品信息：
├── 永久会员：39.9元
├── 一次性买断，永久有效
└── 包含所有付费功能

支付流程：
├── 点击购买按钮
├── 调用后端创建订单
├── 后端返回微信支付参数
├── 前端调起微信支付
├── 支付完成后回调确认
└── 更新用户VIP状态

支付安全：
├── 订单金额在服务端固定（不接受客户端传入）
├── 微信支付回调验签
└── 重复购买检测
```

**正常流程验收标准：**
- [ ] POST /api/v1/payment/create 接口可访问
- [ ] 入参：productType(String)必填，固定为"vip_permanent"
- [ ] 返回200，响应体包含微信支付参数：appId, timeStamp, nonceStr, package, signType, paySign
- [ ] 订单金额固定为3990分（39.9元）

**异常流程验收标准：**
- [ ] 未登录 → 401, code=401, message="请先登录"
- [ ] 已是VIP → 400, code=400, message="您已是永久会员"
- [ ] 微信支付接口异常 → 500, code=500, message="支付服务暂时不可用"

**边界条件验收标准：**
- [ ] 订单号唯一性保证

**公共模块影响：** 需创建微信支付工具类

**变更记录：** （初始为空）

**依赖任务：** Task-009, Task-011

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/CreatePaymentRequest.java
● 新建：backend/src/main/java/com/oralstar/dto/PaymentResponse.java
● 新建：backend/src/main/java/com/oralstar/service/PaymentService.java
● 新建：backend/src/main/java/com/oralstar/service/impl/PaymentServiceImpl.java
● 新建：backend/src/main/java/com/oralstar/controller/PaymentController.java
● 新建：backend/src/main/java/com/oralstar/utils/WxPayUtil.java

---

### Task-026 [已完成] ✅

**类型：** 后端接口

**描述：** 实现微信支付回调接口，路径 POST /api/v1/payment/callback

**需求原文（从PRD直接复制，禁止改写）：**
```
支付回调处理：
├── 验证微信签名
├── 更新订单状态为已支付
├── 更新用户VIP状态
├── 解冻第2+个孩子档案
├── 发放邀请奖励（如有邀请人）
└── 返回成功响应给微信

邀请奖励：
├── 邀请人：获得7天VIP延长
└── 被邀请人：首次付费额外7天VIP
```

**正常流程验收标准：**
- [ ] POST /api/v1/payment/callback 接口可访问
- [ ] 正确验证微信签名
- [ ] 更新订单状态为paid
- [ ] 更新用户is_vip=1, vip_time=当前时间
- [ ] 解冻该用户所有孩子档案
- [ ] 如有邀请人，发放邀请奖励
- [ ] 返回微信要求的成功响应格式

**异常流程验收标准：**
- [ ] 签名验证失败 → 返回失败响应
- [ ] 订单不存在 → 返回失败响应
- [ ] 订单已处理 → 返回成功响应（幂等）

**边界条件验收标准：**
- [ ] 重复回调时幂等处理

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-025

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/WxPayCallbackRequest.java
● 修改：backend/src/main/java/com/oralstar/controller/PaymentController.java
● 修改：backend/src/main/java/com/oralstar/service/PaymentService.java
● 修改：backend/src/main/java/com/oralstar/service/impl/PaymentServiceImpl.java

---

### Task-027 [已完成] ✅

**类型：** 后端接口

**描述：** 实现邀请好友相关接口，路径 POST /api/v1/invite/bind 和 GET /api/v1/invite/stats

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 15：邀请好友页
邀请信息：
├── 用户专属邀请码（6位）
├── 邀请链接（含邀请码参数）
├── 已邀请人数
└── 已获得奖励天数

邀请规则：
├── 被邀请人付费后，邀请人获得7天VIP
├── 被邀请人首次付费额外获得7天VIP
├── 同一设备只能被邀请一次
├── 同一微信号只能被邀请一次
└── 自己不能邀请自己
```

**正常流程验收标准：**
- [ ] POST /api/v1/invite/bind 接口可访问，入参：inviteCode(String)必填
- [ ] GET /api/v1/invite/stats 接口可访问，返回邀请统计
- [ ] 绑定邀请关系成功返回200
- [ ] 统计返回：invite_code, invited_count, reward_days

**异常流程验收标准：**
- [ ] 未登录 → 401, code=401, message="请先登录"
- [ ] 邀请码不存在 → 400, code=400, message="邀请码无效"
- [ ] 自己邀请自己 → 400, code=400, message="不能邀请自己"
- [ ] 已被邀请过 → 400, code=400, message="您已被其他用户邀请"

**边界条件验收标准：**
- [ ] 同一设备重复绑定拒绝

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-008, Task-011

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/BindInviteRequest.java
● 新建：backend/src/main/java/com/oralstar/dto/InviteStatsResponse.java
● 新建：backend/src/main/java/com/oralstar/service/InviteService.java
● 新建：backend/src/main/java/com/oralstar/service/impl/InviteServiceImpl.java
● 新建：backend/src/main/java/com/oralstar/controller/InviteController.java
● 新建：backend/src/main/java/com/oralstar/mapper/InviteRecordMapper.java

---

### Task-028 [已完成] ✅

**类型：** 后端接口

**描述：** 实现使用补签卡接口，路径 POST /api/v1/checkin/makeup

**需求原文（从PRD直接复制，禁止改写）：**
```
补签卡规则：
├── 发放规则：付费用户每月1日自动获得1张
├── 使用规则：仅能补签昨天的打卡
├── 有效期：获得后48小时内有效
├── 数量限制：同时最多持有1张（不累积）
└── 使用条件：昨天未打卡 + 持有有效补签卡
```

**正常流程验收标准：**
- [ ] POST /api/v1/checkin/makeup 接口可访问
- [ ] 入参：childId(Long)必填
- [ ] 返回200，响应体包含：success, new_streak_days
- [ ] 补签卡状态更新为已使用
- [ ] 昨日打卡记录创建，is_makeup=1

**异常流程验收标准：**
- [ ] 未登录 → 401, code=401, message="请先登录"
- [ ] 非VIP用户 → 400, code=400, message="补签卡仅限会员使用"
- [ ] 无有效补签卡 → 400, code=400, message="您没有可用的补签卡"
- [ ] 昨天已打卡 → 400, code=400, message="昨天已完成打卡，无需补签"

**边界条件验收标准：**
- [ ] 补签后连续打卡天数正确计算

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-006, Task-007

**澄清记录：**
- [2026-03-13] 补充依赖 Task-006（打卡记录表），因为补签卡使用需要操作打卡记录

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/MakeupCheckinRequest.java
● 新建：backend/src/main/java/com/oralstar/dto/MakeupCheckinResponse.java
● 新建：backend/src/main/java/com/oralstar/service/CheckinService.java
● 新建：backend/src/main/java/com/oralstar/service/impl/CheckinServiceImpl.java
● 新建：backend/src/main/java/com/oralstar/controller/CheckinController.java
● 新建：backend/src/main/java/com/oralstar/mapper/MakeupCardMapper.java
● 新建：backend/src/main/java/com/oralstar/mapper/CheckinRecordMapper.java

---

### Task-029 [已完成] ✅

**类型：** 后端接口

**描述：** 实现获取周报数据接口，路径 GET /api/v1/report/weekly

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 12：本周报告弹窗
周报内容：
├── 本周练习天数
├── 本周完成总题数
├── 本周平均正确率
├── 正确率趋势图（7天折线图）
├── 薄弱题型分析（付费功能）
└── 与上周对比（付费功能）

薄弱点分析（付费功能）：
├── 近30天内错误率超过25%的题型
├── 按错误率排序展示
└── 每个薄弱点显示：题型名称、错误率、建议练习量
```

**正常流程验收标准：**
- [ ] GET /api/v1/report/weekly 接口可访问
- [ ] 入参：childId(Long)可选
- [ ] 返回200，响应体包含：practice_days, total_questions, avg_accuracy, daily_accuracy(7天数组), weak_points(付费), comparison(付费)

**异常流程验收标准：**
- [ ] 未登录 → 401, code=401, message="请先登录"

**边界条件验收标准：**
- [ ] 本周无练习时返回0
- [ ] 非VIP用户weak_points和comparison返回null

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-003, Task-004

**澄清记录：**
- [2026-03-13] 补充依赖 Task-003（练习记录表），周报数据需要从练习记录中统计

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/WeeklyReportResponse.java
● 新建：backend/src/main/java/com/oralstar/service/ReportService.java
● 新建：backend/src/main/java/com/oralstar/service/impl/ReportServiceImpl.java
● 新建：backend/src/main/java/com/oralstar/controller/ReportController.java

---

## 三、前端页面任务

---

### Task-030 [已完成] ✅

**类型：** 前端页面

**描述：** 实现启动引导页，路径 pages/index/index

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 1：启动引导页
新用户首次进入流程：
├── 欢迎页面（品牌展示）
├── 输入孩子姓名
├── 选择年级（1-5年级）
├── 3道摸底测试题
└── 完成后进入家长首页

摸底测试：
├── 根据选择的年级出3道题
├── 即时反馈对错
├── 完成后显示推荐难度
└── 可跳过（使用默认难度）
```

**正常流程验收标准：**
- [x] 页面正确加载，显示欢迎界面
- [x] 输入孩子姓名，校验最多8字符，仅中英文数字
- [x] 年级选择器正确显示1-5年级
- [x] 摸底测试3道题依次展示
- [x] 完成后调用POST /api/v1/child/create接口
- [x] 成功后跳转到家长首页

**异常流程验收标准：**
- [x] 接口失败 → 显示"创建失败，请重试"toast
- [x] 网络异常 → 显示"网络异常，请检查网络"toast
- [x] 姓名校验失败 → 输入框下方显示红色错误提示

**边界条件验收标准：**
- [x] 老用户直接跳转首页
- [x] 跳过摸底测试时使用默认难度

**公共模块影响：** 需创建api/user.js、api/child.js

**变更记录：** 
- [2026-03-16] 完成实现

**依赖任务：** Task-011, Task-012

**涉及文件：**
● 新建：frontend/src/pages/index/index.vue
● 新建：frontend/src/api/user.ts
● 新建：frontend/src/api/child.ts
● 新建：frontend/src/store/user.ts
● 新建：frontend/src/store/child.ts

---

### Task-031: 实现家长首页
- **状态**: [已完成]
- **优先级**: P0
- **描述**: 实现家长端首页，包含孩子切换器、今日概览、本周数据、快捷入口
- **依赖**: Task-030
- **验收标准**:
  - [x] 顶部孩子切换器（头像+姓名+年级+等级）
  - [x] 今日概览卡片（完成题数/目标、正确率、连续打卡天数）
  - [x] 本周数据卡片（本周完成题数、平均正确率、练习天数）
  - [x] 快捷入口（开始练习、错题本、生成试卷、纸质录入）
  - [x] "交给孩子"按钮，点击进入孩子模式
```

**正常流程验收标准：**
- [ ] 页面加载时调用GET /api/v1/home/parent接口
- [ ] 正确展示孩子信息、今日数据、本周数据
- [ ] 点击孩子头像弹出切换/管理选项
- [ ] 点击「交给孩子」进入孩子模式
- [ ] 点击各功能入口正确跳转

**异常流程验收标准：**
- [ ] 接口失败 → 显示重试按钮
- [ ] 无孩子档案 → 引导创建孩子
- [ ] loading状态 → 显示骨架屏

**边界条件验收标准：**
- [ ] 今日无练习显示0
- [ ] 错题数为0时不显示角标

**公共模块影响：** 需创建api/home.js、store/child.js

**变更记录：** （初始为空）

**依赖任务：** Task-019

**涉及文件：**
● 修改：frontend/src/pages/index/index.vue
● 新建：frontend/src/api/home.js
● 新建：frontend/src/store/child.js
● 新建：frontend/src/components/ChildSwitcher.vue
● 新建：frontend/src/components/TodayCard.vue
● 新建：frontend/src/components/WeekCard.vue

---

### Task-032 [已完成]

**类型：** 前端页面

**描述：** 实现孩子星球首页，路径 pages/child/index

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 3：孩子模式首页（星球首页）
星球主视觉：
├── 中央：孩子头像 + 等级光环
├── 环绕：已解锁勋章（最多展示6个最新）
└── 背景：根据等级变化的星空场景

今日任务卡片：
├── 「开始今日练习」主按钮
├── 今日进度：已完成X题 / 目标Y题
├── 进度条动画
└── 达成目标后显示「✓ 今日目标已达成」

数据展示：
├── 连续打卡天数（火焰图标）
├── 累计答对题数
└── 当前等级 + 升级进度

底部导航：
├── 星球（当前页）
├── 成就
└── 返回家长模式（需要密码验证）
```

**正常流程验收标准：**
- [ ] 页面加载时调用GET /api/v1/home/child接口
- [ ] 正确展示星球视觉、勋章、今日进度
- [ ] 点击「开始今日练习」跳转答题页
- [ ] 底部导航正确切换
- [ ] 返回家长模式需要密码验证

**异常流程验收标准：**
- [ ] 接口失败 → 显示重试按钮
- [ ] loading状态 → 显示加载动画

**边界条件验收标准：**
- [ ] 无勋章时不显示勋章环绕
- [ ] 目标达成时显示完成状态

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-020

**涉及文件：**
● 新建：frontend/src/pages/child/index.vue
● 新建：frontend/src/components/StarPlanet.vue
● 新建：frontend/src/components/TodayTask.vue
● 新建：frontend/src/components/PasswordModal.vue

---

### Task-033 [已完成] ✅

**类型：** 前端页面

**描述：** 实现答题页，路径 pages/answer/index

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 4：答题页
题目展示区：
├── 题目序号（当前第X题）
├── 题目内容（大字体居中）
├── 倒计时（可选，设置中开启）
└── 「不会做」按钮（显示解题提示）

答案输入区：
├── 数字键盘（0-9）
├── 小数点（四年级以上显示）
├── 分数斜杠（五年级显示）
├── 退格键
└── 确认键（分数/小数题目需要）

即时反馈：
├── 正确：绿色对勾 + 音效 + 经验值飘字
├── 错误：红色叉 + 震动 + 显示正确答案
└── 自动进入下一题（1秒后）

进度条：
├── 顶部显示完成进度
├── 显示正确/错误数量
└── 可点击暂停
```

**正常流程验收标准：**
- [ ] 进入页面调用POST /api/v1/question/generate获取题目
- [ ] 正确展示题目内容和键盘
- [ ] 输入答案后调用POST /api/v1/question/answer提交
- [ ] 正确显示对错反馈
- [ ] 完成所有题目后调用POST /api/v1/practice/complete

**异常流程验收标准：**
- [ ] 接口失败 → 显示重试按钮
- [ ] 网络断开 → 本地缓存答案，恢复后同步
- [ ] 中途退出 → 弹窗确认是否保存进度

**边界条件验收标准：**
- [ ] 分数题目正确显示斜杠键盘
- [ ] 小数题目正确显示小数点键盘

**公共模块影响：** 需创建api/question.js

**变更记录：** （初始为空）

**依赖任务：** Task-016, Task-017, Task-018

**涉及文件：**
● 新建：frontend/src/pages/answer/index.vue
● 新建：frontend/src/api/question.js
● 新建：frontend/src/api/practice.js
● 新建：frontend/src/components/QuestionDisplay.vue
● 新建：frontend/src/components/NumberKeyboard.vue
● 新建：frontend/src/components/AnswerFeedback.vue
● 新建：frontend/src/store/practice.js

---

### Task-034 [已完成] ✅

**类型：** 前端页面

**描述：** 实现练习结算页，路径 pages/result/index

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 6：练习完成结算页
结算动画：
├── 星星飞入动画
├── 经验值增长动画
├── 升级特效（如果升级）
└── 新勋章解锁动画（如果有）

数据展示：
├── 本次答题数
├── 正确率
├── 获得经验值
├── 用时统计
└── 连续打卡天数

操作按钮：
├── 「再来一轮」
├── 「查看错题」（如果有错题）
├── 「分享成绩」
└── 「返回首页」
```

**正常流程验收标准：**
- [ ] 正确展示结算数据和动画
- [ ] 升级时显示升级特效
- [ ] 新勋章时显示解锁动画
- [ ] 各按钮正确跳转

**异常流程验收标准：**
- [ ] 数据加载失败 → 显示基础信息

**边界条件验收标准：**
- [ ] 无错题时不显示「查看错题」按钮
- [ ] 100%正确率时显示特殊庆祝动画

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-033, Task-018

**澄清记录：**
- [2026-03-13] 补充依赖说明：Task-034 依赖 Task-018（完成练习接口），而 Task-018 又依赖 Task-003（练习记录表）、Task-005（成就表）、Task-006（打卡记录表）、Task-017（提交答案接口）。执行顺序应为：Task-003/005/006 → Task-017 → Task-018 → Task-033 → Task-034

**涉及文件：**
● 新建：frontend/src/pages/result/index.vue
● 新建：frontend/src/components/ResultAnimation.vue
● 新建：frontend/src/components/LevelUpEffect.vue
● 新建：frontend/src/components/AchievementUnlock.vue

---

### Task-035 [已完成]

**类型：** 前端页面

**描述：** 实现成就页，路径 pages/achievement/index

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 5：成就页
勋章墙：
├── 3x4网格展示12个勋章位
├── 已解锁：彩色 + 解锁日期
├── 未解锁：灰色 + 解锁条件
└── 点击勋章显示详情弹窗

勋章详情弹窗：
├── 勋章大图
├── 勋章名称
├── 解锁条件描述
├── 解锁状态（已解锁显示日期，未解锁显示进度）
└── 分享按钮（已解锁时显示）

统计区域：
├── 已解锁勋章数 / 总勋章数
├── 最近解锁的勋章
└── 距离下一个勋章的进度
```

**正常流程验收标准：**
- [ ] 页面加载时调用GET /api/v1/achievement/list接口
- [ ] 正确展示12个勋章位
- [ ] 已解锁勋章显示彩色和日期
- [ ] 未解锁勋章显示灰色和条件
- [ ] 点击勋章弹出详情弹窗

**异常流程验收标准：**
- [ ] 接口失败 → 显示重试按钮
- [ ] loading状态 → 显示骨架屏

**边界条件验收标准：**
- [ ] 全部解锁时显示特殊提示
- [ ] 无解锁时显示鼓励文案

**公共模块影响：** 需创建api/achievement.js

**变更记录：** （初始为空）

**依赖任务：** Task-021

**涉及文件：**
● 新建：frontend/src/pages/achievement/index.vue
● 新建：frontend/src/api/achievement.js
● 新建：frontend/src/components/AchievementGrid.vue
● 新建：frontend/src/components/AchievementDetail.vue

---

### Task-036 [已完成]

**类型：** 前端页面

**描述：** 实现PDF下载页，路径 pages/pdf/index

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 7：PDF下载页
PDF设置：
├── 题目数量：20/50/100题（单选）
├── 题型选择：加减乘除（多选，至少选1个）
├── 难度选择：跟随当前设置 / 手动选择
├── 是否包含答案页：是/否
└── 纸张方向：竖版/横版

生成按钮：
├── 显示剩余次数（免费版）
├── 点击后显示生成进度
└── 生成完成后显示下载/预览按钮

生成规则：
├── 免费版：每天限制3次，仅基础设置
├── 付费版：无限制，支持自定义设置
└── 生成时间：< 5秒（超3秒显示进度提示）
```

**正常流程验收标准：**
- [ ] 正确展示所有设置选项
- [ ] 点击生成调用POST /api/v1/pdf/generate接口
- [ ] 显示生成进度
- [ ] 生成完成后可下载/预览

**异常流程验收标准：**
- [ ] 接口失败 → 显示"生成失败，请重试"
- [ ] 超过免费次数 → 显示升级会员引导
- [ ] 生成超时 → 显示"生成中，请稍候"

**边界条件验收标准：**
- [ ] 免费用户显示剩余次数
- [ ] VIP用户不显示次数限制

**公共模块影响：** 需创建api/pdf.js

**变更记录：** （初始为空）

**依赖任务：** Task-023

**涉及文件：**
● 新建：frontend/src/pages/pdf/index.vue
● 新建：frontend/src/api/pdf.js
● 新建：frontend/src/components/PdfSettings.vue
● 新建：frontend/src/components/PdfPreview.vue

---

### Task-037 [已完成]

**类型：** 前端页面

**描述：** 实现设置页，路径 pages/settings/index

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 8：练习设置页
题型设置：
├── 加法（默认开启）
├── 减法（默认开启）
├── 乘法
├── 除法
├── 混合运算（四年级以上）
├── 小数（四年级以上，付费）
└── 分数（五年级，付费）

难度设置：
├── 跟随年级自动调整
├── 手动选择难度等级
└── 显示当前难度说明

每日目标：
├── 滑块选择：10-100题
├── 步进：5题
└── 显示预计用时

其他设置：
├── 答题倒计时：开/关
├── 音效：开/关
├── 震动反馈：开/关
└── 孩子模式密码设置
```

**正常流程验收标准：**
- [ ] 正确展示所有设置项
- [ ] 修改设置后调用PUT /api/v1/child/update接口
- [ ] 设置立即生效
- [ ] 付费功能显示锁定状态（非VIP）

**异常流程验收标准：**
- [ ] 接口失败 → 显示"保存失败"并回滚
- [ ] 点击付费功能 → 引导升级会员

**边界条件验收标准：**
- [ ] 至少选择一种题型
- [ ] 每日目标范围10-100

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-015

**涉及文件：**
● 新建：frontend/src/pages/settings/index.vue
● 新建：frontend/src/components/QuestionTypeSelector.vue
● 新建：frontend/src/components/DifficultySelector.vue
● 新建：frontend/src/components/DailyTargetSlider.vue

---

### Task-038 [已完成]

**类型：** 前端页面

**描述：** 实现纸质录入页，路径 pages/paper/index

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 9：纸质练习录入页
录入表单：
├── 总题数输入框
├── 正确题数输入框
├── 题型多选（加减乘除）
└── 提交按钮

录入规则：
├── 每天只能录入1次
├── 正确数不能大于总题数
├── 总题数超过150题弹窗确认
├── 正确率100%弹窗确认
└── 录入后不可修改

录入成功：
├── 显示获得经验值
├── 更新打卡状态
└── 返回首页
```

**正常流程验收标准：**
- [ ] 正确展示录入表单
- [ ] 输入校验（正确数≤总题数）
- [ ] 点击提交调用POST /api/v1/paper/submit接口
- [ ] 成功后显示结果并返回首页

**异常流程验收标准：**
- [ ] 今日已录入 → 显示"今日已录入"提示
- [ ] 接口失败 → 显示"录入失败，请重试"

**边界条件验收标准：**
- [ ] 总题数>150时弹窗确认
- [ ] 正确率100%时弹窗确认

**公共模块影响：** 需创建api/paper.js

**变更记录：** （初始为空）

**依赖任务：** Task-024

**涉及文件：**
● 新建：frontend/src/pages/paper/index.vue
● 新建：frontend/src/api/paper.js
● 新建：frontend/src/components/PaperForm.vue
● 新建：frontend/src/components/ConfirmModal.vue

---

### Task-039 [已完成]

**类型：** 前端页面

**描述：** 实现会员购买页，路径 pages/vip/index

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 10：会员购买页
会员权益展示：
├── 永久会员：39.9元
├── 权益列表（图标+文字）
│   ├── 多孩档案不限制
│   ├── PDF无限生成
│   ├── 薄弱点分析
│   ├── 详细周报
│   ├── 高年级题型
│   └── 补签卡每月发放
└── 用户评价（可选）

购买按钮：
├── 显示价格
├── 点击发起支付
└── 已购买用户显示"已是会员"

支付流程：
├── 调用后端创建订单
├── 调起微信支付
├── 支付成功刷新状态
└── 支付失败/取消提示
```

**正常流程验收标准：**
- [ ] 正确展示会员权益
- [ ] 点击购买调用POST /api/v1/payment/create接口
- [ ] 调起微信支付
- [ ] 支付成功后刷新VIP状态

**异常流程验收标准：**
- [ ] 已是VIP → 显示"已是会员"
- [ ] 支付失败 → 显示"支付失败，请重试"
- [ ] 支付取消 → 显示"已取消支付"

**边界条件验收标准：**
- [ ] 支付中禁止重复点击

**公共模块影响：** 需创建api/payment.js

**变更记录：** （初始为空）

**依赖任务：** Task-025, Task-026

**涉及文件：**
● 新建：frontend/src/pages/vip/index.vue
● 新建：frontend/src/api/payment.js
● 新建：frontend/src/components/VipBenefits.vue
● 新建：frontend/src/components/PayButton.vue

---

### Task-040 [已完成]

**类型：** 前端页面

**描述：** 实现多孩管理页，路径 pages/children/index

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 13：多孩管理页
孩子列表：
├── 显示所有孩子卡片
├── 当前激活孩子高亮
├── 冻结孩子显示锁定状态
└── 添加孩子按钮（未满3个时显示）

孩子卡片：
├── 头像
├── 姓名
├── 年级
├── 等级
├── 切换按钮
└── 编辑按钮

编辑功能：
├── 修改姓名
├── 修改年级
├── 修改头像
├── 修改每日目标
└── 删除孩子（需二次确认）
```

**正常流程验收标准：**
- [ ] 页面加载时调用GET /api/v1/child/list接口
- [ ] 正确展示所有孩子卡片
- [ ] 点击切换调用POST /api/v1/child/switch接口
- [ ] 点击编辑进入编辑模式
- [ ] 点击添加跳转创建流程

**异常流程验收标准：**
- [ ] 接口失败 → 显示重试按钮
- [ ] 切换冻结孩子 → 显示升级会员引导

**边界条件验收标准：**
- [ ] 已有3个孩子时隐藏添加按钮
- [ ] 只有1个孩子时禁止删除

**公共模块影响：** 无

**变更记录：** （初始为空）

**依赖任务：** Task-013, Task-014, Task-015

**涉及文件：**
● 新建：frontend/src/pages/children/index.vue
● 新建：frontend/src/components/ChildCard.vue
● 新建：frontend/src/components/ChildEditor.vue
● 新建：frontend/src/components/AddChildButton.vue

---

### Task-041 [已完成] ✅

**类型：** 前端页面

**描述：** 实现邀请好友页，路径 pages/invite/index

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 15：邀请好友页
邀请信息：
├── 用户专属邀请码（大字体展示）
├── 复制邀请码按钮
├── 生成邀请海报按钮
└── 分享到微信好友/朋友圈

邀请统计：
├── 已邀请人数
├── 已获得奖励天数
└── 邀请记录列表（可选）

规则说明：
├── 邀请规则文字说明
└── 常见问题
```

**正常流程验收标准：**
- [ ] 页面加载时调用GET /api/v1/invite/stats接口
- [ ] 正确展示邀请码和统计数据
- [ ] 复制邀请码功能正常
- [ ] 分享功能正常调起
- [ ] 生成邀请海报功能正常（前端本地Canvas生成）

**异常流程验收标准：**
- [ ] 接口失败 → 显示重试按钮
- [ ] 复制失败 → 显示"复制失败"提示

**边界条件验收标准：**
- [ ] 无邀请记录时显示空状态

**公共模块影响：** 需创建api/invite.js

**变更记录：** （初始为空）

**依赖任务：** Task-027

**涉及文件：**
● 新建：frontend/src/pages/invite/index.vue
● 新建：frontend/src/api/invite.js
● 新建：frontend/src/components/InviteCode.vue
● 新建：frontend/src/components/InviteStats.vue
● 新建：frontend/src/components/SharePoster.vue
● 新建：frontend/src/utils/posterGenerator.js（Canvas海报生成工具）

---

### Task-042 [已完成] ✅

**类型：** 前端组件

**描述：** 实现错题弹窗组件，路径 components/WrongQuestionModal.vue

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 11：错题查看弹窗
错题列表：
├── 按题型分组展示
├── 每道题显示：题目内容、正确答案、错误次数
├── 支持筛选：全部/加法/减法/乘法/除法/混合
└── 付费功能：查看详细错误记录

错题统计：
├── 总错题数
├── 各题型错题占比
└── 最近7天错题趋势
```

**正常流程验收标准：**
- [ ] 弹窗打开时调用GET /api/v1/wrong-question/list接口
- [ ] 正确展示错题列表和统计
- [ ] 筛选功能正常
- [ ] 分页加载正常

**异常流程验收标准：**
- [ ] 接口失败 → 显示"加载失败"
- [ ] 无错题 → 显示空状态"暂无错题"

**边界条件验收标准：**
- [ ] 错题数为0时显示鼓励文案

**公共模块影响：** 需创建api/wrongQuestion.js

**变更记录：** （初始为空）

**依赖任务：** Task-022

**涉及文件：**
● 新建：frontend/src/components/WrongQuestionModal.vue
● 新建：frontend/src/api/wrongQuestion.js
● 新建：frontend/src/components/WrongQuestionList.vue
● 新建：frontend/src/components/WrongQuestionStats.vue

---

### Task-043 [已完成] ✅

**类型：** 前端组件

**描述：** 实现周报弹窗组件，路径 components/WeeklyReportModal.vue

**需求原文（从PRD直接复制，禁止改写）：**
```
Page 12：本周报告弹窗
周报内容：
├── 本周练习天数
├── 本周完成总题数
├── 本周平均正确率
├── 正确率趋势图（7天折线图）
├── 薄弱题型分析（付费功能）
└── 与上周对比（付费功能）
```

**正常流程验收标准：**
- [ ] 弹窗打开时调用GET /api/v1/report/weekly接口
- [ ] 正确展示周报数据
- [ ] 正确率趋势图正常渲染
- [ ] 付费功能正确显示锁定状态

**异常流程验收标准：**
- [ ] 接口失败 → 显示"加载失败"
- [ ] 本周无数据 → 显示"本周暂无练习记录"

**边界条件验收标准：**
- [ ] 非VIP用户薄弱点分析显示锁定

**公共模块影响：** 需创建api/report.js

**变更记录：** （初始为空）

**依赖任务：** Task-029

**涉及文件：**
● 新建：frontend/src/components/WeeklyReportModal.vue
● 新建：frontend/src/api/report.js
● 新建：frontend/src/components/AccuracyChart.vue
● 新建：frontend/src/components/WeakPointAnalysis.vue

---

### Task-044 [已完成] ✅

**类型：** 后端接口

**描述：** 实现通知推送服务接口，支持微信订阅消息发送

**需求原文（从PRD直接复制，禁止改写）：**
```
通知系统：
├── 打卡提醒（每日定时）
├── 连续打卡奖励通知
├── 会员到期提醒
└── 邀请成功通知

微信订阅消息：
├── 需用户授权订阅
├── 支持模板消息
└── 发送频率限制
```

**正常流程验收标准：**
- [ ] POST /api/v1/notification/send 接口可访问
- [ ] 入参：userId(Long), type(String), templateData(Map)
- [ ] 成功调用微信订阅消息API
- [ ] 返回200，响应体包含：success(Boolean), messageId(String)
- [ ] 通知记录写入notification表

**异常流程验收标准：**
- [ ] 用户未授权订阅 → 返回200, success=false, message="用户未授权"
- [ ] 微信API调用失败 → 返回200, success=false, message="发送失败"
- [ ] 参数校验失败 → 返回400, code=400, message="参数错误"

**边界条件验收标准：**
- [ ] 同一用户同一类型通知24小时内限制发送次数
- [ ] 记录发送状态便于重试

**公共模块影响：** 需集成微信订阅消息SDK

**变更记录：** 
- [2026-03-13] 新增任务，补充Task-010缺少的通知发送接口

**依赖任务：** Task-010, Task-011

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/dto/NotificationSendRequest.java
● 新建：backend/src/main/java/com/oralstar/dto/NotificationSendResponse.java
● 新建：backend/src/main/java/com/oralstar/service/NotificationService.java
● 新建：backend/src/main/java/com/oralstar/service/impl/NotificationServiceImpl.java
● 新建：backend/src/main/java/com/oralstar/controller/NotificationController.java
● 新建：backend/src/main/java/com/oralstar/client/WxSubscribeMessageClient.java

---

### Task-045 [已完成] ✅

**类型：** 后端接口

**描述：** 实现删除孩子接口

**需求原文（从PRD直接复制，禁止改写）：**
```
编辑功能：
├── 修改姓名
├── 修改年级
├── 修改头像
├── 修改每日目标
└── 删除孩子（需二次确认）

删除规则：
├── 只有1个孩子时禁止删除
├── 删除后数据不可恢复
└── 删除后自动切换到其他孩子
```

**正常流程验收标准：**
- [ ] DELETE /api/v1/child/{childId} 接口可访问
- [ ] 入参：childId(Long, PathVariable)
- [ ] 删除成功后返回200，响应体包含：success(Boolean), switchedChildId(Long)
- [ ] 删除后自动切换到其他孩子

**异常流程验收标准：**
- [ ] 未登录 → 401, code=401, message="请先登录"
- [ ] 孩子不存在 → 404, code=404, message="孩子档案不存在"
- [ ] 非本人孩子 → 403, code=403, message="无权操作"

**边界条件验收标准：**
- [ ] 只有1个孩子时 → 400, code=400, message="至少保留一个孩子档案"
- [ ] 删除当前激活孩子时自动切换

**公共模块影响：** 无

**变更记录：** 
- [2026-03-13] 新增任务，补充多孩管理中的删除功能

**依赖任务：** Task-002, Task-013

**涉及文件：**
● 修改：backend/src/main/java/com/oralstar/controller/ChildController.java
● 修改：backend/src/main/java/com/oralstar/service/ChildService.java
● 修改：backend/src/main/java/com/oralstar/service/impl/ChildServiceImpl.java

---

### Task-046 [已完成] ✅

**类型：** 后端接口

**描述：** 实现家长模式密码设置与验证接口

**需求原文（从PRD直接复制，禁止改写）：**
```
孩子模式：
├── 简化界面，只显示练习入口
├── 隐藏设置、购买等功能
├── 返回家长模式需要密码验证
└── 家长可设置/修改密码

密码规则：
├── 4-6位数字密码
├── 首次进入孩子模式时设置
└── 忘记密码可通过微信验证重置
```

**正常流程验收标准：**
- [ ] POST /api/v1/user/password/set 接口可访问（设置密码）
- [ ] 入参：password(String, 4-6位数字)
- [ ] 返回200，响应体包含：success(Boolean)
- [ ] POST /api/v1/user/password/verify 接口可访问（验证密码）
- [ ] 入参：password(String)
- [ ] 返回200，响应体包含：success(Boolean), verified(Boolean)
- [ ] POST /api/v1/user/password/reset 接口可访问（重置密码）
- [ ] 入参：newPassword(String)，需微信身份验证
- [ ] 返回200，响应体包含：success(Boolean)

**异常流程验收标准：**
- [ ] 未登录 → 401, code=401, message="请先登录"
- [ ] 密码格式错误 → 400, code=400, message="密码必须为4-6位数字"
- [ ] 验证失败 → 200, verified=false

**边界条件验收标准：**
- [ ] 连续验证失败5次后锁定10分钟
- [ ] 未设置密码时verify返回verified=true（允许直接进入）

**公共模块影响：** 需在user表增加password_hash字段

**变更记录：** 
- [2026-03-13] 新增任务，补充孩子模式返回家长模式的密码验证功能

**依赖任务：** Task-001, Task-011

**涉及文件：**
● 新建：backend/src/main/resources/db/migration/V1.1__add_user_password.sql
● 新建：backend/src/main/java/com/oralstar/dto/PasswordSetRequest.java
● 新建：backend/src/main/java/com/oralstar/dto/PasswordVerifyRequest.java
● 新建：backend/src/main/java/com/oralstar/dto/PasswordVerifyResponse.java
● 修改：backend/src/main/java/com/oralstar/entity/User.java
● 新建：backend/src/main/java/com/oralstar/service/PasswordService.java
● 新建：backend/src/main/java/com/oralstar/service/impl/PasswordServiceImpl.java
● 修改：backend/src/main/java/com/oralstar/controller/UserController.java

---

### Task-047 [已完成] ✅

**类型：** 后端服务

**描述：** 实现试用期状态检查定时任务

**需求原文（从PRD直接复制，禁止改写）：**
```
试用期规则：
├── 新用户7天免费试用
├── 试用期内享受VIP功能
├── 试用期结束后降级为免费版
└── 超过3个孩子的档案会被冻结

冻结规则：
├── 按创建时间保留前3个
├── 冻结档案数据保留
├── 升级VIP后自动解冻
└── 冻结状态下不能切换到该孩子
```

**正常流程验收标准：**
- [ ] 定时任务每日凌晨1点执行
- [ ] 检查所有试用期用户的到期状态
- [ ] 试用期到期用户：is_vip设为false，vip_expire_time清空
- [ ] 超过3个孩子的档案自动冻结（按创建时间保留前3个）
- [ ] 记录状态变更日志

**异常流程验收标准：**
- [ ] 定时任务执行失败 → 记录错误日志，下次重试
- [ ] 单个用户处理失败 → 跳过继续处理其他用户

**边界条件验收标准：**
- [ ] 已是付费VIP用户不受影响
- [ ] 冻结时发送通知提醒用户

**公共模块影响：** 需配置Spring定时任务

**变更记录：** 
- [2026-03-13] 新增任务，补充试用期到期自动处理逻辑

**依赖任务：** Task-001, Task-002, Task-044

**涉及文件：**
● 新建：backend/src/main/java/com/oralstar/scheduler/TrialExpireScheduler.java
● 新建：backend/src/main/java/com/oralstar/service/TrialService.java
● 新建：backend/src/main/java/com/oralstar/service/impl/TrialServiceImpl.java
● 修改：backend/src/main/java/com/oralstar/config/SchedulerConfig.java（如不存在则新建）

---

### Task-048 [已完成] ✅

**类型：** 后端接口

**描述：** 在登录接口中增加试用期状态检查

**需求原文（从PRD直接复制，禁止改写）：**
```
登录时检查：
├── 检查试用期是否到期
├── 到期则更新VIP状态
├── 检查孩子档案冻结状态
└── 返回当前用户完整状态
```

**正常流程验收标准：**
- [ ] 登录成功时检查试用期状态
- [ ] 试用期到期自动更新is_vip=false
- [ ] 返回用户信息中包含trial_expired(Boolean)字段
- [ ] 返回frozen_children_count(Integer)字段

**异常流程验收标准：**
- [ ] 状态更新失败不影响登录流程

**边界条件验收标准：**
- [ ] 已付费VIP用户跳过试用期检查
- [ ] 首次登录用户设置试用期开始时间

**公共模块影响：** 修改登录接口响应结构

**变更记录：** 
- [2026-03-13] 新增任务，在登录时实时检查试用期状态作为定时任务的补充

**依赖任务：** Task-011, Task-047

**涉及文件：**
● 修改：backend/src/main/java/com/oralstar/service/impl/AuthServiceImpl.java
● 修改：backend/src/main/java/com/oralstar/dto/LoginResponse.java

---

### Task-049 [已完成] ✅

**类型：** 前端组件

**描述：** 实现邀请海报本地生成功能

**完成说明：** Task-041（邀请好友页）已完成，邀请海报组件已实现

**需求原文（从PRD直接复制，禁止改写）：**
```
邀请海报：
├── 包含用户专属邀请码
├── 包含小程序码
├── 支持保存到相册
└── 支持直接分享

海报样式：
├── 品牌背景图
├── 邀请文案
├── 二维码/小程序码
└── 用户昵称/头像（可选）
```

**正常流程验收标准：**
- [ ] 点击"生成海报"按钮触发Canvas绘制
- [ ] 海报包含：背景图、邀请码、小程序码、邀请文案
- [ ] 支持保存到手机相册（调用uni.saveImageToPhotosAlbum）
- [ ] 生成过程显示loading状态

**异常流程验收标准：**
- [ ] 保存失败 → 显示"保存失败，请检查相册权限"
- [ ] 用户拒绝相册权限 → 引导用户开启权限

**边界条件验收标准：**
- [ ] 不同屏幕尺寸适配
- [ ] 图片资源加载失败时使用默认图

**公共模块影响：** 无

**变更记录：** 
- [2026-03-13] 新增任务，补充邀请海报前端本地生成功能

**依赖任务：** Task-041

**涉及文件：**
● 新建：frontend/src/utils/posterGenerator.js
● 新建：frontend/src/components/PosterCanvas.vue
● 修改：frontend/src/pages/invite/index.vue
● 新建：frontend/static/images/poster-bg.png（海报背景图）

---

## 【需求覆盖检查表】

| PRD章节 | 具体需求点 | 对应Task | 任务类型 | 是否覆盖 |
|---------|-----------|----------|----------|----------|
| 第二部分-用户身份体系 | 用户表设计 | Task-001 | 数据库变更 | ✅ |
| 第二部分-用户身份体系 | 孩子档案表设计 | Task-002 | 数据库变更 | ✅ |
| 第二部分-用户身份体系 | 微信登录 | Task-011 | 后端接口 | ✅ |
| 第二部分-用户身份体系 | 创建孩子档案 | Task-012 | 后端接口 | ✅ |
| 第二部分-用户身份体系 | 多孩管理 | Task-013,014,015 | 后端接口 | ✅ |
| 第三部分-Page1 | 启动引导页 | Task-030 | 前端页面 | ✅ |
| 第三部分-Page2 | 家长首页 | Task-019,031 | 后端+前端 | ✅ |
| 第三部分-Page3 | 孩子星球首页 | Task-020,032 | 后端+前端 | ✅ |
| 第三部分-Page4 | 答题页 | Task-016,017,033 | 后端+前端 | ✅ |
| 第三部分-Page5 | 成就页 | Task-021,035 | 后端+前端 | ✅ |
| 第三部分-Page6 | 结算页 | Task-018,034 | 后端+前端 | ✅ |
| 第三部分-Page7 | PDF下载页 | Task-023,036 | 后端+前端 | ✅ |
| 第三部分-Page8 | 设置页 | Task-015,037 | 后端+前端 | ✅ |
| 第三部分-Page9 | 纸质录入页 | Task-024,038 | 后端+前端 | ✅ |
| 第三部分-Page10 | 会员购买页 | Task-025,026,039 | 后端+前端 | ✅ |
| 第三部分-Page11 | 错题弹窗 | Task-022,042 | 后端+前端 | ✅ |
| 第三部分-Page12 | 周报弹窗 | Task-029,043 | 后端+前端 | ✅ |
| 第三部分-Page13 | 多孩管理页 | Task-013,040 | 后端+前端 | ✅ |
| 第三部分-Page15 | 邀请好友页 | Task-027,041 | 后端+前端 | ✅ |
| 第四部分 | 经验值与等级系统 | Task-018 | 后端接口 | ✅ |
| 第四部分 | 勋章系统 | Task-005,021 | 数据库+后端 | ✅ |
| 打卡系统 | 打卡记录 | Task-006 | 数据库变更 | ✅ |
| 打卡系统 | 补签卡 | Task-007,028 | 数据库+后端 | ✅ |
| 错题系统 | 错题表 | Task-004 | 数据库变更 | ✅ |
| 错题系统 | 错题列表接口 | Task-022 | 后端接口 | ✅ |
| 支付系统 | 订单表 | Task-009 | 数据库变更 | ✅ |
| 支付系统 | 创建订单 | Task-025 | 后端接口 | ✅ |
| 支付系统 | 支付回调 | Task-026 | 后端接口 | ✅ |
| 邀请系统 | 邀请记录表 | Task-008 | 数据库变更 | ✅ |
| 邀请系统 | 邀请接口 | Task-027 | 后端接口 | ✅ |
| 通知系统 | 通知记录表 | Task-010 | 数据库变更 | ✅ |
| 通知系统 | 通知推送接口 | Task-044 | 后端接口 | ✅ |
| 多孩管理 | 删除孩子接口 | Task-045 | 后端接口 | ✅ |
| 孩子模式 | 密码设置/验证 | Task-046 | 后端接口 | ✅ |
| 试用期系统 | 试用期检查定时任务 | Task-047 | 后端服务 | ✅ |
| 试用期系统 | 登录时试用期检查 | Task-048 | 后端接口 | ✅ |
| 邀请系统 | 邀请海报生成 | Task-049 | 前端组件 | ✅ |

---

## 【待澄清问题列表】

### 问题[1]：
● **所在任务：** Task-023
● **不明确内容：** PDF生成的具体样式和排版规范
● **可能的理解A：** 使用固定模板，题目按行排列
● **可能的理解B：** 支持多种模板选择
● **对实现的影响：** 影响PDF生成服务的复杂度

### 问题[2]：
● **所在任务：** Task-010
● **不明确内容：** 微信订阅消息的具体模板ID
● **可能的理解A：** 使用微信官方标准模板
● **可能的理解B：** 需要自定义申请模板
● **对实现的影响：** 影响通知推送的实现方式

### 问题[3]：
● **所在任务：** Task-016
● **不明确内容：** 题目生成时是否需要考虑去重（避免短时间内出现相同题目）
● **可能的理解A：** 完全随机生成，可能重复
● **可能的理解B：** 需要去重，同一练习内不重复
● **对实现的影响：** 影响题目生成算法的复杂度