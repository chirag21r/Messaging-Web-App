import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 10000, // 10 second timeout
});

// Add response interceptor for error handling
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.code === 'ECONNREFUSED' || error.message.includes('Network Error')) {
      console.error('Backend is not running or not accessible. Make sure backend is running on', API_BASE_URL);
    }
    return Promise.reject(error);
  }
);

export const messageService = {
  getAllMessages: (page = 0, size = 20) => 
    api.get(`/messages?page=${page}&size=${size}`),
  
  getUrgentMessages: (page = 0, size = 20) => 
    api.get(`/messages/urgent?page=${page}&size=${size}`),
  
  getUnreadMessages: (page = 0, size = 20) => 
    api.get(`/messages/unread?page=${page}&size=${size}`),
  
  searchMessages: (query, page = 0, size = 20) => 
    api.get(`/messages/search?query=${encodeURIComponent(query)}&page=${page}&size=${size}`),
  
  getMessageById: (id) => 
    api.get(`/messages/${id}`),
  
  getMessagesByUserId: (userId) => 
    api.get(`/messages/user/${userId}`),
  
  createMessage: (userId, messageBody) => 
    api.post('/messages', { userId, messageBody }),
  
  respondToMessage: (id, response, agentName) => 
    api.post(`/messages/${id}/respond`, { response, agentName }),
  
  markAsRead: (id) => 
    api.put(`/messages/${id}/read`),
  
  getDashboardStats: () => 
    api.get('/messages/stats'),
};

export const cannedMessageService = {
  getAll: () => api.get('/canned-messages'),
  getByCategory: (category) => api.get(`/canned-messages/category/${category}`),
  create: (data) => api.post('/canned-messages', data),
  update: (id, data) => api.put(`/canned-messages/${id}`, data),
  delete: (id) => api.delete(`/canned-messages/${id}`),
};

export const customerService = {
  getAll: () => api.get('/customers'),
  getByUserId: (userId) => api.get(`/customers/${userId}`),
  update: (userId, data) => api.put(`/customers/${userId}`, data),
};

export const csvImportService = {
  importFromFile: (file) => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post('/import/csv', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
  importFromPath: (path) => api.post('/import/csv/path', { path }),
};

export default api;

