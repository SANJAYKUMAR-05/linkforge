export default function FeatureCard({ title, description }) {
  return (
    <article className="feature-card">
      <div className="feature-card-icon" aria-hidden="true">
        <span>✓</span>
      </div>
      <div>
        <h3>{title}</h3>
        <p>{description}</p>
      </div>
    </article>
  );
}
