import { useEffect, useState } from "react";
import Alert from "react-bootstrap/Alert";
import Col from "react-bootstrap/Col";
import Row from "react-bootstrap/Row";
import Spinner from "react-bootstrap/Spinner";
import ChartPanel from "../components/ChartPanel";
import StatsCard from "../components/StatsCard";
import { useAuth } from "../hooks/useAuth";
import { getDashboard } from "../services/dashboardService";
import { formatNumber, toChartData } from "../utils/format";

function StatisticsPage() {
  const { user } = useAuth();
  const [stats, setStats] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let ignore = false;
    async function load() {
      try {
        const data = await getDashboard(user.role);
        if (!ignore) setStats(data);
      } catch (requestError) {
        if (!ignore) setError(requestError.response?.data?.message || "Statistics could not be loaded.");
      }
    }
    load();
    return () => {
      ignore = true;
    };
  }, [user.role]);

  if (!stats && !error) {
    return (
      <div className="loading-state">
        <Spinner animation="border" variant="success" />
      </div>
    );
  }

  return (
    <>
      <section className="page-intro">
        <div>
          <div className="eyebrow-text">Performance view</div>
          <h1 className="page-heading">Role statistics</h1>
          <p className="page-copy">Charts below summarize requests, approvals, alerts, and approved harvesting volume for the current role.</p>
        </div>
      </section>

      {error ? <Alert variant="danger">{error}</Alert> : null}

      <Row className="g-4 mb-4">
        <Col md={4}>
          <StatsCard title="Pending" value={stats?.pendingRequests || 0} hint="Submitted, under review, or scheduled for marking." />
        </Col>
        <Col md={4}>
          <StatsCard title="Approved" value={stats?.approvedRequests || 0} hint="Approved or authorized requests." />
        </Col>
        <Col md={4}>
          <StatsCard title="Approved volume" value={`${formatNumber(stats?.totalApprovedVolume)} mc`} hint="Across all visible exploitation lots." />
        </Col>
      </Row>

      <Row className="g-4">
        <Col xl={4}>
          <ChartPanel title="Request status mix" data={toChartData(stats?.requestsByStatus)} type="pie" />
        </Col>
        <Col xl={4}>
          <ChartPanel title="Alerts by county" data={toChartData(stats?.alertsByCounty)} />
        </Col>
        <Col xl={4}>
          <ChartPanel title="Requested volume by species" data={toChartData(stats?.volumeBySpecies)} />
        </Col>
      </Row>
    </>
  );
}

export default StatisticsPage;

