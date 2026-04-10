import { useRef, useState, useEffect } from 'react';
import './ThumbnailSlider.css';

export default function ThumbnailSlider({ title, items, onItemClick }) {
  const trackRef = useRef(null);
  const [canScrollLeft, setCanScrollLeft] = useState(false);
  const [canScrollRight, setCanScrollRight] = useState(true);

  const updateScrollState = () => {
    const el = trackRef.current;
    if (!el) return;
    setCanScrollLeft(el.scrollLeft > 4);
    setCanScrollRight(el.scrollLeft < el.scrollWidth - el.clientWidth - 4);
  };

  useEffect(() => {
    const el = trackRef.current;
    if (!el) return;
    updateScrollState();
    el.addEventListener('scroll', updateScrollState, { passive: true });
    return () => el.removeEventListener('scroll', updateScrollState);
  }, []);

  const scroll = (dir) => {
    const el = trackRef.current;
    if (!el) return;
    const cardWidth = el.querySelector('.ls-card')?.offsetWidth || 280;
    el.scrollBy({ left: dir * (cardWidth + 12) * 3, behavior: 'smooth' });
  };

  return (
    <section className="ls-section">
      <div className="ls-header">
        <h2 className="section-title">{title}</h2>
      </div>

      <div className="ls-wrapper">
        <button
          className={`ls-arrow ls-arrow--left${canScrollLeft ? '' : ' ls-arrow--hidden'}`}
          onClick={() => scroll(-1)}
          aria-label="Scroll left"
        >&#8249;</button>

        <div className="ls-track" ref={trackRef}>
          {items.map((item) => (
            <div
              key={item.id}
              className="ls-card"
              onClick={() => onItemClick(item)}
            >
              <img src={item.image} alt={item.title} loading="lazy" />
              <div className="ls-overlay">
                <button className="ls-play" aria-label="Play">
                  <svg viewBox="0 0 24 24" fill="currentColor"><path d="M8 5v14l11-7z"/></svg>
                </button>
                <span className="ls-card-title">{item.title}</span>
              </div>
            </div>
          ))}
        </div>

        <button
          className={`ls-arrow ls-arrow--right${canScrollRight ? '' : ' ls-arrow--hidden'}`}
          onClick={() => scroll(1)}
          aria-label="Scroll right"
        >&#8250;</button>
      </div>
    </section>
  );
}
