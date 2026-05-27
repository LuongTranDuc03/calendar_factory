import api from './api'

export const shiftService = {
  getAllShifts() {
    return api.get('/api/shifts')
  }
}

export default shiftService
