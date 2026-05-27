<script setup>
import { ref, onMounted } from 'vue'
import Sidebar from './components/Sidebar.vue'
import Schedule from './views/Schedule.vue'
import Members from './views/Members.vue'

const currentView = ref('schedule-general')
const pageTitle = ref('Lịch lên Lab')
const isSidebarOpen = ref(true)
const savedTheme = localStorage.getItem('theme')
const initialTheme = (savedTheme === 'light') ? 'light' : 'dark'
const currentTheme = ref(initialTheme)

const toggleSidebar = () => {
  isSidebarOpen.value = !isSidebarOpen.value
}

const setView = (view) => {
  currentView.value = view
  if (view === 'schedule-general') {
    pageTitle.value = 'Lịch lên Lab'
  } else if (view === 'schedule-mine') {
    pageTitle.value = 'Lịch của tôi'
  } else if (view === 'members-active') {
    pageTitle.value = 'Thành viên hiện tại'
  } else if (view === 'members-alumni') {
    pageTitle.value = 'Cựu thành viên'
  }
}

const setTheme = (theme) => {
  const finalTheme = theme === 'light' ? 'light' : 'dark'
  currentTheme.value = finalTheme
  localStorage.setItem('theme', finalTheme)
  const root = document.documentElement
  root.classList.remove('theme-dark', 'theme-neutral', 'theme-light')
  root.classList.add(`theme-${finalTheme}`)
}

onMounted(() => {
  setTheme(currentTheme.value)
})
</script>

<template>
  <div class="flex h-screen w-screen flex-col md:flex-row text-textPrimary relative overflow-hidden bg-bgMain">
    <Sidebar :currentView="currentView" :currentTheme="currentTheme" :isOpen="isSidebarOpen" @change-view="setView" @change-theme="setTheme" />
    
    <!-- Toggle Button (Desktop) -->
    <button @click="toggleSidebar" 
            class="hidden md:flex absolute top-1/2 -translate-y-1/2 z-30 items-center justify-center w-7 h-7 bg-[#1E293B] border border-borderColor rounded-full text-textSecondary hover:text-accentPrimary hover:bg-white/5 transition-all duration-300 shadow-[0_0_10px_rgba(0,0,0,0.3)]"
            :style="{ left: isSidebarOpen ? '230px' : '10px' }">
      <i class='bx text-xl transition-transform duration-300' :class="isSidebarOpen ? 'bx-chevron-left' : 'bx-chevron-right'"></i>
    </button>
    
    <main class="flex-1 flex flex-col h-full overflow-hidden transition-all duration-300">
      <div class="flex-1 px-6 py-4 md:px-10 md:py-6 overflow-y-auto relative">
        <transition name="fade" mode="out-in">
          <Schedule v-if="currentView.startsWith('schedule')" :scheduleType="currentView" />
          <Members v-else-if="currentView.startsWith('members')" :memberType="currentView" />
        </transition>
      </div>
    </main>
  </div>
</template>

<style>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.15s ease, transform 0.15s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(10px);
}
</style>
