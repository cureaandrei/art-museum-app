import axios from 'axios';

const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

export const api = axios.create({ baseURL });

let onUnauthorized = null;
export const setUnauthorizedHandler = (fn) => { onUnauthorized = fn; };

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken');
  if (token) {
    config.headers = config.headers || {};
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (resp) => resp,
  async (error) => {
    if (error.response?.status === 401) {
      const refreshToken = localStorage.getItem('refreshToken');
      const original = error.config;
      if (refreshToken && !original._retry && !original.url.includes('/api/auth/')) {
        original._retry = true;
        try {
          const r = await axios.post(`${baseURL}/api/auth/refresh`, { refreshToken });
          localStorage.setItem('accessToken', r.data.accessToken);
          localStorage.setItem('refreshToken', r.data.refreshToken);
          original.headers.Authorization = `Bearer ${r.data.accessToken}`;
          return api(original);
        } catch (_) {
          // fall through to logout
        }
      }
      if (onUnauthorized) onUnauthorized();
    }
    return Promise.reject(error);
  }
);
