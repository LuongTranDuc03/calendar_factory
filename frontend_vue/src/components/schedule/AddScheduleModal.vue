<script setup>
import { ref, onMounted, watch } from 'vue'
import memberService from '../../services/memberService'

const props = defineProps({
  shifts: {
    type: Array,
    required: true
  },
  preselectedDate: String,
  preselectedShiftId: [Number, String]
})

const emit = defineEmits(['close', 'submit'])

const members = ref([])
const loadingMembers = ref(true)

const displayStartDate = ref('')
const displayEndDate = ref('')
const nativeStartDateInput = ref(null)
const nativeEndDateInput = ref(null)

const isRecurring = ref(false)
const selectedDays = ref([])
const selectedShiftIds = ref([])

const weekdays = [
  { label: 'T2', value: 1 },
  { label: 'T3', value: 2 },
  { label: 'T4', value: 3 },
  { label: 'T5', value: 4 },
  { label: 'T6', value: 5 },
  { label: 'T7', value: 6 },
  { label: 'CN', value: 0 }
]

const scheduleData = ref({
  memberId: '',
  shiftId: props.preselectedShiftId || ''
})

onMounted(async () => {
  try {
    const response = await memberService.getAllMembers()
    // Filter only active members if status exists
    members.value = response.data.filter(m => !m.status || m.status === 'Đang hoạt động')
  } catch (error) {
    console.error('Error fetching members for schedule:', error)
  } finally {
    loadingMembers.value = false
  }

  // Format initial date
  const dateToFormat = props.preselectedDate || new Date().toISOString().split('T')[0]
  const [y, m, d] = dateToFormat.split('-')
  displayStartDate.value = `${d}/${m}/${y}`

  // Pre-fill shifts
  if (props.preselectedShiftId) {
    selectedShiftIds.value = [parseInt(props.preselectedShiftId)]
  }
})

// Sync between single select and multi-select shift list when isRecurring toggles
watch(isRecurring, (newVal) => {
  if (newVal) {
    if (scheduleData.value.shiftId) {
      selectedShiftIds.value = [parseInt(scheduleData.value.shiftId)]
    }
  } else {
    if (selectedShiftIds.value.length > 0) {
      scheduleData.value.shiftId = selectedShiftIds.value[0]
    }
  }
})

const onNativeStartDateChange = (event) => {
  const val = event.target.value
  if (val) {
    const [y, m, d] = val.split('-')
    displayStartDate.value = `${d}/${m}/${y}`
  }
}

const triggerNativeStartDatePicker = () => {
  if (nativeStartDateInput.value) {
    try {
      nativeStartDateInput.value.showPicker()
    } catch (e) {
      nativeStartDateInput.value.click()
    }
  }
}

const onNativeEndDateChange = (event) => {
  const val = event.target.value
  if (val) {
    const [y, m, d] = val.split('-')
    displayEndDate.value = `${d}/${m}/${y}`
  }
}

const triggerNativeEndDatePicker = () => {
  if (nativeEndDateInput.value) {
    try {
      nativeEndDateInput.value.showPicker()
    } catch (e) {
      nativeEndDateInput.value.click()
    }
  }
}

const toggleDay = (day) => {
  const idx = selectedDays.value.indexOf(day)
  if (idx > -1) {
    selectedDays.value.splice(idx, 1)
  } else {
    selectedDays.value.push(day)
  }
}

const toggleShift = (shiftId) => {
  const idx = selectedShiftIds.value.indexOf(shiftId)
  if (idx > -1) {
    selectedShiftIds.value.splice(idx, 1)
  } else {
    selectedShiftIds.value.push(shiftId)
  }
}

