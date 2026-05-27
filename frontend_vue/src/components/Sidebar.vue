<script setup>
defineProps({
  currentView: String,
  currentTheme: {
    type: String,
    default: 'dark'
  },
  isOpen: {
    type: Boolean,
    default: true
  }
})
const emit = defineEmits(['change-view', 'change-theme'])
</script>

<template>
  <aside :class="['bg-bgSidebar backdrop-blur-[12px] border-r border-borderColor flex flex-col transition-all duration-300 z-20 md:h-full shrink-0 overflow-x-hidden', isOpen ? 'w-full md:w-[245px]' : 'w-0 opacity-0 overflow-hidden border-none']">
    <!-- Logo Area -->
    <div class="h-[80px] flex items-center justify-center p-2.5 border-b border-borderColor overflow-hidden">
      <img src="/logo/PTPM.png" alt="Lab Logo" class="h-full w-full object-contain scale-[4] drop-shadow-[0_0_8px_rgba(99,102,241,0.5)]" />
    </div>

    <!-- Navbar -->
    <nav class="flex-1 py-6 px-4 overflow-y-auto">
      <ul class="flex md:flex-col flex-row gap-2">
        <!-- General Schedule Nav -->
        <li class="rounded-xl transition-all duration-300" :class="{ 'active-nav': currentView === 'schedule-general' }">
          <a href="#" @click.prevent="$emit('change-view', 'schedule-general')" 
             class="nav-link relative overflow-hidden flex items-center px-4 py-3 text-textSecondary no-underline rounded-xl font-medium transition-all duration-300 hover:text-textPrimary hover:bg-bgHover">
            <i class='bx bx-calendar text-2xl mr-4 transition-all duration-300'></i>
            <span>Lịch lên Lab</span>
          </a>
        </li>
        <!-- My Schedule Nav -->
        <li class="rounded-xl transition-all duration-300" :class="{ 'active-nav': currentView === 'schedule-mine' }">
          <a href="#" @click.prevent="$emit('change-view', 'schedule-mine')" 
             class="nav-link relative overflow-hidden flex items-center px-4 py-3 text-textSecondary no-underline rounded-xl font-medium transition-all duration-300 hover:text-textPrimary hover:bg-bgHover">
            <i class='bx bx-user-pin text-2xl mr-4 transition-all duration-300'></i>
            <span>Lịch của tôi</span>
          </a>
        </li>
        <!-- Active Members Nav -->
        <li class="rounded-xl transition-all duration-300" :class="{ 'active-nav': currentView === 'members-active' }">
          <a href="#" @click.prevent="$emit('change-view', 'members-active')" 
             class="nav-link relative overflow-hidden flex items-center px-4 py-3 text-textSecondary no-underline rounded-xl font-medium transition-all duration-300 hover:text-textPrimary hover:bg-bgHover">
            <i class='bx bx-user text-2xl mr-4 transition-all duration-300'></i>
            <span>Thành viên hiện tại</span>
          </a>
        </li>
        <!-- Alumni Members Nav -->
        <li class="rounded-xl transition-all duration-300" :class="{ 'active-nav': currentView === 'members-alumni' }">
          <a href="#" @click.prevent="$emit('change-view', 'members-alumni')" 
             class="nav-link relative overflow-hidden flex items-center px-4 py-3 text-textSecondary no-underline rounded-xl font-medium transition-all duration-300 hover:text-textPrimary hover:bg-bgHover">
            <i class='bx bx-history text-2xl mr-4 transition-all duration-300'></i>
            <span>Cựu thành viên</span>
          </a>
        </li>
      </ul>
    </nav>
    <!-- Semester Badge (Sidebar Bottom) -->
    <div class="hidden md:flex flex-col items-center justify-center py-4 px-5 border-t border-borderColor mt-auto">
      <div class="flex flex-col items-center bg-gradient-to-br from-emerald-500/10 to-green-500/10 border border-emerald-500/20 rounded-xl py-2 px-6 shadow-[0_0_15px_rgba(16,185,129,0.1)] w-full text-center">
        <div class="flex items-center gap-2 mb-0.5">
          <i class='bx bxs-sun text-yellow-400 text-sm'></i>
          <span class="text-white font-bold tracking-wide text-sm">Summer 2026</span>
        </div>
        <span class="text-emerald-400 font-semibold text-xs tracking-wider">Block 1</span>
      </div>
    </div>
    
    <!-- Theme Switcher Row -->
    <div class="hidden md:flex px-5 py-3 border-t border-borderColor items-center justify-between">
      <span class="text-xs font-semibold uppercase tracking-wider text-textSecondary">Giao diện</span>
      <div class="flex items-center gap-1 bg-white/5 border border-borderColor rounded-xl p-0.5">
        <button 
          @click="emit('change-theme', 'dark')" 
          :class="['w-7 h-7 flex items-center justify-center rounded-lg transition-all cursor-pointer', currentTheme === 'dark' ? 'bg-indigo-500/20 text-indigo-400 border border-indigo-500/30' : 'text-textSecondary hover:text-white']"
          title="Giao diện Tối"
        >
          <i class='bx bx-moon text-base'></i>
        </button>
        <button 
          @click="emit('change-theme', 'light')" 
          :class="['w-7 h-7 flex items-center justify-center rounded-lg transition-all cursor-pointer', currentTheme === 'light' ? 'bg-indigo-500/20 text-indigo-400 border border-indigo-500/30' : 'text-textSecondary hover:text-white']"
          title="Giao diện Sáng"
        >
          <i class='bx bx-sun text-base'></i>
        </button>
      </div>
    </div>

    <!-- Sidebar Footer -->
    <div class="hidden md:block p-5 border-t border-borderColor">
      <div class="flex items-center gap-3 p-2 rounded-xl bg-white/5 cursor-pointer transition-colors hover:bg-white/10">
        <div class="w-9 h-9 rounded-full bg-gradient flex items-center justify-center text-lg">
          <i class='bx bx-user'></i>
        </div>
        <span class="font-semibold text-[0.95rem]">Quản trị viên</span>
      </div>
    </div>
  </aside>
</template>

<style scoped>
/* Active State */
.active-nav .nav-link {
  background: rgba(99, 102, 241, 0.1);
  color: #6366F1;
  border: 1px solid rgba(99, 102, 241, 0.2);
}

.active-nav .nav-link i {
  color: #6366F1;
}

/* Active State Indicator line */
.active-nav .nav-link::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 24px;
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  border-radius: 0 4px 4px 0;
}

.nav-link:hover i {
  transform: scale(1.1);
  color: #6366F1;
}
</style>
