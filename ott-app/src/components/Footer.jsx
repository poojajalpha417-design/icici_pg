import './Footer.css';

export default function Footer({ onNavigate }) {
  return (
    <footer className="footer">
      <div className="footer-inner">
        <div className="footer-top">
          <img src="/logo.png" alt="Logo" className="footer-logo" />
          <p className="footer-tagline">Premium streaming, anytime anywhere.</p>
        </div>
        <div className="footer-divider" />
        <div className="footer-bottom">
          <p className="footer-copy">© 2025, Alphamovil All Rights Reserved</p>
          <div className="footer-links">
            <a href="/terms" onClick={(e) => { e.preventDefault(); onNavigate('terms'); }}>Terms of Services</a>
            <span>|</span>
            <a href="/refund" onClick={(e) => { e.preventDefault(); onNavigate('refund'); }}>Refund Policy</a>
            <span>|</span>
            <a href="/privacy" onClick={(e) => { e.preventDefault(); onNavigate('privacy'); }}>Privacy Policy</a>
          </div>
        </div>
      </div>
    </footer>
  );
}
