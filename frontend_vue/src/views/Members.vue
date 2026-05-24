<script setup>
import { ref, computed, onMounted } from 'vue'
import MemberToolbar from '../components/members/MemberToolbar.vue'
import MemberTable from '../components/members/MemberTable.vue'
import DetailsMemberModal from '../components/members/modals/DetailsMemberModal.vue'
import AddMemberModal from '../components/members/modals/AddMemberModal.vue'
import EditMemberModal from '../components/members/modals/EditMemberModal.vue'
import DeleteMemberModal from '../components/members/modals/DeleteMemberModal.vue'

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

const mockMembers = [
  { id: "SV001", name: "Nguyễn Văn A", semester: "Kỳ 6", level: "Chính thức", major: "Web", position: "Dev", role: "Leader", email: "nva@ptpm.edu.vn", phone: "0987654321", address: "123 Cầu Giấy, Hà Nội", hometown: "Thái Bình", gpa: 3.8, projects: ["Quản lý nhà hàng", "Web bán hàng online"], status: "Đang hoạt động" },
  { id: "SV002", name: "Trần Thị B", semester: "Kỳ 4", level: "lv 3", major: "Mobile", position: "Dev", role: "Mentor", email: "ttb@ptpm.edu.vn", phone: "0912345678", address: "456 Xuân Thủy, Hà Nội", hometown: "Nam Định", gpa: 3.6, projects: ["App đặt xe", "Quản lý Khách sạn"], status: "Đang hoạt động" },
  { id: "SV003", name: "Lê Văn C", semester: "Kỳ 3", level: "lv 2", major: "AI", position: "Dev", role: "Member", email: "lvc@ptpm.edu.vn", phone: "0901234567", address: "789 Hồ Tùng Mậu, Hà Nội", hometown: "Nghệ An", gpa: 3.5, projects: ["Nhận diện khuôn mặt"], status: "Đang hoạt động" },
  { id: "SV004", name: "Phạm Thị D", semester: "Kỳ 2", level: "lv 1", major: "Web", position: "Test", role: "Member", email: "ptd@ptpm.edu.vn", phone: "0934567890", address: "321 Mỹ Đình, Hà Nội", hometown: "Thanh Hóa", gpa: 3.2, projects: [], status: "Đang hoạt động" },
  { id: "SV005", name: "Hoàng Văn E", semester: "Kỳ 5", level: "Chính thức", major: "Unity", position: "Dev", role: "Member", email: "hve@ptpm.edu.vn", phone: "0976543210", address: "654 Nguyễn Trãi, Hà Nội", hometown: "Hải Phòng", gpa: 3.9, projects: ["Game sinh tồn 3D", "Mô phỏng thực tế ảo"], status: "Đang hoạt động" }
]

onMounted(() => {
  setTimeout(() => {
    members.value = mockMembers
    loading.value = false
  }, 500)
})

const uniqueMajors = computed(() => [...new Set(members.value.map(m => m.major))])
const uniqueSemesters = computed(() => [...new Set(members.value.map(m => m.semester))].sort())
const uniqueLevels = computed(() => [...new Set(members.value.map(m => m.level))])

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

const submitAddMember = (newMemberData) => {
  if (!newMemberData.id || !newMemberData.name) {
    alert("Vui lòng nhập Mã Sinh viên và Họ và tên!")
    return
  }

  const projectsArray = newMemberData.projects 
    ? newMemberData.projects.split(',').map(p => p.trim()).filter(p => p) 
    : []

  const memberToAdd = {
    ...newMemberData,
    gpa: parseFloat(newMemberData.gpa) || 0,
    projects: projectsArray
  }
  
  members.value.unshift(memberToAdd)
  closeAddModal()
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

const submitEditMember = (editedData) => {
  if (!editedData.id || !editedData.name) {
    alert("Vui lòng nhập Mã Sinh viên và Họ và tên!")
    return
  }

  const index = members.value.findIndex(m => m.id === editedData.id)
  if (index !== -1) {
    const projectsArray = editedData.projects 
      ? editedData.projects.split(',').map(p => p.trim()).filter(p => p) 
      : []

    members.value[index] = {
      ...editedData,
      gpa: parseFloat(editedData.gpa) || 0,
      projects: projectsArray,
      leaveDate: editedData.status === 'Đã nghỉ' 
        ? (editedData.leaveDate || new Date().toISOString().split('T')[0]) 
        : ''
    }
  }
  
  closeEditModal()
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

const confirmDelete = () => {
  if (memberToDelete.value) {
    members.value = members.value.filter(m => m.id !== memberToDelete.value.id)
  }
  closeDeleteModal()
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
    />
    
    <!-- Table -->
    <MemberTable 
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

    <!-- Modals -->
    <DetailsMemberModal v-if="selectedMember" :member="selectedMember" @close="closeDetails" />
    <AddMemberModal v-if="isAddModalOpen" @close="closeAddModal" @submit="submitAddMember" />
    <EditMemberModal v-if="isEditModalOpen" :member="editingMember" @close="closeEditModal" @submit="submitEditMember" />
    <DeleteMemberModal v-if="isDeleteModalOpen" :member="memberToDelete" @close="closeDeleteModal" @confirm="confirmDelete" />

  </div>
</template>

<style scoped>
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
