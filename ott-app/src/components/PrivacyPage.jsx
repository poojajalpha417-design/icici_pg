import './PrivacyPage.css';

export default function PrivacyPage({ onBack }) {
  return (
    <div className="privacy-page">
      <div className="privacy-container">
        <button className="privacy-back" onClick={onBack}>
          ← Back to Home
        </button>

        <h1 className="privacy-heading">Privacy Policy</h1>
        <p className="privacy-updated">Last Updated: 22-03-2026</p>

        <p className="privacy-intro">
          This Privacy Policy describes how <strong>Alphamovil Digital Solution LLP</strong>{' '}
          ("we", "us", or "our") collects, uses, discloses, and protects your personal information
          when you visit or make a purchase from{' '}
          <a href="https://ez.eyoga.live" target="_blank" rel="noreferrer">
            https://ez.eyoga.live
          </a>{' '}
          (the "Site") or use any of our services (collectively, the "Services").
        </p>
        <p className="privacy-intro">
          By using our Services, you agree to the collection and use of information as outlined in
          this Privacy Policy. If you do not agree, please do not use the Services.
        </p>

        <section className="privacy-section">
          <h2>1. Information We Collect</h2>

          <h3>a) Information You Provide Directly</h3>
          <ul>
            <li><strong>Contact details:</strong> Name, phone number, email address, postal address</li>
            <li><strong>Order details:</strong> Product purchase history, billing/shipping information</li>
            <li><strong>Account information:</strong> Login credentials, preferences</li>
            <li>Customer support queries and feedback</li>
          </ul>

          <h3>b) Automatically Collected Information</h3>
          <ul>
            <li>IP address</li>
            <li>Browser type and version</li>
            <li>Device type and operating system</li>
            <li>Pages visited, time spent, and referring URLs</li>
          </ul>
          <p>
            This data is gathered using technologies like cookies and other tracking tools to
            enhance your browsing experience and improve our services.
          </p>

          <h3>c) Third-Party Sources</h3>
          <ul>
            <li>Payment gateways (e.g., to process transactions)</li>
            <li>Analytics providers (e.g., to analyze traffic and usage patterns)</li>
            <li>Advertising or marketing platforms (e.g., to optimize campaign performance)</li>
          </ul>
        </section>

        <section className="privacy-section">
          <h2>2. How We Use Your Information</h2>
          <ul>
            <li>Process and fulfill orders</li>
            <li>Communicate with you about orders, updates, or issues</li>
            <li>Improve the functionality and user experience of the website</li>
            <li>Respond to inquiries and provide customer support</li>
            <li>
              Send promotional emails, newsletters, and marketing offers (you can opt out anytime)
            </li>
            <li>Monitor and prevent fraudulent transactions and abuse of our Services</li>
          </ul>
        </section>

        <section className="privacy-section">
          <h2>3. How We Share Your Information</h2>
          <p>Your personal information may be shared only in limited circumstances:</p>
          <ul>
            <li>
              With <strong>service providers</strong> such as payment processors, hosting providers,
              and email service platforms
            </li>
            <li>
              With <strong>business partners</strong> to conduct joint promotions or events (only
              with your consent)
            </li>
            <li>
              With <strong>legal authorities</strong> where required by law, to protect our rights
              or in connection with a legal claim
            </li>
            <li>
              With <strong>affiliates</strong> or during business restructuring, such as mergers or
              acquisitions
            </li>
          </ul>
          <p className="privacy-highlight">
            We do not sell your personal information. We do not share sensitive personal information
            for targeted advertising purposes.
          </p>
        </section>

        <section className="privacy-section">
          <h2>4. Cookies and Tracking Technologies</h2>
          <p>
            Cookies help us provide, protect, and improve our services. They enable functionalities
            like remembering your preferences and measuring user activity. You can manage or disable
            cookies in your browser settings. However, disabling cookies may affect certain features
            or functionalities of the website.
          </p>
        </section>

        <section className="privacy-section">
          <h2>5. User-Generated Content</h2>
          <p>
            If you post content (e.g., reviews or comments) on public areas of the Site, it becomes
            publicly accessible. We are not responsible for how others use this information.
          </p>
        </section>

        <section className="privacy-section">
          <h2>6. External Links</h2>
          <p>
            Our website may include links to third-party sites. We are not responsible for the
            privacy or security practices of these external platforms. Please review their privacy
            policies separately.
          </p>
        </section>

        <section className="privacy-section">
          <h2>7. Children's Privacy</h2>
          <p>
            Our Services are not intended for users under the age of 16. We do not knowingly
            collect personal data from children. If you believe a child has submitted personal
            information, please contact us for deletion.
          </p>
        </section>

        <section className="privacy-section">
          <h2>8. Security and Retention</h2>
          <p>
            We take reasonable precautions to protect your personal information. However, no online
            transmission or storage is completely secure. We retain your information only as long as
            necessary for our business purposes or to meet legal requirements.
          </p>
        </section>

        <section className="privacy-section">
          <h2>9. Your Rights</h2>
          <p>Depending on your jurisdiction, you may have the right to:</p>
          <ul>
            <li>Access and update your personal information</li>
            <li>Delete your data</li>
            <li>Opt out of marketing communications</li>
            <li>Restrict or object to certain data processing</li>
            <li>Request data portability</li>
          </ul>
          <p>To make any such request, please contact us at:</p>
          <div className="privacy-contact">
            <p>📧 <a href="mailto:bd@alphamovil.com">bd@alphamovil.com</a></p>
            <p>📍 Alphamovil Digital Solution LLP</p>
            <p>Sector 54, Gurgaon, Haryana, 122011</p>
          </div>
        </section>

        <section className="privacy-section">
          <h2>10. Updates to this Privacy Policy</h2>
          <p>
            We may update this Privacy Policy periodically to reflect changes in our practices or
            legal obligations. Updates will be posted on this page with the revised date.
          </p>
        </section>

        <button className="privacy-back privacy-back--bottom" onClick={onBack}>
          ← Back to Home
        </button>
      </div>
    </div>
  );
}
