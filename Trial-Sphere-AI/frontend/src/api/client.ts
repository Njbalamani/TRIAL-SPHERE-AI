import axios from 'axios';
const api = axios.create({ baseURL: import.meta.env.VITE_API_BASE || '/api', timeout: 15000 });
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('ts_token');
  if (token) { config.headers = config.headers || {}; config.headers.Authorization = `Bearer ${token}`; }
  return config;
});
api.interceptors.response.use(r=>r, (err) => {
  if (err?.response?.status === 401) {
    localStorage.removeItem('ts_token'); localStorage.removeItem('ts_user');
    if (window.location.pathname.startsWith('/app')) window.location.href = '/login';
  }
  return Promise.reject(err);
});
export default api;
export const getError = (e: any) => e?.response?.data?.message || e?.message || 'Request failed';
