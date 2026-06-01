import { useEffect, useState } from "react";
import Alert from "react-bootstrap/Alert";
import Card from "react-bootstrap/Card";
import Col from "react-bootstrap/Col";
import Row from "react-bootstrap/Row";
import Spinner from "react-bootstrap/Spinner";
import { useParams } from "react-router-dom";
import DataTable from "../components/DataTable";
import MapPanel from "../components/MapPanel";
import StatsCard from "../components/StatsCard";
import { getForest } from "../services/forestService";
import { formatNumber } from "../utils/format";

function ForestDetailsPage() {
  const { id } = useParams();
  const [forest, setForest] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let ignore = false;
    async function load() {
      try {
        const data = await getForest(id);
        if (!ignore) setForest(data);
      } catch (requestError) {
        if (!ignore) setError(requestError.response?.data?.message || "Forest details could not be loaded.");
      }
    }
    load();
    return () => {
      ignore = true;
    };
  }, [id]);

  if (!forest && !error) {
    return (
      <div className="loading-state">
        <Spinner animation="border" variant="success" />
      </div>
    );
  }

  const standColumns = [
    { key: "species", label: "Species" },
    { key: "age", label: "Age" },
    {
      key: "area",
      label: "Area",
      render: (row) => `${formatNumber(row.area)} ha`,
    },
    {
      key: "allowedVolume",
      label: "Allowed volume",
      render: (row) => `${formatNumber(row.allowedVolume)} mc`,
    },
    { key: "interventionType", label: "Intervention type" },
  ];

  return (
    <>
      {error ? <Alert variant="danger">{error}</Alert> : null}
      {forest ? (
        <>
          <section className="page-intro">
            <div>
              <div className="eyebrow-text">{forest.code}</div>
              <h1 className="page-heading">{forest.name}</h1>
              <p className="page-copy">
                {forest.county}, {forest.locality}. Responsible district: {forest.responsibleOcolName}.
              </p>
            </div>
          </section>

          <Row className="g-4 mb-4">
            <Col md={4}>
              <StatsCard title="Area" value={`${formatNumber(forest.area)} ha`} hint={forest.protectionStatus} />
            </Col>
            <Col md={4}>
              <StatsCard title="Stand count" value={forest.standCount} hint={`Owner: ${forest.ownerName}`} />
            </Col>
            <Col md={4}>
              <StatsCard title="Allowed volume" value={`${formatNumber(forest.totalAllowedVolume)} mc`} hint="Summed across registered stands." />
            </Col>
          </Row>

          <Row className="g-4">
            <Col xl={7}>
              <Card className="surface-card">
                <Card.Body>
                  <h4 className="section-title mb-3">Forest stands</h4>
                  <DataTable columns={standColumns} rows={forest.stands} emptyText="No stands are registered for this forest." />
                </Card.Body>
              </Card>
            </Col>
            <Col xl={5}>
              <MapPanel
                title="Parcel map placeholder"
                points={[
                  {
                    lat: forest.county === "Brasov" ? 45.65 : 46.87,
                    lng: forest.county === "Brasov" ? 25.61 : 23.05,
                    label: forest.name,
                    meta: `${forest.area} ha / ${forest.protectionStatus}`,
                  },
                ]}
              />
            </Col>
          </Row>
        </>
      ) : null}
    </>
  );
}

export default ForestDetailsPage;

