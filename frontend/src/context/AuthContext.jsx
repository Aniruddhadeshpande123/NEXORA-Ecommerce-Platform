import { createContext, useContext, useState } from "react";

const AuthContext = createContext(null);

// Check whether the JWT token has expired
function isTokenExpired(token) {
  try {
    const base64 = token.split(".")[1]
      .replace(/-/g, "+")
      .replace(/_/g, "/");

    const payload = JSON.parse(atob(base64));

    return !payload.exp || payload.exp * 1000 <= Date.now();
  } catch {
    return true;
  }
}

export function AuthProvider({ children }) {

  const [user, setUser] = useState(() => {
    try {
      const savedUser = JSON.parse(
        localStorage.getItem("nexora_user")
      );

      if (!savedUser?.token || isTokenExpired(savedUser.token)) {
        localStorage.removeItem("nexora_user");
        return null;
      }

      return savedUser;
    } catch {
      localStorage.removeItem("nexora_user");
      return null;
    }
  });

  const login = (userData) => {
    if (!userData?.token || isTokenExpired(userData.token)) {
      throw new Error("Invalid or expired login token");
    }

    setUser(userData);

    localStorage.setItem(
      "nexora_user",
      JSON.stringify(userData)
    );
  };

  const logout = () => {
    setUser(null);
    localStorage.removeItem("nexora_user");
  };

  const token = user?.token || null;

  const isAuthenticated =
    !!token && !isTokenExpired(token);

  const isAdmin =
    isAuthenticated && user?.role === "ADMIN";

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        login,
        logout,
        isAdmin,
        isAuthenticated
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);