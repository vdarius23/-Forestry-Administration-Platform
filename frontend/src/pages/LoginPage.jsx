import { useEffect, useState } from "react";
import Alert from "react-bootstrap/Alert";
import Button from "react-bootstrap/Button";
import Card from "react-bootstrap/Card";
import Col from "react-bootstrap/Col";
import Container from "react-bootstrap/Container";
import Form from "react-bootstrap/Form";
import Row from "react-bootstrap/Row";
import Stack from "react-bootstrap/Stack";
import { Navigate, useLocation, useNavigate } from "react-router-dom";
import forestLogo from "../assets/forest-logo.svg";
import { useAuth } from "../hooks/useAuth";
import {
  getActivitySnapshot,
  recordLandingPreference,
} from "../utils/activityCookies";

function destinationForRole(role) {
  if (role === "CONTRACTOR") return "/dashboard/contractor";
  if (role === "OCOL") return "/dashboard/ocol";
  return "/dashboard/authority";
}

const authModes = [
  { key: "login", label: "Sign In" },
  { key: "register", label: "Register" },
  { key: "recover", label: "Recover" },
];

const landingNavItems = [
  { label: "Home", href: "#top" },
  { label: "Project Overview", href: "#overview" },
  { label: "Quick Start", href: "#quick-start" },
  { label: "Secure Access", href: "#signin" },
];

const requirements = [
  "HTTPS-secured login, register, logout, and password recovery endpoints",
  "Role-aware tokens with contractor, Ocol, and authority permission schemes",
  "Three-step authentication: password, one-time code, and personal security phrase",
  "Automatic session logout after inactivity, plus explicit logout support",
  "Persisted dashboards, admin workspaces, chat, and request automation combined in one final platform",
];

const quickStartSteps = [
  "Open the HTTPS application and choose Sign In, Register, or Recover.",
  "If you register, pick a role and enter the matching invite code.",
  "For sign-in, complete the 3-step challenge: password, one-time code, and security phrase.",
  "After login, the secure session expires automatically if the user stays inactive.",
];

const seededAccounts = [
  "Contractor: contractor@forestapp.ro / Password123! / pine-ridge-echo",
  "Ocol: ocol@forestapp.ro / Password123! / district-cedar-watch",
  "Authority (ADMIN): authority@forestapp.ro / Password123! / oversight-fir-signal",
];

const roleInviteCodes = [
  "Contractor invite: FOREST-CONTRACTOR-2026",
  "Ocol invite: FOREST-OCOL-2026",
  "Authority invite: FOREST-AUTHORITY-2026",
];

