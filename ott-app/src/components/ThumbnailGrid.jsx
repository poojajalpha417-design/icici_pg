import './ThumbnailGrid.css';

export default function ThumbnailGrid({ title, items, onItemClick, rows = 2 }) {
  return (
    <section className="thumb-grid-section">
      <div className="section-header">
        <h2 className="section-title">{title}</h2>
      </div>
      <div className="thumb-grid" style={{ gridTemplateRows: `repeat(${rows}, auto)` }}>
        {items.map((item) => (
          <div
            key={item.id}
            className="thumb-card portrait"
            onClick={() => onItemClick(item)}
          >
            <img src={item.image} alt={item.title} loading="lazy" />
            <div className="thumb-overlay">
              <button className="play-icon" aria-label="Play">
                <svg viewBox="0 0 24 24" fill="currentColor"><path d="M8 5v14l11-7z"/></svg>
              </button>
              <span className="thumb-card-title">{item.title}</span>
            </div>
          </div>
        ))}
      </div>
    </section>
  );
}
