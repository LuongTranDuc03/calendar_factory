<script setup>
defineProps({
  title: String,
  currentView: String
})
</script>

<template>
  <header class="h-[80px] flex items-center justify-between px-5 md:px-10 border-b border-borderColor bg-[#0B0F19]/50 backdrop-blur-[12px] z-10 relative">
    <div class="header-title flex-1">
      <!-- Tiêu đề đã được ẩn theo yêu cầu -->
    </div>
    
    <div class="flex items-center gap-4 flex-1 justify-end">
      <button class="w-10 h-10 rounded-full bg-bgPanel text-textSecondary flex items-center justify-center text-xl border border-borderColor transition-all hover:text-textPrimary hover:bg-bgHover hover:-translate-y-0.5">
        <i class='bx bx-bell'></i>
      </button>
    </div>
  </header>
</template>
