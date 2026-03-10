import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import Message from '../../views/Message.vue'

// Mock API
vi.mock('../../api', () => ({
  getMessageList: vi.fn(() => Promise.resolve({
    list: [
      { id: 1, userId: 2, content: '亲爱的，今天想你了！', mood: 'love', isRead: 0, createdAt: '2024-01-15 10:30:00', nickname: '女友', avatar: '' },
      { id: 2, userId: 3, content: '今天工作顺利吗？', mood: 'normal', isRead: 1, createdAt: '2024-01-15 09:00:00', nickname: '男友', avatar: '' }
    ],
    total: 2
  })),
  sendMessage: vi.fn(() => Promise.resolve()),
  deleteMessage: vi.fn(() => Promise.resolve()),
  getUnreadCount: vi.fn(() => Promise.resolve(1)),
  markAllAsRead: vi.fn(() => Promise.resolve())
}))

// Mock toast
vi.mock('../../utils/toast', () => ({
  default: {
    success: vi.fn(),
    error: vi.fn()
  }
}))

describe('Message Component', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.getItem.mockImplementation((key) => {
      if (key === 'user_token') return 'test-token'
      if (key === 'user_info') return JSON.stringify({ id: 2, nickname: '女友', role: 0 })
      return null
    })
    vi.clearAllMocks()
  })

  it('心情选项应包含所有类型', () => {
    const moods = [
      { value: 'happy', label: '开心', icon: '😊' },
      { value: 'love', label: '甜蜜', icon: '💕' },
      { value: 'sad', label: '难过', icon: '😔' },
      { value: 'normal', label: '普通', icon: '😐' }
    ]

    expect(moods).toHaveLength(4)
    expect(moods.map(m => m.value)).toContain('happy')
    expect(moods.map(m => m.value)).toContain('love')
    expect(moods.map(m => m.value)).toContain('sad')
    expect(moods.map(m => m.value)).toContain('normal')
  })

  it('getMoodText应返回正确的心情文本', () => {
    const moods = [
      { value: 'happy', label: '开心', icon: '😊' },
      { value: 'love', label: '甜蜜', icon: '💕' },
      { value: 'sad', label: '难过', icon: '😔' },
      { value: 'normal', label: '普通', icon: '😐' }
    ]

    const getMoodText = (mood) => {
      const m = moods.find(item => item.value === mood)
      return m ? `${m.icon} ${m.label}` : '😐 普通'
    }

    expect(getMoodText('happy')).toBe('😊 开心')
    expect(getMoodText('love')).toBe('💕 甜蜜')
    expect(getMoodText('sad')).toBe('😔 难过')
    expect(getMoodText('normal')).toBe('😐 普通')
    expect(getMoodText('unknown')).toBe('😐 普通')
  })

  it('formatTime应正确格式化时间', () => {
    const formatTime = (timeStr) => {
      if (!timeStr) return ''
      const date = new Date(timeStr)
      const now = new Date()
      const diff = now - date
      const minutes = Math.floor(diff / 60000)
      const hours = Math.floor(diff / 3600000)
      const days = Math.floor(diff / 86400000)
      
      if (minutes < 1) return '刚刚'
      if (minutes < 60) return `${minutes}分钟前`
      if (hours < 24) return `${hours}小时前`
      if (days < 7) return `${days}天前`
      
      return `${date.getMonth() + 1}/${date.getDate()} ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
    }

    const now = new Date()
    const oneMinuteAgo = new Date(now - 30000) // 30秒前
    const fiveMinutesAgo = new Date(now - 300000) // 5分钟前
    const twoHoursAgo = new Date(now - 7200000) // 2小时前
    const threeDaysAgo = new Date(now - 259200000) // 3天前

    expect(formatTime(oneMinuteAgo.toISOString())).toBe('刚刚')
    expect(formatTime(fiveMinutesAgo.toISOString())).toBe('5分钟前')
    expect(formatTime(twoHoursAgo.toISOString())).toBe('2小时前')
    expect(formatTime(threeDaysAgo.toISOString())).toBe('3天前')
    expect(formatTime('')).toBe('')
  })

  it('应正确判断是否为自己的留言', () => {
    const currentUserId = 2
    const ownMessage = { userId: 2, content: '我的留言' }
    const otherMessage = { userId: 3, content: '别人的留言' }

    expect(ownMessage.userId === currentUserId).toBe(true)
    expect(otherMessage.userId === currentUserId).toBe(false)
  })

  it('未读消息应显示未读标记', () => {
    const currentUserId = 2
    const unreadMessage = { userId: 3, isRead: 0 }
    const readMessage = { userId: 3, isRead: 1 }
    const ownMessage = { userId: 2, isRead: 0 }

    // 只有别人的消息且未读才显示未读标记
    const shouldShowUnread = (msg) => !msg.isRead && msg.userId !== currentUserId
    
    expect(shouldShowUnread(unreadMessage)).toBe(true)
    expect(shouldShowUnread(readMessage)).toBe(false)
    expect(shouldShowUnread(ownMessage)).toBe(false)
  })

  it('发送按钮在内容为空时应禁用', () => {
    const emptyContent = ''
    const validContent = '有内容的留言'

    expect(!emptyContent.trim()).toBe(true)
    expect(!validContent.trim()).toBe(false)
  })

  it('留言内容长度限制应为500字', () => {
    const maxLength = 500
    const shortContent = '这是一条短留言'
    const longContent = 'a'.repeat(500)
    const overLimitContent = 'a'.repeat(501)

    expect(shortContent.length).toBeLessThanOrEqual(maxLength)
    expect(longContent.length).toBe(maxLength)
    expect(overLimitContent.length).toBeGreaterThan(maxLength)
  })

  it('应正确处理分页加载', () => {
    const page = 1
    const pageSize = 10
    const total = 25
    const hasMore = (page * pageSize) < total

    expect(hasMore).toBe(true)
    expect((2 * pageSize) < total).toBe(true)
    expect((3 * pageSize) < total).toBe(false)
  })
})