function LoginPage() {
  const {
    authNotice,
    beginPasswordRecovery,
    bootstrapped,
    clearAuthNotice,
    completeLogin,
    finishPasswordRecovery,
    isAuthenticated,
    register,
    startLogin,
    user,
  } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [activeMode, setActiveMode] = useState("login");
  const [status, setStatus] = useState({ variant: "", message: "" });
  const [submitting, setSubmitting] = useState("");
  const [cookieSnapshot, setCookieSnapshot] = useState(getActivitySnapshot());

  const [email, setEmail] = useState("contractor@forestapp.ro");
  const [password, setPassword] = useState("Password123!");
  const [loginChallenge, setLoginChallenge] = useState(null);
  const [oneTimeCode, setOneTimeCode] = useState("");
  const [securityPhrase, setSecurityPhrase] = useState("pine-ridge-echo");

  const [registerForm, setRegisterForm] = useState({
    name: "",
    email: "",
    password: "",
    confirmPassword: "",
    securityPhrase: "",
    role: "CONTRACTOR",
    inviteCode: "FOREST-CONTRACTOR-2026",
  });

  const [recoveryEmail, setRecoveryEmail] = useState("contractor@forestapp.ro");
  const [recoveryChallenge, setRecoveryChallenge] = useState(null);
  const [recoveryCode, setRecoveryCode] = useState("");
  const [recoveryPhrase, setRecoveryPhrase] = useState("pine-ridge-echo");
  const [newPassword, setNewPassword] = useState("ForestPass2026!");
  const [confirmNewPassword, setConfirmNewPassword] = useState("ForestPass2026!");

  useEffect(() => {
    setCookieSnapshot(getActivitySnapshot());
  }, []);

  useEffect(() => {
    if (authNotice) {
      setStatus({ variant: "warning", message: authNotice });
    }
  }, [authNotice]);

  if (!bootstrapped) {
    return (
      <div className="login-shell">
        <Container className="login-container">
          <Card className="surface-card landing-overview-card">
            <Card.Body className="p-5 text-center">
              <h2 className="landing-card-title">Checking secure session...</h2>
              <p className="landing-card-copy mb-0">
                We are validating the current token before opening the platform.
              </p>
            </Card.Body>
          </Card>
        </Container>
      </div>
    );
  }

  if (isAuthenticated) {
    return <Navigate to={destinationForRole(user.role)} replace />;
  }

  function setMode(mode) {
    setActiveMode(mode);
    recordLandingPreference(mode === "login" ? "Secure Access" : authModes.find((item) => item.key === mode)?.label || mode);
    setCookieSnapshot(getActivitySnapshot());
    if (authNotice) {
      clearAuthNotice();
    }
    setStatus({ variant: "", message: "" });
  }

  async function handleStartLogin(event) {
    event.preventDefault();
    setSubmitting("login-start");
    setStatus({ variant: "", message: "" });
    try {
      const data = await startLogin({ email, password });
      setLoginChallenge(data);
      setOneTimeCode(data.demoOneTimeCode || "");
      setStatus({
        variant: "success",
        message:
          "Password verified. Finish the secure challenge with the one-time code and your security phrase.",
      });
    } catch (requestError) {
      setStatus({
        variant: "danger",
        message:
          requestError.response?.data?.message ||
          "Secure sign-in could not be started.",
      });
    } finally {
      setSubmitting("");
    }
  }

  async function handleVerifyLogin(event) {
    event.preventDefault();
    setSubmitting("login-verify");
    setStatus({ variant: "", message: "" });
    try {
      const data = await completeLogin({
        challengeId: loginChallenge.challengeId,
        oneTimeCode,
        securityPhrase,
      });
      navigate(location.state?.from || destinationForRole(data.role), {
        replace: true,
      });
    } catch (requestError) {
      setStatus({
        variant: "danger",
        message:
          requestError.response?.data?.message ||
          "The verification step failed.",
      });
    } finally {
      setSubmitting("");
    }
  }

  async function handleRegister(event) {
    event.preventDefault();
    if (registerForm.password !== registerForm.confirmPassword) {
      setStatus({
        variant: "danger",
        message: "The password confirmation does not match.",
      });
      return;
    }

    setSubmitting("register");
    setStatus({ variant: "", message: "" });
    try {
      const data = await register({
        name: registerForm.name,
        email: registerForm.email,
        password: registerForm.password,
        securityPhrase: registerForm.securityPhrase,
        role: registerForm.role,
        inviteCode: registerForm.inviteCode,
      });

      setEmail(data.email);
      setPassword(registerForm.password);
      setSecurityPhrase(registerForm.securityPhrase);
      setLoginChallenge(null);
      setMode("login");
      setStatus({
        variant: "success",
        message:
          "Registration completed. Start sign-in now and finish the 3-step challenge.",
      });
    } catch (requestError) {
      setStatus({
        variant: "danger",
        message:
          requestError.response?.data?.message ||
          "Registration could not be completed.",
      });
    } finally {
      setSubmitting("");
    }
  }

  async function handleRequestRecovery(event) {
    event.preventDefault();
    setSubmitting("recover-start");
    setStatus({ variant: "", message: "" });
    try {
      const data = await beginPasswordRecovery({ email: recoveryEmail });
      setRecoveryChallenge(data);
      setRecoveryCode(data.demoRecoveryCode || "");
      setStatus({
        variant: "success",
        message:
          "Recovery challenge started. Enter the recovery code, security phrase, and a new strong password.",
      });
    } catch (requestError) {
      setStatus({
        variant: "danger",
        message:
          requestError.response?.data?.message ||
          "Password recovery could not be started.",
      });
    } finally {
      setSubmitting("");
    }
  }

  async function handleResetPassword(event) {
    event.preventDefault();
    if (newPassword !== confirmNewPassword) {
      setStatus({
        variant: "danger",
        message: "The new password confirmation does not match.",
      });
      return;
    }

    setSubmitting("recover-finish");
    setStatus({ variant: "", message: "" });
    try {
      await finishPasswordRecovery({
        recoveryId: recoveryChallenge.recoveryId,
        recoveryCode,
        securityPhrase: recoveryPhrase,
        newPassword,
      });
      setPassword(newPassword);
      setEmail(recoveryEmail);
      setLoginChallenge(null);
      setRecoveryChallenge(null);
      setMode("login");
      setStatus({
        variant: "success",
        message:
          "Password updated. You can now sign in with the new password.",
      });
    } catch (requestError) {
      setStatus({
        variant: "danger",
        message:
          requestError.response?.data?.message ||
          "Password recovery could not be completed.",
      });
    } finally {
      setSubmitting("");
    }
  }

  return (
    <div className="login-shell">
      <Container className="login-container">
        <section className="login-hero" id="top">
          <img
            src={forestLogo}
            alt="Forestry Administration logo"
            className="hero-logo"
          />
          <div className="eyebrow-text text-light mt-4">
            Romanian Forestry Administration Platform
          </div>
          <h1 className="hero-title">
            Secure every forestry workflow with HTTPS sessions, 3-step
            authentication, and role-aware access control.
          </h1>
          <p className="hero-copy">
            The final platform now presents the cumulative experience: encrypted
            communication, secure register/login/recovery flows, idle session
            timeouts, token-based permissions, persisted forestry data, global
            chat, and authority management workspaces in one polished runtime.
          </p>
          <div className="landing-pill-row">
            {landingNavItems.map((item) => (
              <Button
                key={item.label}
                as="a"
                href={item.href}
                variant="light"
                className="landing-pill"
                onClick={() => {
                  recordLandingPreference(item.label);
                  setCookieSnapshot(getActivitySnapshot());
                }}
              >
                {item.label}
              </Button>
            ))}
          </div>
        </section>

        <Row className="justify-content-center g-4 login-reference-layout">
          <Col lg={7} xl={5}>
            <Card className="login-card login-reference-card" id="signin">
              <Card.Body className="p-4 p-md-5">
                <div className="auth-mode-switcher mb-4">
                  {authModes.map((mode) => (
                    <Button
                      key={mode.key}
                      variant={activeMode === mode.key ? "success" : "outline-secondary"}
                      className="auth-mode-button"
                      onClick={() => setMode(mode.key)}
                    >
                      {mode.label}
                    </Button>
                  ))}
                </div>

                <h2 className="section-title mb-2">
                  {activeMode === "login"
                    ? "Secure Sign In"
                    : activeMode === "register"
                      ? "Secure Registration"
                      : "Password Recovery"}
                </h2>
                <p className="muted-copy mb-4">
                  {activeMode === "login"
                    ? "Use a seeded or registered user to enter the platform."
                    : activeMode === "register"
                      ? "Create a role-based account with a valid invite code and security phrase."
                      : "Recover the password through a secure recovery challenge."}
                </p>

                {status.message ? (
                  <Alert variant={status.variant || "info"}>{status.message}</Alert>
                ) : null}

                {activeMode === "login" ? (
                  !loginChallenge ? (
                    <Form onSubmit={handleStartLogin}>
                      <Form.Group className="mb-3">
                        <Form.Label htmlFor="login-email">Email</Form.Label>
                        <Form.Control
                          id="login-email"
                          value={email}
                          onChange={(event) => setEmail(event.target.value)}
                          required
                        />
                      </Form.Group>
                      <Form.Group className="mb-4">
                        <Form.Label htmlFor="login-password">Password</Form.Label>
                        <Form.Control
                          id="login-password"
                          type="password"
                          value={password}
                          onChange={(event) => setPassword(event.target.value)}
                          required
                        />
                      </Form.Group>
                      <Button
                        type="submit"
                        variant="success"
                        className="w-100"
                        disabled={submitting === "login-start"}
                      >
                        {submitting === "login-start"
                          ? "Checking password..."
                          : "Start secure sign-in"}
                      </Button>
                    </Form>
                  ) : (
                    <Form onSubmit={handleVerifyLogin}>
                      <Alert variant="light" className="auth-helper-alert">
                        <div>
                          <strong>Step 2 and 3</strong>
                        </div>
                        <div>
                          Delivery hint: <code>{loginChallenge.deliveryHint}</code>
                        </div>
                        <div>
                          Expires at: <code>{loginChallenge.expiresAt}</code>
                        </div>
                        {loginChallenge.demoOneTimeCode ? (
                          <div>
                            Demo one-time code:{" "}
                            <code>{loginChallenge.demoOneTimeCode}</code>
                          </div>
                        ) : null}
                      </Alert>
                      <Form.Group className="mb-3">
                        <Form.Label htmlFor="login-code">One-time code</Form.Label>
                        <Form.Control
                          id="login-code"
                          value={oneTimeCode}
                          onChange={(event) => setOneTimeCode(event.target.value)}
                          required
                        />
                      </Form.Group>
                      <Form.Group className="mb-4">
                        <Form.Label htmlFor="login-security-phrase">
                          Security phrase
                        </Form.Label>
                        <Form.Control
                          id="login-security-phrase"
                          value={securityPhrase}
                          onChange={(event) =>
                            setSecurityPhrase(event.target.value)
                          }
                          required
                        />
                      </Form.Group>
                      <Stack direction="horizontal" gap={2}>
                        <Button
                          type="submit"
                          variant="success"
                          className="flex-grow-1"
                          disabled={submitting === "login-verify"}
                        >
                          {submitting === "login-verify"
                            ? "Opening secure session..."
                            : "Verify and enter"}
                        </Button>
                        <Button
                          type="button"
                          variant="outline-secondary"
                          onClick={() => {
                            setLoginChallenge(null);
                            setOneTimeCode("");
                          }}
                        >
                          Restart
                        </Button>
                      </Stack>
                    </Form>
                  )
                ) : null}

                {activeMode === "register" ? (
                  <Form onSubmit={handleRegister}>
                    <Form.Group className="mb-3">
                      <Form.Label htmlFor="register-name">Full name</Form.Label>
                      <Form.Control
                        id="register-name"
                        value={registerForm.name}
                        onChange={(event) =>
                          setRegisterForm((current) => ({
                            ...current,
                            name: event.target.value,
                          }))
                        }
                        required
                      />
                    </Form.Group>
                    <Form.Group className="mb-3">
                      <Form.Label htmlFor="register-email">Email</Form.Label>
                      <Form.Control
                        id="register-email"
                        type="email"
                        value={registerForm.email}
                        onChange={(event) =>
                          setRegisterForm((current) => ({
                            ...current,
                            email: event.target.value,
                          }))
                        }
                        required
                      />
                    </Form.Group>
                    <Form.Group className="mb-3">
                      <Form.Label htmlFor="register-role">Role</Form.Label>
                      <Form.Select
                        id="register-role"
                        value={registerForm.role}
                        onChange={(event) =>
                          setRegisterForm((current) => ({
                            ...current,
                            role: event.target.value,
                            inviteCode:
                              event.target.value === "OCOL"
                                ? "FOREST-OCOL-2026"
                                : event.target.value === "AUTHORITY"
                                  ? "FOREST-AUTHORITY-2026"
                                  : "FOREST-CONTRACTOR-2026",
                          }))
                        }
                      >
                        <option value="CONTRACTOR">Contractor</option>
                        <option value="OCOL">Ocol</option>
                        <option value="AUTHORITY">Authority</option>
                      </Form.Select>
                    </Form.Group>
                    <Form.Group className="mb-3">
                      <Form.Label htmlFor="register-invite">Invite code</Form.Label>
                      <Form.Control
                        id="register-invite"
                        value={registerForm.inviteCode}
                        onChange={(event) =>
                          setRegisterForm((current) => ({
                            ...current,
                            inviteCode: event.target.value,
                          }))
                        }
                        required
                      />
                    </Form.Group>
                    <Form.Group className="mb-3">
                      <Form.Label htmlFor="register-password">Password</Form.Label>
                      <Form.Control
                        id="register-password"
                        type="password"
                        value={registerForm.password}
                        onChange={(event) =>
                          setRegisterForm((current) => ({
                            ...current,
                            password: event.target.value,
                          }))
                        }
                        required
                      />
                    </Form.Group>
                    <Form.Group className="mb-3">
                      <Form.Label htmlFor="register-confirm-password">
                        Confirm password
                      </Form.Label>
                      <Form.Control
                        id="register-confirm-password"
                        type="password"
                        value={registerForm.confirmPassword}
                        onChange={(event) =>
                          setRegisterForm((current) => ({
                            ...current,
                            confirmPassword: event.target.value,
                          }))
                        }
                        required
                      />
                    </Form.Group>
                    <Form.Group className="mb-4">
                      <Form.Label htmlFor="register-security-phrase">
                        Security phrase
                      </Form.Label>
                      <Form.Control
                        id="register-security-phrase"
                        value={registerForm.securityPhrase}
                        onChange={(event) =>
                          setRegisterForm((current) => ({
                            ...current,
                            securityPhrase: event.target.value,
                          }))
                        }
                        required
                      />
                    </Form.Group>
                    <Button
                      type="submit"
                      variant="success"
                      className="w-100"
                      disabled={submitting === "register"}
                    >
                      {submitting === "register"
                        ? "Registering..."
                        : "Create secure account"}
                    </Button>
                  </Form>
                ) : null}

                {activeMode === "recover" ? (
                  !recoveryChallenge ? (
                    <Form onSubmit={handleRequestRecovery}>
                      <Form.Group className="mb-4">
                        <Form.Label htmlFor="recovery-email">Email</Form.Label>
                        <Form.Control
                          id="recovery-email"
                          type="email"
                          value={recoveryEmail}
                          onChange={(event) => setRecoveryEmail(event.target.value)}
                          required
                        />
                      </Form.Group>
                      <Button
                        type="submit"
                        variant="success"
                        className="w-100"
                        disabled={submitting === "recover-start"}
                      >
                        {submitting === "recover-start"
                          ? "Starting recovery..."
                          : "Request recovery code"}
                      </Button>
                    </Form>
                  ) : (
                    <Form onSubmit={handleResetPassword}>
                      <Alert variant="light" className="auth-helper-alert">
                        <div>
                          Recovery delivery hint:{" "}
                          <code>{recoveryChallenge.deliveryHint}</code>
                        </div>
                        <div>
                          Expires at: <code>{recoveryChallenge.expiresAt}</code>
                        </div>
                        {recoveryChallenge.demoRecoveryCode ? (
                          <div>
                            Demo recovery code:{" "}
                            <code>{recoveryChallenge.demoRecoveryCode}</code>
                          </div>
                        ) : null}
                      </Alert>
                      <Form.Group className="mb-3">
                        <Form.Label htmlFor="recovery-code">Recovery code</Form.Label>
                        <Form.Control
                          id="recovery-code"
                          value={recoveryCode}
                          onChange={(event) => setRecoveryCode(event.target.value)}
                          required
                        />
                      </Form.Group>
                      <Form.Group className="mb-3">
                        <Form.Label htmlFor="recovery-phrase">
                          Security phrase
                        </Form.Label>
                        <Form.Control
                          id="recovery-phrase"
                          value={recoveryPhrase}
                          onChange={(event) => setRecoveryPhrase(event.target.value)}
                          required
                        />
                      </Form.Group>
                      <Form.Group className="mb-3">
                        <Form.Label htmlFor="recovery-new-password">
                          New password
                        </Form.Label>
                        <Form.Control
                          id="recovery-new-password"
                          type="password"
                          value={newPassword}
                          onChange={(event) => setNewPassword(event.target.value)}
                          required
                        />
                      </Form.Group>
                      <Form.Group className="mb-4">
                        <Form.Label htmlFor="recovery-confirm-password">
                          Confirm new password
                        </Form.Label>
                        <Form.Control
                          id="recovery-confirm-password"
                          type="password"
                          value={confirmNewPassword}
                          onChange={(event) =>
                            setConfirmNewPassword(event.target.value)
                          }
                          required
                        />
                      </Form.Group>
                      <Stack direction="horizontal" gap={2}>
                        <Button
                          type="submit"
                          variant="success"
                          className="flex-grow-1"
                          disabled={submitting === "recover-finish"}
                        >
                          {submitting === "recover-finish"
                            ? "Updating password..."
                            : "Reset password"}
                        </Button>
                        <Button
                          type="button"
                          variant="outline-secondary"
                          onClick={() => {
                            setRecoveryChallenge(null);
                            setRecoveryCode("");
                          }}
                        >
                          Restart
                        </Button>
                      </Stack>
                    </Form>
                  )
                ) : null}

                <div className="demo-credentials mt-4">
                  <strong>Seeded demo accounts</strong>
                  {seededAccounts.map((item) => (
                    <div key={item}>{item}</div>
                  ))}
                </div>
                <div className="demo-credentials mt-3">
                  <strong>Role invite codes</strong>
                  {roleInviteCodes.map((item) => (
                    <div key={item}>{item}</div>
                  ))}
                </div>
              </Card.Body>
            </Card>
          </Col>
        </Row>

        <Row className="g-4 login-reference-meta">
          <Col md={6} xl={3}>
            <Card className="surface-card login-info-card" id="overview">
              <Card.Body className="p-4">
                <div className="eyebrow-text">Secure access</div>
                <h3 className="landing-section-heading">Project Overview</h3>
                <p className="landing-card-copy mb-3">
                  The platform now combines secure authentication with the
                  persisted forestry, chat, and authority workspaces from the
                  earlier milestones.
                </p>
                <ul className="landing-list login-meta-list">
                  {requirements.map((item) => (
                    <li key={item}>{item}</li>
                  ))}
                </ul>
              </Card.Body>
            </Card>
          </Col>
          <Col md={6} xl={3}>
            <Card className="surface-card login-info-card" id="quick-start">
              <Card.Body className="p-4">
                <div className="eyebrow-text">Quick start</div>
                <h3 className="landing-section-heading">Quick Start</h3>
                <div className="quick-start-list">
                  {quickStartSteps.map((step, index) => (
                    <div key={step} className="quick-start-item">
                      <div className="quick-start-number">{index + 1}</div>
                      <p className="mb-0">{step}</p>
                    </div>
                  ))}
                </div>
              </Card.Body>
            </Card>
          </Col>
          <Col md={6} xl={3}>
            <Card className="surface-card login-info-card">
              <Card.Body className="p-4">
                <div className="eyebrow-text">Demo access</div>
                <h3 className="landing-section-heading">Seeded accounts</h3>
                <div className="demo-credentials mt-0">
                  {seededAccounts.map((item) => (
                    <div key={item}>{item}</div>
                  ))}
                </div>
                <div className="demo-credentials mt-3">
                  <strong>Role invite codes</strong>
                  {roleInviteCodes.map((item) => (
                    <div key={item}>{item}</div>
                  ))}
                </div>
              </Card.Body>
            </Card>
          </Col>
          <Col md={6} xl={3}>
            <Card className="surface-card login-info-card">
              <Card.Body className="p-4">
                <div className="eyebrow-text">Session signals</div>
                <h3 className="landing-section-heading">Cookie activity monitor</h3>
                <p className="landing-card-copy mb-3">
                  Route and preference activity stay visible without storing passwords or tokens in cookies.
                </p>
                <div className="cookie-monitor-grid cookie-monitor-grid-compact">
                  <div>
                    <span>Visit count</span>
                    <strong>{cookieSnapshot.activity.visitCount || 0}</strong>
                  </div>
                  <div>
                    <span>Last route</span>
                    <strong>{cookieSnapshot.activity.lastRoute || "N/A"}</strong>
                  </div>
                  <div>
                    <span>Preferred role</span>
                    <strong>
                      {cookieSnapshot.preferences.preferredRole || "N/A"}
                    </strong>
                  </div>
                  <div>
                    <span>Preferred section</span>
                    <strong>
                      {cookieSnapshot.preferences.preferredLandingSection || "N/A"}
                    </strong>
                  </div>
                </div>
              </Card.Body>
            </Card>
          </Col>
        </Row>
      </Container>
    </div>
  );
}

export default LoginPage;
