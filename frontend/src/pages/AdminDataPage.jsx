import { useEffect, useMemo, useState } from "react";
import Alert from "react-bootstrap/Alert";
import Button from "react-bootstrap/Button";
import Card from "react-bootstrap/Card";
import Col from "react-bootstrap/Col";
import Form from "react-bootstrap/Form";
import Row from "react-bootstrap/Row";
import Spinner from "react-bootstrap/Spinner";
import { getAlerts } from "../services/alertService";
import {
  deleteAlertRecord,
  deleteExploitationLotRecord,
  deleteForestRecord,
  deleteMarkingVisitRecord,
  deleteStandRecord,
  getAdminAlertSettings,
  getAdminReferenceData,
  saveAlertRecord,
  saveExploitationLotRecord,
  saveMarkingVisitRecord,
  saveStandRecord,
  updateAdminAlertSettings,
  updateForestRecord,
} from "../services/adminService";
import { getExploitationLots } from "../services/exploitationService";
import { getForestsPage } from "../services/forestService";
import { getMarkingVisits } from "../services/markingService";
import { getRequests } from "../services/requestService";

function toDateTimeLocal(value) {
  return value ? String(value).slice(0, 16) : "";
}

function toDateOnly(value) {
  return value ? String(value).slice(0, 10) : "";
}

function emptyForestForm() {
  return {
    id: "",
    code: "",
    name: "",
    county: "",
    locality: "",
    area: "",
    protectionStatus: "",
    ownerId: "",
    responsibleOcolId: "",
  };
}

function emptyStandForm() {
  return {
    id: "",
    forestId: "",
    species: "",
    age: "",
    area: "",
    allowedVolume: "",
    interventionType: "",
  };
}

function emptyVisitForm() {
  return {
    id: "",
    requestId: "",
    officialId: "",
    scheduledAt: "",
    status: "SCHEDULED",
  };
}

function emptyLotForm() {
  return {
    id: "",
    forestId: "",
    contractorId: "",
    approvedVolume: "",
    startDate: "",
    deadline: "",
    status: "PLANNED",
    sourceType: "REQUEST_APPROVAL",
  };
}

function emptyAlertForm() {
  return {
    id: "",
    forestId: "",
    county: "",
    changeArea: "",
    confidence: "",
    status: "NEW",
    createdAt: "",
  };
}

function emptySettingsForm() {
  return {
    userId: "",
    notificationsEnabled: true,
    countiesText: "",
  };
}

