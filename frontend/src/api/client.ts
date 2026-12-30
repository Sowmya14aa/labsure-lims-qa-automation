import axios, { AxiosError } from 'axios';
import { ApiErrorPayload } from '../types';

const baseURL = import.meta.env.VITE_API_BASE_URL || '/api';

export const api = axios.create({
  baseURL,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('labsure_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error: AxiosError<ApiErrorPayload>) => {
    const reqUrl = error.config?.url || '';
    if (error.response?.status === 401 && !reqUrl.includes('/auth/login')) {
      localStorage.removeItem('labsure_token');
      localStorage.removeItem('labsure_user');
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export function extractErrorMessage(err: unknown): string {
  if (axios.isAxiosError(err)) {
    const data = err.response?.data as ApiErrorPayload | undefined;
    if (data?.validationErrors) {
      const first = Object.values(data.validationErrors)[0];
      if (first) return first;
    }
    if (data?.message) return data.message;
    if (err.message) return err.message;
  }
  return 'An unexpected error occurred. Please try again.';
}
