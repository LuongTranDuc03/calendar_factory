<script setup>
import { ref } from 'vue'
import Sidebar from './components/Sidebar.vue'
import Header from './components/Header.vue'
import Schedule from './views/Schedule.vue'
import Members from './views/Members.vue'

const currentView = ref('schedule')
const pageTitle = ref('Lịch trình lên Lab')
const isSidebarOpen = ref(true)
const membersView = ref(null)

const toggleSidebar = () => {
  isSidebarOpen.value = !isSidebarOpen.value
}

const setView = (view) => {
  currentView.value = view
  if (view === 'schedule') {
    pageTitle.value = 'Lịch trình lên Lab'
  } else if (view === 'members-active') {
    pageTitle.value = 'Thành viên hiện tại'
  } else if (view === 'members-alumni') {
    pageTitle.value = 'Cựu thành viên'
  }
}

const handleAddAction = () => {
  if (currentView.value.startsWith('members') && membersView.value) {
    membersView.value.openAddModal()
  }
}
</script>

<template>
  <div class="flex h-screen w-screen flex-col md:flex-row text-[#F8FAFC] relative overflow-hidden bg-[#0F172A]">
    <Sidebar :currentView="currentView" :isOpen="isSidebarOpen" @change-view="setView" />
    
    <!-- Toggle Button (Desktop) -->
    <button @click="toggleSidebar" 
            class="hidden md:flex absolute top-[66px] z-30 items-center justify-center w-7 h-7 bg-[#1E293B] border border-borderColor rounded-full text-textSecondary hover:text-accentPrimary hover:bg-white/5 transition-all duration-300 shadow-[0_0_10px_rgba(0,0,0,0.3)]"
            :style="{ left: isSidebarOpen ? '246px' : '16px' }">
      <i class='bx text-xl transition-transform duration-300' :class="isSidebarOpen ? 'bx-chevron-left' : 'bx-chevron-right'"></i>
    </button>
    
    <main class="flex-1 flex flex-col h-full overflow-hidden transition-all duration-300">
      <Header :title="pageTitle" :currentView="currentView" @add-action="handleAddAction" />
      
      <div class="flex-1 p-6 md:p-10 overflow-y-auto relative">
        <transition name="fade" mode="out-in">
          <Schedule v-if="currentView === 'schedule'" />
          <Members v-else-if="currentView.startsWith('members')" ref="membersView" :memberType="currentView" />
        </transition>
      </div>
    </main>
  </div>
</template>

<style>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(10px);
}
</style>
