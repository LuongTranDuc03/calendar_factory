<script setup>
import { ref, onMounted, computed } from 'vue'
import memberService from '../../services/memberService'

const props = defineProps({
  date: {
    type: String,
    required: true
  },
  shift: {
    type: Object,
    required: true
  },
  scheduledMembers: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['close', 'add-member', 'delete-member'])

const allMembers = ref([])
const loadingMembers = ref(true)
const selectedMemberId = ref('')

// Format display date (yyyy-MM-dd -> dd/MM/yyyy)
const formatDateDisplay = (isoDate) => {
  if (!isoDate) return ''
  const [y, m, d] = isoDate.split('-')
  return `${d}/${m}/${y}`
}

onMounted(async () => {
  try {
    const response = await memberService.getAllMembers()
    allMembers.value = response.data.filter(m => !m.status || m.status === 'Đang hoạt động')
  } catch (error) {
    console.error('Error fetching members:', error)
  } finally {
    loadingMembers.value = false
  }
})

// Filter out members already scheduled in this shift
const availableMembers = computed(() => {
  const scheduledIds = props.scheduledMembers.map(m => m.id)
  return allMembers.value.filter(m => !scheduledIds.includes(m.studentId))
})

const submitAddMember = () => {
  if (!selectedMemberId.value) {
    alert('Vui lòng chọn một thành viên!')
    return
  }
  emit('add-member', {
    memberId: parseInt(selectedMemberId.value),
    date: props.date,
    shiftId: props.shift.id
  })
  selectedMemberId.value = ''
}
</script>

<template>
  <div class="fixed inset-0 z-50 flex items-center justify-center p-4">
    <!-- Backdrop -->
    <div class="absolute inset-0 bg-black/80 backdrop-blur-md" @click="emit('close')"></div>

    <!-- Modal Content -->
    <div class="relative w-full max-w-lg bg-[#0F172A] border border-borderColor rounded-2xl shadow-2xl overflow-hidden flex flex-col max-h-[90vh]">
      <!-- Header -->
      <div class="p-5 border-b border-borderColor flex justify-between items-center bg-white/5">
        <div>
          <h2 class="text-lg font-bold text-white flex items-center gap-2">
            <i class='bx bx-calendar-event text-accentPrimary text-2xl'></i>
            Chi Tiết Ca Trực - {{ shift.name }}
          </h2>
          <p class="text-xs text-textSecondary mt-0.5">
            Thời gian: {{ shift.time }} | Ngày: {{ formatDateDisplay(date) }}
          </p>
        </div>
        <button @click="emit('close')" class="text-textSecondary hover:text-white p-1 hover:bg-white/10 rounded-lg transition-colors">
          <i class='bx bx-x text-2xl'></i>
        </button>
      </div>

      <!-- Body -->
      <div class="p-6 space-y-6 overflow-y-auto flex-1">
        <!-- Scheduled Members List -->
        <div>
          <h3 class="text-xs font-bold text-textSecondary uppercase tracking-wider mb-3">
            Thành viên đang trực ({{ scheduledMembers.length }})
          </h3>

          <div v-if="scheduledMembers.length === 0" class="text-center py-6 text-textSecondary/60 bg-black/10 rounded-xl border border-dashed border-borderColor">
            <i class='bx bx-user-x text-3xl mb-1.5 opacity-60'></i>
            <p class="text-sm">Chưa có thành viên nào đăng ký ca trực này.</p>
          </div>

          <div v-else class="space-y-3">
            <div v-for="member in scheduledMembers" :key="member.id" class="flex items-center justify-between p-3.5 bg-white/5 border border-white/10 rounded-xl hover:border-indigo-500/30 transition-colors">
              <div class="flex items-center gap-3">
                <div class="w-10 h-10 rounded-xl bg-indigo-500/10 border border-indigo-500/20 flex items-center justify-center text-indigo-300 font-bold text-base">
                  {{ member.name.charAt(0) }}
                </div>
                <div>
                  <div class="font-bold text-white text-sm flex items-center gap-2">
                    {{ member.name }}
                    <span class="px-1.5 py-0.5 rounded bg-indigo-500/20 text-indigo-300 text-[10px] font-medium border border-indigo-500/30">
                      {{ member.level }}
                    </span>
                  </div>
                  <div class="text-xs text-textSecondary flex items-center gap-2 mt-0.5">
                    <span>Mã SV: {{ member.id }}</span>
                    <span>•</span>
                    <span>Kỳ học: {{ member.semester || 'N/A' }}</span>
                  </div>
                </div>
              </div>

              <!-- Delete Action -->
              <button @click="emit('delete-member', member.scheduleId)" class="p-2 text-textSecondary hover:text-red-400 hover:bg-red-500/10 rounded-lg transition-colors cursor-pointer" title="Xóa khỏi ca trực">
                <i class='bx bx-trash text-lg'></i>
              </button>
            </div>
          </div>
        </div>

        <!-- Add Member Form -->
        <div class="pt-4 border-t border-borderColor">
          <h3 class="text-xs font-bold text-textSecondary uppercase tracking-wider mb-3">
            Thêm thành viên vào ca trực này
          </h3>

          <div class="flex items-center gap-3">
            <div class="relative flex-1">
              <select v-model="selectedMemberId" :disabled="loadingMembers || availableMembers.length === 0" class="w-full bg-black/20 border border-borderColor rounded-xl px-4 py-2.5 text-textPrimary outline-none focus:border-accentPrimary transition-colors appearance-none disabled:opacity-50">
                <option value="" disabled class="bg-[#1E293B]">
                  {{ loadingMembers ? 'Đang tải thành viên...' : (availableMembers.length === 0 ? 'Không còn thành viên khả dụng' : 'Chọn thành viên...') }}
                </option>
                <option v-for="m in availableMembers" :key="m.id" :value="m.id" class="bg-[#1E293B]">
                  {{ m.fullName }} ({{ m.studentId }}) - {{ m.level }}
                </option>
              </select>
              <i class='bx bx-chevron-down absolute right-4 top-1/2 -translate-y-1/2 text-textSecondary pointer-events-none'></i>
            </div>
            
            <button @click="submitAddMember" :disabled="!selectedMemberId" class="px-5 py-2.5 rounded-xl bg-gradient text-white font-semibold shadow-lg hover:-translate-y-0.5 transition-all disabled:opacity-50 disabled:hover:translate-y-0 disabled:cursor-not-allowed flex items-center gap-1.5 shrink-0 cursor-pointer">
              <i class='bx bx-plus text-lg'></i>
              <span>Thêm</span>
            </button>
          </div>
        </div>
      </div>
      
      <!-- Footer -->
      <div class="p-4 border-t border-borderColor bg-black/20 flex justify-end">
        <button @click="emit('close')" class="px-5 py-2 rounded-xl bg-white/5 border border-borderColor text-textSecondary hover:text-white hover:bg-white/10 font-semibold transition-colors cursor-pointer">
          Đóng
        </button>
      </div>
    </div>
  </div>
</template>
