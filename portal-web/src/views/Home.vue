<template>
  <div class="layout">
    <!-- 顶栏 -->
    <header class="header">
      <div class="title">
        <a href="javascript:;">
          <i class="layui-icon layui-icon-auz"></i>
          华夏云智能监控服务管理平台
        </a>
      </div>
      <div class="user-info" @click.stop="userMenuOpen = !userMenuOpen">
        <i class="layui-icon layui-icon-user"></i>
        当前用户：{{ userStore.nickname }}
        <i class="layui-icon layui-icon-triangle-d"></i>
        <ul v-show="userMenuOpen" class="user-dropdown">
          <li @click="openPassword">修改密码</li>
          <li @click="handleLogout">退出登录</li>
        </ul>
      </div>
    </header>

    <section class="section">
      <!-- 侧栏菜单 -->
      <aside class="aside" :class="{ 'aside-open': mobileMenuOpen }">
        <ul class="nav-tree">
          <li
            v-for="group in menuList"
            :key="group.id"
            class="nav-item"
            :class="{ opened: openedIds.includes(group.id) }"
          >
            <a class="nav-title" href="javascript:;" @click="toggleGroup(group.id)">
              <i class="layui-icon" :class="group.icon || 'layui-icon-app'"></i>
              <span>{{ group.name }}</span>
              <i class="layui-icon arrow layui-icon-down"></i>
            </a>
            <dl v-show="openedIds.includes(group.id)" class="nav-child">
              <dd
                v-for="child in group.children || []"
                :key="child.id"
                class="menu-item"
                :class="{ active: activeMenuId === child.id }"
                @click="selectMenu(group, child)"
              >
                <a href="javascript:;">
                  <i class="layui-icon" :class="child.icon || 'layui-icon-file'"></i>
                  {{ child.name }}
                </a>
              </dd>
            </dl>
            <div class="nav-divider"></div>
          </li>
        </ul>
        <div v-if="!menuList.length" class="empty-menu">暂无菜单权限</div>
      </aside>

      <div v-if="mobileMenuOpen" class="aside-mask" @click="mobileMenuOpen = false"></div>

      <!-- 主内容 -->
      <main class="main">
        <article class="p-tab">
          <ul class="tab-title">
            <li
              v-for="tab in tabs"
              :key="tab.id"
              :class="{ active: tab.id === activeMenuId }"
              @click="activateTab(tab)"
            >
              {{ tab.name }}
              <i
                class="layui-icon layui-icon-close"
                @click.stop="closeTab(tab.id)"
              ></i>
            </li>
          </ul>
        </article>

        <div class="content-panel">
          <template v-if="currentTab">
            <component
              :is="resolveMenuComponent(currentTab.url)"
              v-if="resolveMenuComponent(currentTab.url)"
              :key="currentTab.id"
            />
            <div v-else class="welcome">
              <h2>{{ currentTab.name }}</h2>
              <p>当前菜单路径：{{ currentTab.url || '无' }}</p>
              <p class="hint">该模块页面尚未迁移。</p>
            </div>
          </template>
          <div v-else class="welcome">
            <h2>欢迎使用</h2>
            <p>请从左侧菜单选择功能模块</p>
          </div>
        </div>
      </main>

      <button class="menu-btn" @click="mobileMenuOpen = true">
        <i class="layui-icon layui-icon-spread-left"></i>
      </button>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { resolveMenuComponent } from '@/utils/menu-map'

const router = useRouter()
const userStore = useUserStore()

const menuList = computed(() => userStore.menuList || [])
const openedIds = ref([])
const activeMenuId = ref(null)
const tabs = ref([])
const userMenuOpen = ref(false)
const mobileMenuOpen = ref(false)

const currentTab = computed(() => tabs.value.find((t) => t.id === activeMenuId.value) || null)

function toggleGroup(id) {
  const idx = openedIds.value.indexOf(id)
  if (idx >= 0) {
    openedIds.value.splice(idx, 1)
  } else {
    openedIds.value.push(id)
  }
}

