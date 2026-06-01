import Card from "react-bootstrap/Card";

function PlaceholderPage({ title, eyebrow, description, bullets = [] }) {
  return (
    <>
      <section className="page-intro">
        <div>
          <div className="eyebrow-text">{eyebrow}</div>
          <h1 className="page-heading">{title}</h1>
          <p className="page-copy">{description}</p>
        </div>
      </section>
      <Card className="surface-card">
        <Card.Body className="p-4">
          <h4 className="section-title">Current MVP scope</h4>
          <p className="muted-copy mb-4">
            This area is intentionally mocked in the first release and is ready to receive real integrations in the next phase.
          </p>
          <div className="placeholder-list">
            {bullets.map((bullet) => (
              <div key={bullet} className="placeholder-item">
                {bullet}
              </div>
            ))}
          </div>
        </Card.Body>
      </Card>
    </>
  );
}

export default PlaceholderPage;

