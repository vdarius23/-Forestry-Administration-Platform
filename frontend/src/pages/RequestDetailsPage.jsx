import { useEffect, useState } from "react";
import Alert from "react-bootstrap/Alert";
import Button from "react-bootstrap/Button";
import Card from "react-bootstrap/Card";
import Col from "react-bootstrap/Col";
import Row from "react-bootstrap/Row";
import Spinner from "react-bootstrap/Spinner";
import { Link, useParams } from "react-router-dom";
import StatusBadge from "../components/StatusBadge";
import { REQUEST_STATUS } from "../types/domain";
import { getRequest } from "../services/requestService";
import { formatDateTime, formatNumber } from "../utils/format";

function isEditable(status) {
  return [REQUEST_STATUS.SUBMITTED, REQUEST_STATUS.UNDER_REVIEW].includes(status);
}

function RequestDetailsPage() {
  const { id } = useParams();
  const [request, setRequest] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let ignore = false;
    async function load() {
      try {
        const data = await getRequest(id);
        if (!ignore) setRequest(data);
      } catch (requestError) {
        if (!ignore) setError(requestError.response?.data?.message || "Request details could not be loaded.");
      }
    }
    load();
    return () => {
      ignore = true;
    };
  }, [id]);

  if (!request && !error) {
    return (
      <div className="loading-state">
        <Spinner animation="border" variant="success" />
      </div>
    );
  }

  const timeline = [
    { label: "Submitted", value: formatDateTime(request?.submittedAt) },
    { label: "Last updated", value: formatDateTime(request?.updatedAt) },
    { label: "Review notes", value: request?.reviewerNotes || "No notes recorded yet." },
  ];

  return (
    <>
      {error ? <Alert variant="danger">{error}</Alert> : null}
      {request ? (
        <>
          <section className="page-intro">
            <div>
              <div className="eyebrow-text">Request file</div>
              <h1 className="page-heading">{request.forestName}</h1>
              <p className="page-copy">Stand {request.standSpecies}, managed by {request.responsibleOcolName}.</p>
            </div>
            {isEditable(request.status) ? (
              <Button as={Link} to={`/requests/${request.id}/edit`} variant="outline-success">
                Edit request
              </Button>
            ) : null}
          </section>

          <Row className="g-4">
            <Col xl={7}>
              <Card className="surface-card h-100">
                <Card.Body>
                  <div className="d-flex justify-content-between align-items-center mb-4">
                    <h4 className="section-title mb-0">Request summary</h4>
                    <StatusBadge status={request.status} />
                  </div>
                  <div className="detail-grid">
                    <span>Requested volume</span>
                    <strong>{formatNumber(request.requestedVolume)} mc</strong>
                    <span>Allowed volume</span>
                    <strong>{formatNumber(request.allowedVolume)} mc</strong>
                    <span>Requester</span>
                    <strong>{request.requesterName}</strong>
                    <span>Reason</span>
                    <strong>{request.reason}</strong>
                  </div>
                </Card.Body>
              </Card>
            </Col>
            <Col xl={5}>
              <Card className="surface-card h-100">
                <Card.Body>
                  <h4 className="section-title mb-4">Timeline</h4>
                  <div className="timeline-list">
                    {timeline.map((item) => (
                      <div key={item.label} className="timeline-item">
                        <div className="timeline-dot" />
                        <div>
                          <strong>{item.label}</strong>
                          <div className="muted-copy">{item.value}</div>
                        </div>
                      </div>
                    ))}
                  </div>
                </Card.Body>
              </Card>
            </Col>
          </Row>
        </>
      ) : null}
    </>
  );
}

export default RequestDetailsPage;
