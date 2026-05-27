<template>
  <div class="h-full">
    <transition name="fade" mode="out-in">
      <!-- General Schedule (Lịch lên Lab) -->
      <div v-if="scheduleType === 'schedule-general'" key="general" class="h-full flex flex-col">
        <!-- Toolbar / Actions -->
        <div class="flex items-center justify-between mb-4 shrink-0">
          <!-- Left: Week Navigation -->
          <div class="relative z-40 flex items-center gap-2 bg-white/5 p-1 rounded-xl border border-white/10 shadow-sm">
            <button @click="prevWeek" class="w-9 h-9 flex items-center justify-center rounded-lg hover:bg-white/10 text-textSecondary hover:text-white transition-all cursor-pointer">
              <i class='bx bx-chevron-left text-2xl'></i>
            </button>
            <span class="font-semibold text-white tracking-wide w-[185px] text-center text-[0.9rem] tabular-nums">
              {{ currentWeekRange }}
            </span>
            <button @click="nextWeek" class="w-9 h-9 flex items-center justify-center rounded-lg hover:bg-white/10 text-textSecondary hover:text-white transition-all cursor-pointer">
              <i class='bx bx-chevron-right text-2xl'></i>
            </button>
            
            <div class="w-[1px] h-6 bg-white/10 mx-2"></div>
            
            <!-- Combined Today & Calendar Split Button -->
            <div class="flex items-center bg-indigo-500/20 hover:bg-indigo-500/30 border border-indigo-500/30 rounded-lg transition-all overflow-hidden mr-1 shadow-[0_0_10px_rgba(99,102,241,0.1)]">
              <button @click="goToCurrentWeek" class="px-3 py-1.5 text-sm font-medium text-indigo-300 hover:text-indigo-100 transition-all" title="Trở về tuần hiện tại">
                Hôm nay
              </button>
              <div class="w-[1px] h-4 bg-indigo-500/30"></div>
              <div class="relative flex items-center justify-center w-8 h-full group transition-all">
                <input type="date" @change="onDateSelect" class="absolute inset-0 w-full h-full opacity-0 cursor-pointer z-10" title="Chọn ngày cụ thể" />
                <i class='bx bx-calendar text-lg text-indigo-300 group-hover:text-indigo-100 transition-colors'></i>
              </div>
            </div>
            
            <div class="w-[1px] h-6 bg-white/10 mx-1"></div>
            
            <button @click="openAddScheduleModal()" class="flex items-center gap-2 py-1.5 px-4 rounded-lg bg-gradient text-white font-semibold text-sm transition-all shadow-[0_4px_15px_rgba(99,102,241,0.3)] hover:-translate-y-0.5 hover:shadow-[0_6px_20px_rgba(99,102,241,0.4)] cursor-pointer">
              <i class="bx bx-plus"></i>
              <span>Thêm lịch</span>
            </button>
          </div>

          <!-- Right: Action Buttons -->
          <div class="flex items-center gap-4">
            <div class="relative">
              <input type="text" v-model="searchQuery" placeholder="Tìm lịch (Tên, Mã SV)..." class="w-64 bg-white/5 border border-white/10 rounded-xl pl-10 pr-4 py-2.5 text-textPrimary outline-none focus:border-indigo-500/50 focus:bg-white/10 transition-all text-sm placeholder:text-textSecondary/50" />
              <i class='bx bx-search absolute left-3.5 top-1/2 -translate-y-1/2 text-textSecondary text-lg'></i>
            </div>
          </div>
        </div>

        <!-- Schedule Matrix (7 columns x 8 rows) -->
        <div class="glass-panel p-2 md:p-4 overflow-hidden border-indigo-500/20 flex-1 flex flex-col min-h-0">
          <div class="w-full flex-1 flex flex-col min-h-0">
            <!-- Row 1: Header -->
            <div class="grid grid-cols-7 gap-2 mb-2 shrink-0">
              <div class="bg-indigo-500/20 p-2 rounded-lg text-center font-bold text-accentPrimary border border-indigo-500/30 shadow-[0_0_10px_rgba(99,102,241,0.1)] flex flex-col items-center justify-center">
                <span>Thứ</span>
              </div>
              <div class="bg-indigo-500/10 p-2 rounded-lg text-center font-semibold text-white border border-indigo-500/20 flex flex-col items-center justify-center" v-for="shift in shifts" :key="shift.name">
                <span>{{ shift.name }}</span>
                <span class="text-[0.7rem] font-normal text-indigo-200 opacity-90 mt-0.5">{{ shift.time }}</span>
              </div>
            </div>
            
            <!-- Rows 2-8: Data Rows -->
            <div class="flex flex-col gap-2 flex-1 min-h-0">
              <div v-for="(day, index) in weekDays" :key="'row-'+index" class="grid grid-cols-7 gap-2 flex-1">
                <!-- Column 1: Day Info -->
                <div class="bg-white/5 p-2 rounded-lg font-medium text-white border border-white/10 flex flex-col items-center justify-center shadow-sm h-full text-center">
                  <span>{{ day.name }}</span>
                  <span class="text-[0.75rem] font-normal text-textSecondary mt-0.5">{{ day.date }}</span>
                </div>
                
                <!-- Columns 2-7: Shift Slots -->
                <div v-for="slot in 6" :key="'slot-'+slot" @click="openShiftDetails(day.isoDate, slot)" class="bg-black/20 p-2 rounded-lg h-full border border-white/5 hover:border-indigo-500/40 transition-all relative group cursor-pointer flex flex-col items-start justify-start gap-1 overflow-y-auto overflow-x-hidden matrix-slot-scroll select-none">
                  
                  <!-- Pulsing green dot for current active shift slot -->
                  <div v-if="isCurrentShiftSlot(day.isoDate, slot)" class="absolute top-2 right-2 flex h-2 w-2 z-20">
                    <span class="animate-ping absolute inline-flex h-full w-full rounded-full bg-emerald-400 opacity-75"></span>
                    <span class="relative inline-flex rounded-full h-2 w-2 bg-emerald-500"></span>
                  </div>

                  <!-- Members Container -->
                  <div class="w-full flex flex-wrap gap-x-1.5 gap-y-0.5 justify-start items-center z-10">
                    <div v-for="(member, mIdx) in getMembersForSlot(index, slot)" :key="member.id + mIdx" class="shrink-0 whitespace-nowrap">
                      <span :style="getMemberTextColorStyle(member.id)" class="py-0.5 text-[0.75rem] font-extrabold text-left whitespace-nowrap shrink-0 select-none">
                        {{ member.firstName }}
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- My Schedule (Lịch của tôi) -->
      <div v-else-if="scheduleType === 'schedule-mine'" key="mine">
        <div class="glass-panel p-8 mb-8 relative overflow-hidden bg-gradient-to-br from-emerald-500/20 to-teal-500/10 border-emerald-500/30">
          <div class="absolute -top-12 -right-12 w-48 h-48 bg-emerald-500 opacity-20 blur-[80px] rounded-full pointer-events-none"></div>
          <h2 class="text-3xl font-semibold mb-2 relative text-white">Lịch của tôi</h2>
          <p class="text-textSecondary text-lg relative">Quản lý lịch trực cá nhân, đăng ký lịch và xem thống kê của riêng bạn.</p>
        </div>
        
        <div class="glass-panel p-8 flex flex-col items-center justify-center text-center border-dashed border-borderColor h-[300px]">
          <i class='bx bx-calendar-check text-6xl mb-4 text-emerald-500/50'></i>
          <h3 class="text-xl font-medium text-white mb-2">Chưa có lịch trực nào</h3>
          <p class="text-textSecondary max-w-md">Bạn hiện chưa đăng ký lịch trực nào trong tuần này. Vui lòng đăng ký thêm để đóng góp cho Lab.</p>
          <button class="mt-6 px-6 py-2.5 bg-emerald-500/20 text-emerald-400 border border-emerald-500/30 rounded-lg hover:bg-emerald-500/30 transition-all shadow-[0_0_15px_rgba(16,185,129,0.15)] font-medium flex items-center gap-2">
            <i class='bx bx-plus'></i>
            Đăng ký lịch
          </button>
        </div>
      </div>
    </transition>

    <!-- Add Schedule Modal -->
    <AddScheduleModal
      v-if="isAddScheduleModalOpen"
      :shifts="dbShifts"
      :preselectedDate="preselectedDate"
      :preselectedShiftId="preselectedShiftId"
      @close="isAddScheduleModalOpen = false"
      @submit="handleAddSchedule"
    />

    <!-- Shift Details Modal -->
    <ShiftDetailsModal
      v-if="isShiftDetailsModalOpen"
      :date="selectedShiftDate"
      :shift="selectedShift"
      :scheduledMembers="selectedShiftMembers"
      @close="isShiftDetailsModalOpen = false"
      @add-member="handleAddMemberToShift"
      @delete-member="handleDeleteMemberFromShift"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import scheduleService from '../services/scheduleService'
