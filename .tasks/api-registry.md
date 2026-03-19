# 接口注册表

后端完成接口后在此登记，前端实现前必须查阅确认接口可用。

| 接口路径 | HTTP方法 | 功能描述 | 完成Task | 状态 | 前端对应文件 |
|---------|---------|---------|---------|------|-------------|
| /v1/user/login | POST | 微信登录 | Task-011 | ✅已完成 | - |
| /v1/child/create | POST | 创建孩子档案 | Task-012 | ✅已完成 | - |
| /v1/child/list | GET | 获取孩子列表 | Task-013 | ✅已完成 | - |
| /v1/child/switch/{childId} | POST | 切换激活孩子 | Task-014 | ✅已完成 | - |
| /v1/child/update | PUT | 更新孩子信息 | Task-015 | ✅已完成 | - |
| /v1/question/generate | POST | 生成题目 | Task-016 | ✅已完成 | - |
| /v1/question/answer | POST | 提交答案 | Task-017 | ✅已完成 | - |
| /v1/practice/complete | POST | 完成练习 | Task-018 | ✅已完成 | - |
| /v1/home/parent | GET | 获取家长首页数据 | Task-019 | ✅已完成 | - |
| /v1/home/child | GET | 获取孩子首页数据 | Task-020 | ✅已完成 | - |
| /v1/achievement/list | GET | 获取成就列表 | Task-021 | ✅已完成 | - |
| /v1/wrong-question/list | GET | 获取错题列表 | Task-022 | ✅已完成 | - |
| /v1/pdf/generate | POST | 生成PDF练习题 | Task-023 | ✅已完成 | - |
| /v1/pdf/remaining-count | GET | 获取PDF剩余次数 | Task-023 | ✅已完成 | - |
| /v1/pdf/download/{fileName} | GET | 下载PDF文件 | Task-023 | ✅已完成 | - |
| /v1/paper/submit | POST | 纸质练习录入 | Task-024 | ✅已完成 | - |
| /v1/paper/check | GET | 检查今日是否已录入纸质练习 | Task-024 | ✅已完成 | - |
| /v1/payment/create | POST | 创建支付订单 | Task-025 | ✅已完成 | - |
| /v1/payment/status/{orderNo} | GET | 查询订单状态 | Task-025 | ✅已完成 | - |
| /v1/payment/vip-status | GET | 检查用户VIP状态 | Task-025 | ✅已完成 | - |
| /v1/payment/callback | POST | 微信支付回调 | Task-026 | ✅已完成 | - |
| /v1/invite/bind | POST | 绑定邀请关系 | Task-027 | ✅已完成 | - |
| /v1/invite/stats | GET | 获取邀请统计 | Task-027 | ✅已完成 | - |
| /v1/checkin/makeup | POST | 使用补签卡补签 | Task-028 | ✅已完成 | - |
| /v1/checkin/makeup-card-status | GET | 获取补签卡状态 | Task-028 | ✅已完成 | - |
| /v1/report/weekly | GET | 获取周报数据 | Task-029 | ✅已完成 | - |
| /v1/child/{childId} | DELETE | 删除孩子档案 | Task-045 | ✅已完成 | - |
| /v1/user/password/set | POST | 设置家长密码 | Task-046 | ✅已完成 | - |
| /v1/user/password/verify | POST | 验证家长密码 | Task-046 | ✅已完成 | - |
| /v1/user/password/reset | POST | 重置家长密码 | Task-046 | ✅已完成 | - |