const generateRecurringDates = (startStr, endStr, daysOfWeek) => {
  const dates = []
  const start = new Date(startStr)
  const end = new Date(endStr)
  
  if (isNaN(start.getTime()) || isNaN(end.getTime()) || start > end) {
    return []
  }

  let current = new Date(start)
  while (current <= end) {
    const day = current.getDay() // 0 = CN, 1 = T2...
    if (daysOfWeek.includes(day)) {
      const y = current.getFullYear()
      const m = String(current.getMonth() + 1).padStart(2, '0')
      const d = String(current.getDate()).padStart(2, '0')
      dates.push(`${y}-${m}-${d}`)
    }
    current.setDate(current.getDate() + 1)
  }
  return dates
}

const parseDisplayDateToIso = (dateStr) => {
  if (!dateStr) return ''
  const parts = dateStr.split('/')
  if (parts.length === 3) {
    const d = parts[0].padStart(2, '0')
    const m = parts[1].padStart(2, '0')
    const y = parts[2]
    if (d.length === 2 && m.length === 2 && y.length === 4) {
      return `${y}-${m}-${d}`
    }
  }
  return ''
}

const submit = () => {
  if (!scheduleData.value.memberId) {
    alert('Vui lòng chọn thành viên trực!')
    return
  }

  if (isRecurring.value) {
    const startIso = parseDisplayDateToIso(displayStartDate.value)
    const endIso = parseDisplayDateToIso(displayEndDate.value)

    if (!startIso || !endIso) {
      alert('Vui lòng điền đầy đủ ngày bắt đầu và ngày kết thúc!')
      return
    }

    if (new Date(startIso) > new Date(endIso)) {
      alert('Ngày bắt đầu không được lớn hơn ngày kết thúc!')
      return
    }

    if (selectedDays.value.length === 0) {
      alert('Vui lòng chọn ít nhất một thứ trong tuần để lặp lại!')
      return
    }

    if (selectedShiftIds.value.length === 0) {
      alert('Vui lòng chọn ít nhất một ca trực!')
      return
    }

    const generatedDates = generateRecurringDates(startIso, endIso, selectedDays.value)
    if (generatedDates.length === 0) {
      alert('Không tìm thấy ngày trực nào khớp với các thứ đã chọn trong khoảng thời gian này!')
      return
    }

    emit('submit', {
      memberId: parseInt(scheduleData.value.memberId),
      isRecurring: true,
      dates: generatedDates,
      shiftIds: selectedShiftIds.value
    })
  } else {
    if (!scheduleData.value.shiftId) {
      alert('Vui lòng chọn ca trực!')
      return
    }
    const isoDate = parseDisplayDateToIso(displayStartDate.value)
    if (!isoDate) {
      alert('Vui lòng nhập ngày trực hợp lệ!')
      return
    }
    emit('submit', {
      memberId: parseInt(scheduleData.value.memberId),
      shiftId: parseInt(scheduleData.value.shiftId),
      isRecurring: false,
      date: isoDate
    })
  }
}
</script>

