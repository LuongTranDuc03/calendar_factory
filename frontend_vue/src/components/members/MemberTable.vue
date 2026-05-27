<script setup>
defineProps({
  members: {
    type: Array,
    required: true
  },
  loading: Boolean,
  memberType: String,
  sortKey: String,
  sortOrder: String
})

const emit = defineEmits([
  'sort',
  'openDetails',
  'openEditModal',
  'openDeleteModal'
])

const getBadgeClass = (level) => {
  if (!level) return 'bg-gray-400/20 text-gray-400 border border-gray-400/30'
  const l = level.toLowerCase()
  if (l.includes('lv 1')) return 'bg-slate-400/20 text-slate-400 border border-slate-400/30'
  if (l.includes('lv 2')) return 'bg-sky-400/20 text-sky-400 border border-sky-400/30'
  if (l.includes('lv 3')) return 'bg-purple-400/20 text-purple-400 border border-purple-400/30'
  if (l.includes('chính thức')) return 'bg-yellow-400/20 text-yellow-400 border border-yellow-400/30'
  return 'bg-gray-400/20 text-gray-400 border border-gray-400/30'
}

const formatDate = (dateString) => {
  if (!dateString) return 'Chưa cập nhật'
  const date = new Date(dateString)
  if (isNaN(date)) return dateString
  
  const d = String(date.getDate()).padStart(2, '0')
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const y = date.getFullYear()
  
  return `${d}/${m}/${y}`
}
</script>

<template>
  <div class="overflow-x-auto flex-1">
    <table class="w-full text-left border-collapse min-w-[900px]">
      <thead class="bg-white/5">
        <tr>
          <th class="p-4 text-textSecondary font-semibold text-[0.85rem] uppercase tracking-wider border-b border-borderColor w-[1%] whitespace-nowrap">STT</th>
          
          <th @click="emit('sort', 'id')" class="p-4 text-textSecondary font-semibold text-[0.85rem] uppercase tracking-wider border-b border-borderColor cursor-pointer hover:bg-white/5 transition-colors select-none group">
            <div class="flex items-center gap-1">
              Mã SV
              <i class='bx bx-sort-alt-2 text-lg opacity-40 group-hover:opacity-100 transition-opacity' :class="{'text-accentPrimary opacity-100': sortKey === 'id'}"></i>
            </div>
          </th>
          
          <th class="p-4 text-textSecondary font-semibold text-[0.85rem] uppercase tracking-wider border-b border-borderColor">Họ và tên</th>
          
          <th class="p-4 text-textSecondary font-semibold text-[0.85rem] uppercase tracking-wider border-b border-borderColor">Chuyên ngành</th>

          <th class="p-4 text-textSecondary font-semibold text-[0.85rem] uppercase tracking-wider border-b border-borderColor">Vị trí</th>
          
          <th @click="emit('sort', 'semester')" class="p-4 text-textSecondary font-semibold text-[0.85rem] uppercase tracking-wider border-b border-borderColor cursor-pointer hover:bg-white/5 transition-colors select-none group">
            <div class="flex items-center gap-1">
              Kỳ học
              <i class='bx bx-sort-alt-2 text-lg opacity-40 group-hover:opacity-100 transition-opacity' :class="{'text-accentPrimary opacity-100': sortKey === 'semester'}"></i>
            </div>
          </th>
          
          <th @click="emit('sort', 'level')" class="p-4 text-textSecondary font-semibold text-[0.85rem] uppercase tracking-wider border-b border-borderColor cursor-pointer hover:bg-white/5 transition-colors select-none group">
            <div class="flex items-center gap-1">
              Mức độ
              <i class='bx bx-sort-alt-2 text-lg opacity-40 group-hover:opacity-100 transition-opacity' :class="{'text-accentPrimary opacity-100': sortKey === 'level'}"></i>
            </div>
          </th>
          
          <th v-if="memberType === 'members-alumni'" class="p-4 text-textSecondary font-semibold text-[0.85rem] uppercase tracking-wider border-b border-borderColor whitespace-nowrap">
            Ngày nghỉ
          </th>

          <th class="p-4 text-textSecondary font-semibold text-[0.85rem] uppercase tracking-wider border-b border-borderColor text-left pl-6 w-[1%] whitespace-nowrap">Thao tác</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="loading">
          <td colspan="9" class="p-10 text-center text-textSecondary">
            <i class='bx bx-loader-alt bx-spin text-3xl mb-2 text-accentPrimary'></i>
            <p>Đang tải dữ liệu...</p>
          </td>
        </tr>
        <tr v-else-if="members.length === 0">
          <td colspan="9" class="p-10 text-center text-textSecondary">
            <i class='bx bx-search text-4xl mb-2 opacity-50'></i>
            <p>Không tìm thấy kết quả nào phù hợp.</p>
          </td>
        </tr>
        <tr v-else v-for="(member, index) in members" :key="member.id" class="transition-colors hover:bg-white/5 border-b border-borderColor last:border-none">
          <td class="p-4 pl-5 text-textSecondary">{{ index + 1 }}</td>
          <td class="p-4 font-semibold text-textPrimary tracking-wide">{{ member.id }}</td>
          <td class="p-4">
            <div class="font-medium text-[0.95rem] text-textPrimary">{{ member.name }}</div>
          </td>
          <td class="p-4">
            <span class="text-[0.9rem]">{{ member.major }}</span>
          </td>
          <td class="p-4">
            <span class="text-[0.9rem] font-medium text-textPrimary">{{ member.position || 'Chưa có' }}</span>
          </td>
          <td class="p-4 font-medium text-textPrimary">{{ member.semester }}</td>
          <td class="p-4">
            <span :class="['px-3 py-1 rounded-full text-[0.75rem] font-bold uppercase tracking-wider inline-block', getBadgeClass(member.level)]">
              {{ member.level }}
            </span>
          </td>
          
          <td v-if="memberType === 'members-alumni'" class="p-4 whitespace-nowrap">
            <span class="text-[0.9rem] text-textSecondary">{{ formatDate(member.leaveDate) }}</span>
          </td>

          <td class="p-4 text-left whitespace-nowrap">
            <button @click="emit('openDetails', member)" class="text-textSecondary hover:text-sky-400 hover:bg-sky-400/10 p-2 rounded-lg transition-all mr-1" title="Chi tiết">
              <i class='bx bx-detail text-lg'></i>
            </button>
            <button @click="emit('openEditModal', member)" class="text-textSecondary hover:text-accentPrimary hover:bg-accentPrimary/10 p-2 rounded-lg transition-all mr-1" title="Chỉnh sửa">
              <i class='bx bx-edit-alt text-lg'></i>
            </button>
            <button v-if="memberType === 'members-alumni'" @click="emit('openDeleteModal', member)" class="text-textSecondary hover:text-red-400 hover:bg-red-400/10 p-2 rounded-lg transition-all" title="Xóa">
              <i class='bx bx-trash text-lg'></i>
            </button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>
