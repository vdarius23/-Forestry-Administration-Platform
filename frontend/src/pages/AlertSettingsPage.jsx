import { useEffect, useState } from "react";
import Alert from "react-bootstrap/Alert";
import Button from "react-bootstrap/Button";
import Card from "react-bootstrap/Card";
import Form from "react-bootstrap/Form";
import Spinner from "react-bootstrap/Spinner";
import { getAlerts, getAlertSettings, updateAlertSettings } from "../services/alertService";

function AlertSettingsPage() {
  const [settings, setSettings] = useState({ notificationsEnabled: true, counties: [] });
  const [allCounties, setAllCounties] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    let ignore = false;
    async function load() {
      try {
        const [settingsData, alerts] = await Promise.all([getAlertSettings(), getAlerts()]);
        if (!ignore) {
          setSettings(settingsData);
          setAllCounties(Array.from(new Set(alerts.map((item) => item.county))));
        }
      } catch (requestError) {
        if (!ignore) setError(requestError.response?.data?.message || "Alert settings could not be loaded.");
      } finally {
        if (!ignore) setLoading(false);
      }
    }
    load();
    return () => {
      ignore = true;
    };
  }, []);

  function toggleCounty(county) {
    setSettings((current) => ({
      ...current,
      counties: current.counties.includes(county)
        ? current.counties.filter((item) => item !== county)
        : [...current.counties, county],
    }));
  }

  async function handleSave() {
    setSaving(true);
    setMessage("");
    setError("");
    try {
      const updated = await updateAlertSettings(settings);
      setSettings(updated);
      setMessage("Alert settings saved.");
    } catch (requestError) {
      setError(requestError.response?.data?.message || "Alert settings could not be updated.");
    } finally {
      setSaving(false);
    }
  }

  return (
    <>
      <section className="page-intro">
        <div>
          <div className="eyebrow-text">Authority preferences</div>
          <h1 className="page-heading">Alert settings</h1>
          <p className="page-copy">Choose which counties should stay in focus and whether authority notifications are enabled for new anomaly records.</p>
        </div>
      </section>

      {error ? <Alert variant="danger">{error}</Alert> : null}
      {message ? <Alert variant="success">{message}</Alert> : null}

      {loading ? (
        <div className="loading-state">
          <Spinner animation="border" variant="success" />
        </div>
      ) : (
        <Card className="surface-card">
          <Card.Body className="p-4">
            <Form.Check
              type="switch"
              id="notification-switch"
              label="Enable alert notifications"
              checked={settings.notificationsEnabled}
              onChange={(event) =>
                setSettings((current) => ({
                  ...current,
                  notificationsEnabled: event.target.checked,
                }))
              }
              className="mb-4"
            />
            <h4 className="section-title mb-3">Preferred counties</h4>
            <div className="placeholder-list mb-4">
              {allCounties.map((county) => (
                <Form.Check
                  key={county}
                  type="checkbox"
                  id={`settings-${county}`}
                  label={county}
                  checked={settings.counties.includes(county)}
                  onChange={() => toggleCounty(county)}
                />
              ))}
            </div>
            <Button variant="success" onClick={handleSave} disabled={saving}>
              {saving ? "Saving..." : "Save settings"}
            </Button>
          </Card.Body>
        </Card>
      )}
    </>
  );
}

export default AlertSettingsPage;

