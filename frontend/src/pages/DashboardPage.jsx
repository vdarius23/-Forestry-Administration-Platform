import { startTransition, useEffect, useState } from "react";
import Alert from "react-bootstrap/Alert";
import Col from "react-bootstrap/Col";
import Row from "react-bootstrap/Row";
import Spinner from "react-bootstrap/Spinner";
import ChartPanel from "../components/ChartPanel";
import MapPanel from "../components/MapPanel";
import StatsCard from "../components/StatsCard";
import { useAuth } from "../hooks/useAuth";
import { getDashboard } from "../services/dashboardService";
import { subscribeToRequestRealtime } from "../services/requestRealtimeService";
import { formatNumber, toChartData } from "../utils/format";

const mapSeeds = [
  { lat: 45.65, lng: 25.61 },
  { lat: 46.87, lng: 23.05 },
  { lat: 47.16, lng: 27.58 },
  { lat: 45.75, lng: 21.23 },
];

function DashboardPage({ title, subtitle }) {
  const { user } = useAuth();
  const [stats, setStats] = useState(null);
  const [error, setError] = useState("");
  const [liveNotice, setLiveNotice] = useState("");

  useEffect(() => {
    let ignore = false;
    async function load(showLiveNotice = false) {
      try {
        const data = await getDashboard(user.role);
        if (!ignore) {
          startTransition(() => {
            setStats(data);
            if (showLiveNotice) {
              setLiveNotice("Live simulator data refreshed the dashboard charts.");
            }
          });
        }
      } catch (requestError) {
        if (!ignore) {
          setError(requestError.response?.data?.message || "Dashboard data could not be loaded.");
        }
      }
    }
    load();
    return () => {
      ignore = true;
    };
  }, [user.role]);

  useEffect(() => {
    return subscribeToRequestRealtime(() => {
      getDashboard(user.role)
        .then((data) => {
          startTransition(() => {
            setStats(data);
            setLiveNotice("Live simulator data refreshed the dashboard charts.");
          });
        })
        .catch(() => {});
    });
  }, [user.role]);

  if (!stats && !error) {
    return (
      <div className="loading-state">
        <Spinner animation="border" variant="success" />
      </div>
    );
  }

  const requestStatusData = toChartData(stats?.requestsByStatus);
  const alertCountyData = toChartData(stats?.alertsByCounty);
  const volumeBySpeciesData = toChartData(stats?.volumeBySpecies);
  const mapPoints = alertCountyData.map((item, index) => ({
    ...mapSeeds[index % mapSeeds.length],
    label: item.name,
    meta: `${item.value} active alert records`,
  }));

  return (
    <>
      <section className="page-intro">
        <div>
          <div className="eyebrow-text">Role dashboard</div>
          <h1 className="page-heading">{title}</h1>
          <p className="page-copy">{subtitle}</p>
        </div>
      </section>

      {error ? <Alert variant="danger">{error}</Alert> : null}
      {liveNotice ? <Alert variant="info">{liveNotice}</Alert> : null}

      <Row className="g-4 mb-4">
        <Col md={6} xl={3}>
          <StatsCard title="Forests in scope" value={stats?.totalForests || 0} hint="Visible in your current operational perimeter." />
        </Col>
        <Col md={6} xl={3}>
          <StatsCard title="Requests tracked" value={stats?.totalRequests || 0} hint={`${stats?.pendingRequests || 0} pending active decisions.`} />
        </Col>
        <Col md={6} xl={3}>
          <StatsCard title="Approved volume" value={`${formatNumber(stats?.totalApprovedVolume)} mc`} hint={`${stats?.totalLots || 0} exploitation lots currently linked.`} />
        </Col>
        <Col md={6} xl={3}>
          <StatsCard title="Alert records" value={stats?.totalAlerts || 0} hint={`${stats?.approvedRequests || 0} approved or authorized requests.`} />
        </Col>
      </Row>

      <Row className="g-4">
        <Col xl={6}>
          <ChartPanel title="Requests by status" data={requestStatusData} />
        </Col>
        <Col xl={6}>
          <ChartPanel title="Volume by species" data={volumeBySpeciesData} type="pie" />
        </Col>
        <Col xl={7}>
          <MapPanel title="Operational map overview" points={mapPoints} />
        </Col>
        <Col xl={5}>
          <ChartPanel title="Alerts by county" data={alertCountyData} />
        </Col>
      </Row>
    </>
  );
}

export default DashboardPage;