import shiftService from '../services/shiftService'
import termService from '../services/termService'
import AddScheduleModal from '../components/schedule/AddScheduleModal.vue'
import ShiftDetailsModal from '../components/schedule/ShiftDetailsModal.vue'

const props = defineProps({
  scheduleType: {
    type: String,
    default: 'schedule-general'
  }
})

const currentDate = ref(new Date())
const searchQuery = ref('')

// Available shifts loaded from database (merged/mapped from backend)
const dbShifts = ref([])
const activeTerm = ref(null)
const weeklySchedules = ref([])
const loadingSchedules = ref(false)

// Fallback static shifts configuration (if API is not responsive)
const defaultShifts = [
  { name: 'Ca 1', time: '07:15 - 09:15' },
  { name: 'Ca 2', time: '09:25 - 11:25' },
  { name: 'Ca 3', time: '12:00 - 14:00' },
  { name: 'Ca 4', time: '14:10 - 16:10' },
  { name: 'Ca 5', time: '16:20 - 18:20' },
  { name: 'Ca 6', time: '18:30 - 20:30' }
]

// Generate a unique and consistent HSL color based on member ID
const getMemberTextColorStyle = (memberId) => {
  let hash = 0
  const idStr = String(memberId)
  for (let i = 0; i < idStr.length; i++) {
    hash = idStr.charCodeAt(i) + ((hash << 5) - hash)
  }
  // Multiply by 137 (Golden Angle approximation) to distribute consecutive IDs widely on the color wheel
  const hue = (Math.abs(hash) * 137) % 360
  // Saturation 85%, Lightness 65% ensures high readability on dark backgrounds
  return { color: `hsl(${hue}, 85%, 65%)` }
}

