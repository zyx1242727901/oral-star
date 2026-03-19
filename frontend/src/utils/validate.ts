/**
 * 校验工具
 * 提供各种校验函数
 */

/**
 * 校验手机号
 */
export function isValidPhone(phone: string): boolean {
  const reg = /^1[3-9]\d{9}$/
  return reg.test(phone)
}

/**
 * 校验邮箱
 */
export function isValidEmail(email: string): boolean {
  const reg = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
  return reg.test(email)
}

/**
 * 校验身份证号
 */
export function isValidIdCard(idCard: string): boolean {
  const reg = /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/
  return reg.test(idCard)
}

/**
 * 校验用户名（字母、数字、下划线，4-20位）
 */
export function isValidUsername(username: string): boolean {
  const reg = /^[a-zA-Z0-9_]{4,20}$/
  return reg.test(username)
}

/**
 * 校验密码（至少6位）
 */
export function isValidPassword(password: string): boolean {
  return password.length >= 6
}

/**
 * 校验数字
 */
export function isNumber(value: any): boolean {
  return !isNaN(parseFloat(value)) && isFinite(value)
}

/**
 * 校验整数
 */
export function isInteger(value: any): boolean {
  return Number.isInteger(Number(value))
}

/**
 * 校验正整数
 */
export function isPositiveInteger(value: any): boolean {
  return isInteger(value) && Number(value) > 0
}

/**
 * 校验URL
 */
export function isValidUrl(url: string): boolean {
  try {
    new URL(url)
    return true
  } catch {
    return false
  }
}

/**
 * 校验日期
 */
export function isValidDate(date: string): boolean {
  return !isNaN(Date.parse(date))
}

/**
 * 校验是否为空
 */
export function isEmpty(value: any): boolean {
  if (value === null || value === undefined) {
    return true
  }
  if (typeof value === 'string') {
    return value.trim().length === 0
  }
  if (Array.isArray(value)) {
    return value.length === 0
  }
  if (typeof value === 'object') {
    return Object.keys(value).length === 0
  }
  return false
}

/**
 * 校验年龄（1-120岁）
 */
export function isValidAge(age: number): boolean {
  return age >= 1 && age <= 120
}

/**
 * 校验年级（1-6年级）
 */
export function isValidGrade(grade: number): boolean {
  return grade >= 1 && grade <= 6
}
