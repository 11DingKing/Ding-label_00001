<template>
  <div class="message-page">
    <div class="page-header">
      <div class="greeting">💕 甜蜜时光</div>
      <div class="title">情侣留言板</div>
      <div class="subtitle">记录我们的点点滴滴</div>
    </div>

    <!-- 未读消息提示 -->
    <div v-if="unreadCount > 0" class="unread-banner" @click="markAllAsRead">
      <span class="icon">💌</span>
      <span class="text">{{ unreadCount }}条新消息，点击标记已读</span>
    </div>

    <!-- 留言列表 -->
    <div class="message-list" ref="messageListRef">
      <div v-if="loading" class="loading">加载甜蜜回忆中...</div>
      <div v-else-if="messages.length === 0" class="empty">
        <div class="icon">💝</div>
        <div class="text">还没有留言哦<br />快来写下第一条甜蜜留言吧~</div>
      </div>
      <TransitionGroup name="list" tag="div" v-else>
        <div
          v-for="msg in messages"
          :key="msg.id"
          class="message-item"
          :class="{
            'is-mine': msg.userId === userStore.userInfo?.id,
            unread: !msg.isRead && msg.userId !== userStore.userInfo?.id,
          }"
        >
          <div class="message-avatar">
            <span class="avatar-text">{{
              msg.nickname?.charAt(0) || "?"
            }}</span>
          </div>
          <div class="message-content">
            <div class="message-header">
              <span class="nickname">{{ msg.nickname || "神秘人" }}</span>
              <span class="time">{{ formatTime(msg.createdAt) }}</span>
            </div>
            <div class="message-text">{{ msg.content }}</div>
            <div class="message-footer">
              <span class="mood" :class="msg.mood">{{
                getMoodText(msg.mood)
              }}</span>
              <button
                v-if="
                  msg.userId === userStore.userInfo?.id ||
                  userStore.userInfo?.role === 1
                "
                class="delete-btn"
                @click="deleteMessage(msg.id)"
              >
                删除
              </button>
            </div>
          </div>
        </div>
      </TransitionGroup>

      <!-- 加载更多 -->
      <div v-if="hasMore && !loading" class="load-more" @click="loadMore">
        <span>加载更多</span>
      </div>
    </div>

    <!-- 发送留言区域 -->
    <div class="send-area">
      <div class="mood-selector">
        <span class="label">心情：</span>
        <button
          v-for="m in moods"
          :key="m.value"
          class="mood-btn"
          :class="{ active: selectedMood === m.value }"
          @click="selectedMood = m.value"
        >
          {{ m.icon }} {{ m.label }}
        </button>
      </div>
      <div class="input-area">
        <textarea
          v-model="messageContent"
          placeholder="写下你想说的话..."
          class="message-input"
          maxlength="500"
          @keydown.enter.exact.prevent="sendMessage"
        ></textarea>
        <button
          class="send-btn"
          :disabled="!messageContent.trim() || sending"
          @click="sendMessage"
        >
          {{ sending ? "发送中..." : "发送" }}
        </button>
      </div>
      <div class="char-count">{{ messageContent.length }}/500</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from "vue";
import { useUserStore } from "../stores/user";
import toast from "../utils/toast";

const userStore = useUserStore();
const messages = ref([]);
const loading = ref(false);
const sending = ref(false);
const messageContent = ref("");
const selectedMood = ref("normal");
const unreadCount = ref(0);
const hasMore = ref(true);
const page = ref(1);
const pageSize = ref(10);
const messageListRef = ref(null);

const moods = [
  { value: "happy", label: "开心", icon: "😊" },
  { value: "love", label: "甜蜜", icon: "💕" },
  { value: "sad", label: "难过", icon: "😔" },
  { value: "normal", label: "普通", icon: "😐" },
];

const getMoodText = (mood) => {
  const m = moods.find((item) => item.value === mood);
  return m ? `${m.icon} ${m.label}` : "😐 普通";
};

