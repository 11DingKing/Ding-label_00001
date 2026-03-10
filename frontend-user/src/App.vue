<template>
  <div class="app">
    <router-view />
    <nav class="tab-bar" v-if="showTabBar">
      <router-link
        to="/"
        class="tab-item"
        :class="{ active: route.path === '/' }"
      >
        <span class="icon">🍽️</span>
        <span class="text">点餐</span>
      </router-link>
      <router-link
        to="/random"
        class="tab-item"
        :class="{ active: route.path === '/random' }"
      >
        <span class="icon">🎲</span>
        <span class="text">随机</span>
      </router-link>
      <router-link
        to="/history"
        class="tab-item"
        :class="{ active: route.path === '/history' }"
      >
        <span class="icon">📜</span>
        <span class="text">记录</span>
      </router-link>
      <router-link
        to="/wishlist"
        class="tab-item"
        :class="{ active: route.path === '/wishlist' }"
      >
        <span class="icon">💝</span>
        <span class="text">心愿</span>
      </router-link>
      <router-link
        to="/message"
        class="tab-item"
        :class="{ active: route.path === '/message' }"
      >
        <span class="icon" :class="{ 'has-badge': unreadCount > 0 }">
          💌
          <span v-if="unreadCount > 0" class="badge">{{
            unreadCount > 99 ? "99+" : unreadCount
          }}</span>
        </span>
        <span class="text">留言</span>
      </router-link>
    </nav>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { useRoute } from "vue-router";
import { getUnreadCount } from "./api";

const route = useRoute();
const unreadCount = ref(0);
const showTabBar = computed(() => route.path !== "/login");

// 定时获取未读消息数量
const fetchUnread = async () => {
  try {
    const res = await getUnreadCount();
    unreadCount.value = res.data.count;
  } catch (err) {
    console.error("获取未读消息失败", err);
  }
};

onMounted(() => {
  fetchUnread();
  // 每30秒刷新一次未读数量
  const timer = setInterval(fetchUnread, 30000);
  return () => clearInterval(timer);
});
</script>

<style scoped>
.app {
  min-height: 100vh;
  background: #f8f9fa;
  padding-bottom: 70px;
}

.tab-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: white;
  display: flex;
  justify-content: space-around;
  align-items: center;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  z-index: 100;
}

.tab-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-decoration: none;
  color: #999;
  font-size: 12px;
  transition: color 0.2s;
  position: relative;
}

.tab-item.active {
  color: #ff6b9d;
}

.tab-item .icon {
  font-size: 22px;
  margin-bottom: 2px;
  position: relative;
}

.tab-item .icon.has-badge {
  animation: pulse 2s infinite;
}

.badge {
  position: absolute;
  top: -6px;
  right: -10px;
  background: #ff4757;
  color: white;
  font-size: 10px;
  min-width: 16px;
  height: 16px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 4px;
  font-weight: 500;
}

@keyframes pulse {
  0%,
  100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}
</style>
