<script setup>
import { ref, computed, onMounted } from 'vue'
import MemberToolbar from '../components/members/MemberToolbar.vue'
import MemberTable from '../components/members/MemberTable.vue'
import DetailsMemberModal from '../components/members/modals/DetailsMemberModal.vue'
import AddMemberModal from '../components/members/modals/AddMemberModal.vue'
import EditMemberModal from '../components/members/modals/EditMemberModal.vue'
import DeleteMemberModal from '../components/members/modals/DeleteMemberModal.vue'
import memberService from '../services/memberService'

const props = defineProps({
  memberType: {
    type: String,
    default: 'members-active'
  }
})

const members = ref([])
const loading = ref(true)

const searchQuery = ref('')
const filterMajor = ref('')
const filterSemester = ref('')
const filterLevel = ref('')

const sortKey = ref('') 
const sortOrder = ref('asc') 

const selectedMember = ref(null)

// Map backend model to frontend model for UI compatibility
const mapMemberToFrontend = (m) => {
  return {
    dbId: m.id,
    id: m.studentId, // SV001
    name: m.fullName,
    email: m.email,
    phone: m.phone,
    major: m.major,
    semester: m.semester,
    level: m.level,
    gpa: m.gpa,
    role: m.role,
    position: m.position,
    address: m.address,
    currentAddress: m.address, // For Form bindings
    hometown: m.hometown,
    projects: m.projects ? m.projects.split(',').map(p => p.trim()).filter(p => p) : [],
    status: m.status || 'Đang hoạt động',
    leaveDate: m.leaveDate,
    color: m.color
  }
}

// Map frontend UI model to backend format
const mapMemberToBackend = (m) => {
  const projectsStr = Array.isArray(m.projects) 
    ? m.projects.join(', ') 
    : (m.projects || '')

  return {
    id: m.dbId || null,
    studentId: m.id,
    fullName: m.name,
    email: m.email,
    phone: m.phone,
    major: m.major,
    semester: m.semester,
    level: m.level,
    gpa: parseFloat(m.gpa) || 0.0,
    role: m.role,
    position: m.position,
    address: m.currentAddress || m.address || '',
    hometown: m.hometown,
    projects: projectsStr,
    status: m.status || 'Đang hoạt động',
    leaveDate: m.leaveDate,
    color: m.color || 'bg-blue-500/20 text-blue-300 border-blue-500/30'
  }
}

onMounted(async () => {
  try {
    const response = await memberService.getAllMembers()
    members.value = response.data.map(mapMemberToFrontend)
  } catch (error) {
    console.error('Error fetching members:', error)
  } finally {
    loading.value = false
  }
})

const uniqueMajors = computed(() => [...new Set(members.value.map(m => m.major).filter(m => m))])
const uniqueSemesters = computed(() => [...new Set(members.value.map(m => m.semester).filter(s => s))].sort())
const uniqueLevels = computed(() => [...new Set(members.value.map(m => m.level).filter(l => l))])

const handleSort = (key) => {
  if (sortKey.value === key) {
    sortOrder.value = sortOrder.value === 'asc' ? 'desc' : 'asc'
  } else {
    sortKey.value = key
    sortOrder.value = 'asc'
  }
}

const levelWeight = {
  "lv 1": 1,
  "lv 2": 2,
  "lv 3": 3,
  "chính thức": 4
}
const getLevelWeight = (level) => levelWeight[level?.toLowerCase()] || 0

const processedMembers = computed(() => {
  let result = members.value.filter(m => {
    const isActiveType = props.memberType === 'members-active'
    const statusMatch = isActiveType ? (!m.status || m.status === 'Đang hoạt động') : (m.status === 'Đã nghỉ')

    const matchSearch = m.name.toLowerCase().includes(searchQuery.value.toLowerCase()) || m.id.toLowerCase().includes(searchQuery.value.toLowerCase())
    const matchMajor = filterMajor.value ? m.major === filterMajor.value : true
    const matchSemester = filterSemester.value ? m.semester === filterSemester.value : true
    const matchLevel = filterLevel.value ? m.level === filterLevel.value : true
    
    return statusMatch && matchSearch && matchMajor && matchSemester && matchLevel
  })

  if (sortKey.value) {
    result = result.sort((a, b) => {
      let valA = a[sortKey.value]
      let valB = b[sortKey.value]

      if (sortKey.value === 'level') {
        valA = getLevelWeight(a.level)
        valB = getLevelWeight(b.level)
      }

      if (valA < valB) return sortOrder.value === 'asc' ? -1 : 1
      if (valA > valB) return sortOrder.value === 'asc' ? 1 : -1
      return 0
    })
  }

  return result
})

const openDetails = (member) => {
  selectedMember.value = member
}

const closeDetails = () => {
  selectedMember.value = null
}

const isAddModalOpen = ref(false)

const openAddModal = () => {
  isAddModalOpen.value = true
}

const closeAddModal = () => {
  isAddModalOpen.value = false
}

