import './ContactPage.css';

export default function ContactPage({ onBack }) {
  return (
    <div className="contact-page">
      <div className="contact-container">
        <button className="contact-back" onClick={onBack}>← Back to Home</button>

        <div className="contact-header">
          <h1 className="contact-heading">
            Contact <span className="contact-heading-accent">Us</span>
          </h1>
          <p className="contact-subheading">We'd love to hear from you. Reach out anytime.</p>
        </div>

        {/* Company banner */}
        <div className="contact-company-banner">
          <div className="contact-company-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <rect x="2" y="7" width="20" height="14" rx="2"/><path d="M16 7V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v2"/>
            </svg>
          </div>
          <div>
            <p className="contact-company">Alphamovil Digital Solutions LLP</p>
            <p className="contact-company-tagline">Premium Digital Streaming Services</p>
          </div>
        </div>

        <div className="contact-card">
          {/* Info cards */}
          <div className="contact-info-grid">

            {/* Address */}
            <div className="contact-info-card">
              <div className="contact-info-icon-wrap">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M20 10c0 4.993-5.539 10.193-7.399 11.799a1 1 0 0 1-1.202 0C9.539 20.193 4 14.993 4 10a8 8 0 0 1 16 0"/>
                  <circle cx="12" cy="10" r="3"/>
                </svg>
              </div>
              <div>
                <p className="contact-info-label">Address</p>
                <p className="contact-info-value">Sector 54, Gurgaon,<br/>Haryana, 122011</p>
              </div>
            </div>

            {/* Phone */}
            <div className="contact-info-card">
              <div className="contact-info-icon-wrap">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M13.832 16.568a1 1 0 0 0 1.213-.303l.355-.465A2 2 0 0 1 17 15h3a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2A18 18 0 0 1 2 4a2 2 0 0 1 2-2h3a2 2 0 0 1 2 2v3a2 2 0 0 1-.8 1.6l-.468.351a1 1 0 0 0-.292 1.233 14 14 0 0 0 6.392 6.384"/>
                </svg>
              </div>
              <div>
                <p className="contact-info-label">Phone</p>
                <a href="tel:+919667687077" className="contact-info-link">+91 9667687077</a>
              </div>
            </div>

            {/* Email */}
            <div className="contact-info-card">
              <div className="contact-info-icon-wrap">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                  <path d="m22 7-8.991 5.727a2 2 0 0 1-2.009 0L2 7"/>
                  <rect x="2" y="4" width="20" height="16" rx="2"/>
                </svg>
              </div>
              <div>
                <p className="contact-info-label">Email</p>
                <a href="mailto:bd@alphamovil.com" className="contact-info-link">bd@alphamovil.com</a>
              </div>
            </div>

          </div>

          <div className="contact-divider" />

          {/* Message CTA */}
          <div className="contact-form-cta">
            <div className="contact-form-text">
              <h3>Facing an issue?</h3>
              <p>Use our form for the quickest response from our support team.</p>
            </div>
            <a
              href="https://forms.gle/ddgv2HcZjgenot636"
              target="_blank"
              rel="noopener noreferrer"
              className="contact-form-btn"
            >
              <svg viewBox="0 0 20 20" fill="currentColor">
                <path d="M2.003 5.884L10 9.882l7.997-3.998A2 2 0 0016 4H4a2 2 0 00-1.997 1.884z"/>
                <path d="M18 8.118l-8 4-8-4V14a2 2 0 002 2h12a2 2 0 002-2V8.118z"/>
              </svg>
              Send us a Message
            </a>
          </div>
        </div>

        <button className="contact-back contact-back--bottom" onClick={onBack}>← Back to Home</button>
      </div>
    </div>
  );
}
