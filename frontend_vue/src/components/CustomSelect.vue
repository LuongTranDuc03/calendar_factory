<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const props = defineProps({
  modelValue: String,
  options: Array,
  placeholder: String,
  icon: String,
  minWidth: {
    type: String,
    default: '130px'
  }
})

const emit = defineEmits(['update:modelValue'])

const isOpen = ref(false)
const dropdownRef = ref(null)

const toggle = () => {
  isOpen.value = !isOpen.value
}

const selectOption = (option) => {
  emit('update:modelValue', option)
  isOpen.value = false
}

// Close when clicking outside
const handleClickOutside = (event) => {
  if (dropdownRef.value && !dropdownRef.value.contains(event.target)) {
    isOpen.value = false
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<template>
  <div class="relative" ref="dropdownRef">
    <!-- Trigger -->
    <div @click="toggle" class="flex items-center bg-bgPanel border border-borderColor rounded-xl px-4 py-2.5 text-sm cursor-pointer hover:bg-white/5 transition-all focus-within:border-accentPrimary select-none">
      <i :class="[icon, 'text-textSecondary mr-2 text-lg']"></i>
      <span class="text-textPrimary flex-1 font-medium whitespace-nowrap" :style="{ minWidth: minWidth }">{{ modelValue || placeholder }}</span>
      <i class='bx bx-chevron-down text-textSecondary text-lg transition-transform duration-300 ml-2' :class="{'rotate-180': isOpen}"></i>
    </div>

    <!-- Dropdown Menu -->
    <transition name="dropdown">
      <div v-if="isOpen" class="absolute top-[calc(100%+8px)] left-0 w-full min-w-[180px] bg-[#1E293B] border border-borderColor rounded-xl shadow-[0_10px_40px_rgba(0,0,0,0.5)] z-50 overflow-hidden backdrop-blur-xl">
        <ul class="max-h-60 overflow-y-auto py-1">
          <!-- Tùy chọn Mặc định -->
          <li 
            @click="selectOption('')" 
            class="px-4 py-2.5 text-sm cursor-pointer transition-colors flex items-center"
            :class="modelValue === '' ? 'bg-accentPrimary/20 text-accentPrimary font-semibold' : 'text-textSecondary hover:bg-white/5 hover:text-textPrimary'"
          >
            <i class='bx bx-check mr-2 text-lg opacity-0' :class="{'opacity-100': modelValue === ''}"></i>
            {{ placeholder }}
          </li>
          
          <!-- Các tùy chọn khác -->
          <li 
            v-for="option in options" 
            :key="option" 
            @click="selectOption(option)"
            class="px-4 py-2.5 text-sm cursor-pointer transition-colors flex items-center"
            :class="modelValue === option ? 'bg-accentPrimary/20 text-accentPrimary font-semibold' : 'text-textPrimary hover:bg-white/5'"
          >
            <i class='bx bx-check mr-2 text-lg opacity-0' :class="{'opacity-100': modelValue === option}"></i>
            {{ option }}
          </li>
        </ul>
      </div>
    </transition>
  </div>
</template>

<style scoped>
.dropdown-enter-active,
.dropdown-leave-active {
  transition: opacity 0.2s ease, transform 0.2s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

.dropdown-enter-from,
.dropdown-leave-to {
  opacity: 0;
  transform: translateY(-10px) scaleY(0.95);
  transform-origin: top;
}

/* Custom scrollbar cho dropdown */
ul::-webkit-scrollbar {
  width: 4px;
}
ul::-webkit-scrollbar-track {
  background: transparent;
}
ul::-webkit-scrollbar-thumb {
  background: rgba(99, 102, 241, 0.3);
  border-radius: 10px;
}
</style>
