# FoodShare

FoodShare is a full-stack web app for redistributing surplus food from donors such as hotels and hostels to NGOs and volunteers.

## Tech Stack

- Frontend: React functional components and hooks, React Router, React Leaflet, standard CSS
- Backend: Java Servlets, Maven, JDBC
- Database: MySQL
- Maps: Leaflet.js with OpenStreetMap tiles
- Notifications: Optional NodeMailer microservice

## Directory Structure

```text
FoodShare/
  backend/
    pom.xml
    src/main/java/com/foodshare/...
    src/main/webapp/WEB-INF/web.xml
  database/
    schema.sql
  frontend/
    package.json
    vite.config.js
    src/...
  notification-service/
    package.json
    server.js
    .env.example
  README.md
```

## Database Setup

1. Start MySQL.
2. Run the schema:

```bash
mysql -u root -p < database/schema.sql
```

The schema creates:

- `users` with roles `Donor`, `Volunteer`, and `NGO`
- `pickups` with latitude, longitude, and optional volunteer assignment
- `food_items` with quantity, expiry time, status, donor, and pickup location reference

## Backend Setup

From `backend/`:

```bash
mvn clean package
```

Deploy `target/foodshare-backend.war` to Tomcat 10+.

Default database settings:

- URL: `jdbc:mysql://localhost:3306/foodshare?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
- User: `root`
- Password: `password`

Override them with environment variables:

```bash
DB_URL="jdbc:mysql://localhost:3306/foodshare?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
DB_USER="root"
DB_PASSWORD="your_password"
NOTIFICATION_URL="http://localhost:5001/notify"
```

Backend API runs under:

```text
http://localhost:8080/foodshare-backend/api
```

Available endpoints:

- `POST /api/signup`
- `POST /api/login`
- `POST /api/add-food`
- `GET /api/get-food`
- `GET /api/health`

## Frontend Setup

From `frontend/`:

```bash
npm install
npm run dev
```

The React app runs on:

```text
http://localhost:3000
```

If your backend is deployed at a different URL, create `frontend/.env`:

```bash
VITE_API_BASE_URL=http://localhost:8080/foodshare-backend/api
```

## Notification Service Setup

The backend can optionally notify a NodeMailer microservice whenever a new donation is added.

From `notification-service/`:

```bash
npm install
cp .env.example .env
npm start
```

Configure `.env` with SMTP credentials. Then set this for the Java backend:

```bash
NOTIFICATION_URL=http://localhost:5001/notify
```

## Demo Flow

1. Sign up as a `Donor`.
2. Add a donation with quantity, expiry time, pickup address, latitude, and longitude.
3. Sign up or log in as an `NGO`.
4. Open the dashboard to see available food in a list and on the Leaflet map.

