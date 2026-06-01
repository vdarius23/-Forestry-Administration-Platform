import Card from "react-bootstrap/Card";

function StatsCard({ title, value, hint }) {
  return (
    <Card className="surface-card stats-card h-100">
      <Card.Body>
        <div className="stats-card-head">
          <div className="eyebrow-text">{title}</div>
          <div className="stats-card-symbol" aria-hidden="true">
            {title.charAt(0)}
          </div>
        </div>
        <div className="display-value">{value}</div>
        <div className="muted-copy">{hint}</div>
      </Card.Body>
    </Card>
  );
}

export default StatsCard;
