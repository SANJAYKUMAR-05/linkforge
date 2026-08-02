export default function Header() {
  return (
    <header className="topbar">
      <div className="brand">
        <span className="brand-mark">LF</span>
        <div>
          <p className="brand-name">LinkForge</p>
          <p className="brand-tagline">Fast links with expiration and analytics.</p>
        </div>
      </div>

      <nav aria-label="Primary navigation">
        <a href="#shorten">Shorten</a>
        <a href="#results">Analytics</a>
        <a href="#features">Features</a>
      </nav>
    </header>
  )
}
