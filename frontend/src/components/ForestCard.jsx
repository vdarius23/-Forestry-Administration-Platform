import Card from "react-bootstrap/Card";
import Button from "react-bootstrap/Button";
import { Link } from "react-router-dom";
import { formatNumber } from "../utils/format";

function ForestCard({ forest }) {
  return (
    <Card className="forest-card h-100">
      <Card.Body>
        <div className="d-flex justify-content-between align-items-start gap-3 mb-3">
          <div>
            <div className="eyebrow-text">{forest.code}</div>
            <h4 className="section-title mb-1">{forest.name}</h4>
            <div className="muted-copy">
              {forest.county}, {forest.locality}
            </div>
          </div>
          <div className="metric-chip">{formatNumber(forest.area)} ha</div>
        </div>
        <div className="detail-grid">
          <span>Protection</span>
          <strong>{forest.protectionStatus}</strong>
          <span>Stands</span>
          <strong>{forest.standCount}</strong>
          <span>Allowed volume</span>
          <strong>{formatNumber(forest.totalAllowedVolume)} mc</strong>
        </div>
        <Button
          as={Link}
          to={`/forests/${forest.id}`}
          variant="outline-success"
          className="mt-4 forest-card-action"
        >
          Open forest file
        </Button>
      </Card.Body>
    </Card>
  );
}

export default ForestCard;
