
import './App.css'

function App() {
  return (
      <div className="app">
        <nav className="navbar">
          <div className="logo">Event<span>Ease</span></div>

          <div className="nav-links">
            <a href="/">Home</a>
            <a href="#events">Explore Events</a>
            <a href="#about">About</a>
          </div>

          <button className="login-btn">Admin Login</button>
        </nav>

        <section className="hero">
          <div className="hero-content">
            <p className="tagline">YOUR NEXT EXPERIENCE STARTS HERE</p>

            <h1>
              Discover Events.
              <br />
              Create <span>Memories.</span>
            </h1>

            <p className="hero-description">
              Find exciting events around you and book your
              tickets in just a few clicks.
            </p>

            <a href="#events" className="explore-btn">
              Explore Events →
            </a>
          </div>
        </section>

        <section className="events-section" id="events">
          <div className="section-heading">
            <p>DON'T MISS OUT</p>
            <h2>Upcoming Events</h2>
            <span>Discover experiences worth remembering.</span>
          </div>

          <div className="event-grid">
            <div className="event-card">
              <div className="event-image music">🎵</div>
              <div className="event-info">
                <p>LIVE MUSIC</p>
                <h3>Music Festival 2026</h3>
                <span>New Delhi · December 2026</span>
                <div className="event-footer">
                  <strong>₹999</strong>
                  <button>Book Now</button>
                </div>
              </div>
            </div>

            <div className="event-card">
              <div className="event-image tech">💻</div>
              <div className="event-info">
                <p>TECHNOLOGY</p>
                <h3>Tech Innovation Summit</h3>
                <span>Bengaluru · December 2026</span>
                <div className="event-footer">
                  <strong>₹1,499</strong>
                  <button>Book Now</button>
                </div>
              </div>
            </div>

            <div className="event-card">
              <div className="event-image art">🎨</div>
              <div className="event-info">
                <p>ART & CULTURE</p>
                <h3>Creative Art Exhibition</h3>
                <span>Mumbai · December 2026</span>
                <div className="event-footer">
                  <strong>₹499</strong>
                  <button>Book Now</button>
                </div>
              </div>
            </div>
          </div>
        </section>

        <footer id="about">
          © 2026 EventEase. All rights reserved.
        </footer>
      </div>
  )
}

export default App