function selectMenu(group, child) {
  if (!openedIds.value.includes(group.id)) {
    openedIds.value.push(group.id)
  }
  activeMenuId.value = child.id
  const exist = tabs.value.find((t) => t.id === child.id)
  if (exist) {
    Object.assign(exist, { ...child, fatherId: group.id })
  } else {
    tabs.value.push({ ...child, fatherId: group.id })
  }
  mobileMenuOpen.value = false
}

function activateTab(tab) {
  activeMenuId.value = tab.id
  if (tab.fatherId && !openedIds.value.includes(tab.fatherId)) {
    openedIds.value.push(tab.fatherId)
  }
}

function closeTab(id) {
  if (tabs.value.length === 1) {
    window.alert('最后一个窗口不可关闭')
    return
  }
  const index = tabs.value.findIndex((t) => t.id === id)
  if (index < 0) return
  const wasActive = activeMenuId.value === id
  tabs.value.splice(index, 1)
  if (wasActive) {
    const next = tabs.value[index] || tabs.value[index - 1]
    if (next) activateTab(next)
  }
}

function openPassword() {
  userMenuOpen.value = false
  const group = menuList.value.find((g) => (g.children || []).some((c) => c.url && c.url.includes('password')))
  const child = group?.children?.find((c) => c.url && c.url.includes('password'))
  if (group && child) {
    selectMenu(group, child)
  } else {
    window.alert('未配置修改密码菜单')
  }
}

async function handleLogout() {
  userMenuOpen.value = false
  if (!window.confirm('正在退出登录是否继续？')) return
  await userStore.logout()
  router.replace('/login')
}

function onDocClick() {
  userMenuOpen.value = false
}

onMounted(() => {
  document.addEventListener('click', onDocClick)
  const list = menuList.value
  if (list.length && list[0].children?.length) {
    openedIds.value = [list[0].id]
    selectMenu(list[0], list[0].children[0])
  }
})

onUnmounted(() => {
  document.removeEventListener('click', onDocClick)
})
</script>

<style scoped>
.layout {
  width: 100%;
  height: 100%;
  overflow: hidden;
  background: #f2f2f2;
}

/* ===== 顶栏（对齐原 common.css） ===== */
.header {
  height: 60px;
  background-color: #2f4056;
  display: flex;
  justify-content: space-between;
  padding: 0 15px;
  align-items: center;
  position: relative;
  z-index: 20;
}

.header .title {
  font-size: 20px;
  font-weight: 900;
  height: 100%;
  line-height: 60px;
}

.header .title .layui-icon {
  font-size: 20px;
}

.header .title a {
  color: #ddd;
  text-decoration: none;
}

.header .title a:hover {
  color: #fff;
}

.user-info {
  position: relative;
  cursor: pointer;
  height: 100%;
  line-height: 60px;
  color: #ddd;
  user-select: none;
}

.user-info:hover {
  color: #fff;
}

.user-dropdown {
  position: absolute;
  right: 0;
  top: 56px;
  min-width: 120px;
  background: #fff;
  border-radius: 2px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.18);
  list-style: none;
  padding: 6px 0;
  z-index: 50;
}

.user-dropdown li {
  line-height: 36px;
  padding: 0 16px;
  color: #333;
  font-size: 14px;
}

.user-dropdown li:hover {
  background: #f2f2f2;
  color: #009688;
}

/* ===== 主体布局 ===== */
.section {
  height: calc(100% - 60px);
  width: 100%;
  display: flex;
  position: relative;
}

.aside {
  width: 250px;
  height: 100%;
  background: #393d49;
  overflow-y: auto;
  flex-shrink: 0;
  transition: transform 0.35s;
}

.nav-tree {
  width: 100%;
  list-style: none;
  margin: 0;
  padding: 0;
}

.nav-item .nav-title {
  display: flex;
  align-items: center;
  height: 50px;
  padding: 0 20px;
  color: #fff;
  text-decoration: none;
  font-size: 14px;
  line-height: 50px;
}

