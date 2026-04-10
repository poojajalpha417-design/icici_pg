import { useState, useEffect, useRef } from 'react';
import { fetchPortalConfig, initiatePayment, checkSubscription } from '../services/paymentApi';
import PaymentQrStep from './PaymentQrStep';
import './SubscriptionFlow.css';

const PORTAL_ID = Number(import.meta.env.VITE_PORTAL_ID) || 1;
const STORAGE_KEY = 'eyoga_mobile';

// Step constants
const STEP_MOBILE  = 1;
const STEP_PLAN    = 2;
const STEP_PAYMENT = 3;
const STEP_SUCCESS = 4;
const STEP_VIDEO   = 5;

const PLAN_META = {
  WEEKLY:  { period: '/week',  desc: 'Full access for 7 days',  badge: 'Most Popular' },
  MONTHLY: { period: '/month', desc: 'Full access for 30 days', badge: 'Best Value' },
};

export default function SubscriptionFlow({ item, onClose }) {
  const [step, setStep]               = useState(STEP_MOBILE);
  const [mobile, setMobile]           = useState(localStorage.getItem(STORAGE_KEY) || '');
  const [mobileError, setMobileError] = useState('');
  const [successData, setSuccessData] = useState(null);
  const [checking, setChecking]       = useState(!!localStorage.getItem(STORAGE_KEY));

  // Portal / plan state
  const [plans, setPlans]             = useState([]);
  const [plansLoading, setPlansLoading] = useState(false);
  const [plansError, setPlansError]   = useState('');
  const [selectedPlan, setSelectedPlan] = useState(null);

  // Payment state
  const [initiating, setInitiating]   = useState(false);
  const [initiateError, setInitiateError] = useState('');
  const [paymentData, setPaymentData] = useState(null); // initiate response

  // Video
  const videoRef = useRef(null);

  // Check existing subscription on open
  useEffect(() => {
    const saved = localStorage.getItem(STORAGE_KEY);
    if (!saved) { setChecking(false); return; }
    checkSubscription(saved, PORTAL_ID)
      .then(res => { if (res.subscriptionActive) setStep(STEP_VIDEO); })
      .catch(() => {})
      .finally(() => setChecking(false));
  }, []);

  // Lock body scroll
  useEffect(() => {
    document.body.style.overflow = 'hidden';
    return () => { document.body.style.overflow = ''; };
  }, []);

  // Autoplay video when reaching step 4
  useEffect(() => {
    if (step === STEP_VIDEO && videoRef.current) {
      videoRef.current.play().catch(() => {});
    }
  }, [step]);

  // ── Step 1 → 2: validate mobile, fetch plans ─────────────
  const handleMobileNext = async () => {
    const cleaned = mobile.replace(/\s/g, '');
    if (!cleaned) { setMobileError('Please enter your mobile number.'); return; }
    if (!/^[6-9]\d{9}$/.test(cleaned)) { setMobileError('Enter a valid 10-digit Indian mobile number.'); return; }
    setMobileError('');

    setPlansLoading(true);
    setPlansError('');
    try {
      const portalConfig = await fetchPortalConfig(PORTAL_ID);
      const planMap = portalConfig.multiplePackType || {};
      const planList = Object.entries(planMap).map(([code, price]) => ({
        code,
        price: Number(price),
        ...(PLAN_META[code] || { period: '', desc: '', badge: '' }),
      }));
      setPlans(planList);
      setSelectedPlan(planList[0]?.code || null);
      setStep(STEP_PLAN);
    } catch (err) {
      setPlansError('Could not load plans. Please try again.');
    } finally {
      setPlansLoading(false);
    }
  };

  // ── Step 2 → 3: initiate payment ─────────────────────────
  const handlePayNow = async () => {
    if (!selectedPlan) return;
    setInitiating(true);
    setInitiateError('');
    try {
      const response = await initiatePayment({
        portalId: PORTAL_ID,
        mobile,
        planCode: selectedPlan,
        clickId: new URLSearchParams(window.location.search).get('clickid') || '',
        videoId: item.id,
      });

      if (!response.success) {
        setInitiateError(response.message || 'Payment initiation failed. Please try again.');
        return;
      }

      setPaymentData(response);
      setStep(STEP_PAYMENT);
    } catch (err) {
      setInitiateError(err.message || 'Something went wrong. Please try again.');
    } finally {
      setInitiating(false);
    }
  };

  // ── Step 3 → 4: payment confirmed ────────────────────────
  const handlePaymentSuccess = ({ subscriptionEndDate } = {}) => {
    localStorage.setItem(STORAGE_KEY, mobile);
    setSuccessData({ subscriptionEndDate });
    setStep(STEP_SUCCESS);
  };

  const handlePaymentFailure = (status) => {
    setInitiateError(
      status === 'EXPIRED'
        ? 'Payment session expired. Please try again.'
        : 'Payment failed. Please try again.'
    );
    setPaymentData(null);
    setStep(STEP_PLAN);
  };

  // Close on backdrop (not on payment or video step)
  const handleBackdrop = (e) => {
    if (e.target === e.currentTarget && step !== STEP_PAYMENT && step !== STEP_VIDEO && step !== STEP_SUCCESS) {
      onClose();
    }
  };

  const selectedPlanData = plans.find(p => p.code === selectedPlan);

  if (checking) return (
    <div className="sf-backdrop">
      <div className="sf-modal">
        <div className="sf-step">
          <div className="sf-checking-spinner" />
          <p className="sf-subtitle" style={{ marginTop: 16 }}>Checking subscription…</p>
        </div>
      </div>
    </div>
  );

  return (
    <div className="sf-backdrop" onClick={handleBackdrop}>
      <div className={`sf-modal${step === STEP_VIDEO ? ' sf-modal--video' : ''}`}>

        {/* ── Step 1: Mobile Number ── */}
        {step === STEP_MOBILE && (
          <div className="sf-step">
            <button className="sf-close" onClick={onClose} aria-label="Close">✕</button>
            <div className="sf-icon">📱</div>
            <h2 className="sf-title">Enter Mobile Number</h2>
            <p className="sf-subtitle">We'll link your subscription to this number.</p>
            <div className="sf-input-wrap">
              <span className="sf-prefix">+91</span>
              <input
                className={`sf-input${mobileError ? ' sf-input--error' : ''}`}
                type="tel"
                placeholder="10-digit mobile number"
                maxLength={10}
                value={mobile}
                onChange={(e) => { setMobile(e.target.value.replace(/\D/g, '')); setMobileError(''); }}
                onKeyDown={(e) => e.key === 'Enter' && handleMobileNext()}
                autoFocus
              />
            </div>
            {mobileError && <p className="sf-error">{mobileError}</p>}
            <button
              className="sf-btn sf-btn--primary"
              onClick={handleMobileNext}
              disabled={plansLoading}
            >
              {plansLoading ? 'Loading plans…' : 'Continue →'}
            </button>
            {plansError && <p className="sf-error" style={{ marginTop: 8 }}>{plansError}</p>}
          </div>
        )}

        {/* ── Step 2: Plan Selection ── */}
        {step === STEP_PLAN && (
          <div className="sf-step">
            <button className="sf-close" onClick={onClose} aria-label="Close">✕</button>
            <div className="sf-icon">🎬</div>
            <h2 className="sf-title">Choose Your Plan</h2>
            <p className="sf-subtitle">Select a plan to unlock all content.</p>

            <div className="sf-plans-list">
              {plans.map((plan) => (
                <div
                  key={plan.code}
                  className={`sf-plan-card${selectedPlan === plan.code ? ' sf-plan-card--selected' : ''}`}
                  onClick={() => setSelectedPlan(plan.code)}
                >
                  {plan.badge && (
                    <div className="sf-plan-badge">{plan.badge}</div>
                  )}
                  <div className="sf-plan-info">
                    <span className="sf-plan-name">{plan.code.charAt(0) + plan.code.slice(1).toLowerCase()} Plan</span>
                    <span className="sf-plan-desc">{plan.desc}</span>
                  </div>
                  <div className="sf-plan-price">
                    <span className="sf-plan-amount">₹{plan.price}</span>
                    <span className="sf-plan-period">{plan.period}</span>
                  </div>
                  <div className={`sf-plan-check${selectedPlan === plan.code ? ' sf-plan-check--active' : ''}`}>
                    {selectedPlan === plan.code ? '✓' : ''}
                  </div>
                </div>
              ))}
            </div>

            {initiateError && <p className="sf-error" style={{ marginTop: 8 }}>{initiateError}</p>}

            <button
              className="sf-btn sf-btn--primary"
              onClick={handlePayNow}
              disabled={initiating || !selectedPlan}
            >
              {initiating ? 'Initiating payment…' : `Pay ₹${selectedPlanData?.price || ''} via UPI`}
            </button>
            <button className="sf-btn sf-btn--ghost" onClick={() => setStep(STEP_MOBILE)}>
              ← Change Number
            </button>
          </div>
        )}

        {/* ── Step 3: UPI QR / Intent + Polling ── */}
        {step === STEP_PAYMENT && paymentData && (
          <div className="sf-step">
            <button className="sf-close" onClick={onClose} aria-label="Close">✕</button>
            <h2 className="sf-title">Complete Payment</h2>
            <p className="sf-subtitle">Approve the UPI mandate to activate your subscription.</p>
            <PaymentQrStep
              merchantTranId={paymentData.merchantTranId}
              upiIntent={paymentData.upiIntent}
              qrString={paymentData.qrString}
              planCode={paymentData.planCode}
              amount={paymentData.amount}
              mobile={mobile}
              onSuccess={handlePaymentSuccess}
              onFailure={handlePaymentFailure}
            />
          </div>
        )}

        {/* ── Step 4: Success Popup ── */}
        {step === STEP_SUCCESS && (
          <div className="sf-step sf-step--success">
            <div className="sf-success-icon">🎉</div>
            <h2 className="sf-title">Payment Successful!</h2>
            <p className="sf-subtitle">Your subscription is now active.</p>
            {successData?.subscriptionEndDate && (
              <p className="sf-success-expiry">Valid until: <strong>{successData.subscriptionEndDate}</strong></p>
            )}
            <button className="sf-btn sf-btn--primary" onClick={() => setStep(STEP_VIDEO)}>
              Watch Now →
            </button>
          </div>
        )}

        {/* ── Step 5: Video Player ── */}
        {step === STEP_VIDEO && (
          <div className="sf-video-wrap">
            <button className="sf-close sf-close--video" onClick={onClose} aria-label="Close">✕</button>
            <h3 className="sf-video-title">{item.title}</h3>
            <video
              ref={videoRef}
              className="sf-video"
              src={item.videoUrl}
              controls
              controlsList="nodownload"
              playsInline
              preload="auto"
            />
          </div>
        )}

      </div>
    </div>
  );
}
