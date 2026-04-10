import { useState, useEffect, useRef, useCallback } from 'react';
import { getPaymentStatus } from '../services/paymentApi';

const POLL_INTERVAL_MS = 3000;
const MAX_POLLS        = 40; // 40 × 3s = 2 minutes max

/**
 * Polls GET /api/payment/status/{merchantTranId} every 3 seconds.
 * Stops when status is SUCCESS, FAILED, or max polls reached.
 *
 * @param {string|null} merchantTranId  — starts polling when non-null
 * @returns {{ status, subscriptionActive, subscriptionEndDate, umn, planCode, polling, error }}
 */
export default function usePaymentStatus(merchantTranId) {
  const [status, setStatus]                       = useState('PENDING');
  const [subscriptionActive, setSubscriptionActive] = useState(false);
  const [subscriptionEndDate, setSubscriptionEndDate] = useState(null);
  const [umn, setUmn]                             = useState(null);
  const [planCode, setPlanCode]                   = useState(null);
  const [polling, setPolling]                     = useState(false);
  const [error, setError]                         = useState(null);

  const pollCount  = useRef(0);
  const intervalId = useRef(null);

  const stopPolling = useCallback(() => {
    if (intervalId.current) {
      clearInterval(intervalId.current);
      intervalId.current = null;
    }
    setPolling(false);
  }, []);

  const poll = useCallback(async () => {
    if (!merchantTranId) return;

    pollCount.current += 1;

    // Stop after max polls
    if (pollCount.current > MAX_POLLS) {
      stopPolling();
      setError('Payment confirmation timed out. Please check your UPI app.');
      return;
    }

    try {
      const data = await getPaymentStatus(merchantTranId);

      setStatus(data.status);
      setPlanCode(data.planCode);
      setUmn(data.umn);

      if (data.subscriptionActive) {
        setSubscriptionActive(true);
        setSubscriptionEndDate(data.subscriptionEndDate);
      }

      // Stop polling on final states
      if (data.status === 'SUCCESS' || data.status === 'FAILED' || data.status === 'EXPIRED') {
        stopPolling();
      }
    } catch (err) {
      // Don't stop on transient network errors — keep polling
      console.warn('Payment status poll error:', err.message);
    }
  }, [merchantTranId, stopPolling]);

  useEffect(() => {
    if (!merchantTranId) return;

    // Reset state for new transaction
    pollCount.current = 0;
    setStatus('PENDING');
    setSubscriptionActive(false);
    setSubscriptionEndDate(null);
    setUmn(null);
    setError(null);
    setPolling(true);

    // Poll immediately then every 3s
    poll();
    intervalId.current = setInterval(poll, POLL_INTERVAL_MS);

    return () => stopPolling();
  }, [merchantTranId]); // eslint-disable-line react-hooks/exhaustive-deps

  return { status, subscriptionActive, subscriptionEndDate, umn, planCode, polling, error };
}
