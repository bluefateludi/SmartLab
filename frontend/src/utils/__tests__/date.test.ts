import { formatDate, formatDateTime, isToday, getRelativeTime } from '../date'

describe('formatDate', () => {
  it('formats Date object with default YYYY-MM-DD format', () => {
    const date = new Date(2026, 0, 15) // Jan 15, 2026
    expect(formatDate(date)).toBe('2026-01-15')
  })

  it('formats date string with default format', () => {
    expect(formatDate('2026-03-05T10:30:00')).toBe('2026-03-05')
  })

  it('formats with custom YYYY-MM-DD HH:mm:ss format', () => {
    const date = new Date(2026, 5, 10, 14, 30, 45) // Jun 10, 2026 14:30:45
    expect(formatDate(date, 'YYYY-MM-DD HH:mm:ss')).toBe('2026-06-10 14:30:45')
  })

  it('pads single-digit month and day with zeros', () => {
    const date = new Date(2026, 0, 5) // Jan 5, 2026
    expect(formatDate(date)).toBe('2026-01-05')
  })

  it('formats with HH:mm format', () => {
    const date = new Date(2026, 0, 1, 9, 5, 0)
    expect(formatDate(date, 'HH:mm')).toBe('09:05')
  })
})

describe('formatDateTime', () => {
  it('formats with YYYY-MM-DD HH:mm', () => {
    const date = new Date(2026, 11, 25, 8, 30, 0) // Dec 25, 2026 08:30
    expect(formatDateTime(date)).toBe('2026-12-25 08:30')
  })

  it('accepts string input', () => {
    expect(formatDateTime('2026-06-01T15:45:00')).toBe('2026-06-01 15:45')
  })
})

describe('isToday', () => {
  it('returns true for today', () => {
    expect(isToday(new Date())).toBe(true)
  })

  it('returns false for yesterday', () => {
    const yesterday = new Date()
    yesterday.setDate(yesterday.getDate() - 1)
    expect(isToday(yesterday)).toBe(false)
  })

  it('returns false for a past date', () => {
    expect(isToday('2020-01-01')).toBe(false)
  })

  it('accepts string input for today', () => {
    const todayStr = new Date().toISOString()
    expect(isToday(todayStr)).toBe(true)
  })
})

describe('getRelativeTime', () => {
  it('returns "just now" for less than 1 minute ago', () => {
    const now = new Date()
    expect(getRelativeTime(now)).toBe('\u521a\u521a')
  })

  it('returns minutes ago for less than 60 minutes', () => {
    const date = new Date(Date.now() - 5 * 60000) // 5 minutes ago
    expect(getRelativeTime(date)).toBe('5\u5206\u949f\u524d')
  })

  it('returns hours ago for less than 24 hours', () => {
    const date = new Date(Date.now() - 3 * 3600000) // 3 hours ago
    expect(getRelativeTime(date)).toBe('3\u5c0f\u65f6\u524d')
  })

  it('returns days ago for less than 30 days', () => {
    const date = new Date(Date.now() - 7 * 86400000) // 7 days ago
    expect(getRelativeTime(date)).toBe('7\u5929\u524d')
  })

  it('returns formatted date for 30+ days ago', () => {
    const date = new Date(Date.now() - 60 * 86400000) // 60 days ago
    const result = getRelativeTime(date)
    // Should be formatted as YYYY-MM-DD
    expect(result).toMatch(/^\d{4}-\d{2}-\d{2}$/)
  })
})