const submitAddMember = async (newMemberData) => {
  try {
    const backendData = mapMemberToBackend(newMemberData)
    const response = await memberService.createMember(backendData)
    const frontendData = mapMemberToFrontend(response.data)

    members.value.unshift(frontendData)
    closeAddModal()
  } catch (error) {
    console.error('Error adding member:', error)
    alert('Có lỗi xảy ra khi thêm thành viên: ' + (error.response?.data?.message || error.message))
  }
}

const isEditModalOpen = ref(false)
const editingMember = ref({})

const openEditModal = (member) => {
  editingMember.value = {
    ...member,
    projects: member.projects ? member.projects.join(', ') : ''
  }
  isEditModalOpen.value = true
}

const closeEditModal = () => {
  isEditModalOpen.value = false
  editingMember.value = {}
}

const submitEditMember = async (editedData) => {
  if (!editedData.id || !editedData.name) {
    alert("Vui lòng nhập Mã Sinh viên và Họ và tên!")
    return
  }

  try {
    const backendData = mapMemberToBackend(editedData)
    const response = await memberService.updateMember(editedData.dbId, backendData)
    const frontendData = mapMemberToFrontend(response.data)

    const index = members.value.findIndex(m => m.dbId === editedData.dbId)
    if (index !== -1) {
      members.value[index] = frontendData
    }
    closeEditModal()
  } catch (error) {
    console.error('Error updating member:', error)
    alert('Có lỗi xảy ra khi cập nhật thành viên: ' + (error.response?.data?.message || error.message))
  }
}

const isDeleteModalOpen = ref(false)
const memberToDelete = ref(null)

const openDeleteModal = (member) => {
  memberToDelete.value = member
  isDeleteModalOpen.value = true
}

const closeDeleteModal = () => {
  isDeleteModalOpen.value = false
  memberToDelete.value = null
}

const confirmDelete = async () => {
  if (!memberToDelete.value) return

  try {
    await memberService.deleteMember(memberToDelete.value.dbId)
    members.value = members.value.filter(m => m.dbId !== memberToDelete.value.dbId)
    closeDeleteModal()
  } catch (error) {
    console.error('Error deleting member:', error)
    alert('Có lỗi xảy ra khi xóa thành viên: ' + (error.response?.data?.message || error.message))
  }
}

defineExpose({
  openAddModal
})
</script>

<template>
  <div class="glass-panel flex flex-col h-full relative">
    <!-- Toolbar -->
    <MemberToolbar 
      v-model:searchQuery="searchQuery"
      v-model:filterMajor="filterMajor"
      v-model:filterSemester="filterSemester"
      v-model:filterLevel="filterLevel"
      v-model:sortKey="sortKey"
      :uniqueMajors="uniqueMajors"
      :uniqueSemesters="uniqueSemesters"
      :uniqueLevels="uniqueLevels"
      :showAddButton="memberType !== 'members-alumni'"
      @add-member="openAddModal"
    />
    
    <!-- Table -->
    <transition name="fade-table" mode="out-in">
      <MemberTable 
        :key="memberType"
        :members="processedMembers"
        :loading="loading"
        :memberType="memberType"
        :sortKey="sortKey"
        :sortOrder="sortOrder"
        @sort="handleSort"
        @openDetails="openDetails"
        @openEditModal="openEditModal"
        @openDeleteModal="openDeleteModal"
      />
    </transition>

    <!-- Modals -->
    <DetailsMemberModal v-if="selectedMember" :member="selectedMember" @close="closeDetails" />
    <AddMemberModal v-if="isAddModalOpen" @close="closeAddModal" @submit="submitAddMember" />
    <EditMemberModal v-if="isEditModalOpen" :member="editingMember" @close="closeEditModal" @submit="submitEditMember" />
    <DeleteMemberModal v-if="isDeleteModalOpen" :member="memberToDelete" @close="closeDeleteModal" @confirm="confirmDelete" />

  </div>
</template>

<style scoped>
/* Table Transition */
.fade-table-enter-active,
.fade-table-leave-active {
  transition: opacity 0.15s ease, transform 0.15s ease;
}
.fade-table-enter-from {
  opacity: 0;
  transform: translateY(8px);
}
.fade-table-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

/* Custom scrollbar for table and modal */
.overflow-x-auto::-webkit-scrollbar,
.overflow-y-auto::-webkit-scrollbar {
  height: 6px;
  width: 6px;
}
.overflow-x-auto::-webkit-scrollbar-track,
.overflow-y-auto::-webkit-scrollbar-track {
  background: rgba(15, 23, 42, 0.3);
}
.overflow-x-auto::-webkit-scrollbar-thumb,
.overflow-y-auto::-webkit-scrollbar-thumb {
  background: rgba(99, 102, 241, 0.3);
  border-radius: 10px;
}
.overflow-x-auto::-webkit-scrollbar-thumb:hover,
.overflow-y-auto::-webkit-scrollbar-thumb:hover {
  background: rgba(99, 102, 241, 0.6);
}
</style>
