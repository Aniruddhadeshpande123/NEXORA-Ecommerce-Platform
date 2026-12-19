
import { Link, useNavigate } from 'react-router-dom';
import { FiUser, FiLogOut } from 'react-icons/fi';
import { useAuth } from '../../context/AuthContext';

export default function UserMenu() {
  const {
    user,
    logout,
    isAdmin,
    isAuthenticated,
  } = useAuth();

  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/', { replace: true });
  };

  if (!isAuthenticated) {
    return (
      <div className="user-menu">
        <Link to="/login">
          Login
        </Link>

        <Link to="/register">
          Register
        </Link>
      </div>
    );
  }

  return (
    <div className="user-menu">

      <FiUser aria-hidden="true" />

      <span
        className="user-menu__name"
        title={user?.name}
      >
        Hi, {user?.name}
      </span>

      {isAdmin ? (
        <Link to="/admin">
          Admin
        </Link>
      ) : (
        <Link to="/my-orders">
          Orders
        </Link>
      )}

      <button
        type="button"
        onClick={handleLogout}
        aria-label="Logout"
        title="Logout"
      >
        <FiLogOut aria-hidden="true" />
      </button>

    </div>
  );
}
