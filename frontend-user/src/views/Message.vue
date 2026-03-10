<template>
  <div class="message-page">
    <div class="page-header">
      <h2>💌 情侣留言板</h2>
      <p class="subtitle">写下想对TA说的话吧~</p>
    </div>

    <!-- 发布留言区域 -->
    <div class="post-section">
      <div class="mood-selector">
        <span class="label">心情：</span>
        <button
          v-for="mood in moodOptions"
          :key="mood.value"
          :class="['mood-btn', { active: selectedMood === mood.value }]"
          @click="selectedMood = mood.value"
        >
          {{ mood.emoji }} {{ mood.label }}
        </button>
      </div>

      <textarea
        v-model="newMessage"
        placeholder="写下你想说的话..."
        maxlength="500"
        rows="4"
      ></textarea>

      <div class="post-footer">
        <span class="char-count">{{ newMessage.length }}/500</span>
        <button
          class="submit-btn"
          :disabled="!newMessage.trim() || submitting"
          @click="submitMessage"
        >
          {{ submitting ? "发送中..." : "发送留言 💌" }}
        </button>
      </div>
    </div>

    <!-- 未读提示 -->
    <div v-if="unreadCount > 0" class="unread-bar" @click="handleMarkAllRead">
      <span class="unread-badge">{{ unreadCount }}</span>
      <span>条新留言，点击全部标记已读</span>
    </div>

    <!-- 留言列表 -->
    <div class="message-list">
      <div
        v-for="msg in messages"
        :key="msg.id"
        :class="['message-item', { unread: msg.isRead === 0 }]"
        @click="handleMarkRead(msg.id)"
      >
        <div class="message-header">
          <div class="sender-info">
            <span class="avatar">{{ getAvatar(msg.sender) }}</span>
            <span class="sender-name">{{ msg.sender }}</span>
            <span class="mood-tag" :class="msg.mood">
              {{ getMoodEmoji(msg.mood) }}
            </span>
          </div>
          <div class="message-actions">
            <button class="delete-btn" @click.stop="handleDelete(msg.id)">
              删除
            </button>
          </div>
        </div>

        <div class="message-content">{{ msg.content }}</div>

        <div class="message-time">
          {{ formatTime(msg.createdAt) }}
        </div>
      </div>

      <!-- 加载更多 -->
      <div v-if="hasMore" class="load-more" @click="loadMore">加载更多留言</div>

      <div v-if="!loading && messages.length === 0" class="empty-state">
        <div class="empty-icon">💌</div>
        <p>还没有留言，快来写下第一条吧~</p>
      </div>
    </div>

    <!-- 交互提示Toast -->
    <transition name="fade">
      <div v-if="showToast" class="toast" :class="toastType">
        {{ toastMessage }}
      </div>
    </transition>
  </div>
</template>

<script>
import { ref, onMounted } from "vue";
import {
  getMessages,
  createMessage,
  getUnreadCount,
  markAsRead,
  markAllAsRead,
  deleteMessage,
} from "../api";
import { toast as showToastUtil } from "../utils/toast";

export default {
  name: "MessagePage",
  setup() {
    const newMessage = ref("");
    const selectedMood = ref("normal");
    const messages = ref([]);
    const page = ref(1);
    const hasMore = ref(true);
    const loading = ref(false);
    const submitting = ref(false);
    const unreadCount = ref(0);
    const showToast = ref(false);
    const toastMessage = ref("");
    const toastType = ref("success");

    const moodOptions = [
      { value: "happy", label: "开心", emoji: "😊" },
      { value: "sweet", label: "甜蜜", emoji: "💖" },
      { value: "love", label: "爱你", emoji: "❤️" },
      { value: "sad", label: "难过", emoji: "😢" },
      { value: "normal", label: "普通", emoji: "📝" },
    ];

    const getMoodEmoji = (mood) => {
      const option = moodOptions.find((m) => m.value === mood);
      return option ? option.emoji : "📝";
    };

    const getAvatar = (name) => {
      return name.charAt(0);
    };

    const formatTime = (timeStr) => {
      const date = new Date(timeStr);
      const now = new Date();
      const diff = now - date;

      if (diff < 60000) return "刚刚";
      if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`;
      if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`;

      return `${date.getMonth() + 1}/${date.getDate()} ${date.getHours()}:${String(date.getMinutes()).padStart(2, "0")}`;
    };

    const fetchMessages = async (reset = false) => {
      if (loading.value) return;

      loading.value = true;
      try {
        const res = await getMessages({
          page: reset ? 1 : page.value,
          size: 10,
        });
        if (reset) {
          messages.value = res.data.records;
          page.value = 1;
        } else {
          messages.value = [...messages.value, ...res.data.records];
        }
        hasMore.value =
          res.data.records.length === 10 &&
          messages.value.length < res.data.total;
        page.value++;
      } catch (err) {
        console.error("获取留言失败", err);
        showToastMessage("获取留言失败", "error");
      } finally {
        loading.value = false;
      }
    };

    const fetchUnreadCount = async () => {
      try {
        const res = await getUnreadCount();
        unreadCount.value = res.data.count;
      } catch (err) {
        console.error("获取未读数量失败", err);
      }
    };

    const submitMessage = async () => {
      if (!newMessage.value.trim() || submitting.value) return;

      submitting.value = true;
      try {
        await createMessage({
          content: newMessage.value.trim(),
          mood: selectedMood.value,
        });
        newMessage.value = "";
        selectedMood.value = "normal";
        showToastMessage("留言发送成功！💌", "success");
        fetchMessages(true);
        fetchUnreadCount();
      } catch (err) {
        console.error("发送留言失败", err);
        showToastMessage("发送失败，请重试", "error");
      } finally {
        submitting.value = false;
      }
    };

    const handleMarkRead = async (id) => {
      try {
        await markAsRead(id);
        const msg = messages.value.find((m) => m.id === id);
        if (msg) {
          msg.isRead = 1;
        }
        unreadCount.value = Math.max(0, unreadCount.value - 1);
      } catch (err) {
        console.error("标记已读失败", err);
      }
    };

    const handleMarkAllRead = async () => {
      try {
        await markAllAsRead();
        messages.value.forEach((msg) => (msg.isRead = 1));
        unreadCount.value = 0;
        showToastMessage("已全部标记为已读 ✓", "success");
      } catch (err) {
        console.error("标记全部已读失败", err);
      }
    };

    const handleDelete = async (id) => {
      if (!confirm("确定要删除这条留言吗？")) return;

      try {
        await deleteMessage(id);
        messages.value = messages.value.filter((m) => m.id !== id);
        showToastMessage("删除成功", "success");
      } catch (err) {
        console.error("删除失败", err);
        showToastMessage("删除失败，请重试", "error");
      }
    };

    const loadMore = () => {
      fetchMessages();
    };

    const showToastMessage = (msg, type = "success") => {
      toastMessage.value = msg;
      toastType.value = type;
      showToast.value = true;
      setTimeout(() => {
        showToast.value = false;
      }, 2000);
    };

    onMounted(() => {
      fetchMessages();
      fetchUnreadCount();
    });

    return {
      newMessage,
      selectedMood,
      messages,
      hasMore,
      loading,
      submitting,
      unreadCount,
      showToast,
      toastMessage,
      toastType,
      moodOptions,
      getMoodEmoji,
      getAvatar,
      formatTime,
      submitMessage,
      handleMarkRead,
      handleMarkAllRead,
      handleDelete,
      loadMore,
    };
  },
};
</script>

