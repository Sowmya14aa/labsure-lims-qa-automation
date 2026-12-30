import React, { createContext, useContext, useEffect, useState } from 'react';
import { authApi } from '../api/services';
import { RoleName, User } from '../types';

interface AuthContextValue {
  user: User | null;
  token: string | null;
  loading: boolean;
  login: (username: string, password: string) => Promise<User>;
  logout: () => Promise<void>;
  hasRole: (...roles: RoleName[]) => boolean;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<User | null>(() => {
    const raw = localStorage.getItem('labsure_user');
    return raw ? (JSON.parse(raw) as User) : null;
  });
  const [token, setToken] = useState<string | null>(() => localStorage.getItem('labsure_token'));
  const [loading, setLoading] = useState<boolean>(!!localStorage.getItem('labsure_token'));

  useEffect(() => {
    if (!token) {
      setLoading(false);
      return;
    }
    authApi
      .me()
      .then((u) => {
        setUser(u);
        localStorage.setItem('labsure_user', JSON.stringify(u));
      })
      .catch(() => {
        localStorage.removeItem('labsure_token');
        localStorage.removeItem('labsure_user');
        setToken(null);
        setUser(null);
      })
      .finally(() => setLoading(false));
  }, [token]);

  const login = async (username: string, password: string): Promise<User> => {
    const res = await authApi.login(username, password);
    localStorage.setItem('labsure_token', res.token);
    localStorage.setItem('labsure_user', JSON.stringify(res.user));
    setToken(res.token);
    setUser(res.user);
    return res.user;
  };

  const logout = async () => {
    try {
      await authApi.logout();
    } catch {
      // Ignore network error during logout cleanup
    } finally {
      localStorage.removeItem('labsure_token');
      localStorage.removeItem('labsure_user');
      setToken(null);
      setUser(null);
    }
  };

  const hasRole = (...roles: RoleName[]) => {
    if (!user) return false;
    return roles.some((r) => user.roles.includes(r));
  };

  return (
    <AuthContext.Provider value={{ user, token, loading, login, logout, hasRole }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
