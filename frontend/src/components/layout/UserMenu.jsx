import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";

export default function UserMenu() {
  const { user, logout, isAdmin, isAuthenticated } = useAuth();
  const navigate = useNavigate();

  // Handle logout
  const handleLogout = () => {
    logout();
    navigate("/", { replace: true });
  };

  // Show Login and Register for unauthenticated users
  if (!isAuthenticated) {
    return (
      <span className="user-menu">
        <Link to="/login">Login</Link>
        <Link to="/register">Register</Link>
      </span>
    );
  }

  // Show authenticated user details
  return (
    <span className="user-menu">
      <span>Hi, {user.name}</span>

      {isAdmin && <Link to="/admin">Admin</Link>}

      <button onClick={handleLogout}>Logout</button>
    </span>
  );
}