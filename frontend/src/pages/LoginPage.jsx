import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { login } from '../api.js';

export default function LoginPage({ onLogin }) {
  const navigate = useNavigate();
  const [form, setForm] = useState({ email: 'ngo@foodshare.test', password: 'password123' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setLoading(true);
    setError('');
    try {
      const user = await login(form);
      onLogin(user);
      navigate('/dashboard');
    } catch (exception) {
      setError(exception.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="auth-grid">
      <div className="intro-panel">
        <p className="eyebrow">Redistribute surplus with speed</p>
        <h1>Connect food donors with NGOs and volunteers before meals go to waste.</h1>
        <p>
          FoodShare keeps available donations visible, mapped, and ready for action.
        </p>
      </div>

      <form className="form-card" onSubmit={handleSubmit}>
        <h2>Login</h2>
        {error && <p className="alert">{error}</p>}
        <label>
          Email
          <input
            type="email"
            value={form.email}
            onChange={(event) => setForm({ ...form, email: event.target.value })}
            required
          />
        </label>
        <label>
          Password
          <input
            type="password"
            value={form.password}
            onChange={(event) => setForm({ ...form, password: event.target.value })}
            required
          />
        </label>
        <button className="primary-button" disabled={loading} type="submit">
          {loading ? 'Logging in...' : 'Login'}
        </button>
        <p className="muted">New here? <Link to="/signup">Create an account</Link></p>
      </form>
    </section>
  );
}

