const ERROR_MESSAGES: Record<number, string> = {
  400: '请求参数错误',
  401: '未授权，请重新登录',
  403: '拒绝访问',
  404: '请求的资源不存在',
  405: '请求方法不允许',
  408: '请求超时',
  409: '数据冲突',
  422: '数据验证失败',
  429: '请求过于频繁，请稍后再试',
  500: '服务器内部错误',
  502: '网关错误',
  503: '服务暂不可用',
  504: '网关超时',

  // Business error codes
  1001: '用户名或密码错误',
  1002: '账号已被禁用',
  1003: '验证码错误',
  1004: '用户名已存在',
  1005: '账号待管理员审核',
  1006: '仅待审核用户可执行审核操作',

  2001: '设备不存在',
  2002: '设备当前不可用',
  2003: '设备已被预约',

  3001: '预约时段冲突',
  3002: '超过最大预约数量限制',
  3003: '信用积分不足',
  3004: '已超过取消时间限制',
  3005: '预约不存在或已被处理',

  4001: '实验室不存在',
  4002: '实验室已关闭',
}

export class BusinessError extends Error {
  code: number
  constructor(code: number, message?: string) {
    super(message || ERROR_MESSAGES[code] || '未知错误')
    this.code = code
  }
}

export function getErrorMessage(code: number): string {
  return ERROR_MESSAGES[code] ?? '未知错误'
}
