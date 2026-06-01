import { useEffect, useState } from "react";
import Alert from "react-bootstrap/Alert";
import Button from "react-bootstrap/Button";
import Col from "react-bootstrap/Col";
import Card from "react-bootstrap/Card";
import Row from "react-bootstrap/Row";
import Spinner from "react-bootstrap/Spinner";
import ForestCard from "../components/ForestCard";
import { getForestsPage } from "../services/forestService";

function ForestsPage() {
  const [forests, setForests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [page, setPage] = useState(1);
  const [pageMeta, setPageMeta] = useState({
    page: 1,
    size: 6,
    totalItems: 0,
    totalPages: 1,
  });

  useEffect(() => {
    let ignore = false;
    async function load() {
      try {
        const data = await getForestsPage(page, 6);
        if (!ignore) {
          setForests(data.items);
          setPageMeta(data);
        }
      } catch (requestError) {
        if (!ignore) setError(requestError.response?.data?.message || "Forests could not be loaded.");
      } finally {
        if (!ignore) setLoading(false);
      }
    }
    load();
    return () => {
      ignore = true;
    };
  }, [page]);

  return (
    <>
      <section className="page-intro">
        <div>
          <div className="eyebrow-text">Forest registry</div>
          <h1 className="page-heading">Managed forests</h1>
          <p className="page-copy">Browse all forests visible to your role, including stand counts, protection status, and available harvesting volume.</p>
        </div>
      </section>

      {error ? <Alert variant="danger">{error}</Alert> : null}

      {loading ? (
        <div className="loading-state">
          <Spinner animation="border" variant="success" />
        </div>
      ) : (
        <Card className="surface-card">
          <Card.Body>
            <Row className="g-4">
              {forests.map((forest) => (
                <Col key={forest.id} md={6} xl={4}>
                  <ForestCard forest={forest} />
                </Col>
              ))}
            </Row>
            <div className="table-pagination mt-4">
              <div className="muted-copy">
                Page {pageMeta.page} of {pageMeta.totalPages}
              </div>
              <div className="d-flex gap-2">
                <Button
                  variant="outline-secondary"
                  size="sm"
                  onClick={() => setPage((current) => Math.max(1, current - 1))}
                  disabled={pageMeta.page <= 1}
                >
                  Previous
                </Button>
                <Button
                  variant="outline-secondary"
                  size="sm"
                  onClick={() =>
                    setPage((current) => Math.min(pageMeta.totalPages, current + 1))
                  }
                  disabled={pageMeta.page >= pageMeta.totalPages}
                >
                  Next
                </Button>
              </div>
            </div>
          </Card.Body>
        </Card>
      )}
    </>
  );
}

export default ForestsPage;
