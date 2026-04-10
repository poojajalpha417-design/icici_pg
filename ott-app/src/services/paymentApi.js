// src/services/paymentApi.js
// All payment-related API calls to the eYoga Spring Boot backend

const BASE_URL = import.meta.env.VITE_API_BASE_URL === 'http://localhost:8080'
  ? ''
  : (import.meta.env.VITE_API_BASE_URL || '');

const handleResponse = async (res) => {
  const data = await res.json();
  if (!res.ok) {
    throw new Error(data.message || `HTTP ${res.status}`);
  }
  return data;
};

/**
 * Fetches portal config including dynamic plan list.
 * GET /api/payment/portal/{portalId}?clickid={clickId}
 */
export const fetchPortalConfig = async (portalId = 1, clickId = '') => {
  const url = `${BASE_URL}/api/payment/portal/${portalId}${clickId ? `?clickid=${encodeURIComponent(clickId)}` : ''}`;
  const res = await fetch(url);
  return handleResponse(res);
};

/**
 * Initiates a UPI recurring mandate.
 * POST /api/payment/initiate
 * @param {{ portalId, mobile, planCode, clickId, videoId }} payload
 */
export const initiatePayment = async (payload) => {
  const res = await fetch(`${BASE_URL}/api/payment/initiate`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });
  return handleResponse(res);
};

/**
 * Polls payment and subscription status.
 * GET /api/payment/status/{merchantTranId}
 */
export const getPaymentStatus = async (merchantTranId) => {
  const res = await fetch(`${BASE_URL}/api/payment/status/${merchantTranId}`);
  return handleResponse(res);
};

/**
 * Checks if a mobile number has an active subscription.
 * GET /api/payment/subscription/status?mobile={mobile}&portalId={portalId}
 */
export const checkSubscription = async (mobile, portalId = 1) => {
  const res = await fetch(`${BASE_URL}/api/payment/subscription/status?mobile=${mobile}&portalId=${portalId}`);
  return handleResponse(res);
};
