import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { useMemo, useState } from 'react';
import Header from './components/Header.jsx';
import LoginPage from './pages/LoginPage.jsx';
import SignupPage from './pages/SignupPage.jsx';
import DashboardPage from './pages/DashboardPage.jsx';
import DonateFoodPage from './pages/DonateFoodPage.jsx';

const savedUser = localStorage.getItem('foodshare-user');

export default function App() {
  const [user, setUser] = useState(savedUser ? JSON.parse(savedUser) : null);

  const auth = useMemo(() => ({
    user,
    setUser: (nextUser) => {
      setUser(nextUser);
      if (nextUser) {
        localStorage.setItem('foodshare-user', JSON.stringify(nextUser));
      } else {
        localStorage.removeItem('foodshare-user');
      }
    }
  }), [user]);

  return (
    <BrowserRouter>
      <Header user={auth.user} onLogout={() => auth.setUser(null)} />
      <main className="app-shell">
        <Routes>
          <Route path="/" element={<Navigate to={user ? '/dashboard' : '/login'} replace />} />
          <Route path="/login" element={<LoginPage onLogin={auth.setUser} />} />
          <Route path="/signup" element={<SignupPage onSignup={auth.setUser} />} />
          <Route
            path="/dashboard"
            element={user ? <DashboardPage user={user} /> : <Navigate to="/login" replace />}
          />
          <Route
            path="/donate"
            element={user ? <DonateFoodPage user={user} /> : <Navigate to="/login" replace />}
          />
        </Routes>
      </main>
    </BrowserRouter>
  );
}

