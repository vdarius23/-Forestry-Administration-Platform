import { useEffect, useState } from "react";
import Alert from "react-bootstrap/Alert";
import Card from "react-bootstrap/Card";
import Col from "react-bootstrap/Col";
import Row from "react-bootstrap/Row";
import Spinner from "react-bootstrap/Spinner";
import ChartPanel from "../components/ChartPanel";
import CountyFilter from "../components/CountyFilter";
import DataTable from "../components/DataTable";
import MapPanel from "../components/MapPanel";
import StatusBadge from "../components/StatusBadge";
import { getAlerts } from "../services/alertService";
import { formatDateTime, formatNumber, toChartData } from "../utils/format";

const countyCoordinates = {
  Brasov: { lat: 45.65, lng: 25.61 },
  Cluj: { lat: 46.77, lng: 23.59 },
  Iasi: { lat: 47.16, lng: 27.58 },
  Timis: { lat: 45.75, lng: 21.23 },
};

function AlertsPage() {
  const [alerts, setAlerts] = useState([]);
  const [allCounties, setAllCounties] = useState([]);
  const [selectedCounties, setSelectedCounties] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let ignore = false;
    async function loadCounties() {
      try {
        const allAlerts = await getAlerts();
        if (!ignore) {
          setAllCounties(Array.from(new Set(allAlerts.map((item) => item.county))));
        }
      } catch (requestError) {
        if (!ignore) {
          setError(requestError.response?.data?.message || "Alerts could not be loaded.");
        }
      }
    }
    loadCounties();
    return () => {
      ignore = true;
    };
  }, []);

  useEffect(() => {
    let ignore = false;
    async function load() {
      setLoading(true);
      try {
        const data = await getAlerts(selectedCounties);
        if (!ignore) setAlerts(data);
      } catch (requestError) {
        if (!ignore) setError(requestError.response?.data?.message || "Alerts could not be loaded.");
      } finally {
        if (!ignore) setLoading(false);
      }
    }
    load();
    return () => {
      ignore = true;
    };
  }, [selectedCounties]);

  const chartData = toChartData(
    alerts.reduce((accumulator, item) => {
      accumulator[item.county] = (accumulator[item.county] || 0) + 1;
      return accumulator;
    }, {})
  );
  const points = alerts.map((item) => ({
    ...(countyCoordinates[item.county] || { lat: 45.9, lng: 24.9 }),
    label: item.forestName,
    meta: `${item.county} / confidence ${item.confidence}`,
    color: "#bc6c25",
  }));
  const columns = [
    { key: "forestName", label: "Forest" },
    { key: "county", label: "County" },
    {
      key: "changeArea",
      label: "Change area",
      render: (row) => `${formatNumber(row.changeArea)} ha`,
    },
    {
      key: "confidence",
      label: "Confidence",
      render: (row) => formatNumber(row.confidence, 2),
    },
    {
      key: "status",
      label: "Status",
      render: (row) => <StatusBadge status={row.status} />,
    },
    {
      key: "createdAt",
      label: "Created",
      render: (row) => formatDateTime(row.createdAt),
    },
  ];

  return (
    <>
      <section className="page-intro">
        <div>
          <div className="eyebrow-text">Oversight alerts</div>
          <h1 className="page-heading">Satellite anomaly alerts</h1>
          <p className="page-copy">Alerts are informative signals only and do not automatically indicate illegal cutting. Filter by county to focus investigations.</p>
        </div>
      </section>

      {error ? <Alert variant="danger">{error}</Alert> : null}

      <Card className="surface-card mb-4">
        <Card.Body>
          <div className="d-flex flex-column gap-3">
            <div>
              <h4 className="section-title mb-2">County filter</h4>
              <CountyFilter options={allCounties} selected={selectedCounties} onChange={setSelectedCounties} />
            </div>
          </div>
        </Card.Body>
      </Card>

      {loading ? (
        <div className="loading-state">
          <Spinner animation="border" variant="success" />
        </div>
      ) : (
        <Row className="g-4">
          <Col xl={7}>
            <MapPanel title="Alert map placeholder" points={points} />
          </Col>
          <Col xl={5}>
            <ChartPanel title="Alert density by county" data={chartData} />
          </Col>
          <Col xs={12}>
            <Card className="surface-card">
              <Card.Body>
                <DataTable columns={columns} rows={alerts} emptyText="No alerts match the current county selection." />
              </Card.Body>
            </Card>
          </Col>
        </Row>
      )}
    </>
  );
}

export default AlertsPage;