const formatTime = (timeStr) => {
  if (!timeStr) return "";
  const date = new Date(timeStr);
  const now = new Date();
  const diff = now - date;
  const minutes = Math.floor(diff / 60000);
  const hours = Math.floor(diff / 3600000);
  const days = Math.floor(diff / 86400000);

  if (minutes < 1) return "刚刚";
  if (minutes < 60) return `${minutes}分钟前`;
  if (hours < 24) return `${hours}小时前`;
  if (days < 7) return `${days}天前`;

  return `${date.getMonth() + 1}/${date.getDate()} ${date.getHours()}:${String(date.getMinutes()).padStart(2, "0")}`;
};

const fetchMessages = async (reset = false) => {
  if (reset) {
    page.value = 1;
    messages.value = [];
    hasMore.value = true;
  }

  if (!hasMore.value || loading.value) return;

  loading.value = true;
  try {
    const res = await fetch(
      `/api/message/list?page=${page.value}&pageSize=${pageSize.value}`,
      {
        headers: {
          Authorization: `Bearer ${localStorage.getItem("token")}`,
        },
      },
    );
    const data = await res.json();
    if (data.code === 200) {
      const newMessages = data.data.records || [];
      if (reset) {
        messages.value = newMessages;
      } else {
        messages.value = [...messages.value, ...newMessages];
      }
      hasMore.value = messages.value.length < data.data.total;
      page.value++;
    }
  } catch (e) {
    toast.error("加载留言失败");
  } finally {
    loading.value = false;
  }
};

const fetchUnreadCount = async () => {
  try {
    const res = await fetch("/api/message/unread", {
      headers: {
        Authorization: `Bearer ${localStorage.getItem("token")}`,
      },
    });
    const data = await res.json();
    if (data.code === 200) {
      unreadCount.value = data.data;
    }
  } catch (e) {
    console.error("获取未读消息数失败");
  }
};

const markAllAsRead = async () => {
  try {
    const res = await fetch("/api/message/mark-read", {
      method: "PUT",
      headers: {
        Authorization: `Bearer ${localStorage.getItem("token")}`,
      },
    });
    const data = await res.json();
    if (data.code === 200) {
      unreadCount.value = 0;
      messages.value.forEach((msg) => {
        if (msg.userId !== userStore.userInfo?.id) {
          msg.isRead = 1;
        }
      });
      toast.success("已标记全部已读");
    }
  } catch (e) {
    toast.error("操作失败");
  }
};

