import { useEffect, useState } from "react";
import Button from "react-bootstrap/Button";
import Col from "react-bootstrap/Col";
import Form from "react-bootstrap/Form";
import Row from "react-bootstrap/Row";

function RequestForm({ forests, initialValues, onSubmit, loading }) {
  const [forestId, setForestId] = useState(initialValues?.forestId || "");
  const [standId, setStandId] = useState(initialValues?.standId || "");
  const [requestedVolume, setRequestedVolume] = useState(initialValues?.requestedVolume || "");
  const [reason, setReason] = useState(initialValues?.reason || "");
  const [errors, setErrors] = useState({});

  useEffect(() => {
    if (!initialValues) return;
    setForestId(String(initialValues.forestId || ""));
    setStandId(String(initialValues.standId || ""));
    setRequestedVolume(initialValues.requestedVolume || "");
    setReason(initialValues.reason || "");
    setErrors({});
  }, [initialValues]);

  useEffect(() => {
    if (!forestId && forests.length) {
      setForestId(String(forests[0].id));
    }
  }, [forestId, forests]);

  useEffect(() => {
    const selectedForest = forests.find((forest) => String(forest.id) === String(forestId));
    if (!selectedForest) return;
    const hasSelectedStand = selectedForest.stands.some(
      (stand) => String(stand.id) === String(standId)
    );
    if (!hasSelectedStand && selectedForest.stands.length) {
      setStandId(String(selectedForest.stands[0].id));
    }
  }, [forestId, standId, forests]);

  const selectedForest = forests.find((forest) => String(forest.id) === String(forestId));
  const stands = selectedForest?.stands || [];
  const selectedStand = stands.find((stand) => String(stand.id) === String(standId));

  function validate() {
    const nextErrors = {};
    const numericVolume = Number(requestedVolume);

    if (!forestId) {
      nextErrors.forestId = "Choose a forest.";
    }
    if (!standId) {
      nextErrors.standId = "Choose a stand.";
    }
    if (!Number.isFinite(numericVolume) || numericVolume <= 0) {
      nextErrors.requestedVolume = "Requested volume must be greater than zero.";
    } else if (selectedStand && numericVolume > Number(selectedStand.allowedVolume)) {
      nextErrors.requestedVolume = `Requested volume cannot exceed ${selectedStand.allowedVolume} mc for this stand.`;
    }
    if (!reason.trim()) {
      nextErrors.reason = "Explain why the intervention is needed.";
    } else if (reason.trim().length < 10) {
      nextErrors.reason = "Use at least 10 characters so the justification is meaningful.";
    }

    return nextErrors;
  }

  function handleSubmit(event) {
    event.preventDefault();
    const nextErrors = validate();
    setErrors(nextErrors);
    if (Object.keys(nextErrors).length) {
      return;
    }

    onSubmit({
      forestId: Number(forestId),
      standId: Number(standId),
      requestedVolume: Number(requestedVolume),
      reason: reason.trim(),
    });
  }

  return (
    <Form onSubmit={handleSubmit} className="surface-card p-4">
      <Row className="g-3">
        <Col md={6}>
          <Form.Label htmlFor="request-forest">Forest</Form.Label>
          <Form.Select
            id="request-forest"
            value={forestId}
            isInvalid={Boolean(errors.forestId)}
            onChange={(event) => {
              setForestId(event.target.value);
              setErrors((current) => ({ ...current, forestId: "", standId: "" }));
            }}
          >
            {forests.map((forest) => (
              <option key={forest.id} value={forest.id}>
                {forest.code} - {forest.name}
              </option>
            ))}
          </Form.Select>
          <Form.Control.Feedback type="invalid">{errors.forestId}</Form.Control.Feedback>
        </Col>
        <Col md={6}>
          <Form.Label htmlFor="request-stand">Stand</Form.Label>
          <Form.Select
            id="request-stand"
            value={standId}
            isInvalid={Boolean(errors.standId)}
            onChange={(event) => {
              setStandId(event.target.value);
              setErrors((current) => ({ ...current, standId: "", requestedVolume: "" }));
            }}
          >
            {stands.map((stand) => (
              <option key={stand.id} value={stand.id}>
                {stand.species} / {stand.interventionType} / {stand.allowedVolume} mc
              </option>
            ))}
          </Form.Select>
          <Form.Control.Feedback type="invalid">{errors.standId}</Form.Control.Feedback>
        </Col>
        <Col md={6}>
          <Form.Label htmlFor="request-volume">Requested volume (mc)</Form.Label>
          <Form.Control
            id="request-volume"
            type="number"
            min="1"
            step="0.01"
            value={requestedVolume}
            isInvalid={Boolean(errors.requestedVolume)}
            onChange={(event) => {
              setRequestedVolume(event.target.value);
              setErrors((current) => ({ ...current, requestedVolume: "" }));
            }}
            required
          />
          <Form.Control.Feedback type="invalid">{errors.requestedVolume}</Form.Control.Feedback>
          <Form.Text className="text-muted">
            {selectedStand
              ? `Allowed maximum for this stand: ${selectedStand.allowedVolume} mc.`
              : "Pick a stand to see its allowed maximum."}
          </Form.Text>
        </Col>
        <Col xs={12}>
          <Form.Label htmlFor="request-reason">Reason</Form.Label>
          <Form.Control
            id="request-reason"
            as="textarea"
            rows={4}
            value={reason}
            isInvalid={Boolean(errors.reason)}
            onChange={(event) => {
              setReason(event.target.value);
              setErrors((current) => ({ ...current, reason: "" }));
            }}
            required
          />
          <Form.Control.Feedback type="invalid">{errors.reason}</Form.Control.Feedback>
        </Col>
        <Col xs={12} className="d-flex justify-content-end">
          <Button type="submit" variant="success" disabled={loading || !forests.length || !stands.length}>
            {loading ? "Saving..." : "Save request"}
          </Button>
        </Col>
      </Row>
    </Form>
  );
}

export default RequestForm;
