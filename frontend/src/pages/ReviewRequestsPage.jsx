import { useEffect, useState } from "react";
import Alert from "react-bootstrap/Alert";
import Button from "react-bootstrap/Button";
import Card from "react-bootstrap/Card";
import Col from "react-bootstrap/Col";
import Form from "react-bootstrap/Form";
import Row from "react-bootstrap/Row";
import Spinner from "react-bootstrap/Spinner";
import StatusBadge from "../components/StatusBadge";
import {
  approveRequest,
  getRequests,
  rejectRequest,
  reviewRequest,
} from "../services/requestService";
import { createMarkingVisit } from "../services/markingService";
import { formatNumber } from "../utils/format";

function defaultDraft(request) {
  return {
    adjustedVolume: request.requestedVolume,
    reviewerNotes: request.reviewerNotes || "",
    scheduledAt: "",
  };
}

function ReviewRequestsPage() {
  const [requests, setRequests] = useState([]);
  const [drafts, setDrafts] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  async function loadRequests() {
    setLoading(true);
    try {
      const data = await getRequests();
      setRequests(data);
      setDrafts(
        data.reduce((accumulator, request) => {
          accumulator[request.id] = defaultDraft(request);
          return accumulator;
        }, {})
      );
      setError("");
    } catch (requestError) {
      setError(requestError.response?.data?.message || "Requests could not be loaded for review.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadRequests();
  }, []);

  const actionableRequests = requests.filter(
    (request) =>
      !["APPROVED", "REJECTED", "CANCELLED", "CUTTING_AUTHORIZED"].includes(
        request.status
      )
  );

  function updateDraft(id, field, value) {
    setDrafts((current) => ({
      ...current,
      [id]: {
        ...current[id],
        [field]: value,
      },
    }));
  }

  async function handleAction(id, action) {
    const draft = drafts[id];
    setSuccess("");
    try {
      if (action === "review") {
        await reviewRequest(id, {
          adjustedVolume: Number(draft.adjustedVolume),
          reviewerNotes: draft.reviewerNotes,
        });
        setSuccess("Request moved to UNDER_REVIEW.");
      }
      if (action === "approve") {
        await approveRequest(id, {
          adjustedVolume: Number(draft.adjustedVolume),
          reviewerNotes: draft.reviewerNotes,
        });
        setSuccess("Request approved and exploitation lot seeded.");
      }
      if (action === "reject") {
        await rejectRequest(id, {
          reviewerNotes: draft.reviewerNotes,
        });
        setSuccess("Request rejected.");
      }
      if (action === "schedule") {
        await createMarkingVisit({
          requestId: id,
          scheduledAt: draft.scheduledAt,
          status: "SCHEDULED",
        });
        setSuccess("Marking visit scheduled.");
      }
      loadRequests();
    } catch (requestError) {
      setError(requestError.response?.data?.message || "The review action failed.");
    }
  }

  return (
    <>
      <section className="page-intro">
        <div>
          <div className="eyebrow-text">District workflow</div>
          <h1 className="page-heading">Review contractor requests</h1>
          <p className="page-copy">Inspect request details, adjust approved volume, and schedule marking visits directly from this queue.</p>
        </div>
      </section>

      {error ? <Alert variant="danger">{error}</Alert> : null}
      {success ? <Alert variant="success">{success}</Alert> : null}

      {loading ? (
        <div className="loading-state">
          <Spinner animation="border" variant="success" />
        </div>
      ) : actionableRequests.length ? (
        <Row className="g-4">
          {actionableRequests.map((request) => {
            const draft = drafts[request.id] || defaultDraft(request);
            return (
              <Col key={request.id} xl={6}>
                <Card className="surface-card h-100">
                  <Card.Body className="p-4">
                    <div className="d-flex justify-content-between align-items-start gap-3 mb-3">
                      <div>
                        <div className="eyebrow-text">{request.forestName}</div>
                        <h4 className="section-title mb-1">{request.standSpecies}</h4>
                        <div className="muted-copy">Requester: {request.requesterName}</div>
                      </div>
                      <StatusBadge status={request.status} />
                    </div>

                    <div className="detail-grid mb-4">
                      <span>Requested</span>
                      <strong>{formatNumber(request.requestedVolume)} mc</strong>
                      <span>Allowed</span>
                      <strong>{formatNumber(request.allowedVolume)} mc</strong>
                      <span>Reason</span>
                      <strong>{request.reason}</strong>
                    </div>

                    <Row className="g-3">
                      <Col md={6}>
                        <Form.Label>Adjusted volume</Form.Label>
                        <Form.Control
                          type="number"
                          min="1"
                          step="0.01"
                          value={draft.adjustedVolume}
                          onChange={(event) => updateDraft(request.id, "adjustedVolume", event.target.value)}
                        />
                      </Col>
                      <Col md={6}>
                        <Form.Label>Schedule marking</Form.Label>
                        <Form.Control
                          type="datetime-local"
                          value={draft.scheduledAt}
                          onChange={(event) => updateDraft(request.id, "scheduledAt", event.target.value)}
                        />
                      </Col>
                      <Col xs={12}>
                        <Form.Label>Reviewer notes</Form.Label>
                        <Form.Control
                          as="textarea"
                          rows={3}
                          value={draft.reviewerNotes}
                          onChange={(event) => updateDraft(request.id, "reviewerNotes", event.target.value)}
                        />
                      </Col>
                    </Row>

                    <div className="d-flex flex-wrap gap-2 mt-4">
                      <Button variant="outline-primary" onClick={() => handleAction(request.id, "review")}>
                        Set under review
                      </Button>
                      <Button variant="success" onClick={() => handleAction(request.id, "approve")}>
                        Approve
                      </Button>
                      <Button variant="outline-danger" onClick={() => handleAction(request.id, "reject")}>
                        Reject
                      </Button>
                      <Button variant="warning" onClick={() => handleAction(request.id, "schedule")} disabled={!draft.scheduledAt}>
                        Schedule marking
                      </Button>
                    </div>
                  </Card.Body>
                </Card>
              </Col>
            );
          })}
        </Row>
      ) : (
        <Card className="surface-card">
          <Card.Body className="p-4">
            <h4 className="section-title">No active review items</h4>
            <p className="muted-copy mb-0">All contractor requests in your district are currently finalized.</p>
          </Card.Body>
        </Card>
      )}
    </>
  );
}

export default ReviewRequestsPage;
