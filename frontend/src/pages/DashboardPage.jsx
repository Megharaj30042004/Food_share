import { useEffect, useMemo, useState } from 'react';
import { getFood } from '../api.js';
import FoodMap from '../components/FoodMap.jsx';

export default function DashboardPage({ user }) {
  const [foodItems, setFoodItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  async function loadFood() {
    setLoading(true);
    setError('');
    try {
      setFoodItems(await getFood());
    } catch (exception) {
      setError(exception.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadFood();
  }, []);

  const stats = useMemo(() => ({
    donations: foodItems.length,
    packets: foodItems.reduce((total, item) => {
      const match = String(item.quantity).match(/\d+/);
      return total + (match ? Number(match[0]) : 0);
    }, 0)
  }), [foodItems]);

  return (
    <section className="dashboard">
      <div className="dashboard-heading">
        <div>
          <p className="eyebrow">Live redistribution board</p>
          <h1>Available food near you</h1>
        </div>
        <button className="ghost-button" type="button" onClick={loadFood}>Refresh</button>
      </div>

      <div className="stats-row">
        <div>
          <span>{stats.donations}</span>
          <p>Open donations</p>
        </div>
        <div>
          <span>{stats.packets}</span>
          <p>Estimated packets</p>
        </div>
        <div>
          <span>{user.role}</span>
          <p>Current role</p>
        </div>
      </div>

      {error && <p className="alert">{error}</p>}
      {loading ? (
        <p className="loading">Loading available donations...</p>
      ) : (
        <div className="dashboard-grid">
          <div className="list-panel">
            {foodItems.length === 0 && <p className="muted">No available food right now.</p>}
            {foodItems.map((item) => (
              <article className="food-card" key={item.id}>
                <div>
                  <h2>{item.title}</h2>
                  <p>{item.description || 'Ready for coordinated pickup.'}</p>
                </div>
                <dl>
                  <div><dt>Quantity</dt><dd>{item.quantity}</dd></div>
                  <div><dt>Expires</dt><dd>{new Date(item.expiryTime).toLocaleString()}</dd></div>
                  <div><dt>Donor</dt><dd>{item.donorName}</dd></div>
                  <div><dt>Pickup</dt><dd>{item.address}</dd></div>
                </dl>
              </article>
            ))}
          </div>
          <FoodMap foodItems={foodItems} />
        </div>
      )}
    </section>
  );
}

