import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('fincore_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      const path = window.location.pathname;
      if (path !== '/login' && path !== '/register') {
        localStorage.removeItem('fincore_token');
        localStorage.removeItem('fincore_user');
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export const formatINR = (amount) => {
  const num = Number(amount || 0);
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    minimumFractionDigits: 2
  }).format(num);
};

export const formatDateTime = (isoString) => {
  if (!isoString) return '-';
  return new Date(isoString).toLocaleString('en-IN', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  });
};

export const authApi = {
  login: (payload) => api.post('/auth/login', payload),
  register: (payload) => api.post('/auth/register', payload),
  getAllUsers: () => api.get('/auth/users')
};

export const userApi = {
  getMyProfile: () => api.get('/users/me'),
  updateMyProfile: (payload) => api.put('/users/me', payload),
  getAllCustomers: () => api.get('/users')
};

export const accountApi = {
  getMyAccounts: () => api.get('/accounts/me'),
  createAccount: (payload) => api.post('/accounts', payload),
  getAccountByNumber: (accountNumber) => api.get(`/accounts/${accountNumber}`),
  getBalance: (accountNumber) => api.get(`/accounts/${accountNumber}/balance`),
  updateStatus: (accountNumber, status) => api.patch(`/accounts/${accountNumber}/status`, { status }),
  getAllAccounts: () => api.get('/accounts')
};

export const paymentApi = {
  transfer: (payload, idempotencyKey) =>
    api.post('/payments/transfer', payload, {
      headers: idempotencyKey ? { 'Idempotency-Key': idempotencyKey } : {}
    }),
  getMyPayments: () => api.get('/payments/me'),
  getByReference: (reference) => api.get(`/payments/${reference}`),
  getAllPayments: () => api.get('/payments'),
  getStats: () => api.get('/payments/stats')
};

export const ledgerApi = {
  getByReference: (reference) => api.get(`/ledger/reference/${reference}`),
  getByAccount: (accountNumber) => api.get(`/ledger/account/${accountNumber}`),
  getAll: () => api.get('/ledger')
};

export const fraudApi = {
  getMyFlagged: () => api.get('/fraud/flagged/me'),
  getAllFlagged: () => api.get('/fraud/flagged')
};

export const notificationApi = {
  getMyNotifications: () => api.get('/notifications/me'),
  markAsRead: (id) => api.patch(`/notifications/${id}/read`)
};

export default api;