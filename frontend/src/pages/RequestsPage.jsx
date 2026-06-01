import { useEffect, useMemo, useState } from "react";
import Alert from "react-bootstrap/Alert";
import Button from "react-bootstrap/Button";
import Card from "react-bootstrap/Card";
import Col from "react-bootstrap/Col";
import Form from "react-bootstrap/Form";
import Row from "react-bootstrap/Row";
import Spinner from "react-bootstrap/Spinner";
import { Link } from "react-router-dom";
import ChartPanel from "../components/ChartPanel";
import ConfirmDeleteModal from "../components/ConfirmDeleteModal";
import DataTable from "../components/DataTable";
import StatusBadge from "../components/StatusBadge";
import {
  cancelRequest,
  flushPendingRequestSync,
  getRequests,
  getRequestsPage,
  getRequestSyncState,
  subscribeToRequestSync,
} from "../services/requestService";
import { subscribeToRequestRealtime } from "../services/requestRealtimeService";
import {
  getRequestSimulationStatus,
  startRequestSimulation,
  stopRequestSimulation,
} from "../services/simulationService";
import { REQUEST_STATUS } from "../types/domain";
import { formatDateTime, formatNumber, toChartData } from "../utils/format";

function canEdit(status) {
  return [REQUEST_STATUS.SUBMITTED, REQUEST_STATUS.UNDER_REVIEW].includes(status);
}

function countByStatus(items) {
  return items.reduce((accumulator, item) => {
    accumulator[item.status] = (accumulator[item.status] || 0) + 1;
    return accumulator;
  }, {});
}

