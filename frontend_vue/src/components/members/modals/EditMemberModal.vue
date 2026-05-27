<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  member: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['close', 'submit'])

const memberData = ref({ ...props.member })
const errors = ref({})

// Reset and copy data when prop changes
watch(() => props.member, (newVal) => {
  memberData.value = { ...newVal }
}, { deep: true })

const handleStatusChange = () => {
  if (memberData.value.status === 'Đã nghỉ' && !memberData.value.leaveDate) {
    memberData.value.leaveDate = new Date().toISOString().split('T')[0]
  } else if (memberData.value.status !== 'Đã nghỉ') {
    memberData.value.leaveDate = ''
  }
}

const validateForm = () => {
  errors.value = {}

  // 1. Mã sinh viên (Bắt buộc, 2 chữ hoa + số)
  if (!memberData.value.id) {
    errors.value.id = "Mã sinh viên là bắt buộc."
  } else if (!/^[A-Z]{2}\d+$/.test(memberData.value.id)) {
    errors.value.id = "Mã sinh viên phải có 2 chữ cái viết hoa đầu tiên và các ký tự sau là số (VD: SV001)."
  }

  // 2. Họ và tên (Bắt buộc, tối thiểu Họ và Tên chính)
  if (!memberData.value.name) {
    errors.value.name = "Họ và tên là bắt buộc."
  } else {
    const words = memberData.value.name.trim().split(/\s+/)
    if (words.length < 2) {
      errors.value.name = "Họ và tên phải có ít nhất Họ và Tên chính (VD: Nguyễn Văn)."
    }
  }

  // 3. Vị trí, Mức độ, Vai trò (Bắt buộc)
  if (!memberData.value.position) errors.value.position = "Vui lòng chọn vị trí."
  if (!memberData.value.level) errors.value.level = "Vui lòng chọn mức độ."
  if (!memberData.value.role) errors.value.role = "Vui lòng chọn vai trò."

  // 4. Email (Không bắt buộc, nếu nhập thì check định dạng)
  if (memberData.value.email && !/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(memberData.value.email)) {
    errors.value.email = "Email không đúng định dạng."
  }

  // 5. Số điện thoại (Không bắt buộc, nếu nhập thì check SĐT Việt Nam)
  if (memberData.value.phone && !/^0\d{9}$/.test(memberData.value.phone)) {
    errors.value.phone = "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng số 0."
  }

  // 6. GPA (Không bắt buộc, nếu nhập thì phải từ 0.0 đến 4.0)
  if (memberData.value.gpa !== "" && memberData.value.gpa !== null && memberData.value.gpa !== undefined) {
    const gpaVal = parseFloat(memberData.value.gpa)
    if (isNaN(gpaVal) || gpaVal < 0 || gpaVal > 4.0) {
      errors.value.gpa = "GPA phải nằm trong khoảng từ 0.0 đến 4.0."
    }
  }

  return Object.keys(errors.value).length === 0
}

const submit = () => {
  if (validateForm()) {
    emit('submit', memberData.value)
  }
}
</script>

