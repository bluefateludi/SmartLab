import { getErrorMessage } from '../error-codes'

describe('getErrorMessage', () => {
  describe('HTTP standard error codes', () => {
    it('returns message for 400', () => {
      expect(getErrorMessage(400)).toBe('\u8bf7\u6c42\u53c2\u6570\u9519\u8bef')
    })

    it('returns message for 401', () => {
      expect(getErrorMessage(401)).toBe('\u672a\u6388\u6743\uff0c\u8bf7\u91cd\u65b0\u767b\u5f55')
    })

    it('returns message for 403', () => {
      expect(getErrorMessage(403)).toBe('\u62d2\u7edd\u8bbf\u95ee')
    })

    it('returns message for 404', () => {
      expect(getErrorMessage(404)).toBe('\u8bf7\u6c42\u7684\u8d44\u6e90\u4e0d\u5b58\u5728')
    })

    it('returns message for 500', () => {
      expect(getErrorMessage(500)).toBe('\u670d\u52a1\u5668\u5185\u90e8\u9519\u8bef')
    })

    it('returns message for 429', () => {
      expect(getErrorMessage(429)).toBe('\u8bf7\u6c42\u8fc7\u4e8e\u9891\u7e41\uff0c\u8bf7\u7a0d\u540e\u518d\u8bd5')
    })
  })

  describe('business error codes - user module', () => {
    it('returns message for 1001 (wrong credentials)', () => {
      expect(getErrorMessage(1001)).toBe('\u7528\u6237\u540d\u6216\u5bc6\u7801\u9519\u8bef')
    })

    it('returns message for 1002 (account disabled)', () => {
      expect(getErrorMessage(1002)).toBe('\u8d26\u53f7\u5df2\u88ab\u7981\u7528')
    })

    it('returns message for 1003 (captcha error)', () => {
      expect(getErrorMessage(1003)).toBe('\u9a8c\u8bc1\u7801\u9519\u8bef')
    })

    it('returns message for 1004 (username exists)', () => {
      expect(getErrorMessage(1004)).toBe('\u7528\u6237\u540d\u5df2\u5b58\u5728')
    })

    it('returns message for 1005 (pending review)', () => {
      expect(getErrorMessage(1005)).toBe('\u8d26\u53f7\u5f85\u7ba1\u7406\u5458\u5ba1\u6838')
    })

    it('returns message for 1006 (review status invalid)', () => {
      expect(getErrorMessage(1006)).toBe('\u4ec5\u5f85\u5ba1\u6838\u7528\u6237\u53ef\u6267\u884c\u5ba1\u6838\u64cd\u4f5c')
    })
  })

  describe('business error codes - equipment module', () => {
    it('returns message for 2001', () => {
      expect(getErrorMessage(2001)).toBe('\u8bbe\u5907\u4e0d\u5b58\u5728')
    })

    it('returns message for 2002', () => {
      expect(getErrorMessage(2002)).toBe('\u8bbe\u5907\u5f53\u524d\u4e0d\u53ef\u7528')
    })

    it('returns message for 2003', () => {
      expect(getErrorMessage(2003)).toBe('\u8bbe\u5907\u5df2\u88ab\u9884\u7ea6')
    })
  })

  describe('business error codes - reservation module', () => {
    it('returns message for 3001 (time conflict)', () => {
      expect(getErrorMessage(3001)).toBe('\u9884\u7ea6\u65f6\u6bb5\u51b2\u7a81')
    })

    it('returns message for 3002 (max reservations)', () => {
      expect(getErrorMessage(3002)).toBe('\u8d85\u8fc7\u6700\u5927\u9884\u7ea6\u6570\u91cf\u9650\u5236')
    })

    it('returns message for 3003 (insufficient credit)', () => {
      expect(getErrorMessage(3003)).toBe('\u4fe1\u7528\u79ef\u5206\u4e0d\u8db3')
    })

    it('returns message for 3004 (cancel timeout)', () => {
      expect(getErrorMessage(3004)).toBe('\u5df2\u8d85\u8fc7\u53d6\u6d88\u65f6\u95f4\u9650\u5236')
    })

    it('returns message for 3005 (already processed)', () => {
      expect(getErrorMessage(3005)).toBe('\u9884\u7ea6\u4e0d\u5b58\u5728\u6216\u5df2\u88ab\u5904\u7406')
    })
  })

  describe('business error codes - lab module', () => {
    it('returns message for 4001', () => {
      expect(getErrorMessage(4001)).toBe('\u5b9e\u9a8c\u5ba4\u4e0d\u5b58\u5728')
    })

    it('returns message for 4002', () => {
      expect(getErrorMessage(4002)).toBe('\u5b9e\u9a8c\u5ba4\u5df2\u5173\u95ed')
    })
  })

  describe('unknown error codes', () => {
    it('returns default message for unknown code', () => {
      expect(getErrorMessage(9999)).toBe('\u672a\u77e5\u9519\u8bef')
    })

    it('returns default message for 0', () => {
      expect(getErrorMessage(0)).toBe('\u672a\u77e5\u9519\u8bef')
    })
  })
})
