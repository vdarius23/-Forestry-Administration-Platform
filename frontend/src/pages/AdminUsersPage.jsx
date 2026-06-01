import { useEffect, useState } from "react";
import Alert from "react-bootstrap/Alert";
import Button from "react-bootstrap/Button";
import Card from "react-bootstrap/Card";
import Col from "react-bootstrap/Col";
import Form from "react-bootstrap/Form";
import Row from "react-bootstrap/Row";
import Spinner from "react-bootstrap/Spinner";
import DataTable from "../components/DataTable";
import {
  deleteAdminUser,
  getAdminUsers,
  getAdminReferenceData,
  saveAdminUser,
} from "../services/adminService";

function emptyUserForm(defaultRoles = ["USER"]) {
  return {
    id: null,
    name: "",
    email: "",
    password: "",
    securityPhrase: "",
    role: "CONTRACTOR",
    accessRoles: defaultRoles,
  };
}

function AdminUsersPage() {
  const [users, setUsers] = useState([]);
  const [referenceData, setReferenceData] = useState(null);
  const [form, setForm] = useState(emptyUserForm());
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [status, setStatus] = useState({ variant: "", message: "" });

  async function loadUsers() {
    setLoading(true);
    try {
      const [userData, referenceDataResponse] = await Promise.all([
        getAdminUsers(),
        getAdminReferenceData(),
      ]);
      setUsers(userData);
      setReferenceData(referenceDataResponse);
      setStatus({ variant: "", message: "" });
    } catch (requestError) {
      setStatus({
        variant: "danger",
        message:
          requestError.response?.data?.message ||
          "The admin user workspace could not be loaded.",
      });
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadUsers();
  }, []);

  function resetForm() {
    setForm(emptyUserForm());
  }

  function beginEdit(user) {
      setForm({
        id: user.id,
        name: user.name,
        email: user.email,
        password: "",
        securityPhrase: "",
        role: user.role,
        accessRoles: user.accessRoles,
      });
  }

  function toggleAccessRole(accessRole) {
    setForm((current) => {
      const exists = current.accessRoles.includes(accessRole);
      return {
        ...current,
        accessRoles: exists
          ? current.accessRoles.filter((item) => item !== accessRole)
          : [...current.accessRoles, accessRole],
      };
    });
  }

  async function handleSave(event) {
    event.preventDefault();
    setSubmitting(true);
    try {
      await saveAdminUser(
        {
          name: form.name,
          email: form.email,
          password: form.password,
          securityPhrase: form.securityPhrase,
          role: form.role,
          accessRoles: form.accessRoles,
        },
        form.id,
      );
      setStatus({
        variant: "success",
        message: form.id
          ? "User updated successfully."
          : "User created successfully.",
      });
      resetForm();
      await loadUsers();
    } catch (requestError) {
      setStatus({
        variant: "danger",
        message:
          requestError.response?.data?.message ||
          "The user record could not be saved.",
      });
    } finally {
      setSubmitting(false);
    }
  }

  async function handleDelete(userId) {
    try {
      await deleteAdminUser(userId);
      setStatus({
        variant: "success",
        message: "User deleted successfully.",
      });
      if (form.id === userId) {
        resetForm();
      }
      await loadUsers();
    } catch (requestError) {
      setStatus({
        variant: "danger",
        message:
          requestError.response?.data?.message ||
          "The user could not be deleted.",
      });
    }
  }

  const columns = [
    { key: "name", label: "Name" },
    { key: "email", label: "Email" },
    { key: "role", label: "Workspace role" },
    {
      key: "accessRoles",
      label: "Access roles",
      render: (row) => row.accessRoles.join(", "),
    },
    {
      key: "permissions",
      label: "Permissions",
      render: (row) => row.permissions.join(", "),
    },
    {
      key: "actions",
      label: "Actions",
      render: (row) => (
        <div className="d-flex gap-2">
          <Button size="sm" variant="outline-primary" onClick={() => beginEdit(row)}>
            Edit
          </Button>
          <Button size="sm" variant="outline-danger" onClick={() => handleDelete(row.id)}>
            Delete
          </Button>
        </div>
      ),
    },
  ];

  return (
    <>
      <section className="page-intro">
        <div>
          <div className="eyebrow-text">Secure access control</div>
          <h1 className="page-heading">Admin user management</h1>
          <p className="page-copy">
            Manage the final platform's persisted workspace roles, access roles, passwords, and secure login phrases from one authority-only workspace.
          </p>
        </div>
      </section>

      {status.message ? <Alert variant={status.variant || "info"}>{status.message}</Alert> : null}

      <Row className="g-4">
        <Col xl={7}>
          <Card className="surface-card">
            <Card.Body>
              <h4 className="section-title mb-3">Persisted users</h4>
              {loading ? (
                <div className="loading-state">
                  <Spinner animation="border" variant="success" />
                </div>
              ) : (
                <DataTable
                  columns={columns}
                  rows={users}
                  emptyText="No users were found in the secure platform database."
                />
              )}
            </Card.Body>
          </Card>
        </Col>

        <Col xl={5}>
          <Card className="surface-card">
            <Card.Body>
              <h4 className="section-title mb-3">
                {form.id ? "Edit user" : "Create user"}
              </h4>
              <Form onSubmit={handleSave} className="d-grid gap-3">
                <Form.Group>
                  <Form.Label htmlFor="admin-user-name">Name</Form.Label>
                  <Form.Control
                    id="admin-user-name"
                    value={form.name}
                    onChange={(event) =>
                      setForm((current) => ({ ...current, name: event.target.value }))
                    }
                    required
                  />
                </Form.Group>
                <Form.Group>
                  <Form.Label htmlFor="admin-user-email">Email</Form.Label>
                  <Form.Control
                    id="admin-user-email"
                    type="email"
                    value={form.email}
                    onChange={(event) =>
                      setForm((current) => ({ ...current, email: event.target.value }))
                    }
                    required
                  />
                </Form.Group>
                <Form.Group>
                  <Form.Label htmlFor="admin-user-password">
                    {form.id ? "New password (optional)" : "Password"}
                  </Form.Label>
                  <Form.Control
                    id="admin-user-password"
                    type="password"
                    value={form.password}
                    onChange={(event) =>
                      setForm((current) => ({ ...current, password: event.target.value }))
                    }
                    required={!form.id}
                  />
                </Form.Group>
                <Form.Group>
                  <Form.Label htmlFor="admin-user-security-phrase">
                    {form.id ? "New security phrase (optional)" : "Security phrase"}
                  </Form.Label>
                  <Form.Control
                    id="admin-user-security-phrase"
                    value={form.securityPhrase}
                    onChange={(event) =>
                      setForm((current) => ({
                        ...current,
                        securityPhrase: event.target.value,
                      }))
                    }
                    required={!form.id}
                  />
                </Form.Group>
                <Form.Group>
                  <Form.Label htmlFor="admin-user-role">Workspace role</Form.Label>
                  <Form.Select
                    id="admin-user-role"
                    value={form.role}
                    onChange={(event) =>
                      setForm((current) => ({ ...current, role: event.target.value }))
                    }
                  >
                    {(referenceData?.workspaceRoles || []).map((role) => (
                      <option key={role} value={role}>
                        {role}
                      </option>
                    ))}
                  </Form.Select>
                </Form.Group>
                <div>
                  <Form.Label>Access roles</Form.Label>
                  <div className="d-grid gap-2">
                    {(referenceData?.accessRoles || []).map((accessRole) => (
                      <Form.Check
                        key={accessRole}
                        id={`access-role-${accessRole}`}
                        type="checkbox"
                        label={accessRole}
                        checked={form.accessRoles.includes(accessRole)}
                        onChange={() => toggleAccessRole(accessRole)}
                      />
                    ))}
                  </div>
                </div>

                <div className="d-flex flex-wrap gap-2">
                  <Button type="submit" variant="success" disabled={submitting}>
                    {submitting
                      ? "Saving..."
                      : form.id
                        ? "Update user"
                        : "Create user"}
                  </Button>
                  <Button type="button" variant="outline-secondary" onClick={resetForm}>
                    Reset
                  </Button>
                </div>
              </Form>
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </>
  );
}

export default AdminUsersPage;
