import { useEffect, useState } from "react";
import Alert from "react-bootstrap/Alert";
import Spinner from "react-bootstrap/Spinner";
import { useNavigate, useParams } from "react-router-dom";
import RequestForm from "../components/RequestForm";
import { getForests } from "../services/forestService";
import { createRequest, getRequest, updateRequest } from "../services/requestService";

function RequestEditorPage() {
  const navigate = useNavigate();
  const { id } = useParams();
  const isEdit = Boolean(id);
  const [forests, setForests] = useState([]);
  const [initialValues, setInitialValues] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    let ignore = false;
    async function load() {
      try {
        const forestData = await getForests();
        if (!ignore) setForests(forestData);
        if (isEdit) {
          const requestData = await getRequest(id);
          if (!ignore) setInitialValues(requestData);
        }
      } catch (requestError) {
        if (!ignore) setError(requestError.response?.data?.message || "The request form could not be prepared.");
      } finally {
        if (!ignore) setLoading(false);
      }
    }
    load();
    return () => {
      ignore = true;
    };
  }, [id, isEdit]);

  async function handleSubmit(payload) {
    setSaving(true);
    setError("");
    try {
      if (isEdit) {
        await updateRequest(id, {
          standId: payload.standId,
          requestedVolume: payload.requestedVolume,
          reason: payload.reason,
        });
      } else {
        await createRequest(payload);
      }
      navigate("/requests");
    } catch (requestError) {
      setError(requestError.response?.data?.message || "The request could not be saved.");
    } finally {
      setSaving(false);
    }
  }

  return (
    <>
      <section className="page-intro">
        <div>
          <div className="eyebrow-text">{isEdit ? "Update request" : "Create request"}</div>
          <h1 className="page-heading">{isEdit ? "Edit cutting request" : "New cutting request"}</h1>
          <p className="page-copy">Choose the forest and stand, keep the requested volume within the allowed threshold, and explain the intervention need.</p>
        </div>
      </section>

      {error ? <Alert variant="danger">{error}</Alert> : null}

      {loading ? (
        <div className="loading-state">
          <Spinner animation="border" variant="success" />
        </div>
      ) : (
        <RequestForm forests={forests} initialValues={initialValues} onSubmit={handleSubmit} loading={saving} />
      )}
    </>
  );
}

export default RequestEditorPage;

