import { Link, NavLink } from 'react-router-dom';

export default function Header({ user, onLogout }) {
  return (
    <header className="site-header">
      <Link className="brand" to="/">
        <span className="brand-mark">FS</span>
        <span>FoodShare</span>
      </Link>

      <nav className="nav-links">
        {user && <NavLink to="/dashboard">Dashboard</NavLink>}
        {user?.role === 'Donor' && <NavLink to="/donate">Donate Food</NavLink>}
        {!user && <NavLink to="/login">Login</NavLink>}
        {!user && <NavLink to="/signup">Signup</NavLink>}
        {user && (
          <>
            <span className="user-pill">{user.name} · {user.role}</span>
            <button className="ghost-button" type="button" onClick={onLogout}>Logout</button>
          </>
        )}
      </nav>
    </header>
  );
}

