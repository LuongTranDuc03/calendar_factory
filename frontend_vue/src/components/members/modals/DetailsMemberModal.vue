<script setup>
defineProps({
  member: Object
})

const emit = defineEmits(['close'])

const getBadgeClass = (level) => {
  if (!level) return 'bg-gray-400/20 text-gray-400 border border-gray-400/30'
  const l = level.toLowerCase()
  if (l.includes('lv 1')) return 'bg-slate-400/20 text-slate-400 border border-slate-400/30'
  if (l.includes('lv 2')) return 'bg-sky-400/20 text-sky-400 border border-sky-400/30'
  if (l.includes('lv 3')) return 'bg-purple-400/20 text-purple-400 border border-purple-400/30'
  if (l.includes('chính thức')) return 'bg-yellow-400/20 text-yellow-400 border border-yellow-400/30'
  return 'bg-gray-400/20 text-gray-400 border border-gray-400/30'
}
</script>

<template>
  <div class="fixed inset-0 z-50 flex items-center justify-center p-4 sm:p-6">
    <!-- Backdrop -->
    <div class="absolute inset-0 bg-black/60 backdrop-blur-sm" @click="emit('close')"></div>
    
    <!-- Modal Content -->
    <div class="relative w-full max-w-2xl bg-bgSidebar border border-borderColor rounded-2xl shadow-2xl overflow-hidden flex flex-col max-h-full">
      <!-- Header -->
      <div class="p-6 border-b border-borderColor flex justify-between items-center bg-white/5">
        <h2 class="text-xl font-bold text-white flex items-center gap-2">
          <i class='bx bx-id-card text-accentPrimary text-2xl'></i>
          Hồ sơ Sinh viên
        </h2>
        <button @click="emit('close')" class="text-textSecondary hover:text-white p-1 rounded-lg transition-colors">
          <i class='bx bx-x text-2xl'></i>
        </button>
      </div>
      
      <!-- Body -->
      <div class="p-6 overflow-y-auto">
        <div class="flex items-start gap-6 mb-8">
          <div class="w-24 h-24 rounded-full bg-gradient flex items-center justify-center text-4xl text-white font-bold shadow-lg shrink-0">
            {{ member.name.charAt(0) }}
          </div>
          <div>
            <h3 class="text-2xl font-bold text-white mb-1">{{ member.name }}</h3>
            <p class="text-accentPrimary font-medium mb-3">{{ member.id }} &bull; {{ member.role }}</p>
            <div class="flex gap-2">
              <span :class="['px-3 py-1 rounded-full text-[0.75rem] font-bold uppercase tracking-wider inline-block', getBadgeClass(member.level)]">
                {{ member.level }}
              </span>
              <span v-if="member.position" class="px-3 py-1 rounded-full text-[0.75rem] font-bold uppercase tracking-wider inline-block bg-teal-400/20 text-teal-400 border border-teal-400/30">
                {{ member.position }}
              </span>
            </div>
          </div>
        </div>

        <div class="grid grid-cols-1 sm:grid-cols-2 gap-6">
          <div class="bg-black/20 p-4 rounded-xl border border-borderColor">
            <p class="text-textSecondary text-xs uppercase tracking-wider mb-1">Liên hệ</p>
            <div class="flex items-center gap-2 mb-2">
              <i class='bx bx-envelope text-textSecondary'></i>
              <span class="text-[0.95rem] text-white">{{ member.email }}</span>
            </div>
            <div class="flex items-center gap-2">
              <i class='bx bx-phone text-textSecondary'></i>
              <span class="text-[0.95rem] text-white">{{ member.phone }}</span>
            </div>
          </div>

          <div class="bg-black/20 p-4 rounded-xl border border-borderColor">
            <p class="text-textSecondary text-xs uppercase tracking-wider mb-1">Học vấn</p>
            <div class="flex items-center justify-between mb-2">
              <span class="text-textSecondary">Chuyên ngành:</span>
              <span class="font-medium text-white">{{ member.major }}</span>
            </div>
            <div class="flex items-center justify-between mb-2">
              <span class="text-textSecondary">Kỳ học:</span>
              <span class="font-medium text-white">{{ member.semester }}</span>
            </div>
            <div class="flex items-center justify-between">
              <span class="text-textSecondary">GPA:</span>
              <span class="font-bold text-accentPrimary">{{ member.gpa }}</span>
            </div>
          </div>

          <div class="bg-black/20 p-4 rounded-xl border border-borderColor sm:col-span-2">
            <p class="text-textSecondary text-xs uppercase tracking-wider mb-1">Nơi ở</p>
            <div class="flex items-start gap-2 mb-2">
              <i class='bx bx-map-pin text-textSecondary mt-1'></i>
              <span class="text-[0.95rem] text-white">Hiện tại: {{ member.address }}</span>
            </div>
            <div class="flex items-start gap-2">
              <i class='bx bx-home-alt text-textSecondary mt-1'></i>
              <span class="text-[0.95rem] text-white">Quê quán: {{ member.hometown }}</span>
            </div>
          </div>

          <div class="bg-black/20 p-4 rounded-xl border border-borderColor sm:col-span-2">
            <p class="text-textSecondary text-xs uppercase tracking-wider mb-2">Dự án đã thực hiện</p>
            <div v-if="member.projects && member.projects.length > 0" class="flex flex-wrap gap-2">
              <span v-for="project in member.projects" :key="project" class="px-3 py-1.5 bg-accentPrimary/20 text-accentPrimary border border-accentPrimary/30 rounded-lg text-sm font-medium">
                <i class='bx bx-folder-open mr-1'></i> {{ project }}
              </span>
            </div>
            <div v-else class="text-textSecondary text-sm italic">
              Chưa có dự án nào được cập nhật.
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
