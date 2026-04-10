import { useState, useEffect, useCallback } from 'react';
import { heroSlides } from '../data/mediaData';
import './HeroSlider.css';

export default function HeroSlider() {
  const [current, setCurrent] = useState(0);
  const [animating, setAnimating] = useState(false);

  const goTo = useCallback((index) => {
    if (animating) return;
    setAnimating(true);
    setCurrent(index);
    setTimeout(() => setAnimating(false), 700);
  }, [animating]);

  const next = useCallback(() => goTo((current + 1) % heroSlides.length), [current, goTo]);
  const prev = useCallback(() => goTo((current - 1 + heroSlides.length) % heroSlides.length), [current, goTo]);

  useEffect(() => {
    const timer = setInterval(next, 5000);
    return () => clearInterval(timer);
  }, [next]);

  return (
    <section className="hero-slider">
      <div className="hero-track" style={{ transform: `translateX(-${current * 100}%)` }}>
        {heroSlides.map((slide) => (
          <div key={slide.id} className="hero-slide">
            <img src={slide.image} alt={slide.title} className="hero-bg" />
            <div className="hero-overlay" />
          </div>
        ))}
      </div>

      <div className="hero-content">
        <p className="hero-genre">{heroSlides[current].genre}</p>
        <h1 className="hero-title">{heroSlides[current].title}</h1>
        <p className="hero-desc">{heroSlides[current].description}</p>
      </div>

      <button className="hero-arrow hero-arrow-left" onClick={prev} aria-label="Previous">&#8249;</button>
      <button className="hero-arrow hero-arrow-right" onClick={next} aria-label="Next">&#8250;</button>

      <div className="hero-indicators">
        {heroSlides.map((_, i) => (
          <button
            key={i}
            className={`indicator${i === current ? ' active' : ''}`}
            onClick={() => goTo(i)}
            aria-label={`Slide ${i + 1}`}
          />
        ))}
      </div>
    </section>
  );
}
