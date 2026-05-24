<template>
  <div>
    <div class="glass-panel p-8 mb-8 relative overflow-hidden bg-gradient-to-br from-indigo-500/20 to-purple-500/10 border-indigo-500/30">
      <div class="absolute -top-12 -right-12 w-48 h-48 bg-gradient opacity-30 blur-[80px] rounded-full pointer-events-none"></div>
      <h2 class="text-3xl font-semibold mb-2 relative">Chào mừng đến với hệ thống quản lý Lab</h2>
      <p class="text-textSecondary text-lg relative">Chọn một mục bên menu trái để bắt đầu quản lý lịch trình hoặc thành viên.</p>
    </div>
    
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
      <div class="glass-panel p-6 flex items-center gap-5 transition-all hover:-translate-y-1 hover:shadow-[0_10px_40px_rgba(0,0,0,0.5)] hover:border-indigo-500/30">
        <div class="w-12 h-12 rounded-xl bg-indigo-500/15 text-accentPrimary flex items-center justify-center text-3xl">
          <i class='bx bx-time-five'></i>
        </div>
        <div>
          <h3 class="text-sm text-textSecondary font-medium mb-1">Lịch hôm nay</h3>
          <p class="text-3xl font-bold">5</p>
        </div>
      </div>
      
      <div class="glass-panel p-6 flex items-center gap-5 transition-all hover:-translate-y-1 hover:shadow-[0_10px_40px_rgba(0,0,0,0.5)] hover:border-indigo-500/30">
        <div class="w-12 h-12 rounded-xl bg-indigo-500/15 text-accentPrimary flex items-center justify-center text-3xl">
          <i class='bx bxs-user-check'></i>
        </div>
        <div>
          <h3 class="text-sm text-textSecondary font-medium mb-1">Đang ở Lab</h3>
          <p class="text-3xl font-bold">12</p>
        </div>
      </div>
    </div>
  </div>
</template>
