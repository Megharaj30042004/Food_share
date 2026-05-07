import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { signup } from '../api.js';

export default function SignupPage({ onSignup }) {
  const navigate = useNavigate();
  const [form, setForm] = useState({
    name: '',
    email: '',
    password: '',
    phone: '',
    role: 'NGO'
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setLoading(true);
    setError('');
    try {
      const user = await signup(form);
      onSignup(user);
      navigate('/dashboard');
    } catch (exception) {
      setError(exception.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="single-column">
      <form className="form-card wide" onSubmit={handleSubmit}>
        <h2>Create your FoodShare account</h2>
        {error && <p className="alert">{error}</p>}
        <div className="form-grid">
          <label>
            Name
            <input value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} required />
          </label>
          <label>
            Email
            <input type="email" value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} required />
          </label>
          <label>
            Password
            <input type="password" minLength="6" value={form.password} onChange={(event) => setForm({ ...form, password: event.target.value })} required />
          </label>
          <label>
            Phone
            <input value={form.phone} onChange={(event) => setForm({ ...form, phone: event.target.value })} />
          </label>
          <label>
            Role
            <select value={form.role} onChange={(event) => setForm({ ...form, role: event.target.value })}>
              <option>NGO</option>
              <option>Donor</option>
              <option>Volunteer</option>
            </select>
          </label>
        </div>
        <button className="primary-button" disabled={loading} type="submit">
          {loading ? 'Creating account...' : 'Create account'}
        </button>
        <p className="muted">Already registered? <Link to="/login">Login</Link></p>
      </form>
    </section>
  );
}

