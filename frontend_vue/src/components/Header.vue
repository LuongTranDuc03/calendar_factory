<script setup>
defineProps({
  title: String,
  currentView: String
})
defineEmits(['add-action'])
</script>

<template>
  <header class="h-[80px] flex items-center justify-between px-5 md:px-10 border-b border-borderColor bg-[#0B0F19]/50 backdrop-blur-[12px] z-10">
    <div class="header-title">
      <h1 class="text-2xl font-semibold">{{ title }}</h1>
    </div>
    
    <div class="flex items-center gap-4">
      <button class="w-10 h-10 rounded-full bg-bgPanel text-textSecondary flex items-center justify-center text-xl border border-borderColor transition-all hover:text-textPrimary hover:bg-bgHover hover:-translate-y-0.5">
        <i class='bx bx-bell'></i>
      </button>
      
      <button @click="$emit('add-action')" class="flex items-center gap-2 py-2.5 px-5 rounded-xl bg-gradient text-white font-semibold text-[0.95rem] transition-all shadow-[0_4px_15px_rgba(99,102,241,0.3)] hover:-translate-y-0.5 hover:shadow-[0_6px_20px_rgba(99,102,241,0.4)]">
        <i :class="currentView?.startsWith('members') ? 'bx bx-user-plus' : 'bx bx-plus'"></i>
        <span>{{ currentView?.startsWith('members') ? 'Thêm thành viên' : 'Thêm lịch' }}</span>
      </button>
    </div>
  </header>
</template>
