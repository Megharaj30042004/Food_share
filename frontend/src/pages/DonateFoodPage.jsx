import { useState } from 'react';
import { addFood } from '../api.js';

function nextExpiryValue() {
  const date = new Date(Date.now() + 6 * 60 * 60 * 1000);
  date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
  return date.toISOString().slice(0, 16);
}

export default function DonateFoodPage({ user }) {
  const [form, setForm] = useState({
    title: '',
    quantity: '',
    expiryTime: nextExpiryValue(),
    address: '',
    locationLat: '12.9716',
    locationLong: '77.5946',
    description: ''
  });
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setLoading(true);
    setMessage('');
    setError('');

    try {
      await addFood({
        ...form,
        donorId: user.id,
        locationLat: Number(form.locationLat),
        locationLong: Number(form.locationLong)
      });
      setMessage('Donation added and visible to NGOs.');
      setForm({
        title: '',
        quantity: '',
        expiryTime: nextExpiryValue(),
        address: '',
        locationLat: form.locationLat,
        locationLong: form.locationLong,
        description: ''
      });
    } catch (exception) {
      setError(exception.message);
    } finally {
      setLoading(false);
    }
  }

  if (user.role !== 'Donor') {
    return (
      <section className="empty-state">
        <h1>Donate Food</h1>
        <p>Only donor accounts can add food donations.</p>
      </section>
    );
  }

  return (
    <section className="single-column">
      <form className="form-card wide" onSubmit={handleSubmit}>
        <p className="eyebrow">Donor workflow</p>
        <h1>Donate Food</h1>
        {message && <p className="success">{message}</p>}
        {error && <p className="alert">{error}</p>}
        <div className="form-grid">
          <label>
            Food title
            <input value={form.title} onChange={(event) => setForm({ ...form, title: event.target.value })} required />
          </label>
          <label>
            Quantity
            <input placeholder="Example: 50 packets" value={form.quantity} onChange={(event) => setForm({ ...form, quantity: event.target.value })} required />
          </label>
          <label>
            Expiry time
            <input type="datetime-local" value={form.expiryTime} onChange={(event) => setForm({ ...form, expiryTime: event.target.value })} required />
          </label>
          <label>
            Pickup address
            <input value={form.address} onChange={(event) => setForm({ ...form, address: event.target.value })} required />
          </label>
          <label>
            Latitude
            <input type="number" step="0.000001" value={form.locationLat} onChange={(event) => setForm({ ...form, locationLat: event.target.value })} required />
          </label>
          <label>
            Longitude
            <input type="number" step="0.000001" value={form.locationLong} onChange={(event) => setForm({ ...form, locationLong: event.target.value })} required />
          </label>
        </div>
        <label>
          Notes
          <textarea rows="4" value={form.description} onChange={(event) => setForm({ ...form, description: event.target.value })} />
        </label>
        <button className="primary-button" disabled={loading} type="submit">
          {loading ? 'Adding donation...' : 'Add donation'}
        </button>
      </form>
    </section>
  );
}

