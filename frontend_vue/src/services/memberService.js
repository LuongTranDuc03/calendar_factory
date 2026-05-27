import api from './api'

export const memberService = {
  getAllMembers() {
    return api.get('/api/members')
  },

  getMemberById(id) {
    return api.get(`/api/members/${id}`)
  },

  createMember(memberData) {
    return api.post('/api/members', memberData)
  },

  updateMember(id, memberData) {
    return api.put(`/api/members/${id}`, memberData)
  },

  deleteMember(id) {
    return api.delete(`/api/members/${id}`)
  }
}

export default memberService
