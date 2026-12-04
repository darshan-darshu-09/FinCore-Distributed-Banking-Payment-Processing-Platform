import React, { createContext, useContext, useMemo, useState } from 'react';
import { authApi } from '../api/client';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem('fincore_user');
    return stored ? JSON.parse(stored) : null;
  });

  const [token, setToken] = useState(() => localStorage.getItem('fincore_token'));

  const persistSession = (authData) => {
    const sessionUser = {
      userId: authData.userId,
      fullName: authData.fullName,
      email: authData.email,
      role: authData.role
    };
    localStorage.setItem('fincore_token', authData.token);
    localStorage.setItem('fincore_user', JSON.stringify(sessionUser));
    setToken(authData.token);
    setUser(sessionUser);
    return sessionUser;
  };

  const login = async (email, password) => {
    const { data } = await authApi.login({ email, password });
    return persistSession(data);
  };

  const register = async (formData) => {
    const { data } = await authApi.register(formData);
    return persistSession(data);
  };

  const logout = () => {
    localStorage.removeItem('fincore_token');
    localStorage.removeItem('fincore_user');
    setToken(null);
    setUser(null);
  };

  const value = useMemo(
    () => ({
      user,
      token,
      isAuthenticated: Boolean(token && user),
      isAdmin: user?.role === 'ADMIN',
      login,
      register,
      logout
    }),
    [user, token]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return context;
}