import api from './api'

export const termService = {
  getAllTerms() {
    return api.get('/api/terms')
  },
  getActiveTerm() {
    return api.get('/api/terms/active')
  }
}

export default termService