function RequestsPage() {
  const [requests, setRequests] = useState([]);
  const [allRequests, setAllRequests] = useState([]);
  const [page, setPage] = useState(1);
  const [statusFilter, setStatusFilter] = useState("");
  const [pageMeta, setPageMeta] = useState({
    page: 1,
    size: 6,
    totalItems: 0,
    totalPages: 1,
  });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [selectedId, setSelectedId] = useState(null);
  const [requestToDelete, setRequestToDelete] = useState(null);
  const [syncState, setSyncState] = useState(getRequestSyncState());
  const [liveMessage, setLiveMessage] = useState("");
  const [simulationStatus, setSimulationStatus] = useState({
    running: false,
    batchSize: 3,
    intervalMs: 2500,
  });
  const [simulationForm, setSimulationForm] = useState({
    batchSize: 3,
    intervalMs: 2500,
  });

  async function loadRequests(targetPage = page) {
    setLoading(true);
    try {
      const [pageData, allData] = await Promise.all([
        getRequestsPage(targetPage, 6, statusFilter),
        getRequests({ size: 250, status: statusFilter }),
      ]);
      setRequests(pageData.items);
      setAllRequests(allData);
      setPageMeta(pageData);
      setSelectedId((current) => {
        if (current && allData.some((item) => item.id === current)) {
          return current;
        }
        return pageData.items[0]?.id || null;
      });
      setError("");
    } catch (requestError) {
      setError(requestError.response?.data?.message || "Requests could not be loaded.");
    } finally {
      setLoading(false);
    }
  }

  async function loadSimulationStatus() {
    try {
      const data = await getRequestSimulationStatus();
      setSimulationStatus(data);
      setSimulationForm({
        batchSize: data.batchSize,
        intervalMs: data.intervalMs,
      });
    } catch {
      // Keep the UI usable even if the simulator endpoints are temporarily unavailable.
    }
  }

  useEffect(() => {
    loadRequests(page);
  }, [page, statusFilter]);

  useEffect(() => subscribeToRequestSync(setSyncState), []);

  useEffect(() => {
    loadSimulationStatus();
  }, []);

  useEffect(
    () =>
      subscribeToRequestRealtime((event) => {
        setLiveMessage(
          event?.message || "The simulator added fresh entities and refreshed the live request view."
        );
        loadRequests(page);
      }),
    [page]
  );

  const selectedRequest = useMemo(
    () => allRequests.find((request) => request.id === selectedId) || requests[0] || null,
    [allRequests, requests, selectedId]
  );

  const chartData = useMemo(
    () => toChartData(countByStatus(allRequests)),
    [allRequests]
  );

  const columns = [
    { key: "forestName", label: "Forest" },
    { key: "standSpecies", label: "Stand" },
    {
      key: "requestedVolume",
      label: "Requested volume",
      render: (row) => `${formatNumber(row.requestedVolume)} mc`,
    },
    {
      key: "status",
      label: "Status",
      render: (row) => <StatusBadge status={row.status} />,
    },
    {
      key: "updatedAt",
      label: "Updated",
      render: (row) => formatDateTime(row.updatedAt),
    },
    {
      key: "actions",
      label: "Actions",
      render: (row) => (
        <div className="d-flex gap-2">
          <Button as={Link} to={`/requests/${row.id}`} size="sm" variant="outline-success">
            View
          </Button>
          {canEdit(row.status) ? (
            <>
              <Button as={Link} to={`/requests/${row.id}/edit`} size="sm" variant="outline-primary">
                Edit
              </Button>
              <Button
                size="sm"
                variant="outline-danger"
                onClick={(event) => {
                  event.stopPropagation();
                  setRequestToDelete(row.id);
                }}
              >
                Delete
              </Button>
            </>
          ) : null}
        </div>
      ),
    },
  ];

  async function handleDelete() {
    try {
      await cancelRequest(requestToDelete);
      setRequestToDelete(null);
      loadRequests(Math.min(page, pageMeta.totalPages));
    } catch (requestError) {
      setError(requestError.response?.data?.message || "Request deletion failed.");
    }
  }

  async function handleSyncNow() {
    try {
      await flushPendingRequestSync();
      await loadRequests(page);
    } catch (requestError) {
      setError(requestError.response?.data?.message || "Manual synchronization failed.");
    }
  }

  async function handleSimulationStart() {
    try {
      const data = await startRequestSimulation({
        batchSize: Number(simulationForm.batchSize),
        intervalMs: Number(simulationForm.intervalMs),
      });
      setSimulationStatus(data);
      setLiveMessage("The fake entity generator is running. Watch the table and chart update live.");
    } catch (requestError) {
      setError(requestError.response?.data?.message || "The fake generator could not be started.");
    }
  }

  async function handleSimulationStop() {
    try {
      const data = await stopRequestSimulation();
      setSimulationStatus(data);
      setLiveMessage("The fake entity generator has been stopped.");
    } catch (requestError) {
      setError(requestError.response?.data?.message || "The fake generator could not be stopped.");
    }
  }

  return (
    <>
      <section className="page-intro">
        <div>
          <div className="eyebrow-text">Final request workspace</div>
          <h1 className="page-heading">Persisted requests, filters, and live sync</h1>
          <p className="page-copy">
            This final workspace combines PostgreSQL-backed pagination and filtering with
            client-memory offline CRUD fallback, reconnect synchronization, and live WebSocket
            updates from the fake-entity simulator.
          </p>
        </div>
        <Button as={Link} to="/requests/new" variant="success">
          New request
        </Button>
      </section>

      <Card className="surface-card mb-4">
        <Card.Body className="d-flex flex-wrap align-items-end gap-3">
          <div>
            <div className="section-title mb-2">Status filter</div>
            <Form.Select
              value={statusFilter}
              onChange={(event) => {
                setPage(1);
                setStatusFilter(event.target.value);
              }}
            >
              <option value="">All statuses</option>
              {Object.values(REQUEST_STATUS).map((statusValue) => (
                <option key={statusValue} value={statusValue}>
                  {statusValue}
                </option>
              ))}
            </Form.Select>
          </div>
          <div className="muted-copy">
            The table uses server-side pagination and filtering when online, then falls back to the
            synced local mirror if the backend is temporarily unreachable.
          </div>
        </Card.Body>
      </Card>
      {syncState.isOfflineMode ? (
        <Alert variant="warning" className="sync-alert">
          <strong>Offline mode active.</strong> {syncState.lastError}
          {syncState.pendingCount ? (
            <span> Pending changes: {syncState.pendingCount}.</span>
          ) : null}
        </Alert>
      ) : null}
      {!syncState.isOfflineMode && syncState.pendingCount ? (
        <Alert variant="info" className="sync-alert">
          <strong>Reconnected.</strong> {syncState.pendingCount} client-side changes are waiting
          to sync.
        </Alert>
      ) : null}
      {syncState.lastSyncAt ? (
        <Alert variant="success" className="sync-alert">
          Last successful sync: {formatDateTime(syncState.lastSyncAt)}
        </Alert>
      ) : null}
      {liveMessage ? <Alert variant="info">{liveMessage}</Alert> : null}
      {error ? <Alert variant="danger">{error}</Alert> : null}

      <Row className="g-4">
        <Col xl={8}>
          <Card className="surface-card">
            <Card.Body>
              {loading ? (
                <div className="loading-state">
                  <Spinner animation="border" variant="success" />
                </div>
              ) : (
                <>
                  <DataTable
                    columns={columns}
                    rows={requests}
                    emptyText="No cutting requests have been created yet."
                    onRowClick={(row) => setSelectedId(row.id)}
                    selectedRowKey={selectedRequest?.id || null}
                  />
                  <div className="table-pagination">
                    <div className="muted-copy">
                      Server page {pageMeta.page} of {pageMeta.totalPages}
                    </div>
                    <div className="d-flex flex-wrap gap-2">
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
                      <Button
                        variant="outline-success"
                        size="sm"
                        onClick={handleSyncNow}
                        disabled={!syncState.pendingCount || syncState.syncInProgress}
                      >
                        {syncState.syncInProgress ? "Syncing..." : "Sync now"}
                      </Button>
                    </div>
                  </div>
                </>
              )}
            </Card.Body>
          </Card>
        </Col>

        <Col xl={4}>
          <Card className="surface-card mb-4">
            <Card.Body>
              <h4 className="section-title mb-3">Selected request detail</h4>
              {selectedRequest ? (
                <div className="detail-grid">
                  <span>Forest</span>
                  <strong>{selectedRequest.forestName}</strong>
                  <span>Stand</span>
                  <strong>{selectedRequest.standSpecies}</strong>
                  <span>Status</span>
                  <strong>{selectedRequest.status}</strong>
                  <span>Volume</span>
                  <strong>{formatNumber(selectedRequest.requestedVolume)} mc</strong>
                  <span>Reason</span>
                  <strong>{selectedRequest.reason}</strong>
                </div>
              ) : (
                <p className="muted-copy mb-0">Select a request row to inspect its details.</p>
              )}
            </Card.Body>
          </Card>

          <div className="mb-4">
            <ChartPanel title="Visible requests by status" data={chartData} />
          </div>
          <Card className="surface-card simulation-card">
            <Card.Body>
              <div className="d-flex justify-content-between align-items-start gap-3 mb-3">
                <div>
                  <div className="eyebrow-text">Async server loop</div>
                  <h4 className="section-title mb-1">Fake entity generator</h4>
                </div>
                <StatusBadge status={simulationStatus.running ? "APPROVED" : "CANCELLED"} />
              </div>

              <Form className="d-grid gap-3">
                <Form.Group>
                  <Form.Label htmlFor="simulation-batch-size">Batch size</Form.Label>
                  <Form.Control
                    id="simulation-batch-size"
                    type="number"
                    min="1"
                    max="20"
                    value={simulationForm.batchSize}
                    onChange={(event) =>
                      setSimulationForm((current) => ({
                        ...current,
                        batchSize: event.target.value,
                      }))
                    }
                  />
                </Form.Group>
                <Form.Group>
                  <Form.Label htmlFor="simulation-interval-ms">Interval (ms)</Form.Label>
                  <Form.Control
                    id="simulation-interval-ms"
                    type="number"
                    min="500"
                    max="15000"
                    step="100"
                    value={simulationForm.intervalMs}
                    onChange={(event) =>
                      setSimulationForm((current) => ({
                        ...current,
                        intervalMs: event.target.value,
                      }))
                    }
                  />
                </Form.Group>
              </Form>

              <div className="simulation-status mt-3">
                <div>Running: {simulationStatus.running ? "Yes" : "No"}</div>
                <div>Batch size: {simulationStatus.batchSize}</div>
                <div>Interval: {simulationStatus.intervalMs} ms</div>
              </div>

              <div className="d-flex flex-wrap gap-2 mt-4">
                <Button variant="success" onClick={handleSimulationStart}>
                  Start generator
                </Button>
                <Button variant="outline-danger" onClick={handleSimulationStop}>
                  Stop generator
                </Button>
              </div>
            </Card.Body>
          </Card>
        </Col>
      </Row>

      <ConfirmDeleteModal
        show={Boolean(requestToDelete)}
        title="Delete cutting request"
        body="This action removes the request from the current workspace. If the server is offline, the deletion will stay in client memory until it can be synchronized."
        confirmLabel="Delete request"
        onHide={() => setRequestToDelete(null)}
        onConfirm={handleDelete}
      />
    </>
  );
}

export default RequestsPage;
