<script setup>
import { ref } from 'vue'

defineProps({
  member: Object
})

const emit = defineEmits(['close', 'confirm'])

const password = ref('')

const handleConfirm = () => {
  if (password.value !== '2003') {
    alert('Mật khẩu xác nhận không chính xác!')
    return
  }
  emit('confirm')
}
</script>

<template>
  <div class="fixed inset-0 z-50 flex items-center justify-center p-4 sm:p-6">
    <!-- Backdrop -->
    <div class="absolute inset-0 bg-black/80 backdrop-blur-md" @click="emit('close')"></div>
    
    <!-- Modal Content -->
    <div class="relative w-full max-w-md bg-[#0F172A] border border-borderColor rounded-2xl shadow-2xl overflow-hidden flex flex-col">
      <!-- Header -->
      <div class="p-6 border-b border-borderColor flex justify-between items-center bg-white/5">
        <h2 class="text-xl font-bold text-white flex items-center gap-3">
          <div class="w-10 h-10 rounded-xl bg-red-500/20 flex items-center justify-center text-red-400 shadow-lg border border-red-500/30">
            <i class='bx bx-error-circle text-2xl'></i>
          </div>
          Xác nhận xóa
        </h2>
        <button @click="emit('close')" class="text-textSecondary hover:text-white p-2 hover:bg-white/10 rounded-xl transition-colors">
          <i class='bx bx-x text-2xl'></i>
        </button>
      </div>
      
      <!-- Body -->
      <div class="p-6 space-y-4">
        <p class="text-textSecondary text-[0.95rem] leading-relaxed">
          Bạn có chắc chắn muốn xóa thành viên <strong class="text-white">{{ member?.name }}</strong> ({{ member?.id }}) không?
        </p>
        
        <!-- Password confirmation input -->
        <div class="flex flex-col gap-1.5">
          <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Mật khẩu xác nhận để xóa</label>
          <input 
            v-model="password" 
            type="password" 
            placeholder="Nhập mật khẩu..." 
            :class="['w-full bg-black/20 border rounded-xl px-4 py-2.5 text-textPrimary outline-none transition-colors', password && password !== '2003' ? 'border-red-500/50 focus:border-red-500' : 'border-borderColor focus:border-accentPrimary']" 
            @keydown.enter="handleConfirm"
          />
          <span v-if="password && password !== '2003'" class="text-red-400 text-[0.75rem] font-medium">Mật khẩu không chính xác!</span>
        </div>

        <p class="text-red-400 text-[0.8rem] flex items-center gap-1.5 font-medium pt-2">
          <i class='bx bx-info-circle text-base'></i> Hành động này không thể hoàn tác.
        </p>
      </div>

      <!-- Footer -->
      <div class="p-5 border-t border-borderColor bg-black/20 flex justify-end gap-3">
        <button @click="emit('close')" class="px-5 py-2.5 rounded-xl text-textSecondary font-medium border border-borderColor hover:text-white hover:bg-white/5 transition-colors">
          Hủy bỏ
        </button>
        <button 
          @click="handleConfirm" 
          :disabled="password !== '2003'"
          :class="['px-6 py-2.5 rounded-xl text-white font-semibold flex items-center gap-2 transition-all', password === '2003' ? 'bg-red-500 hover:bg-red-600 shadow-[0_4px_15px_rgba(239,68,68,0.3)] hover:-translate-y-0.5 hover:shadow-[0_6px_20px_rgba(239,68,68,0.4)] cursor-pointer' : 'bg-red-500/30 text-white/50 cursor-not-allowed']"
        >
          <i class='bx bx-trash text-lg'></i> Xóa
        </button>
      </div>
    </div>
  </div>
</template>