const sendMessage = async () => {
  if (!messageContent.value.trim() || sending.value) return;

  sending.value = true;
  try {
    const res = await fetch("/api/message/send", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${localStorage.getItem("token")}`,
      },
      body: JSON.stringify({
        content: messageContent.value.trim(),
        mood: selectedMood.value,
      }),
    });
    const data = await res.json();
    if (data.code === 200) {
      messageContent.value = "";
      selectedMood.value = "normal";
      await fetchMessages(true);
      toast.success("发送成功 💕");
      // 滚动到底部
      setTimeout(() => {
        if (messageListRef.value) {
          messageListRef.value.scrollTop = messageListRef.value.scrollHeight;
        }
      }, 100);
    } else {
      toast.error(data.message || "发送失败");
    }
  } catch (e) {
    toast.error("发送失败");
  } finally {
    sending.value = false;
  }
};

const deleteMessage = async (id) => {
  if (!confirm("确定要删除这条留言吗？")) return;

  try {
    const res = await fetch(`/api/message/${id}`, {
      method: "DELETE",
      headers: {
        Authorization: `Bearer ${localStorage.getItem("token")}`,
      },
    });
    const data = await res.json();
    if (data.code === 200) {
      messages.value = messages.value.filter((msg) => msg.id !== id);
      toast.success("删除成功");
    } else {
      toast.error(data.message || "删除失败");
    }
  } catch (e) {
    toast.error("删除失败");
  }
};

const loadMore = () => {
  fetchMessages();
};

let intervalId = null;

onMounted(() => {
  fetchMessages(true);
  fetchUnreadCount();
  // 定时刷新未读消息数
  intervalId = setInterval(fetchUnreadCount, 30000);
});

onUnmounted(() => {
  if (intervalId) {
    clearInterval(intervalId);
  }
});
</script>

<style scoped lang="scss">
@import "../styles/index.scss";
.list-enter-active,
.list-leave-active {
  transition: all 0.4s ease;
}

.list-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.list-leave-to {
  opacity: 0;
  transform: translateX(30px);
}

.message-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  padding-bottom: 200px;
}

.page-header {
  padding: 24px 20px 20px;
  background: $gradient-primary;
  color: $text-white;
  border-radius: 0 0 32px 32px;
  position: relative;
  overflow: hidden;

  &::before {
    content: "";
    position: absolute;
    top: -30px;
    right: -30px;
    width: 120px;
    height: 120px;
    background: rgba(255, 255, 255, 0.1);
    border-radius: 50%;
  }

  &::after {
    content: "";
    position: absolute;
    bottom: -20px;
    left: 20%;
    width: 80px;
    height: 80px;
    background: rgba(255, 255, 255, 0.08);
    border-radius: 50%;
  }

  .greeting {
    font-size: 14px;
    opacity: 0.9;
    font-weight: 400;
    letter-spacing: 0.5px;
  }

  .title {
    font-size: 26px;
    font-weight: 700;
    margin-top: 6px;
    letter-spacing: -0.5px;
    text-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }

  .subtitle {
    font-size: 13px;
    opacity: 0.85;
    margin-top: 4px;
  }
}

.unread-banner {
  margin: 12px 20px;
  padding: 12px 16px;
  background: linear-gradient(135deg, #fff3e0, #ffe0b2);
  border-radius: $radius-lg;
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: all $duration-normal $ease-smooth;
  box-shadow: $shadow-sm;

  &:hover {
    transform: translateY(-2px);
    box-shadow: $shadow-md;
  }

  &:active {
    transform: scale(0.98);
  }

  .icon {
    font-size: 20px;
  }

  .text {
    flex: 1;
    font-size: 14px;
    color: #e65100;
    font-weight: 500;
  }
}

.message-list {
  flex: 1;
  padding: 12px 20px;
  overflow-y: auto;
}

.message-item {
  background: $bg-card;
  border-radius: $radius-xl;
  padding: 16px;
  margin-bottom: 12px;
  display: flex;
  gap: 12px;
  box-shadow: $shadow-sm;
  transition: all $duration-normal $ease-smooth;
  animation: slideInUp 0.4s ease-out both;
  position: relative;

  &.is-mine {
    background: linear-gradient(135deg, #fff5f7 0%, #ffffff 100%);
    border-left: 4px solid $primary;
  }

  &.unread {
    &::before {
      content: "";
      position: absolute;
      top: 16px;
      right: 16px;
      width: 8px;
      height: 8px;
      background: $primary;
      border-radius: 50%;
      animation: pulse 2s infinite;
    }
  }

  &:hover {
    transform: translateX(4px);
    box-shadow: $shadow-md;
  }
}

.message-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: $gradient-primary;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: $shadow-sm;

  .avatar-text {
    color: $text-white;
    font-size: 18px;
    font-weight: 600;
  }
}

.message-content {
  flex: 1;
  min-width: 0;

  .message-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;

    .nickname {
      font-size: 14px;
      font-weight: 600;
      color: $primary;
    }

    .time {
      font-size: 12px;
      color: $text-muted;
    }
  }

  .message-text {
    font-size: 15px;
    color: $text-primary;
    line-height: 1.6;
    margin-bottom: 10px;
    word-break: break-all;
  }

  .message-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .mood {
      font-size: 12px;
      padding: 4px 10px;
      border-radius: $radius-full;

      &.happy {
        background: linear-gradient(135deg, #e8f5e9, #c8e6c9);
        color: #388e3c;
      }

      &.love {
        background: linear-gradient(135deg, #fce4ec, #f8bbd9);
        color: #c2185b;
      }

      &.sad {
        background: linear-gradient(135deg, #e3f2fd, #bbdefb);
        color: #1976d2;
      }

      &.normal {
        background: #f5f5f5;
        color: $text-secondary;
      }
    }

    .delete-btn {
      font-size: 12px;
      color: $text-muted;
      background: none;
      border: none;
      cursor: pointer;
      padding: 4px 8px;
      border-radius: 4px;
      transition: all $duration-fast;

      &:hover {
        color: #f44336;
        background: rgba(244, 67, 54, 0.1);
      }
    }
  }
}

.load-more {
  text-align: center;
  padding: 16px;
  color: $text-secondary;
  font-size: 14px;
  cursor: pointer;
  transition: all $duration-normal;

  &:hover {
    color: $primary;
  }
}

.send-area {
  position: fixed;
  bottom: 70px;
  left: 50%;
  transform: translateX(-50%);
  width: 100%;
  max-width: 480px;
  background: $bg-card;
  border-top: 1px solid rgba(255, 107, 157, 0.1);
  padding: 16px 20px;
  box-shadow: 0 -4px 24px rgba(255, 107, 157, 0.12);
  z-index: 50;

  .mood-selector {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 12px;
    overflow-x: auto;
    padding-bottom: 4px;

    &::-webkit-scrollbar {
      display: none;
    }

    .label {
      font-size: 13px;
      color: $text-secondary;
      flex-shrink: 0;
    }

    .mood-btn {
      padding: 6px 12px;
      border: 2px solid #f0f0f0;
      border-radius: $radius-full;
      background: $bg-card;
      font-size: 13px;
      cursor: pointer;
      transition: all $duration-normal $ease-smooth;
      white-space: nowrap;
      flex-shrink: 0;

      &:hover {
        border-color: $secondary;
        background: rgba(255, 107, 157, 0.05);
      }

      &.active {
        border-color: $primary;
        background: rgba(255, 107, 157, 0.1);
        color: $primary;
        font-weight: 500;
      }
    }
  }

  .input-area {
    display: flex;
    gap: 12px;
    align-items: flex-end;

    .message-input {
      flex: 1;
      min-height: 48px;
      max-height: 100px;
      border: 2px solid #f0f0f0;
      border-radius: $radius-lg;
      padding: 12px 16px;
      font-size: 14px;
      resize: none;
      font-family: inherit;
      transition: all $duration-normal $ease-smooth;
      line-height: 1.5;

      &:focus {
        outline: none;
        border-color: $primary;
        box-shadow: 0 0 0 4px rgba(255, 107, 157, 0.1);
      }

      &::placeholder {
        color: $text-muted;
      }
    }

    .send-btn {
      height: 48px;
      padding: 0 24px;
      background: $gradient-button;
      color: $text-white;
      border: none;
      border-radius: $radius-lg;
      font-size: 15px;
      font-weight: 600;
      cursor: pointer;
      transition: all $duration-normal $ease-smooth;
      box-shadow: $shadow-sm;

      &:hover:not(:disabled) {
        transform: translateY(-2px);
        box-shadow: $shadow-md, $shadow-glow;
      }

      &:active:not(:disabled) {
        transform: scale(0.98);
      }

      &:disabled {
        opacity: 0.5;
        cursor: not-allowed;
        transform: none;
      }
    }
  }

  .char-count {
    text-align: right;
    font-size: 12px;
    color: $text-muted;
    margin-top: 8px;
  }
}

@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes pulse {
  0%,
  100% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.7;
    transform: scale(1.2);
  }
}
</style>
