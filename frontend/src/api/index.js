import request from './request'

export const plantAPI = {
  getPlantPage(params) {
    return request.get('/plant/list', { params })
  },
  getPlantDetail(id) {
    return request.get(`/plant/${id}`)
  },
  getRecommendPlants() {
    return request.get('/plant/home/recommend')
  },
  searchPlants(keyword) {
    return request.get('/plant/list', { params: { pageNum: 1, pageSize: 50, keyword } })
  },
  addPlant(data) {
    return request.post('/plant', data)
  },
  updatePlant(id, data) {
    return request.put(`/plant/${id}`, data)
  },
  deletePlant(id) {
    return request.delete(`/plant/${id}`)
  }
}

export const categoryAPI = {
  getAllCategories() {
    return request.get('/category/list')
  }
}

export const cultureAPI = {
  getStoryPage(params) {
    return request.get('/culture/list', { params })
  },
  getHomeRecommend() {
    return request.get('/culture/home/recommend')
  },
  getStoryDetail(id) {
    return request.get(`/culture/${id}`)
  },
  addStory(data) {
    return request.post('/culture', data)
  },
  updateStory(id, data) {
    return request.put(`/culture/${id}`, data)
  },
  deleteStory(id) {
    return request.delete(`/culture/${id}`)
  }
}

export const questionAPI = {
  getQuestionPage(params) {
    return request.get('/question/list', { params })
  },
  getQuestionDetail(id) {
    return request.get(`/question/${id}`)
  },
  publishQuestion(data) {
    return request.post('/question', data)
  }
}

export const answerAPI = {
  getAnswersByQuestionId(questionId) {
    return request.get(`/answer/list/${questionId}`)
  },
  publishAnswer(data) {
    return request.post('/answer', data)
  }
}

export const userAPI = {
  login(data) {
    return request.post('/user/login', data)
  },
  register(data) {
    return request.post('/user/register', data)
  },
  getUserInfo(id) {
    return request.get(`/user/info/${id}`)
  },
  getCurrentUser() {
    return request.get('/user/current')
  },
  changePassword(data) {
    return request.post('/user/changePassword', data)
  },
  updateUserInfo(id, data) {
    return request.put(`/user/${id}`, data)
  }
}

export const uploadAPI = {
  uploadImage(data) {
    return request.post('/upload', data, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  submitPlant(data) {
    return request.post('/plant-upload/submit', data)
  },
  getPendingPlants(params) {
    return request.get('/plant-upload/pending', { params })
  },
  approvePlant(id) {
    return request.post(`/plant-upload/approve/${id}`)
  },
  rejectPlant(id, reason) {
    return request.post('/plant-upload/reject', { id, reason })
  },
  submitStory(data) {
    return request.post('/story-upload/submit', data)
  },
  getPendingStories(params) {
    return request.get('/story-upload/pending', { params })
  },
  approveStory(id) {
    return request.post(`/story-upload/approve/${id}`)
  },
  rejectStory(id, reason) {
    return request.post('/story-upload/reject', { id, reason })
  }
}

export const aiAPI = {
  askQuestion(param) {
    return request.post('/ai/answer', param)
  },
  chat(message) {
    return request.post('/ai/chat', { message })
  }
}
