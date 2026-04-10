-- ============================================================
-- eYoga Payment Backend — Seed Data
-- ============================================================
USE eyoga_db;

-- ── Portal seed ──────────────────────────────────────────────
INSERT INTO portals (
    id, portal_name, pg_name, currency_code, currency_num,
    success_url, fail_url,
    portal_success_url, portal_fail_url,
    mandate, dsp, dsp_url, logo, banner, active
) VALUES (
    1, 'eYoga', 'icici', 'INR', '356',
    'https://ez.eyoga.live/api/payment/callback',
    'https://ez.eyoga.live/api/payment/callback',
    'https://ez.eyoga.live/success?portalId=1&msisdn=',
    'https://ez.eyoga.live/failure?portalId=1&msisdn=',
    1, 'eyoga', 'https://ez.eyoga.live?clickid=',
    'https://ez.eyoga.live/logo.png',
    'https://ez.eyoga.live/assets/hero/SR1.png',
    1
);

-- ── Plans seed ───────────────────────────────────────────────
INSERT INTO plans (portal_id, plan_code, plan_name, amount, frequency_code, validity_days, mandate_type, active)
VALUES
    (1, 'WEEKLY',  'Weekly Plan',  10.00,  'WK', 7,  'RECURRING', 1),
    (1, 'MONTHLY', 'Monthly Plan', 299.00, 'MT', 30, 'RECURRING', 1);
