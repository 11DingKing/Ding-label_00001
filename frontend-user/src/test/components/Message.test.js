import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import Message from '../../views/Message.vue'
import * as api from '../../api'

vi.mock('../../api', () => ({
  getMessages: vi.fn(),
  createMessage: vi.fn(),
  getUnreadCount: vi.fn(),
  markAsRead: vi.fn(),
  markAllAsRead: vi.fn(),
  deleteMessage: vi.fn()
}))

vi.mock('../../utils/toast', () => ({
  default: vi.fn(),
  showToast: vi.fn()
}))

describe('Message.vue', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    api.getMessages.mockResolvedValue({
      data: {
        records: [
          {
            id: 1,
            content: '测试留言1',
            sender: '小可爱',
            mood: 'happy',
            isRead: 0,
            createdAt: new Date().toISOString()
          },
          {
            id: 2,
            content: '测试留言2',
            sender: '男朋友',
            mood: 'love',
            isRead: 1,
            createdAt: new Date(Date.now() - 3600000).toISOString()
          }
        ],
        total: 2
      }
    })
    api.getUnreadCount.mockResolvedValue({ data: { count: 1 } })
  })

  it('应该正确渲染留言页面', async () => {
    const wrapper = mount(Message, {
      global: {
        stubs: ['router-link', 'router-view']
      }
    })

    await new Promise(resolve => setTimeout(resolve, 0))

    expect(wrapper.find('h2').text()).toContain('情侣留言板')
    expect(wrapper.find('textarea').exists()).toBe(true)
    expect(wrapper.find('.submit-btn').exists()).toBe(true)
  })

  it('应该加载并显示留言列表', async () => {
    const wrapper = mount(Message, {
      global: {
        stubs: ['router-link', 'router-view']
      }
    })

    await new Promise(resolve => setTimeout(resolve, 0))

    const messages = wrapper.findAll('.message-item')
    expect(messages.length).toBe(2)
    expect(messages[0].find('.message-content').text()).toBe('测试留言1')
    expect(messages[1].find('.message-content').text()).toBe('测试留言2')
  })

  it('应该显示未读消息提示', async () => {
    const wrapper = mount(Message, {
      global: {
        stubs: ['router-link', 'router-view']
      }
    })

    await new Promise(resolve => setTimeout(resolve, 0))

    expect(wrapper.find('.unread-bar').exists()).toBe(true)
    expect(wrapper.find('.unread-badge').text()).toBe('1')
  })

  it('应该在输入内容时禁用发送按钮', async () => {
    const wrapper = mount(Message, {
      global: {
        stubs: ['router-link', 'router-view']
      }
    })

    await new Promise(resolve => setTimeout(resolve, 0))

    // 初始状态应该禁用
    expect(wrapper.find('.submit-btn').attributes('disabled')).toBeDefined()

    // 输入内容后应该启用
    await wrapper.find('textarea').setValue('测试留言内容')
    expect(wrapper.find('.submit-btn').attributes('disabled')).toBeUndefined()
  })

  it('应该可以选择心情标签', async () => {
    const wrapper = mount(Message, {
      global: {
        stubs: ['router-link', 'router-view']
      }
    })

    await new Promise(resolve => setTimeout(resolve, 0))

    const moodBtns = wrapper.findAll('.mood-btn')
    expect(moodBtns.length).toBe(5)

    // 点击开心心情
    await moodBtns[0].trigger('click')
    expect(moodBtns[0].classes()).toContain('active')
  })

  it('发送留言时应该调用API', async () => {
    api.createMessage.mockResolvedValue({ data: {} })

    const wrapper = mount(Message, {
      global: {
        stubs: ['router-link', 'router-view']
      }
    })

    await new Promise(resolve => setTimeout(resolve, 0))

    await wrapper.find('textarea').setValue('测试发送留言')
    await wrapper.find('.submit-btn').trigger('click')

    expect(api.createMessage).toHaveBeenCalledWith({
      content: '测试发送留言',
      mood: 'normal'
    })
  })

  it('点击留言应该标记为已读', async () => {
    api.markAsRead.mockResolvedValue({})

    const wrapper = mount(Message, {
      global: {
        stubs: ['router-link', 'router-view']
      }
    })

    await new Promise(resolve => setTimeout(resolve, 0))

    const messages = wrapper.findAll('.message-item')
    await messages[0].trigger('click')

    expect(api.markAsRead).toHaveBeenCalledWith(1)
  })

  it('点击未读栏应该标记全部已读', async () => {
    api.markAllAsRead.mockResolvedValue({})

    const wrapper = mount(Message, {
      global: {
        stubs: ['router-link', 'router-view']
      }
    })

    await new Promise(resolve => setTimeout(resolve, 0))

    await wrapper.find('.unread-bar').trigger('click')

    expect(api.markAllAsRead).toHaveBeenCalled()
  })
})