<template>
  <div class="fixed inset-0 z-50 flex items-center justify-center p-4 sm:p-6">
    <!-- Backdrop -->
    <div class="absolute inset-0 bg-black/80 backdrop-blur-md" @click="emit('close')"></div>
    
    <!-- Modal Content -->
    <div class="relative w-full max-w-3xl bg-bgMain border border-borderColor rounded-2xl shadow-2xl overflow-hidden flex flex-col max-h-full">
      <!-- Header -->
      <div class="p-6 border-b border-borderColor flex justify-between items-center bg-white/5 shrink-0">
        <h2 class="text-xl font-bold text-white flex items-center gap-3">
          <div class="w-10 h-10 rounded-xl bg-gradient flex items-center justify-center text-white shadow-lg">
            <i class='bx bx-edit text-2xl'></i>
          </div>
          Chỉnh sửa Thành viên
        </h2>
        <button @click="emit('close')" class="text-textSecondary hover:text-white p-2 hover:bg-white/10 rounded-xl transition-colors">
          <i class='bx bx-x text-2xl'></i>
        </button>
      </div>
      
      <!-- Body (Form) -->
      <div class="p-6 overflow-y-auto">
        <form class="space-y-6">
          <!-- Thông tin cơ bản -->
          <div>
            <h3 class="text-white font-medium mb-4 flex items-center gap-2 text-[0.95rem]">
              <i class='bx bx-id-card text-accentPrimary'></i> Thông tin cơ bản
            </h3>
            <div class="grid grid-cols-1 md:grid-cols-2 gap-5">
              <div class="flex flex-col gap-1.5">
                <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Mã Sinh viên <span class="text-red-500 font-bold ml-0.5">*</span></label>
                <input type="text" v-model="memberData.id" disabled class="bg-black/40 border border-borderColor rounded-xl px-4 py-2.5 text-textSecondary outline-none cursor-not-allowed" />
              </div>
              <div class="flex flex-col gap-1.5">
                <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Họ và tên <span class="text-red-500 font-bold ml-0.5">*</span></label>
                <input type="text" v-model="memberData.name" placeholder="Nhập họ tên đầy đủ" :class="['bg-black/20 border rounded-xl px-4 py-2.5 text-textPrimary outline-none transition-colors placeholder:text-textSecondary/50', errors.name ? 'border-red-500/50 focus:border-red-500' : 'border-borderColor focus:border-accentPrimary']" />
                <span v-if="errors.name" class="text-red-400 text-[0.75rem] font-medium">{{ errors.name }}</span>
              </div>
              <div class="flex flex-col gap-1.5">
                <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Email</label>
                <input type="email" v-model="memberData.email" placeholder="email@ptpm.edu.vn" :class="['bg-black/20 border rounded-xl px-4 py-2.5 text-textPrimary outline-none transition-colors placeholder:text-textSecondary/50', errors.email ? 'border-red-500/50 focus:border-red-500' : 'border-borderColor focus:border-accentPrimary']" />
                <span v-if="errors.email" class="text-red-400 text-[0.75rem] font-medium">{{ errors.email }}</span>
              </div>
              <div class="flex flex-col gap-1.5">
                <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Số điện thoại</label>
                <input type="tel" v-model="memberData.phone" placeholder="09xx xxx xxx" :class="['bg-black/20 border rounded-xl px-4 py-2.5 text-textPrimary outline-none transition-colors placeholder:text-textSecondary/50', errors.phone ? 'border-red-500/50 focus:border-red-500' : 'border-borderColor focus:border-accentPrimary']" />
                <span v-if="errors.phone" class="text-red-400 text-[0.75rem] font-medium">{{ errors.phone }}</span>
              </div>
            </div>
          </div>

          <hr class="border-borderColor border-t" />

          <!-- Học vấn & CLB -->
          <div>
            <h3 class="text-white font-medium mb-4 flex items-center gap-2 text-[0.95rem]">
              <i class='bx bx-book-reader text-accentPrimary'></i> Học vấn & Vai trò CLB
            </h3>
            <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-4 gap-5">
              <div class="flex flex-col gap-1.5 sm:col-span-2">
                <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Chuyên ngành</label>
                <div class="relative">
                  <select v-model="memberData.major" class="w-full bg-black/20 border border-borderColor rounded-xl px-4 py-2.5 text-textPrimary outline-none focus:border-accentPrimary transition-colors appearance-none">
                    <option value="" class="bg-[#1E293B]">Chọn ngành</option>
                    <option value="Phát triển phần mềm" class="bg-[#1E293B]">Phát triển phần mềm</option>
                    <option value="Ứng dụng phần mềm" class="bg-[#1E293B]">Ứng dụng phần mềm</option>
                  </select>
                  <i class='bx bx-chevron-down absolute right-4 top-1/2 -translate-y-1/2 text-textSecondary pointer-events-none'></i>
                </div>
              </div>

              <!-- Vị trí (Dev / Test) -->
              <div class="flex flex-col gap-1.5 sm:col-span-2">
                <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Vị trí <span class="text-red-500 font-bold ml-0.5">*</span></label>
                <div class="relative">
                  <select v-model="memberData.position" :class="['w-full bg-black/20 border rounded-xl px-4 py-2.5 text-textPrimary outline-none transition-colors appearance-none', errors.position ? 'border-red-500/50 focus:border-red-500' : 'border-borderColor focus:border-accentPrimary']">
                    <option value="" class="bg-[#1E293B]">Chọn vị trí</option>
                    <option value="Dev" class="bg-[#1E293B]">Dev</option>
                    <option value="Test" class="bg-[#1E293B]">Test</option>
                  </select>
                  <i class='bx bx-chevron-down absolute right-4 top-1/2 -translate-y-1/2 text-textSecondary pointer-events-none'></i>
                </div>
                <span v-if="errors.position" class="text-red-400 text-[0.75rem] font-medium">{{ errors.position }}</span>
              </div>
              
              <div class="flex flex-col gap-1.5">
                <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Kỳ học</label>
                <div class="relative">
                  <select v-model="memberData.semester" class="w-full bg-black/20 border border-borderColor rounded-xl px-4 py-2.5 text-textPrimary outline-none focus:border-accentPrimary transition-colors appearance-none">
                    <option value="" class="bg-[#1E293B]">Kỳ</option>
                    <option v-for="i in 6" :key="i" :value="`Kỳ ${i}`" class="bg-[#1E293B]">Kỳ {{i}}</option>
                  </select>
                  <i class='bx bx-chevron-down absolute right-3 top-1/2 -translate-y-1/2 text-textSecondary pointer-events-none'></i>
                </div>
              </div>

              <div class="flex flex-col gap-1.5">
                <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">GPA</label>
                <input type="number" v-model="memberData.gpa" step="0.1" min="0" max="4.0" placeholder="VD: 3.5" :class="['bg-black/20 border rounded-xl px-4 py-2.5 text-textPrimary outline-none transition-colors placeholder:text-textSecondary/50', errors.gpa ? 'border-red-500/50 focus:border-red-500' : 'border-borderColor focus:border-accentPrimary']" />
                <span v-if="errors.gpa" class="text-red-400 text-[0.75rem] font-medium">{{ errors.gpa }}</span>
              </div>

              <div class="flex flex-col gap-1.5 sm:col-span-2">
                <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Vai trò <span class="text-red-500 font-bold ml-0.5">*</span></label>
                <div class="relative">
                  <select v-model="memberData.role" :class="['w-full bg-black/20 border rounded-xl px-4 py-2.5 text-textPrimary outline-none transition-colors appearance-none', errors.role ? 'border-red-500/50 focus:border-red-500' : 'border-borderColor focus:border-accentPrimary']">
                    <option value="" class="bg-[#1E293B]">Chọn vai trò</option>
                    <option value="Member" class="bg-[#1E293B]">Member</option>
                    <option value="Leader" class="bg-[#1E293B]">Leader</option>
                  </select>
                  <i class='bx bx-chevron-down absolute right-4 top-1/2 -translate-y-1/2 text-textSecondary pointer-events-none'></i>
                </div>
                <span v-if="errors.role" class="text-red-400 text-[0.75rem] font-medium">{{ errors.role }}</span>
              </div>

              <div class="flex flex-col gap-1.5 sm:col-span-2">
                <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Mức độ <span class="text-red-500 font-bold ml-0.5">*</span></label>
                <div class="relative">
                  <select v-model="memberData.level" :class="['w-full bg-black/20 border rounded-xl px-4 py-2.5 text-textPrimary outline-none transition-colors appearance-none', errors.level ? 'border-red-500/50 focus:border-red-500' : 'border-borderColor focus:border-accentPrimary']">
                    <option value="" class="bg-[#1E293B]">Chọn level</option>
                    <option value="lv 1" class="bg-[#1E293B]">Lv 1</option>
                    <option value="lv 2" class="bg-[#1E293B]">Lv 2</option>
                    <option value="lv 3" class="bg-[#1E293B]">Lv 3</option>
                    <option value="Chính thức" class="bg-[#1E293B]">Chính thức</option>
                  </select>
                  <i class='bx bx-chevron-down absolute right-4 top-1/2 -translate-y-1/2 text-textSecondary pointer-events-none'></i>
                </div>
                <span v-if="errors.level" class="text-red-400 text-[0.75rem] font-medium">{{ errors.level }}</span>
              </div>
            </div>
          </div>

          <hr class="border-borderColor border-t" />

          <!-- Nơi ở & Dự án -->
          <div>
            <h3 class="text-white font-medium mb-4 flex items-center gap-2 text-[0.95rem]">
              <i class='bx bx-map-pin text-accentPrimary'></i> Thông tin bổ sung
            </h3>
            <div class="grid grid-cols-1 md:grid-cols-2 gap-5 mb-5">
              <div class="flex flex-col gap-1.5">
                <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Nơi ở hiện tại</label>
                <input type="text" v-model="memberData.currentAddress" placeholder="Ví dụ: 123 Cầu Giấy, Hà Nội" class="bg-black/20 border border-borderColor rounded-xl px-4 py-2.5 text-textPrimary outline-none focus:border-accentPrimary transition-colors placeholder:text-textSecondary/50" />
              </div>
              <div class="flex flex-col gap-1.5">
                <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Quê quán</label>
                <input type="text" v-model="memberData.hometown" placeholder="Ví dụ: Thái Bình" class="bg-black/20 border border-borderColor rounded-xl px-4 py-2.5 text-textPrimary outline-none focus:border-accentPrimary transition-colors placeholder:text-textSecondary/50" />
              </div>
            </div>

            <div class="flex flex-col gap-1.5">
              <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Các dự án đã thực hiện</label>
              <textarea v-model="memberData.projects" rows="2" placeholder="Nhập tên các dự án, phân cách bằng dấu phẩy. Ví dụ: Quản lý nhà hàng, Web bán hàng..." class="bg-black/20 border border-borderColor rounded-xl px-4 py-2.5 text-textPrimary outline-none focus:border-accentPrimary transition-colors resize-none placeholder:text-textSecondary/50"></textarea>
            </div>

            <div class="flex flex-col gap-1.5 mt-5">
              <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide">Trạng thái hoạt động trong phòng Lab</label>
              <div class="relative">
                <select v-model="memberData.status" @change="handleStatusChange" class="w-full bg-black/20 border border-borderColor rounded-xl px-4 py-2.5 text-textPrimary outline-none focus:border-accentPrimary transition-colors appearance-none">
                  <option value="Đang hoạt động" class="bg-[#1E293B]">Đang hoạt động</option>
                  <option value="Đã nghỉ" class="bg-[#1E293B]">Đã nghỉ</option>
                </select>
                <i class='bx bx-chevron-down absolute right-4 top-1/2 -translate-y-1/2 text-textSecondary pointer-events-none'></i>
              </div>
            </div>

            <div v-if="memberData.status === 'Đã nghỉ'" class="flex flex-col gap-1.5 mt-5">
              <label class="text-[0.8rem] font-medium text-textSecondary uppercase tracking-wide text-red-300">Ngày dừng hoạt động</label>
              <input type="date" v-model="memberData.leaveDate" class="w-full bg-black/20 border border-borderColor rounded-xl px-4 py-2.5 text-textPrimary outline-none focus:border-red-400 transition-colors" />
            </div>
          </div>
        </form>
      </div>

      <!-- Footer -->
      <div class="p-5 border-t border-borderColor bg-black/20 flex justify-end gap-3 shrink-0">
        <button @click="emit('close')" class="px-5 py-2.5 rounded-xl text-textSecondary font-medium border border-borderColor hover:text-white hover:bg-white/5 transition-colors">
          Hủy bỏ
        </button>
        <button @click.prevent="submit" class="px-6 py-2.5 rounded-xl bg-gradient text-white font-semibold shadow-[0_4px_15px_rgba(99,102,241,0.3)] hover:-translate-y-0.5 hover:shadow-[0_6px_20px_rgba(99,102,241,0.4)] transition-all flex items-center gap-2">
          <i class='bx bx-save text-lg'></i> Lưu thay đổi
        </button>
      </div>
    </div>
  </div>
</template>
