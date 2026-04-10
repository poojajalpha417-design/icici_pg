// src/services/subscriptionApi.js

const BASE_URL = import.meta.env.VITE_API_BASE_URL === 'http://localhost:8080'
  ? ''
  : (import.meta.env.VITE_API_BASE_URL || '');

const handleResponse = async (res) => {
  const data = await res.json();
  if (!res.ok) throw new Error(data.message || `HTTP ${res.status}`);
  return data;
};

/**
 * POST /api/subscription/access
 * Checks if mobile has an active subscription to unlock a video.
 * @returns {{ allowed, message, subscriptionStatus, planCode, endDate }}
 */
export const checkVideoAccess = async (mobile, videoId) => {
  const res = await fetch(`${BASE_URL}/api/subscription/access`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ mobile, videoId }),
  });
  return handleResponse(res);
};

/**
 * GET /api/subscription/{mobile}
 * Returns active plan, expiry date, mandate status, UMN.
 * @returns {{ mobile, status, planCode, planName, amount, startDate, endDate, mandateStatus, umn }}
 */
export const getSubscriptionDetail = async (mobile) => {
  const res = await fetch(`${BASE_URL}/api/subscription/${encodeURIComponent(mobile)}`);
  return handleResponse(res);
};