<template>
  <div class="fixed inset-0 z-50 flex items-center justify-center p-4">
    <!-- Backdrop -->
    <div class="absolute inset-0 bg-black/80 backdrop-blur-md" @click="emit('close')"></div>
    
    <!-- Modal Content -->
    <div class="relative w-full max-w-md bg-[#0F172A] border border-borderColor rounded-2xl shadow-2xl overflow-hidden flex flex-col max-h-full">
      <!-- Header -->
      <div class="p-5 border-b border-borderColor flex justify-between items-center bg-white/5">
        <h2 class="text-lg font-bold text-white flex items-center gap-2">
          <i class='bx bx-calendar-plus text-accentPrimary text-2xl'></i>
          Thêm Lịch Trực Mới
        </h2>
        <button @click="emit('close')" class="text-textSecondary hover:text-white p-1 hover:bg-white/10 rounded-lg transition-colors">
          <i class='bx bx-x text-2xl'></i>
        </button>
      </div>
      
      <!-- Body -->
      <div class="p-6 space-y-4 overflow-y-auto max-h-[70vh]">
        <!-- Thành viên -->
        <div class="flex flex-col gap-1.5">
          <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Thành viên trực</label>
          <div class="relative">
            <select v-model="scheduleData.memberId" class="w-full bg-black/20 border border-borderColor rounded-xl px-4 py-2.5 text-textPrimary outline-none focus:border-accentPrimary transition-colors appearance-none">
              <option value="" disabled class="bg-[#1E293B]">Chọn thành viên...</option>
              <option v-for="member in members" :key="member.id" :value="member.id" class="bg-[#1E293B]">
                {{ member.fullName }} ({{ member.studentId }})
              </option>
            </select>
            <i class='bx bx-chevron-down absolute right-4 top-1/2 -translate-y-1/2 text-textSecondary pointer-events-none'></i>
          </div>
          <p v-if="loadingMembers" class="text-xs text-indigo-400 mt-1 flex items-center gap-1">
            <i class='bx bx-loader-alt bx-spin'></i> Đang tải danh sách thành viên...
          </p>
        </div>

        <!-- Ca trực (Chế độ Đơn) -->
        <div v-if="!isRecurring" class="flex flex-col gap-1.5">
          <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Ca trực</label>
          <div class="relative">
            <select v-model="scheduleData.shiftId" class="w-full bg-black/20 border border-borderColor rounded-xl px-4 py-2.5 text-textPrimary outline-none focus:border-accentPrimary transition-colors appearance-none">
              <option value="" disabled class="bg-[#1E293B]">Chọn ca trực...</option>
              <option v-for="shift in shifts" :key="shift.id" :value="shift.id" class="bg-[#1E293B]">
                {{ shift.name }} ({{ shift.startTime }} - {{ shift.endTime }})
              </option>
            </select>
            <i class='bx bx-chevron-down absolute right-4 top-1/2 -translate-y-1/2 text-textSecondary pointer-events-none'></i>
          </div>
        </div>

        <!-- Ca trực (Chế độ Lặp lại) -->
        <div v-else class="flex flex-col gap-2">
          <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Ca trực áp dụng</label>
          <div class="grid grid-cols-2 gap-2 animate-fade">
            <button 
              v-for="shift in shifts" 
              :key="shift.id"
              type="button"
              @click="toggleShift(shift.id)"
              :class="[
                'py-2 px-3 text-xs font-bold rounded-lg border transition-all text-left flex flex-col justify-center gap-0.5 cursor-pointer select-none',
                selectedShiftIds.includes(shift.id)
                  ? 'bg-accentPrimary/20 text-white border-accentPrimary shadow-[0_0_10px_rgba(99,102,241,0.2)]'
                  : 'bg-black/20 text-textSecondary border-borderColor hover:text-white hover:bg-white/5'
              ]"
            >
              <span class="font-bold">{{ shift.name }}</span>
              <span class="text-[0.65rem] font-normal opacity-85">{{ shift.time }}</span>
            </button>
          </div>
        </div>

        <!-- Tùy chọn lặp lại -->
        <div class="flex items-center gap-2.5 py-1.5 select-none border-t border-b border-borderColor">
          <input 
            type="checkbox" 
            id="recurring-checkbox" 
            v-model="isRecurring"
            class="w-4 h-4 rounded border-borderColor text-accentPrimary focus:ring-accentPrimary bg-black/20 cursor-pointer"
          />
          <label for="recurring-checkbox" class="text-sm font-semibold text-textPrimary hover:text-white cursor-pointer transition-colors">
            Lặp lại lịch trực (Tùy chỉnh)
          </label>
        </div>

        <!-- Ngày trực (Chế độ Đơn) -->
        <div v-if="!isRecurring" class="flex flex-col gap-1.5">
          <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Ngày trực</label>
          <div class="relative flex items-center">
            <input 
              type="text" 
              v-model="displayStartDate" 
              placeholder="dd/MM/yyyy"
              class="w-full bg-black/20 border border-borderColor rounded-xl pl-4 pr-12 py-2.5 text-textPrimary outline-none focus:border-accentPrimary transition-colors"
            />
            <input 
              type="date" 
              ref="nativeStartDateInput"
              @change="onNativeStartDateChange"
              class="absolute opacity-0 pointer-events-none w-0 h-0"
            />
            <button 
              type="button"
              @click="triggerNativeStartDatePicker"
              class="absolute right-3 p-1.5 text-textSecondary hover:text-white transition-colors hover:bg-white/5 rounded-lg cursor-pointer"
            >
              <i class='bx bx-calendar text-xl'></i>
            </button>
          </div>
        </div>

        <!-- Ngày trực (Chế độ Lặp lại) -->
        <div v-else class="space-y-4">
          <div class="grid grid-cols-2 gap-4">
            <!-- Ngày bắt đầu -->
            <div class="flex flex-col gap-1.5">
              <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Ngày bắt đầu</label>
              <div class="relative flex items-center">
                <input 
                  type="text" 
                  v-model="displayStartDate" 
                  placeholder="dd/MM/yyyy"
                  class="w-full bg-black/20 border border-borderColor rounded-xl pl-4 pr-12 py-2.5 text-textPrimary outline-none focus:border-accentPrimary transition-colors text-sm"
                />
                <input 
                  type="date" 
                  ref="nativeStartDateInput"
                  @change="onNativeStartDateChange"
                  class="absolute opacity-0 pointer-events-none w-0 h-0"
                />
                <button 
                  type="button"
                  @click="triggerNativeStartDatePicker"
                  class="absolute right-3 p-1.5 text-textSecondary hover:text-white transition-colors hover:bg-white/5 rounded-lg cursor-pointer"
                >
                  <i class='bx bx-calendar text-lg'></i>
                </button>
              </div>
            </div>

            <!-- Ngày kết thúc -->
            <div class="flex flex-col gap-1.5">
              <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Ngày kết thúc</label>
              <div class="relative flex items-center">
                <input 
                  type="text" 
                  v-model="displayEndDate" 
                  placeholder="dd/MM/yyyy"
                  class="w-full bg-black/20 border border-borderColor rounded-xl pl-4 pr-12 py-2.5 text-textPrimary outline-none focus:border-accentPrimary transition-colors text-sm"
                />
                <input 
                  type="date" 
                  ref="nativeEndDateInput"
                  @change="onNativeEndDateChange"
                  class="absolute opacity-0 pointer-events-none w-0 h-0"
                />
                <button 
                  type="button"
                  @click="triggerNativeEndDatePicker"
                  class="absolute right-3 p-1.5 text-textSecondary hover:text-white transition-colors hover:bg-white/5 rounded-lg cursor-pointer"
                >
                  <i class='bx bx-calendar text-lg'></i>
                </button>
              </div>
            </div>
          </div>

          <!-- Chọn thứ lặp lại -->
          <div class="flex flex-col gap-2">
            <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Hàng tuần vào thứ</label>
            <div class="flex flex-wrap gap-2">
              <button 
                v-for="day in weekdays" 
                :key="day.value"
                type="button"
                @click="toggleDay(day.value)"
                :class="[
                  'flex-1 min-w-[40px] py-2 text-xs font-bold rounded-lg border transition-all text-center select-none cursor-pointer',
                  selectedDays.includes(day.value) 
                    ? 'bg-accentPrimary/20 text-white border-accentPrimary shadow-[0_0_10px_rgba(99,102,241,0.2)]' 
                    : 'bg-black/20 text-textSecondary border-borderColor hover:text-white hover:bg-white/5'
                ]"
              >
                {{ day.label }}
              </button>
            </div>
          </div>
        </div>
      </div>
      
      <!-- Footer -->
      <div class="p-4 border-t border-borderColor bg-black/20 flex justify-end gap-3">
        <button @click="emit('close')" class="px-4 py-2 rounded-xl text-textSecondary font-medium border border-borderColor hover:text-white hover:bg-white/5 transition-colors">
          Hủy
        </button>
        <button @click="submit" class="px-5 py-2 rounded-xl bg-gradient text-white font-semibold shadow-lg hover:-translate-y-0.5 transition-all">
          Hoàn tất
        </button>
      </div>
    </div>
  </div>
</template>
