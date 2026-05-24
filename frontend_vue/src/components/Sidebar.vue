<script setup>
defineProps({
  currentView: String,
  isOpen: {
    type: Boolean,
    default: true
  }
})
defineEmits(['change-view'])
</script>

<template>
  <aside :class="['bg-bgSidebar backdrop-blur-[12px] border-r border-borderColor flex flex-col transition-all duration-300 z-20 md:h-full shrink-0', isOpen ? 'w-full md:w-[260px]' : 'w-0 opacity-0 overflow-hidden border-none']">
    <!-- Logo Area -->
    <div class="h-[80px] flex items-center justify-center p-2.5 border-b border-borderColor">
      <img src="/logo/PTPM.png" alt="Lab Logo" class="h-full w-full object-contain scale-[4] drop-shadow-[0_0_8px_rgba(99,102,241,0.5)]" />
    </div>

    <!-- Navbar -->
    <nav class="flex-1 py-6 px-4 overflow-y-auto">
      <ul class="flex md:flex-col flex-row gap-2">
        <!-- Schedule Nav -->
        <li class="rounded-xl transition-all duration-300" :class="{ 'active-nav': currentView === 'schedule' }">
          <a href="#" @click.prevent="$emit('change-view', 'schedule')" 
             class="nav-link relative overflow-hidden flex items-center px-4 py-3 text-textSecondary no-underline rounded-xl font-medium transition-all duration-300 hover:text-textPrimary hover:bg-bgHover">
            <i class='bx bx-calendar text-2xl mr-4 transition-all duration-300'></i>
            <span>Lịch trình</span>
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