.nav-item .nav-title:hover {
  background: rgba(0, 0, 0, 0.2);
}

.nav-item .nav-title > .layui-icon:first-child {
  margin-right: 8px;
  font-size: 16px;
}

.nav-item .nav-title > span {
  flex: 1;
}

.nav-item .arrow {
  font-size: 12px;
  transition: transform 0.25s;
  color: rgba(255, 255, 255, 0.7);
}

.nav-item.opened .arrow {
  transform: rotate(180deg);
}

.nav-child {
  background: rgba(0, 0, 0, 0.25);
  margin: 0;
  padding: 0;
}

.nav-child .menu-item a {
  display: block;
  height: 45px;
  line-height: 45px;
  padding-left: 35px;
  color: #fff;
  text-decoration: none;
  font-size: 14px;
}

.nav-child .menu-item a .layui-icon {
  margin-right: 6px;
  font-size: 14px;
}

.nav-child .menu-item:hover a {
  background: rgba(0, 0, 0, 0.15);
}

/* 选中项：对齐原 layui 青色高亮 */
.nav-child .menu-item.active a {
  background: #009688;
  color: #fff;
}

.nav-divider {
  height: 1px;
  background: rgba(255, 255, 255, 0.08);
  margin: 0;
}

.empty-menu {
  color: rgba(255, 255, 255, 0.55);
  padding: 24px 16px;
  font-size: 13px;
  text-align: center;
}

.main {
  flex: 1;
  min-width: 0;
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 0 15px;
  overflow: hidden;
  background: #f2f2f2;
}

/* ===== Tab 栏 ===== */
.p-tab {
  padding-top: 8px;
}

.tab-title {
  list-style: none;
  display: flex;
  flex-wrap: wrap;
  gap: 0;
  border-bottom: 1px solid #e2e2e2;
  margin: 0;
  padding: 0;
}

.tab-title li {
  position: relative;
  line-height: 36px;
  padding: 0 18px;
  min-width: 65px;
  text-align: center;
  cursor: pointer;
  color: #555;
  font-size: 14px;
  border: 1px solid transparent;
  border-bottom: none;
  margin-right: 2px;
  background: #fff;
}

.tab-title li.active {
  color: #009688;
  border-color: #e2e2e2;
  border-radius: 2px 2px 0 0;
  border-bottom: 1px solid #f2f2f2;
  margin-bottom: -1px;
}

.tab-title li .layui-icon-close {
  display: none;
  font-size: 12px;
  margin-left: 4px;
}

.tab-title li.active:hover .layui-icon-close,
.tab-title li:hover .layui-icon-close {
  display: inline-block;
}

.tab-title li .layui-icon-close:hover {
  font-weight: 900;
}

.content-panel {
  flex: 1;
  overflow: auto;
  background: #fff;
  border: 1px solid #e2e2e2;
  border-top: none;
  padding: 24px;
}

.welcome h2 {
  margin-bottom: 12px;
  color: #333;
  font-size: 20px;
}

.welcome p {
  color: #666;
  line-height: 1.8;
  font-size: 14px;
}

.welcome .hint {
  margin-top: 16px;
  color: #999;
}

/* 移动端菜单按钮 */
.menu-btn {
  display: none;
  position: fixed;
  left: 15px;
  bottom: 15px;
  z-index: 900;
  width: 48px;
  height: 48px;
  border: none;
  border-radius: 2px;
  background: #009688;
  color: #fff;
  font-size: 24px;
  cursor: pointer;
}

.aside-mask {
  display: none;
}

@media (max-width: 768px) {
  .aside {
    position: fixed;
    left: 0;
    top: 0;
    height: 100%;
    z-index: 1000;
    transform: translateX(-100%);
  }

  .aside.aside-open {
    transform: translateX(0);
  }

  .aside-mask {
    display: block;
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, 0.35);
    backdrop-filter: blur(3px);
    z-index: 990;
  }

  .menu-btn {
    display: block;
  }

  .header .title {
    font-size: 15px;
  }
}
</style>
