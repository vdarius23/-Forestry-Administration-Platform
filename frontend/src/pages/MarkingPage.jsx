import { useEffect, useState } from "react";
import Alert from "react-bootstrap/Alert";
import Card from "react-bootstrap/Card";
import Spinner from "react-bootstrap/Spinner";
import DataTable from "../components/DataTable";
import { getMarkingVisits } from "../services/markingService";
import { formatDateTime } from "../utils/format";

function MarkingPage({ title, description }) {
  const [visits, setVisits] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let ignore = false;
    async function load() {
      try {
        const data = await getMarkingVisits();
        if (!ignore) setVisits(data);
      } catch (requestError) {
        if (!ignore) setError(requestError.response?.data?.message || "Marking visits could not be loaded.");
      } finally {
        if (!ignore) setLoading(false);
      }
    }
    load();
    return () => {
      ignore = true;
    };
  }, []);

  const columns = [
    { key: "requestId", label: "Request ID" },
    { key: "officialName", label: "Official" },
    {
      key: "scheduledAt",
      label: "Scheduled at",
      render: (row) => formatDateTime(row.scheduledAt),
    },
    { key: "status", label: "Status" },
  ];

  return (
    <>
      <section className="page-intro">
        <div>
          <div className="eyebrow-text">Field operations</div>
          <h1 className="page-heading">{title}</h1>
          <p className="page-copy">{description}</p>
        </div>
      </section>

      {error ? <Alert variant="danger">{error}</Alert> : null}

      <Card className="surface-card">
        <Card.Body>
          {loading ? (
            <div className="loading-state">
              <Spinner animation="border" variant="success" />
            </div>
          ) : (
            <DataTable columns={columns} rows={visits} emptyText="No marking visits are currently scheduled." />
          )}
        </Card.Body>
      </Card>
    </>
  );
}

export default MarkingPage;

