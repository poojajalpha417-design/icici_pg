import { useState } from 'react';
import Navbar from './components/Navbar';
import HeroSlider from './components/HeroSlider';
import ThumbnailGrid from './components/ThumbnailGrid';
import ThumbnailSlider from './components/ThumbnailSlider';
import Footer from './components/Footer';
import TermsPage from './components/TermsPage';
import RefundPage from './components/RefundPage';
import PrivacyPage from './components/PrivacyPage';
import AboutPage from './components/AboutPage';
import ContactPage from './components/ContactPage';
import SubscriptionFlow from './components/SubscriptionFlow';
import { getPortraitItems, getLandscapeItems } from './data/mediaData';

export default function App() {
  const [page, setPage] = useState('home');
  const [selectedItem, setSelectedItem] = useState(null);

  const handleItemClick = (item) => setSelectedItem(item);
  const handleCloseFlow = () => setSelectedItem(null);

  if (page === 'terms')   return <><Navbar onNavigate={setPage} /><TermsPage   onBack={() => setPage('home')} /></>;
  if (page === 'refund')  return <><Navbar onNavigate={setPage} /><RefundPage  onBack={() => setPage('home')} /></>;
  if (page === 'privacy') return <><Navbar onNavigate={setPage} /><PrivacyPage onBack={() => setPage('home')} /></>;
  if (page === 'about')   return <><Navbar onNavigate={setPage} /><AboutPage   onBack={() => setPage('home')} /></>;
  if (page === 'contact') return <><Navbar onNavigate={setPage} /><ContactPage onBack={() => setPage('home')} /></>;

  return (
    <div className="app">
      <Navbar onNavigate={setPage} />

      <HeroSlider />

      {/* Section 1 */}
      <ThumbnailGrid
        title="Find Your Inner Balance"
        items={getPortraitItems(10)}
        onItemClick={handleItemClick}
      />

      {/* Section 2 */}
      <ThumbnailSlider
        title="Flow Into Mindful Living"
        items={getLandscapeItems(15, 0)}
        onItemClick={handleItemClick}
      />

      {/* Section 3 */}
      <ThumbnailGrid
        title="Awaken Your Inner Energy"
        items={getPortraitItems(10, 0)}
        onItemClick={handleItemClick}
      />

      {/* Section 4 */}
      <ThumbnailSlider
        title="Move With Purpose Daily"
        items={getLandscapeItems(15, 5)}
        onItemClick={handleItemClick}
      />

      {/* Section 5 */}
      <ThumbnailSlider
        title="Relax Deeply, Live Fully"
        items={getLandscapeItems(15, 10)}
        onItemClick={handleItemClick}
      />

      {/* Section 6 */}
      <ThumbnailGrid
        title="Calm Mind, Strong Body"
        items={getPortraitItems(15, 0)}
        rows={3}
        onItemClick={handleItemClick}
      />

      <Footer onNavigate={setPage} />

      {/* Subscription flow modal — renders on top when item selected */}
      {selectedItem && (
        <SubscriptionFlow item={selectedItem} onClose={handleCloseFlow} />
      )}
    </div>
  );
}
