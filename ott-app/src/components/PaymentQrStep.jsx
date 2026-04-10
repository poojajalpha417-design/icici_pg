import { useEffect, useState } from 'react';
import { QRCodeSVG } from 'qrcode.react';
import usePaymentStatus from '../hooks/usePaymentStatus';
import './PaymentQrStep.css';

/**
 * Step 3 of the subscription flow.
 * Shows UPI deep-link button (mobile) + QR code (desktop) + polls payment status.
 *
 * Props:
 *   merchantTranId  — from initiate response
 *   upiIntent       — upi://mandate?... string
 *   qrString        — same or signed QR data string
 *   planCode        — "WEEKLY" | "MONTHLY"
 *   amount          — number e.g. 79
 *   mobile          — user's mobile number
 *   onSuccess       — called when subscription is confirmed active
 *   onFailure       — called when payment fails
 */
export default function PaymentQrStep({
  merchantTranId,
  upiIntent,
  qrString,
  planCode,
  amount,
  mobile,
  onSuccess,
  onFailure,
}) {
  const { status, subscriptionActive, subscriptionEndDate, polling, error } =
    usePaymentStatus(merchantTranId);

  const [upiLaunched, setUpiLaunched] = useState(false);
  const isMobile = /Android|iPhone|iPad/i.test(navigator.userAgent);

  // React to final status
  useEffect(() => {
    if (status === 'SUCCESS' && subscriptionActive) {
      onSuccess({ subscriptionEndDate });
    } else if (status === 'FAILED' || status === 'EXPIRED') {
      onFailure(status);
    }
  }, [status, subscriptionActive]); // eslint-disable-line react-hooks/exhaustive-deps

  const handleOpenUpi = () => {
    if (upiIntent) {
      window.location.href = upiIntent;
      setUpiLaunched(true);
    }
  };

  const statusLabel = {
    PENDING:   { text: 'Waiting for payment approval…', color: '#f5a623' },
    INITIATED: { text: 'Waiting for payment approval…', color: '#f5a623' },
    SUCCESS:   { text: 'Payment successful! Activating subscription…', color: '#27ae60' },
    FAILED:    { text: 'Payment failed. Please try again.', color: '#e50914' },
    EXPIRED:   { text: 'Payment expired. Please try again.', color: '#e50914' },
  }[status] || { text: 'Checking status…', color: '#aaa' };

  return (
    <div className="pqs-wrap">
      <div className="pqs-header">
        <span className="pqs-plan-badge">{planCode}</span>
        <p className="pqs-amount">₹{amount}</p>
        <p className="pqs-mobile">+91 {mobile}</p>
      </div>

      {/* QR Code — shown on desktop or after UPI launch */}
      {qrString && (!isMobile || upiLaunched) && (
        <div className="pqs-qr-wrap">
          <p className="pqs-qr-label">Scan with any UPI app</p>
          <div className="pqs-qr-box">
            <QRCodeSVG
              value={qrString}
              size={200}
              bgColor="#ffffff"
              fgColor="#12121f"
              level="M"
            />
          </div>
          <p className="pqs-qr-hint">Google Pay · PhonePe · Paytm · BHIM</p>
        </div>
      )}

      {/* UPI Intent button — shown on mobile before launch */}
      {isMobile && !upiLaunched && upiIntent && (
        <button className="pqs-upi-btn" onClick={handleOpenUpi}>
          <svg viewBox="0 0 24 24" fill="currentColor" width="20" height="20">
            <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 14H9V8h2v8zm4 0h-2V8h2v8z"/>
          </svg>
          Open UPI App to Pay
        </button>
      )}

      {/* After UPI launch on mobile — show QR as fallback */}
      {isMobile && upiLaunched && (
        <p className="pqs-fallback-hint">
          Didn't open? Use the QR code above or try another UPI app.
        </p>
      )}

      {/* Status indicator */}
      <div className="pqs-status-row">
        {polling && (
          <span className="pqs-spinner" aria-label="Checking payment status" />
        )}
        <p className="pqs-status-text" style={{ color: statusLabel.color }}>
          {error || statusLabel.text}
        </p>
      </div>

      <p className="pqs-note">
        Do not close this window until payment is confirmed.
      </p>
    </div>
  );
}
