# 实现答题页 (Task-033)

## 目标描述
实现孩子模式的答题页面，路径 `pages/answer/index`，包含题目展示、数字键盘输入、即时反馈动画和进度条等核心功能。

## Proposed Changes

### 答题页主页面
#### [MODIFY] [index.vue](file:///Users/zhangyuxiao/private/code/private/oral-star/frontend/src/pages/answer/index.vue)
完善答题页主页面，实现完整的答题流程：
- 页面加载时调用 `POST /api/v1/question/generate` 获取题目
- 管理答题状态（当前题目索引、答案、正确/错误计数）
- 处理答案提交和反馈显示
- 完成所有题目后调用 `POST /api/v1/practice/complete`
- 支持暂停、退出确认等功能

---

### 题目展示组件
#### [MODIFY] [QuestionCard.vue](file:///Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/practice/QuestionCard.vue)
完善题目卡片组件：
- 显示题目序号（当前第X题）
- 大字体居中显示题目内容（如 "3 + 5 = ?"）
- 可选的倒计时功能
- "不会做"按钮（显示解题提示）

---

### 数字键盘组件
#### [NEW] [NumberKeyboard.vue](file:///Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/practice/NumberKeyboard.vue)
创建数字键盘组件：
- 数字键盘（0-9）
- 小数点键（四年级以上显示）
- 分数斜杠键（五年级显示）
- 退格键
- 确认键（分数/小数题目需要）
- 负号键（支持负数答案）

---

### 答案反馈组件
#### [NEW] [AnswerFeedback.vue](file:///Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/practice/AnswerFeedback.vue)
创建即时反馈组件：
- 正确：绿色对勾 + 经验值飘字动画
- 错误：红色叉 + 显示正确答案
- 自动进入下一题（1秒后）

---

### 进度条组件
#### [MODIFY] [ProgressBar.vue](file:///Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/practice/ProgressBar.vue)
完善进度条组件：
- 顶部显示完成进度
- 显示正确/错误数量
- 可点击暂停

---

### 练习 API 补充
#### [MODIFY] [practice.ts](file:///Users/zhangyuxiao/private/code/private/oral-star/frontend/src/api/practice.ts)
补充完成练习接口：
- `completePractice` - 完成练习并获取结算数据

---

### 组件导出更新
#### [MODIFY] [index.ts](file:///Users/zhangyuxiao/private/code/private/oral-star/frontend/src/components/practice/index.ts)
更新组件导出，添加新组件

## Verification Plan

### Automated Tests
- 使用 `read_lints` 检查所有修改文件的语法错误

### Manual Verification
- 进入答题页，验证题目正确加载
- 测试数字键盘输入功能
- 验证答案提交和反馈动画
- 测试进度条显示
- 验证完成后跳转结算页


---
生成时间: 2026/3/16 16:23:29
planId: 
plan_status: review