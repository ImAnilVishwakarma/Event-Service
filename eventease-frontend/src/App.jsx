import Events from "./pages/Events";
import './App.css'

const events = [
  {
    id: 1,
    title: 'Neon Music Festival',
    category: 'MUSIC',
    date: '20 DEC 2026',
    location: 'New Delhi',
    price: 999,
    emoji: '🎵',
    theme: 'music',
    featured: true
  },
  {
    id: 2,
    title: 'Tech Innovation Summit',
    category: 'TECHNOLOGY',
    date: '22 DEC 2026',
    location: 'Bengaluru',
    price: 1499,
    emoji: '💻',
    theme: 'technology'
  },
  {
    id: 3,
    title: 'Art & Culture Fest',
    category: 'ART & CULTURE',
    date: '25 DEC 2026',
    location: 'Mumbai',
    price: 499,
    emoji: '🎨',
    theme: 'art'
  }
]

function Navbar() {
  return (
      <nav className="navbar">
        <a className="logo" href="/">
          Event<span>Ease</span><i>.</i>
        </a>

        <div className="nav-links">
          <a href="/">Home</a>
          <a href="#events">Explore Events</a>
          <a href="#categories">Categories</a>
          <a href="#about">About</a>
        </div>

        <button className="admin-button">Admin Login ↗</button>
      </nav>
  )
}

function EventCard({ event }) {
  return (
      <article className="event-card">
        <div className={`event-art ${event.theme}`}>
          <span className="event-emoji">{event.emoji}</span>
          <span className="event-category">{event.category}</span>
          {event.featured && <span className="featured-tag">FEATURED</span>}
        </div>

        <div className="event-info">
          <p className="event-date">{event.date}</p>
          <h3>{event.title}</h3>
          <p className="event-location">📍 {event.location}</p>

          <div className="event-bottom">
            <div>
              <small>Starting from</small>
              <strong>₹{event.price}</strong>
            </div>
            <button className="book-button">Book Now ↗</button>
          </div>
        </div>
      </article>
  )
}

function App() {
  return (
      <div className="app">
        <Navbar />

        <main>
          <section className="hero">
            <div className="hero-content">
              <div className="hero-label">
                <span className="live-dot"></span>
                EXPERIENCE SOMETHING AMAZING
              </div>

              <h1>
                Find Your Next
                <br />
                <span>Unforgettable</span>
                <br />
                Experience.
              </h1>

              <p className="hero-description">
                Discover extraordinary events, connect with people
                and create memories that last forever.
              </p>

              <div className="hero-actions">
                <a href="#events" className="primary-button">
                  Explore Events ↗
                </a>
                <a href="#categories" className="secondary-button">
                  Browse Categories
                </a>
              </div>

              <div className="hero-stats">
                <div><strong>01</strong><small>Discover</small></div>
                <div><strong>02</strong><small>Book</small></div>
                <div><strong>03</strong><small>Experience</small></div>
              </div>
            </div>

            <div className="hero-visual">
              <div className="hero-orbit orbit-one"></div>
              <div className="hero-orbit orbit-two"></div>
              <div className="hero-feature">
                <span>✦</span>
                <h2>Make Every<br />Moment Count.</h2>
                <p>Discover. Experience. Repeat.</p>
              </div>
            </div>
          </section>

          <section className="search-section">
            <div className="search-box">
              <div className="search-field">
                <label>WHAT ARE YOU LOOKING FOR?</label>
                <input placeholder="Search concerts, events, festivals..." />
              </div>

              <div className="search-field location-field">
                <label>LOCATION</label>
                <input placeholder="Choose your city" />
              </div>

              <button className="search-button">Search Events ↗</button>
            </div>
          </section>

          <section className="categories-section" id="categories">
            <p className="section-label">FIND YOUR INTEREST</p>
            <h2>Explore by <span>Category.</span></h2>

            <div className="category-grid">
              <a href="#events">🎵 <span>Music & Concerts</span></a>
              <a href="#events">💻 <span>Technology</span></a>
              <a href="#events">🎨 <span>Art & Culture</span></a>
              <a href="#events">⚽ <span>Sports</span></a>
            </div>
          </section>
        </main>

        <footer id="about">
          <a className="logo" href="/">Event<span>Ease</span><i>.</i></a>
          <p>Discover. Experience. Make memories.</p>
          <small>© 2026 EventEase. All rights reserved.</small>
        </footer>
      </div>
  )
}

export default App
