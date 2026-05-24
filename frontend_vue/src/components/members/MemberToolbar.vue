<script setup>
import { computed } from 'vue'
import CustomSelect from '../CustomSelect.vue'

const props = defineProps({
  searchQuery: String,
  filterMajor: String,
  filterSemester: String,
  filterLevel: String,
  sortKey: String,
  uniqueMajors: Array,
  uniqueSemesters: Array,
  uniqueLevels: Array
})

const emit = defineEmits([
  'update:searchQuery',
  'update:filterMajor',
  'update:filterSemester',
  'update:filterLevel',
  'update:sortKey'
])

const hasActiveFilters = computed(() => {
  return props.searchQuery !== '' || props.filterMajor !== '' || props.filterSemester !== '' || props.filterLevel !== '' || props.sortKey !== ''
})

const resetFilters = () => {
  emit('update:searchQuery', '')
  emit('update:filterMajor', '')
  emit('update:filterSemester', '')
  emit('update:filterLevel', '')
  emit('update:sortKey', '')
}
</script>

<template>
  <div class="p-5 border-b border-borderColor flex flex-col lg:flex-row justify-between gap-4">
    <!-- Search Bar -->
    <div class="flex items-center bg-black/20 border border-borderColor rounded-xl px-4 py-2.5 w-full lg:w-80 transition-colors focus-within:border-accentPrimary">
      <i class='bx bx-search text-textSecondary text-xl mr-2'></i>
      <input 
        :value="searchQuery" 
        @input="emit('update:searchQuery', $event.target.value)" 
        type="text" 
        placeholder="Tìm kiếm theo tên, mã SV..." 
        class="bg-transparent border-none text-textPrimary text-[0.95rem] w-full outline-none placeholder:text-textSecondary" 
      />
    </div>

    <!-- Filters -->
    <div class="flex flex-wrap gap-3">
      <!-- Nút Reset -->
      <button v-if="hasActiveFilters" @click="resetFilters" class="flex items-center gap-1.5 bg-red-500/10 hover:bg-red-500/20 text-red-400 border border-red-500/20 rounded-xl px-4 py-2 text-sm transition-all shadow-[0_0_10px_rgba(239,68,68,0.1)] hover:shadow-[0_0_15px_rgba(239,68,68,0.2)]">
        <i class='bx bx-reset text-lg'></i>
        <span class="font-medium">Hủy lọc</span>
      </button>

      <!-- Chuyên ngành Filter -->
      <CustomSelect 
        :modelValue="filterMajor" 
        @update:modelValue="emit('update:filterMajor', $event)" 
        :options="uniqueMajors" 
        placeholder="Tất cả chuyên ngành" 
        icon="bx bx-code-alt" 
        minWidth="130px" 
      />
      
      <!-- Kỳ học Filter -->
      <CustomSelect 
        :modelValue="filterSemester" 
        @update:modelValue="emit('update:filterSemester', $event)" 
        :options="uniqueSemesters" 
        placeholder="Tất cả kỳ học" 
        icon="bx bx-book-bookmark" 
        minWidth="80px" 
      />

      <!-- Mức độ Filter -->
      <CustomSelect 
        :modelValue="filterLevel" 
        @update:modelValue="emit('update:filterLevel', $event)" 
        :options="uniqueLevels" 
        placeholder="Tất cả mức độ" 
        icon="bx bx-medal" 
        minWidth="90px" 
      />
    </div>
  </div>
</template>
