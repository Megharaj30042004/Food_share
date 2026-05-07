import cors from 'cors';
import dotenv from 'dotenv';
import express from 'express';
import nodemailer from 'nodemailer';

dotenv.config();

const app = express();
const port = process.env.PORT || 5001;

app.use(cors({ origin: ['http://localhost:3000', 'http://localhost:8080'] }));
app.use(express.json());

const transporter = nodemailer.createTransport({
  host: process.env.SMTP_HOST,
  port: Number(process.env.SMTP_PORT || 587),
  secure: process.env.SMTP_SECURE === 'true',
  auth: process.env.SMTP_USER
    ? {
        user: process.env.SMTP_USER,
        pass: process.env.SMTP_PASS
      }
    : undefined
});

app.get('/health', (request, response) => {
  response.json({ success: true, message: 'Notification service is running' });
});

app.post('/notify', async (request, response) => {
  const { subject, message } = request.body;

  if (!subject || !message) {
    response.status(400).json({ success: false, message: 'subject and message are required' });
    return;
  }

  try {
    await transporter.sendMail({
      from: process.env.ALERT_FROM,
      to: process.env.ALERT_TO,
      subject,
      text: message
    });
    response.json({ success: true, message: 'Notification sent' });
  } catch (error) {
    response.status(500).json({ success: false, message: error.message });
  }
});

app.listen(port, () => {
  console.log(`FoodShare notification service listening on port ${port}`);
});

