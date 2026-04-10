import './RefundPage.css';

export default function RefundPage({ onBack }) {
  return (
    <div className="refund-page">
      <div className="refund-container">
        <button className="refund-back" onClick={onBack}>
          ← Back to Home
        </button>

        <h1 className="refund-heading">Refund Policy</h1>
        <p className="refund-updated">Last Updated: 22-03-2026</p>

        <p className="refund-intro">
          Thank you for subscribing to <strong>Alphamovil's</strong> services. We hope you are
          satisfied with our services, but if not, we're here to help.
        </p>

        <section className="refund-section">
          <h2>1. Free Trial</h2>
          <p>
            Alphamovil offers no free trial for new users to experience the services before
            purchasing a subscription. During the trial period, users can cancel their subscription
            at any time without being charged.
          </p>
        </section>

        <section className="refund-section">
          <h2>2. Cancellation Policy</h2>
          <p>
            Subscribers may cancel their recurring subscription at any time. Upon cancellation,
            your account will remain active until the end of your current billing cycle.
          </p>
        </section>

        <section className="refund-section">
          <h2>3. Refund Eligibility</h2>
          <p>
            To be eligible for a refund, you must submit a request within <strong>2 days</strong> of
            your subscription start date. Refunds may be considered on a case-by-case basis and are
            granted at the sole discretion of Alphamovil.
          </p>
          <p>
            Refund requests can be made if you encounter technical issues that prevent you from
            using our service and that cannot be resolved by our support team. Proof of the issue
            may be required.
          </p>
          <p>
            Please note that refunds are not guaranteed and may vary depending on the circumstances.
            Refund requests due to issues beyond Alphamovil's control (e.g., changes in personal
            circumstances, third-party hardware or software failures) will not be honored.
          </p>
        </section>

        <section className="refund-section">
          <h2>4. Process for Requesting a Refund</h2>
          <p>
            To request a refund, please contact our customer support team at{' '}
            <a href="mailto:bd@alphamovil.com">bd@alphamovil.com</a>. Include your account
            information, subscription details, and a brief explanation of why you are requesting a
            refund.
          </p>
        </section>

        <section className="refund-section">
          <h2>5. Refund Processing</h2>
          <p>
            Once your refund request is received and inspected, we will send you an email to notify
            you of the approval or rejection of your refund.
          </p>
          <p>
            If approved, your refund will be processed, and a credit will automatically be applied
            to your original method of payment within <strong>7 working days</strong>. Please note
            that refunds can only be made back to the original payment method used at the time of
            purchase.
          </p>
        </section>

        <section className="refund-section">
          <h2>6. Changes to Refund Policy</h2>
          <p>
            Alphamovil reserves the right to modify this refund policy at any time. Changes will
            take effect immediately upon their posting on the website. By continuing to use our
            services after changes are made, you agree to be bound by the revised policy.
          </p>
        </section>

        <section className="refund-section">
          <h2>7. Contact Us</h2>
          <p>
            If you have any questions about our refund policy, please contact us at{' '}
            <a href="mailto:bd@alphamovil.com">bd@alphamovil.com</a>.
          </p>
        </section>

        <section className="refund-section">
          <h2>Scenarios Where Refunds Would Typically Be Granted</h2>
          <div className="refund-scenario refund-scenario--granted">
            <h3>1. Technical Issues</h3>
            <p>
              The customer experiences persistent technical issues that prevent them from using the
              product effectively, despite multiple attempts by the support team to resolve the
              problem. For example, the software fails to load or crashes frequently, impeding the
              customer's ability to perform necessary tasks.
            </p>
          </div>
          <div className="refund-scenario refund-scenario--granted">
            <h3>2. Billing Error</h3>
            <p>
              The customer was incorrectly charged due to a billing error on Alphamovil's part. For
              example, they were billed twice in one month, or charged after cancelling their
              subscription in accordance with the cancellation policy.
            </p>
          </div>
        </section>

        <section className="refund-section">
          <h2>Scenarios Where Refunds Would Not Typically Be Granted</h2>
          <div className="refund-scenario refund-scenario--denied">
            <h3>1. Change of Mind</h3>
            <p>
              The customer decides they no longer want or need the product after the refund
              eligibility period has passed. For example, they found a different product they
              prefer, or they no longer need the service due to changes in their business.
            </p>
          </div>
        </section>

        <button className="refund-back refund-back--bottom" onClick={onBack}>
          ← Back to Home
        </button>
      </div>
    </div>
  );
}
