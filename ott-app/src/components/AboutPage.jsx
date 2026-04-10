import './AboutPage.css';

export default function AboutPage({ onBack }) {
  return (
    <div className="about-page">
      <div className="about-container">
        <button className="about-back" onClick={onBack}>
          ← Back to Home
        </button>

        <h1 className="about-heading">About Us</h1>

        <p className="about-tagline">
          Welcome to <strong>eYoga</strong> – Your Digital Gateway to Holistic Wellness.
        </p>

        <div className="about-body">
          <p>
            At <strong>eYoga</strong>, we believe that wellness should be accessible, flexible, and
            empowering. That's why we created a modern Video-on-Demand (VOD) yoga platform designed
            to bring the benefits of yoga directly to your screen — anytime, anywhere.
          </p>

          <p>
            Our platform offers a curated collection of high-quality yoga videos led by experienced
            instructors, focused on improving your physical health, mental clarity, and inner peace.
            Whether you're a beginner or an advanced practitioner, our diverse video library helps
            you stay consistent with your practice, at your own pace.
          </p>

          <p>
            As a VOD (Video-on-Demand) yoga subscription service, <strong>eYoga</strong> bridges
            the gap between traditional yoga practice and the demands of today's digital lifestyle.
            No more fixed schedules or crowded studios — just pure, uninterrupted yoga whenever you
            need it.
          </p>

          <div className="about-mission">
            <h2>Our Mission</h2>
            <p>
              To make yoga an everyday habit for everyone by delivering affordable, expert-guided,
              and health-focused content that nurtures your body, mind, and soul.
            </p>
          </div>

          <div className="about-features">
            <div className="about-feature-card">
              <span className="about-feature-icon">🧘</span>
              <h3>Expert Instructors</h3>
              <p>Guided by experienced yoga professionals for all skill levels.</p>
            </div>
            <div className="about-feature-card">
              <span className="about-feature-icon">📱</span>
              <h3>Anytime, Anywhere</h3>
              <p>Stream on any device, on your schedule — no studio required.</p>
            </div>
            <div className="about-feature-card">
              <span className="about-feature-icon">🌿</span>
              <h3>Holistic Wellness</h3>
              <p>Content focused on physical health, mental clarity, and inner peace.</p>
            </div>
          </div>

          <p className="about-cta">
            Join the <strong>eYoga</strong> movement today — and let's breathe, move, and grow
            together.
          </p>
        </div>

        <button className="about-back about-back--bottom" onClick={onBack}>
          ← Back to Home
        </button>
      </div>
    </div>
  );
}
