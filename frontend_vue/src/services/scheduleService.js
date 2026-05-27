import api from './api'

export const scheduleService = {
  getSchedules(startDate, endDate) {
    return api.get('/api/schedules', {
      params: { startDate, endDate }
    })
  },

  getSchedulesByMember(memberId) {
    return api.get(`/api/schedules/member/${memberId}`)
  },

  createSchedule(scheduleData) {
    return api.post('/api/schedules', scheduleData)
  },

  deleteSchedule(id) {
    return api.delete(`/api/schedules/${id}`)
  }
}

export default scheduleService
