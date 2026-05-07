const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/foodshare-backend/api';

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {})
    },
    ...options
  });

  const payload = await response.json();
  if (!response.ok || !payload.success) {
    throw new Error(payload.message || 'Request failed');
  }
  return payload.data;
}

export function login(credentials) {
  return request('/login', {
    method: 'POST',
    body: JSON.stringify(credentials)
  });
}

export function signup(user) {
  return request('/signup', {
    method: 'POST',
    body: JSON.stringify(user)
  });
}

export function addFood(foodItem) {
  return request('/add-food', {
    method: 'POST',
    body: JSON.stringify(foodItem)
  });
}

export function getFood() {
  return request('/get-food');
}

