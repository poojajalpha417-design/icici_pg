import { useState, useEffect, useRef } from 'react';
import './Navbar.css';

const STORAGE_KEY = 'eyoga_mobile';

const menuItems = [
  { label: 'Home',       page: 'home' },
  { label: 'About Us',   page: 'about' },
  { label: 'Contact Us', page: 'contact' },
];

export default function Navbar({ onNavigate }) {
  const [scrolled, setScrolled] = useState(false);
  const [menuOpen, setMenuOpen] = useState(false);
  const [userMobile, setUserMobile] = useState(localStorage.getItem(STORAGE_KEY) || '');
  const panelRef = useRef(null);

  // Refresh mobile from localStorage when menu opens
  useEffect(() => {
    if (menuOpen) setUserMobile(localStorage.getItem(STORAGE_KEY) || '');
  }, [menuOpen]);

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 20);
    window.addEventListener('scroll', onScroll);
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

  // Close on outside click
  useEffect(() => {
    const onClickOutside = (e) => {
      if (menuOpen && panelRef.current && !panelRef.current.contains(e.target)) {
        setMenuOpen(false);
      }
    };
    document.addEventListener('mousedown', onClickOutside);
    return () => document.removeEventListener('mousedown', onClickOutside);
  }, [menuOpen]);

  // Prevent body scroll when menu open
  useEffect(() => {
    document.body.style.overflow = menuOpen ? 'hidden' : '';
    return () => { document.body.style.overflow = ''; };
  }, [menuOpen]);

  return (
    <>
      <nav className={`navbar${scrolled ? ' scrolled' : ''}`}>
        <div className="navbar-logo" onClick={() => onNavigate('home')} style={{ cursor: 'pointer' }}>
          <img src="/logo.png" alt="Logo" className="logo-img" />
        </div>

        <button
          className={`nav-hamburger${menuOpen ? ' is-open' : ''}`}
          onClick={() => setMenuOpen(!menuOpen)}
          aria-label="Toggle menu"
          aria-expanded={menuOpen}
        >
          <span />
          <span />
          <span />
        </button>
      </nav>

      {/* Backdrop */}
      <div
        className={`nav-backdrop${menuOpen ? ' visible' : ''}`}
        onClick={() => setMenuOpen(false)}
      />

      {/* Slide panel */}
      <div
        className={`nav-panel${menuOpen ? ' open' : ''}`}
        ref={panelRef}
        role="dialog"
        aria-label="Navigation menu"
      >
        <button
          className="nav-panel-close"
          onClick={() => setMenuOpen(false)}
          aria-label="Close menu"
        >
          ✕
        </button>

        <ul className="nav-panel-links">
          {menuItems.map((item, i) => (
            <li key={item.label} style={{ '--i': i }}>
              <a
                href="#"
                onClick={(e) => {
                  e.preventDefault();
                  setMenuOpen(false);
                  if (item.page && onNavigate) onNavigate(item.page);
                }}
              >
                {item.label}
              </a>
            </li>
          ))}

          {/* My Account */}
          <li style={{ '--i': menuItems.length }}>
            <div className="nav-account">
              <span className="nav-account-label">My Account</span>
              {userMobile
                ? <span className="nav-account-mobile">+91 {userMobile}</span>
                : <span className="nav-account-guest">Not subscribed</span>
              }
            </div>
          </li>
        </ul>
      </div>
    </>
  );
}
