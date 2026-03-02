import React, { createContext, useContext, useState, useEffect, useMemo, useCallback } from "react";

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const initAuth = () => {
      try {
        const savedUser = localStorage.getItem("user");
        if (savedUser) {
          const parsed = JSON.parse(savedUser);
          if (parsed?.token && parsed?.role) {
            setUser(parsed);
          } else {
            localStorage.removeItem("user");
          }
        }
      } catch { 
        // Đã xóa bỏ hoàn toàn biến (_) để fix lỗi no-unused-vars
        localStorage.removeItem("user");
      } finally {
        setLoading(false);
      }
    };
    initAuth();
  }, []);

  const login = useCallback((userData) => {
    if (!userData || !userData.token) return;
    localStorage.setItem("user", JSON.stringify(userData));
    setUser(userData);
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem("user");
    setUser(null);
    window.location.href = "/login";
  }, []);

  const value = useMemo(() => ({
    user,
    loading,
    login,
    logout,
    isAuthenticated: !!(user && user.token),
    isAdmin: user?.role === "ROLE_ADMIN"
  }), [user, loading, login, logout]);

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
};

// Hook này vẫn để ở đây, nhưng nếu máy bạn vẫn báo lỗi Fast Refresh, 
// bạn hãy tạm thời comment đoạn check 'isAdmin' ở file khác xem sao.
export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
};