const shifts = computed(() => {
  if (dbShifts.value.length > 0) {
    return dbShifts.value.map(s => ({
      id: s.id,
      name: s.name,
      time: `${s.startTime} - ${s.endTime}`,
      startTime: s.startTime,
      endTime: s.endTime
    }))
  }
  return defaultShifts.map((s, idx) => {
    const times = s.time.split(' - ')
    return {
      id: idx + 1,
      name: s.name,
      time: s.time,
      startTime: times[0] || '00:00',
      endTime: times[1] || '00:00'
    }
  })
})

onMounted(async () => {
  try {
    const termRes = await termService.getActiveTerm()
    activeTerm.value = termRes.data
  } catch (err) {
    console.warn('Unable to load active term:', err)
  }

  try {
    const shiftRes = await shiftService.getAllShifts()
    dbShifts.value = shiftRes.data
  } catch (err) {
    console.warn('Unable to load shifts from backend, using fallbacks:', err)
  }

  await fetchWeeklySchedules()
})

const fetchWeeklySchedules = async () => {
  if (!weekDays.value || weekDays.value.length === 0) return
  loadingSchedules.value = true
  try {
    const startDate = weekDays.value[0].isoDate
    const endDate = weekDays.value[6].isoDate
    const response = await scheduleService.getSchedules(startDate, endDate)
    weeklySchedules.value = response.data
  } catch (error) {
    console.error('Error fetching weekly schedules:', error)
  } finally {
    loadingSchedules.value = false
  }
}

watch(currentDate, () => {
  fetchWeeklySchedules()
}, { deep: true })

const getMembersForSlot = (dayIndex, slot) => {
  const day = weekDays.value[dayIndex]
  if (!day) return []

  const matching = weeklySchedules.value.filter(s => {
    return s.date === day.isoDate && s.shift.name === `Ca ${slot}`
  })

  const mapped = matching.map(s => {
    const m = s.member
    return {
      scheduleId: s.id,
      id: m.studentId,
      name: m.fullName,
      firstName: m.fullName ? m.fullName.trim().split(' ').pop() : '',
      major: m.major,
      position: m.position,
      role: m.role,
      level: m.level,
      semester: m.semester,
      color: m.color || 'bg-blue-500/20 text-blue-300 border-blue-500/30'
    }
  })

  // Sort alphabetically by student ID
  mapped.sort((a, b) => a.id.localeCompare(b.id))

  if (searchQuery.value.trim()) {
    const q = searchQuery.value.trim().toLowerCase()
    return mapped.filter(m => 
      m.name.toLowerCase().includes(q) || 
      m.id.toLowerCase().includes(q)
    )
  }

  return mapped
}

