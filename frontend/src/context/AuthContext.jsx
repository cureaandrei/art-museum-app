import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { api, setUnauthorizedHandler } from '../api/client.js';

const AuthContext = createContext(null);

function decodeJwt(token) {
  try {
    const payload = token.split('.')[1];
    const json = atob(payload.replace(/-/g, '+').replace(/_/g, '/'));
    return JSON.parse(json);
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const [accessToken, setAccessToken] = useState(() => localStorage.getItem('accessToken'));

  const claims = useMemo(() => (accessToken ? decodeJwt(accessToken) : null), [accessToken]);
  const role = claims?.role || null;
  const userId = claims?.sub || null;
  const username = claims?.username || null;

  useEffect(() => {
    setUnauthorizedHandler(() => logout());
  }, []);

  const login = async (usernameInput, password) => {
    const { data } = await api.post('/api/auth/login', {
      username: usernameInput,
      password,
    });
    localStorage.setItem('accessToken', data.accessToken);
    localStorage.setItem('refreshToken', data.refreshToken);
    setAccessToken(data.accessToken);
    return data;
  };

  const logout = async () => {
    const refreshToken = localStorage.getItem('refreshToken');
    try {
      if (refreshToken) await api.post('/api/auth/logout', { refreshToken });
    } catch (_) {
      /* ignore */
    }
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    setAccessToken(null);
  };

  const value = {
    accessToken,
    role,
    userId,
    username,
    isAuthenticated: !!accessToken,
    hasRole: (...roles) => roles.includes(role),
    login,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