function AdminDataPage() {
  const [referenceData, setReferenceData] = useState(null);
  const [forests, setForests] = useState([]);
  const [requests, setRequests] = useState([]);
  const [visits, setVisits] = useState([]);
  const [lots, setLots] = useState([]);
  const [alerts, setAlerts] = useState([]);
  const [alertSettings, setAlertSettings] = useState([]);
  const [forestForm, setForestForm] = useState(emptyForestForm());
  const [standForm, setStandForm] = useState(emptyStandForm());
  const [visitForm, setVisitForm] = useState(emptyVisitForm());
  const [lotForm, setLotForm] = useState(emptyLotForm());
  const [alertForm, setAlertForm] = useState(emptyAlertForm());
  const [settingsForm, setSettingsForm] = useState(emptySettingsForm());
  const [loading, setLoading] = useState(true);
  const [status, setStatus] = useState({ variant: "", message: "" });

  const standRows = useMemo(
    () =>
      forests.flatMap((forest) =>
        (forest.stands || []).map((stand) => ({
          ...stand,
          forestId: forest.id,
          forestName: forest.name,
        })),
      ),
    [forests],
  );

  async function loadData() {
    setLoading(true);
    try {
      const [
        referenceDataResponse,
        forestPage,
        requestRows,
        visitRows,
        lotRows,
        alertRows,
        settingsRows,
      ] = await Promise.all([
        getAdminReferenceData(),
        getForestsPage(1, 250),
        getRequests({ size: 250 }),
        getMarkingVisits(),
        getExploitationLots(),
        getAlerts(),
        getAdminAlertSettings(),
      ]);
      setReferenceData(referenceDataResponse);
      setForests(forestPage.items || []);
      setRequests(requestRows);
      setVisits(visitRows);
      setLots(lotRows);
      setAlerts(alertRows);
      setAlertSettings(settingsRows);
      setStatus({ variant: "", message: "" });
    } catch (requestError) {
      setStatus({
        variant: "danger",
        message:
          requestError.response?.data?.message ||
          "The admin data workspace could not be loaded.",
      });
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadData();
  }, []);

  function applyMessage(message, variant = "success") {
    setStatus({ variant, message });
  }

  function selectForest(id) {
    if (!id) {
      setForestForm(emptyForestForm());
      return;
    }
    const forest = forests.find((item) => String(item.id) === String(id));
    if (!forest) return;
    setForestForm({
      id: forest.id,
      code: forest.code,
      name: forest.name,
      county: forest.county,
      locality: forest.locality,
      area: forest.area,
      protectionStatus: forest.protectionStatus,
      ownerId: forest.ownerId,
      responsibleOcolId: forest.responsibleOcolId,
    });
  }

  function selectStand(id) {
    if (!id) {
      setStandForm(emptyStandForm());
      return;
    }
    const stand = standRows.find((item) => String(item.id) === String(id));
    if (!stand) return;
    setStandForm({
      id: stand.id,
      forestId: stand.forestId,
      species: stand.species,
      age: stand.age,
      area: stand.area,
      allowedVolume: stand.allowedVolume,
      interventionType: stand.interventionType,
    });
  }

  function selectVisit(id) {
    if (!id) {
      setVisitForm(emptyVisitForm());
      return;
    }
    const visit = visits.find((item) => String(item.id) === String(id));
    if (!visit) return;
    setVisitForm({
      id: visit.id,
      requestId: visit.requestId,
      officialId: visit.officialId,
      scheduledAt: toDateTimeLocal(visit.scheduledAt),
      status: visit.status,
    });
  }

  function selectLot(id) {
    if (!id) {
      setLotForm(emptyLotForm());
      return;
    }
    const lot = lots.find((item) => String(item.id) === String(id));
    if (!lot) return;
    setLotForm({
      id: lot.id,
      forestId: lot.forestId,
      contractorId: lot.contractorId,
      approvedVolume: lot.approvedVolume,
      startDate: toDateOnly(lot.startDate),
      deadline: toDateOnly(lot.deadline),
      status: lot.status,
      sourceType: lot.sourceType,
    });
  }

  function selectAlert(id) {
    if (!id) {
      setAlertForm(emptyAlertForm());
      return;
    }
    const alert = alerts.find((item) => String(item.id) === String(id));
    if (!alert) return;
    setAlertForm({
      id: alert.id,
      forestId: alert.forestId,
      county: alert.county,
      changeArea: alert.changeArea,
      confidence: alert.confidence,
      status: alert.status,
      createdAt: toDateTimeLocal(alert.createdAt),
    });
  }

  function selectSettings(userId) {
    if (!userId) {
      setSettingsForm(emptySettingsForm());
      return;
    }
    const row = alertSettings.find((item) => String(item.userId) === String(userId));
    if (!row) return;
    setSettingsForm({
      userId: row.userId,
      notificationsEnabled: row.notificationsEnabled,
      countiesText: (row.counties || []).join(", "),
    });
  }

  async function saveForest(event) {
    event.preventDefault();
    try {
      await updateForestRecord(forestForm.id, {
        ...forestForm,
        area: Number(forestForm.area),
        ownerId: Number(forestForm.ownerId),
        responsibleOcolId: Number(forestForm.responsibleOcolId),
      });
      applyMessage(forestForm.id ? "Forest updated." : "Forest created.");
      setForestForm(emptyForestForm());
      await loadData();
    } catch (requestError) {
      applyMessage(
        requestError.response?.data?.message || "Forest save failed.",
        "danger",
      );
    }
  }

  async function deleteForestItem() {
    if (!forestForm.id) return;
    try {
      await deleteForestRecord(forestForm.id);
      applyMessage("Forest deleted.");
      setForestForm(emptyForestForm());
      await loadData();
    } catch (requestError) {
      applyMessage(
        requestError.response?.data?.message || "Forest delete failed.",
        "danger",
      );
    }
  }

  async function saveStand(event) {
    event.preventDefault();
    try {
      await saveStandRecord(
        {
          ...standForm,
          forestId: Number(standForm.forestId),
          age: Number(standForm.age),
          area: Number(standForm.area),
          allowedVolume: Number(standForm.allowedVolume),
        },
        standForm.id,
      );
      applyMessage(standForm.id ? "Stand updated." : "Stand created.");
      setStandForm(emptyStandForm());
      await loadData();
    } catch (requestError) {
      applyMessage(
        requestError.response?.data?.message || "Stand save failed.",
        "danger",
      );
    }
  }

  async function deleteStandItem() {
    if (!standForm.id) return;
    try {
      await deleteStandRecord(standForm.id);
      applyMessage("Stand deleted.");
      setStandForm(emptyStandForm());
      await loadData();
    } catch (requestError) {
      applyMessage(
        requestError.response?.data?.message || "Stand delete failed.",
        "danger",
      );
    }
  }

  async function saveVisit(event) {
    event.preventDefault();
    try {
      await saveMarkingVisitRecord(
        {
          requestId: Number(visitForm.requestId),
          officialId: Number(visitForm.officialId),
          scheduledAt: visitForm.scheduledAt,
          status: visitForm.status,
        },
        visitForm.id,
      );
      applyMessage(visitForm.id ? "Marking visit updated." : "Marking visit created.");
      setVisitForm(emptyVisitForm());
      await loadData();
    } catch (requestError) {
      applyMessage(
        requestError.response?.data?.message || "Marking visit save failed.",
        "danger",
      );
    }
  }

  async function deleteVisitItem() {
    if (!visitForm.id) return;
    try {
      await deleteMarkingVisitRecord(visitForm.id);
      applyMessage("Marking visit deleted.");
      setVisitForm(emptyVisitForm());
      await loadData();
    } catch (requestError) {
      applyMessage(
        requestError.response?.data?.message || "Marking visit delete failed.",
        "danger",
      );
    }
  }

  async function saveLot(event) {
    event.preventDefault();
    try {
      await saveExploitationLotRecord(
        {
          forestId: Number(lotForm.forestId),
          contractorId: Number(lotForm.contractorId),
          approvedVolume: Number(lotForm.approvedVolume),
          startDate: lotForm.startDate,
          deadline: lotForm.deadline,
          status: lotForm.status,
          sourceType: lotForm.sourceType,
        },
        lotForm.id,
      );
      applyMessage(lotForm.id ? "Exploitation lot updated." : "Exploitation lot created.");
      setLotForm(emptyLotForm());
      await loadData();
    } catch (requestError) {
      applyMessage(
        requestError.response?.data?.message || "Exploitation lot save failed.",
        "danger",
      );
    }
  }

  async function deleteLotItem() {
    if (!lotForm.id) return;
    try {
      await deleteExploitationLotRecord(lotForm.id);
      applyMessage("Exploitation lot deleted.");
      setLotForm(emptyLotForm());
      await loadData();
    } catch (requestError) {
      applyMessage(
        requestError.response?.data?.message || "Exploitation lot delete failed.",
        "danger",
      );
    }
  }

  async function saveAlert(event) {
    event.preventDefault();
    try {
      await saveAlertRecord(
        {
          forestId: Number(alertForm.forestId),
          county: alertForm.county,
          changeArea: Number(alertForm.changeArea),
          confidence: Number(alertForm.confidence),
          status: alertForm.status,
          createdAt: alertForm.createdAt,
        },
        alertForm.id,
      );
      applyMessage(alertForm.id ? "Alert updated." : "Alert created.");
      setAlertForm(emptyAlertForm());
      await loadData();
    } catch (requestError) {
      applyMessage(
        requestError.response?.data?.message || "Alert save failed.",
        "danger",
      );
    }
  }

  async function deleteAlertItem() {
    if (!alertForm.id) return;
    try {
      await deleteAlertRecord(alertForm.id);
      applyMessage("Alert deleted.");
      setAlertForm(emptyAlertForm());
      await loadData();
    } catch (requestError) {
      applyMessage(
        requestError.response?.data?.message || "Alert delete failed.",
        "danger",
      );
    }
  }

  async function saveSettings(event) {
    event.preventDefault();
    try {
      await updateAdminAlertSettings(settingsForm.userId, {
        notificationsEnabled: settingsForm.notificationsEnabled,
        counties: settingsForm.countiesText
          .split(",")
          .map((value) => value.trim())
          .filter(Boolean),
      });
      applyMessage("Alert settings updated.");
      await loadData();
    } catch (requestError) {
      applyMessage(
        requestError.response?.data?.message || "Alert settings save failed.",
        "danger",
      );
    }
  }

  const ocolUsers = (referenceData?.users || []).filter((item) =>
    item.meta?.includes("OCOL"),
  );
  const contractorUsers = (referenceData?.users || []).filter((item) =>
    item.meta?.includes("CONTRACTOR"),
  );

  return (
    <>
      <section className="page-intro">
        <div>
          <div className="eyebrow-text">Bronze + Silver data workspace</div>
          <h1 className="page-heading">Admin data management</h1>
          <p className="page-copy">
            Maintain forests, stands, visits, exploitation lots, alerts, and authority notification settings from the final secure application shell.
          </p>
        </div>
      </section>

      {status.message ? <Alert variant={status.variant || "info"}>{status.message}</Alert> : null}

      {loading ? (
        <div className="loading-state">
          <Spinner animation="border" variant="success" />
        </div>
      ) : (
        <Row className="g-4">
          <Col xl={6}>
            <Card className="surface-card h-100">
              <Card.Body>
                <h4 className="section-title mb-3">Forests</h4>
                <Form onSubmit={saveForest} className="d-grid gap-3">
                  <Form.Select
                    value={forestForm.id}
                    onChange={(event) => selectForest(event.target.value)}
                  >
                    <option value="">Create new forest</option>
                    {forests.map((forest) => (
                      <option key={forest.id} value={forest.id}>
                        {forest.name} ({forest.code})
                      </option>
                    ))}
                  </Form.Select>
                  <Form.Control placeholder="Code" value={forestForm.code} onChange={(event) => setForestForm((current) => ({ ...current, code: event.target.value }))} required />
                  <Form.Control placeholder="Name" value={forestForm.name} onChange={(event) => setForestForm((current) => ({ ...current, name: event.target.value }))} required />
                  <Form.Control placeholder="County" value={forestForm.county} onChange={(event) => setForestForm((current) => ({ ...current, county: event.target.value }))} required />
                  <Form.Control placeholder="Locality" value={forestForm.locality} onChange={(event) => setForestForm((current) => ({ ...current, locality: event.target.value }))} required />
                  <Form.Control type="number" step="0.01" placeholder="Area" value={forestForm.area} onChange={(event) => setForestForm((current) => ({ ...current, area: event.target.value }))} required />
                  <Form.Control placeholder="Protection status" value={forestForm.protectionStatus} onChange={(event) => setForestForm((current) => ({ ...current, protectionStatus: event.target.value }))} required />
                  <Form.Select value={forestForm.ownerId} onChange={(event) => setForestForm((current) => ({ ...current, ownerId: event.target.value }))} required>
                    <option value="">Select owner</option>
                    {contractorUsers.map((user) => (
                      <option key={user.id} value={user.id}>{user.label}</option>
                    ))}
                  </Form.Select>
                  <Form.Select value={forestForm.responsibleOcolId} onChange={(event) => setForestForm((current) => ({ ...current, responsibleOcolId: event.target.value }))} required>
                    <option value="">Select responsible Ocol</option>
                    {ocolUsers.map((user) => (
                      <option key={user.id} value={user.id}>{user.label}</option>
                    ))}
                  </Form.Select>
                  <div className="d-flex flex-wrap gap-2">
                    <Button type="submit" variant="success">{forestForm.id ? "Update forest" : "Create forest"}</Button>
                    <Button type="button" variant="outline-danger" disabled={!forestForm.id} onClick={deleteForestItem}>Delete</Button>
                    <Button type="button" variant="outline-secondary" onClick={() => setForestForm(emptyForestForm())}>Reset</Button>
                  </div>
                </Form>
              </Card.Body>
            </Card>
          </Col>

          <Col xl={6}>
            <Card className="surface-card h-100">
              <Card.Body>
                <h4 className="section-title mb-3">Stands</h4>
                <Form onSubmit={saveStand} className="d-grid gap-3">
                  <Form.Select value={standForm.id} onChange={(event) => selectStand(event.target.value)}>
                    <option value="">Create new stand</option>
                    {standRows.map((stand) => (
                      <option key={stand.id} value={stand.id}>
                        {stand.forestName} / {stand.species}
                      </option>
                    ))}
                  </Form.Select>
                  <Form.Select value={standForm.forestId} onChange={(event) => setStandForm((current) => ({ ...current, forestId: event.target.value }))} required>
                    <option value="">Select forest</option>
                    {forests.map((forest) => (
                      <option key={forest.id} value={forest.id}>{forest.name}</option>
                    ))}
                  </Form.Select>
                  <Form.Control placeholder="Species" value={standForm.species} onChange={(event) => setStandForm((current) => ({ ...current, species: event.target.value }))} required />
                  <Form.Control type="number" placeholder="Age" value={standForm.age} onChange={(event) => setStandForm((current) => ({ ...current, age: event.target.value }))} required />
                  <Form.Control type="number" step="0.01" placeholder="Area" value={standForm.area} onChange={(event) => setStandForm((current) => ({ ...current, area: event.target.value }))} required />
                  <Form.Control type="number" step="0.01" placeholder="Allowed volume" value={standForm.allowedVolume} onChange={(event) => setStandForm((current) => ({ ...current, allowedVolume: event.target.value }))} required />
                  <Form.Control placeholder="Intervention type" value={standForm.interventionType} onChange={(event) => setStandForm((current) => ({ ...current, interventionType: event.target.value }))} required />
                  <div className="d-flex flex-wrap gap-2">
                    <Button type="submit" variant="success">{standForm.id ? "Update stand" : "Create stand"}</Button>
                    <Button type="button" variant="outline-danger" disabled={!standForm.id} onClick={deleteStandItem}>Delete</Button>
                    <Button type="button" variant="outline-secondary" onClick={() => setStandForm(emptyStandForm())}>Reset</Button>
                  </div>
                </Form>
              </Card.Body>
            </Card>
          </Col>

          <Col xl={6}>
            <Card className="surface-card h-100">
              <Card.Body>
                <h4 className="section-title mb-3">Marking visits</h4>
                <Form onSubmit={saveVisit} className="d-grid gap-3">
                  <Form.Select value={visitForm.id} onChange={(event) => selectVisit(event.target.value)}>
                    <option value="">Create new visit</option>
                    {visits.map((visit) => (
                      <option key={visit.id} value={visit.id}>
                        Request #{visit.requestId} / {visit.officialName}
                      </option>
                    ))}
                  </Form.Select>
                  <Form.Select value={visitForm.requestId} onChange={(event) => setVisitForm((current) => ({ ...current, requestId: event.target.value }))} required>
                    <option value="">Select request</option>
                    {requests.map((request) => (
                      <option key={request.id} value={request.id}>
                        #{request.id} - {request.forestName} / {request.standSpecies}
                      </option>
                    ))}
                  </Form.Select>
                  <Form.Select value={visitForm.officialId} onChange={(event) => setVisitForm((current) => ({ ...current, officialId: event.target.value }))} required>
                    <option value="">Select official</option>
                    {ocolUsers.map((user) => (
                      <option key={user.id} value={user.id}>{user.label}</option>
                    ))}
                  </Form.Select>
                  <Form.Control type="datetime-local" value={visitForm.scheduledAt} onChange={(event) => setVisitForm((current) => ({ ...current, scheduledAt: event.target.value }))} required />
                  <Form.Control placeholder="Status" value={visitForm.status} onChange={(event) => setVisitForm((current) => ({ ...current, status: event.target.value }))} required />
                  <div className="d-flex flex-wrap gap-2">
                    <Button type="submit" variant="success">{visitForm.id ? "Update visit" : "Create visit"}</Button>
                    <Button type="button" variant="outline-danger" disabled={!visitForm.id} onClick={deleteVisitItem}>Delete</Button>
                    <Button type="button" variant="outline-secondary" onClick={() => setVisitForm(emptyVisitForm())}>Reset</Button>
                  </div>
                </Form>
              </Card.Body>
            </Card>
          </Col>

          <Col xl={6}>
            <Card className="surface-card h-100">
              <Card.Body>
                <h4 className="section-title mb-3">Exploitation lots</h4>
                <Form onSubmit={saveLot} className="d-grid gap-3">
                  <Form.Select value={lotForm.id} onChange={(event) => selectLot(event.target.value)}>
                    <option value="">Create new lot</option>
                    {lots.map((lot) => (
                      <option key={lot.id} value={lot.id}>
                        {lot.forestName} / {lot.contractorName}
                      </option>
                    ))}
                  </Form.Select>
                  <Form.Select value={lotForm.forestId} onChange={(event) => setLotForm((current) => ({ ...current, forestId: event.target.value }))} required>
                    <option value="">Select forest</option>
                    {forests.map((forest) => (
                      <option key={forest.id} value={forest.id}>{forest.name}</option>
                    ))}
                  </Form.Select>
                  <Form.Select value={lotForm.contractorId} onChange={(event) => setLotForm((current) => ({ ...current, contractorId: event.target.value }))} required>
                    <option value="">Select contractor</option>
                    {contractorUsers.map((user) => (
                      <option key={user.id} value={user.id}>{user.label}</option>
                    ))}
                  </Form.Select>
                  <Form.Control type="number" step="0.01" placeholder="Approved volume" value={lotForm.approvedVolume} onChange={(event) => setLotForm((current) => ({ ...current, approvedVolume: event.target.value }))} required />
                  <Form.Control type="date" value={lotForm.startDate} onChange={(event) => setLotForm((current) => ({ ...current, startDate: event.target.value }))} required />
                  <Form.Control type="date" value={lotForm.deadline} onChange={(event) => setLotForm((current) => ({ ...current, deadline: event.target.value }))} required />
                  <Form.Select value={lotForm.status} onChange={(event) => setLotForm((current) => ({ ...current, status: event.target.value }))}>
                    {(referenceData?.exploitationStatuses || []).map((statusValue) => (
                      <option key={statusValue} value={statusValue}>{statusValue}</option>
                    ))}
                  </Form.Select>
                  <Form.Control placeholder="Source type" value={lotForm.sourceType} onChange={(event) => setLotForm((current) => ({ ...current, sourceType: event.target.value }))} required />
                  <div className="d-flex flex-wrap gap-2">
                    <Button type="submit" variant="success">{lotForm.id ? "Update lot" : "Create lot"}</Button>
                    <Button type="button" variant="outline-danger" disabled={!lotForm.id} onClick={deleteLotItem}>Delete</Button>
                    <Button type="button" variant="outline-secondary" onClick={() => setLotForm(emptyLotForm())}>Reset</Button>
                  </div>
                </Form>
              </Card.Body>
            </Card>
          </Col>

          <Col xl={6}>
            <Card className="surface-card h-100">
              <Card.Body>
                <h4 className="section-title mb-3">Alerts</h4>
                <Form onSubmit={saveAlert} className="d-grid gap-3">
                  <Form.Select value={alertForm.id} onChange={(event) => selectAlert(event.target.value)}>
                    <option value="">Create new alert</option>
                    {alerts.map((alert) => (
                      <option key={alert.id} value={alert.id}>
                        {alert.forestName} / {alert.county}
                      </option>
                    ))}
                  </Form.Select>
                  <Form.Select value={alertForm.forestId} onChange={(event) => setAlertForm((current) => ({ ...current, forestId: event.target.value }))} required>
                    <option value="">Select forest</option>
                    {forests.map((forest) => (
                      <option key={forest.id} value={forest.id}>{forest.name}</option>
                    ))}
                  </Form.Select>
                  <Form.Control placeholder="County" value={alertForm.county} onChange={(event) => setAlertForm((current) => ({ ...current, county: event.target.value }))} required />
                  <Form.Control type="number" step="0.01" placeholder="Change area" value={alertForm.changeArea} onChange={(event) => setAlertForm((current) => ({ ...current, changeArea: event.target.value }))} required />
                  <Form.Control type="number" step="0.01" placeholder="Confidence" value={alertForm.confidence} onChange={(event) => setAlertForm((current) => ({ ...current, confidence: event.target.value }))} required />
                  <Form.Select value={alertForm.status} onChange={(event) => setAlertForm((current) => ({ ...current, status: event.target.value }))}>
                    {(referenceData?.alertStatuses || []).map((statusValue) => (
                      <option key={statusValue} value={statusValue}>{statusValue}</option>
                    ))}
                  </Form.Select>
                  <Form.Control type="datetime-local" value={alertForm.createdAt} onChange={(event) => setAlertForm((current) => ({ ...current, createdAt: event.target.value }))} required />
                  <div className="d-flex flex-wrap gap-2">
                    <Button type="submit" variant="success">{alertForm.id ? "Update alert" : "Create alert"}</Button>
                    <Button type="button" variant="outline-danger" disabled={!alertForm.id} onClick={deleteAlertItem}>Delete</Button>
                    <Button type="button" variant="outline-secondary" onClick={() => setAlertForm(emptyAlertForm())}>Reset</Button>
                  </div>
                </Form>
              </Card.Body>
            </Card>
          </Col>

          <Col xl={6}>
            <Card className="surface-card h-100">
              <Card.Body>
                <h4 className="section-title mb-3">Alert settings by user</h4>
                <Form onSubmit={saveSettings} className="d-grid gap-3">
                  <Form.Select value={settingsForm.userId} onChange={(event) => selectSettings(event.target.value)} required>
                    <option value="">Select user settings</option>
                    {alertSettings.map((setting) => (
                      <option key={setting.userId} value={setting.userId}>
                        {setting.userName} ({setting.userEmail})
                      </option>
                    ))}
                  </Form.Select>
                  <Form.Check
                    type="switch"
                    id="admin-alerts-enabled"
                    label="Notifications enabled"
                    checked={settingsForm.notificationsEnabled}
                    onChange={(event) =>
                      setSettingsForm((current) => ({
                        ...current,
                        notificationsEnabled: event.target.checked,
                      }))
                    }
                  />
                  <Form.Control
                    placeholder="Counties (comma-separated)"
                    value={settingsForm.countiesText}
                    onChange={(event) =>
                      setSettingsForm((current) => ({
                        ...current,
                        countiesText: event.target.value,
                      }))
                    }
                  />
                  <div className="d-flex flex-wrap gap-2">
                    <Button type="submit" variant="success" disabled={!settingsForm.userId}>
                      Save settings
                    </Button>
                    <Button type="button" variant="outline-secondary" onClick={() => setSettingsForm(emptySettingsForm())}>
                      Reset
                    </Button>
                  </div>
                </Form>
              </Card.Body>
            </Card>
          </Col>
        </Row>
      )}
    </>
  );
}

export default AdminDataPage;