const isCurrentShiftSlot = (isoDate, slotNum) => {
  const today = new Date()
  const year = today.getFullYear()
  const month = String(today.getMonth() + 1).padStart(2, '0')
  const dateVal = String(today.getDate()).padStart(2, '0')
  const todayIsoStr = `${year}-${month}-${dateVal}`
  
  if (isoDate !== todayIsoStr) return false

  const shiftName = `Ca ${slotNum}`
  const foundShift = shifts.value.find(s => s.name === shiftName)
  if (!foundShift) return false

  const currentHours = today.getHours()
  const currentMinutes = today.getMinutes()
  const currentTimeVal = currentHours * 60 + currentMinutes

  const parseTimeToMinutes = (timeStr) => {
    if (!timeStr) return 0
    const [h, m] = timeStr.split(':').map(Number)
    return h * 60 + m
  }

  const startVal = parseTimeToMinutes(foundShift.startTime)
  const endVal = parseTimeToMinutes(foundShift.endTime)

  return currentTimeVal >= startVal && currentTimeVal <= endVal
}

const getShiftIdByName = (shiftName) => {
  const found = dbShifts.value.find(s => s.name === shiftName)
  return found ? found.id : null
}

// Modal States
const isAddScheduleModalOpen = ref(false)
const preselectedDate = ref('')
const preselectedShiftId = ref('')

const isShiftDetailsModalOpen = ref(false)
const selectedShiftDate = ref('')
const selectedShift = ref(null)
const selectedShiftMembers = ref([])

const openAddScheduleModal = (date = '', shiftId = '') => {
  preselectedDate.value = date || new Date().toISOString().split('T')[0]
  preselectedShiftId.value = shiftId || ''
  isAddScheduleModalOpen.value = true
}

const openShiftDetails = (date, slotNum) => {
  selectedShiftDate.value = date
  const shiftName = `Ca ${slotNum}`
  const foundShift = dbShifts.value.find(s => s.name === shiftName)
  
  selectedShift.value = {
    id: foundShift ? foundShift.id : null,
    name: shiftName,
    time: foundShift ? `${foundShift.startTime} - ${foundShift.endTime}` : defaultShifts[slotNum - 1].time
  }
  
  const dayIndex = weekDays.value.findIndex(d => d.isoDate === date)
  selectedShiftMembers.value = getMembersForSlot(dayIndex, slotNum)
  
  isShiftDetailsModalOpen.value = true
}

const handleAddSchedule = async (data) => {
  if (!activeTerm.value) {
    alert('Không tìm thấy học kỳ hoạt động! Vui lòng thiết lập học kỳ ở Backend.')
    return
  }

  if (data.isRecurring) {
    let successCount = 0
    let duplicateCount = 0
    let errorCount = 0

    const promises = []
    data.dates.forEach((date) => {
      data.shiftIds.forEach((shiftId) => {
        promises.push(
          (async () => {
            try {
              const payload = {
                member: { id: data.memberId },
                term: { id: activeTerm.value.id },
                shift: { id: shiftId },
                date: date,
                description: 'Lịch trực phòng Lab'
              }
              await scheduleService.createSchedule(payload)
              successCount++
            } catch (error) {
              const errMsg = error.response?.data?.message || ''
              if (error.response?.status === 400 && errMsg.includes('đã đăng ký')) {
                duplicateCount++
              } else {
                console.error(`Error creating schedule for date ${date} shift ${shiftId}:`, error)
                errorCount++
              }
            }
          })()
        )
      })
    })

    await Promise.all(promises)
    await fetchWeeklySchedules()
    isAddScheduleModalOpen.value = false
    
    alert(`Đăng ký lịch lặp lại hoàn tất!\n- Thành công: ${successCount} ca trực\n- Trùng lặp (đã bỏ qua): ${duplicateCount} ca trực\n- Lỗi khác: ${errorCount} ca trực`)
  } else {
    // Check if member already has this shift scheduled
    const isDuplicate = weeklySchedules.value.some(s => {
      return s.date === data.date && 
             s.shift.id === data.shiftId && 
             s.member.id === data.memberId
    })

    if (isDuplicate) {
      alert('Thành viên này đã đăng ký ca trực này rồi!')
      return
    }

    try {
      const payload = {
        member: { id: data.memberId },
        term: { id: activeTerm.value.id },
        shift: { id: data.shiftId },
        date: data.date,
        description: 'Lịch trực phòng Lab'
      }

      await scheduleService.createSchedule(payload)
      await fetchWeeklySchedules()
      isAddScheduleModalOpen.value = false
    } catch (error) {
      console.error('Error creating schedule:', error)
      alert('Có lỗi xảy ra: ' + (error.response?.data?.message || error.message))
    }
  }
}

