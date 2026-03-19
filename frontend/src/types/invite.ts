/**
 * 邀请相关类型定义
 */

// 邀请统计信息
export interface InviteStats {
  inviteCode: string
  invitedCount: number
  rewardDays: number
  totalRewards: number
}

/**
 * 邀请记录
 */
export interface InviteRecord {
  id: number
  inviteeNickname: string
  inviteeAvatar?: string
  inviteTime: string
  rewardDays: number
  status: 'pending' | 'completed' | 'expired'
}

/**
 * 邀请奖励信息
 */
export interface InviteReward {
  totalDays: number
  usedDays: number
  remainingDays: number
  rewards: RewardItem[]
}

/**
 * 奖励项
 */
export interface RewardItem {
  id: number
  type: 'vip_days' | 'checkin_card' | 'exp'
  amount: number
  description: string
  createTime: string
}

/**
 * 邀请规则
 */
export const INVITE_RULES = [
  {
    icon: '🎁',
    title: '邀请奖励',
    content: '每成功邀请1位好友注册并完成首次练习，您将获得3天VIP会员'
  },
  {
    icon: '👥',
    title: '邀请上限',
    content: '每位用户最多可邀请50位好友，累计最高可获得150天VIP'
  },
  {
    icon: '⏰',
    title: '有效期',
    content: '邀请码长期有效，奖励将在好友完成首次练习后自动发放'
  },
  {
    icon: '📱',
    title: '邀请方式',
    content: '复制邀请码或生成海报分享给好友，好友注册时填写即可'
  }
]

/**
 * 常见问题
 */
export const INVITE_FAQ = [
  {
    question: '邀请奖励什么时候到账？',
    answer: '好友注册并完成首次练习后，奖励将在24小时内自动发放到您的账户'
  },
  {
    question: '邀请码可以重复使用吗？',
    answer: '可以，您的专属邀请码可以分享给多位好友使用'
  },
  {
    question: '好友已经注册了还能填邀请码吗？',
    answer: '抱歉，邀请码只能在注册时填写，已注册用户无法补填'
  }
]