<style scoped>
.message-page {
  max-width: 600px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-header h2 {
  font-size: 24px;
  color: #ff6b9d;
  margin-bottom: 8px;
}

.subtitle {
  color: #999;
  font-size: 14px;
}

.post-section {
  background: white;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.mood-selector {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.mood-selector .label {
  color: #666;
  font-size: 14px;
}

.mood-btn {
  padding: 6px 12px;
  border: 1px solid #eee;
  border-radius: 20px;
  background: white;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.mood-btn:hover {
  border-color: #ff6b9d;
}

.mood-btn.active {
  background: linear-gradient(135deg, #ff6b9d, #ff8a80);
  color: white;
  border-color: transparent;
}

textarea {
  width: 100%;
  border: 1px solid #eee;
  border-radius: 12px;
  padding: 16px;
  font-size: 15px;
  resize: none;
  outline: none;
  transition: border-color 0.2s;
  box-sizing: border-box;
}

textarea:focus {
  border-color: #ff6b9d;
}

.post-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}

.char-count {
  color: #999;
  font-size: 12px;
}

.submit-btn {
  background: linear-gradient(135deg, #ff6b9d, #ff8a80);
  color: white;
  border: none;
  padding: 10px 24px;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(255, 107, 157, 0.3);
}

.unread-bar {
  background: linear-gradient(135deg, #fff5f7, #ffe8ec);
  border: 1px solid #ffccd5;
  border-radius: 12px;
  padding: 12px 16px;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: background 0.2s;
}

.unread-bar:hover {
  background: #ffe8ec;
}

.unread-badge {
  background: #ff4757;
  color: white;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
  font-weight: 500;
}

.message-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message-item {
  background: white;
  border-radius: 16px;
  padding: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition:
    transform 0.2s,
    box-shadow 0.2s;
  position: relative;
}

.message-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.message-item.unread::before {
  content: "";
  position: absolute;
  top: 16px;
  left: 16px;
  width: 8px;
  height: 8px;
  background: #ff4757;
  border-radius: 50%;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.sender-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ff6b9d, #ff8a80);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: 500;
}

.sender-name {
  font-weight: 500;
  color: #333;
}

.mood-tag {
  font-size: 16px;
}

.message-actions {
  opacity: 0;
  transition: opacity 0.2s;
}

.message-item:hover .message-actions {
  opacity: 1;
}

.delete-btn {
  background: none;
  border: none;
  color: #999;
  font-size: 12px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
}

.delete-btn:hover {
  color: #ff4757;
  background: #fff5f5;
}

.message-content {
  color: #333;
  font-size: 15px;
  line-height: 1.6;
  margin-bottom: 12px;
  white-space: pre-wrap;
  word-break: break-word;
}

.message-time {
  color: #999;
  font-size: 12px;
}

.load-more {
  text-align: center;
  padding: 16px;
  color: #ff6b9d;
  cursor: pointer;
  font-size: 14px;
}

.load-more:hover {
  text-decoration: underline;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.toast {
  position: fixed;
  top: 80px;
  left: 50%;
  transform: translateX(-50%);
  padding: 12px 24px;
  border-radius: 8px;
  color: white;
  font-size: 14px;
  z-index: 1000;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.toast.success {
  background: #52c41a;
}

.toast.error {
  background: #ff4d4f;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