const handleAddMemberToShift = async (data) => {
  if (!activeTerm.value) {
    alert('Không tìm thấy học kỳ hoạt động! Vui lòng thiết lập học kỳ ở Backend.')
    return
  }

  // Check if member already has this shift scheduled
  const isDuplicate = weeklySchedules.value.some(s => {
    return s.date === data.date && 
           s.shift.id === data.shiftId && 
           s.member.id === data.memberId
  })

  if (isDuplicate) {
    alert('Thành viên này đã đăng ký ca trực này rồi!')
    return
  }

  try {
    const payload = {
      member: { id: data.memberId },
      term: { id: activeTerm.value.id },
      shift: { id: data.shiftId },
      date: data.date,
      description: 'Lịch trực phòng Lab'
    }

    await scheduleService.createSchedule(payload)
    await fetchWeeklySchedules()
    
    // Refresh modal member list
    const slotNum = parseInt(selectedShift.value.name.replace('Ca ', ''))
    const dayIndex = weekDays.value.findIndex(d => d.isoDate === data.date)
    selectedShiftMembers.value = getMembersForSlot(dayIndex, slotNum)
  } catch (error) {
    console.error('Error adding member to shift:', error)
    alert('Có lỗi xảy ra: ' + (error.response?.data?.message || error.message))
  }
}

const handleDeleteMemberFromShift = async (scheduleId) => {
  if (!confirm('Bạn có chắc chắn muốn xóa thành viên này khỏi ca trực không?')) return

  try {
    await scheduleService.deleteSchedule(scheduleId)
    await fetchWeeklySchedules()
    
    // Refresh modal member list
    const slotNum = parseInt(selectedShift.value.name.replace('Ca ', ''))
    const dayIndex = weekDays.value.findIndex(d => d.isoDate === selectedShiftDate.value)
    selectedShiftMembers.value = getMembersForSlot(dayIndex, slotNum)
  } catch (error) {
    console.error('Error removing member from shift:', error)
    alert('Có lỗi xảy ra: ' + (error.response?.data?.message || error.message))
  }
}

const deleteScheduleItem = async (scheduleId) => {
  if (!confirm('Bạn có chắc chắn muốn xóa lịch trực này không?')) return

  try {
    await scheduleService.deleteSchedule(scheduleId)
    await fetchWeeklySchedules()
  } catch (error) {
    console.error('Error deleting schedule:', error)
    alert('Có lỗi xảy ra khi xóa lịch trực: ' + (error.response?.data?.message || error.message))
  }
}

const getWeekDays = (baseDate) => {
  const days = ['Thứ 2', 'Thứ 3', 'Thứ 4', 'Thứ 5', 'Thứ 6', 'Thứ 7', 'Chủ Nhật']
  const result = []
  
  let dayOfWeek = baseDate.getDay()
  dayOfWeek = dayOfWeek === 0 ? 7 : dayOfWeek
  
  for (let i = 1; i <= 7; i++) {
    const d = new Date(baseDate)
    d.setDate(baseDate.getDate() - dayOfWeek + i)
    const dayStr = d.getDate().toString().padStart(2, '0')
    const monthStr = (d.getMonth() + 1).toString().padStart(2, '0')
    const yearStr = d.getFullYear()
    result.push({
      name: days[i - 1],
      date: `${dayStr}/${monthStr}`,
      fullDate: `${dayStr}/${monthStr}/${yearStr}`,
      isoDate: `${yearStr}-${monthStr}-${dayStr}`
    })
  }
  return result
}

const weekDays = computed(() => getWeekDays(currentDate.value))

const currentWeekRange = computed(() => {
  if (!weekDays.value || weekDays.value.length === 0) return ''
  const start = weekDays.value[0].fullDate
  const end = weekDays.value[weekDays.value.length - 1].fullDate
  return `${start} - ${end}`
})

const prevWeek = () => {
  const newDate = new Date(currentDate.value)
  newDate.setDate(newDate.getDate() - 7)
  currentDate.value = newDate
}

const nextWeek = () => {
  const newDate = new Date(currentDate.value)
  newDate.setDate(newDate.getDate() + 7)
  currentDate.value = newDate
}

const goToCurrentWeek = () => {
  currentDate.value = new Date()
}

const onDateSelect = (event) => {
  if (event.target.value) {
    currentDate.value = new Date(event.target.value)
  }
}
</script>

<style scoped>
/* Custom thin scrollbar for matrix slots */
.matrix-slot-scroll::-webkit-scrollbar {
  width: 4px;
}
.matrix-slot-scroll::-webkit-scrollbar-track {
  background: transparent;
}
.matrix-slot-scroll::-webkit-scrollbar-thumb {
  background: rgba(99, 102, 241, 0.15);
  border-radius: 10px;
}
.matrix-slot-scroll:hover::-webkit-scrollbar-thumb {
  background: rgba(99, 102, 241, 0.4);
}
</style>
