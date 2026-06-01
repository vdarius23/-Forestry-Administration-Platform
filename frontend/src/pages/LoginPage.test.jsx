import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { AuthProvider } from "../hooks/useAuth";
import LoginPage from "./LoginPage";

const authServiceMock = vi.hoisted(() => ({
  getCurrentSession: vi.fn(),
  login: vi.fn(),
  logoutSession: vi.fn(),
  registerAccount: vi.fn(),
  requestPasswordRecovery: vi.fn(),
  resetPassword: vi.fn(),
  startLogin: vi.fn(),
  verifyLogin: vi.fn(),
}));

vi.mock("../services/authService", () => authServiceMock);
vi.mock("../services/serverMirror", () => ({
  primeServerMirror: vi.fn(() => Promise.resolve()),
  resetServerMirror: vi.fn(),
}));

function renderLoginPage() {
  return render(
    <MemoryRouter initialEntries={["/login"]}>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route
            path="/dashboard/contractor"
            element={<div>Contractor Dashboard</div>}
          />
          <Route path="/dashboard/ocol" element={<div>Ocol Dashboard</div>} />
          <Route
            path="/dashboard/authority"
            element={<div>Authority Dashboard</div>}
          />
        </Routes>
      </AuthProvider>
    </MemoryRouter>,
  );
}

describe("LoginPage", () => {
  beforeEach(() => {
    authServiceMock.getCurrentSession.mockRejectedValue(
      new Error("no active session"),
    );
    authServiceMock.login.mockReset();
    authServiceMock.logoutSession.mockResolvedValue({ message: "ok" });
    authServiceMock.registerAccount.mockReset();
    authServiceMock.requestPasswordRecovery.mockReset();
    authServiceMock.resetPassword.mockReset();
    authServiceMock.startLogin.mockReset();
    authServiceMock.verifyLogin.mockReset();
  });

  it("renders the secure final-platform presentation", async () => {
    renderLoginPage();

    expect(
      screen.getByAltText("Forestry Administration logo"),
    ).toBeInTheDocument();
    expect(
      screen.getByText("Romanian Forestry Administration Platform"),
    ).toBeInTheDocument();
    expect(
      screen.getByRole("heading", {
        name: "Access the final forestry platform",
      }),
    ).toBeInTheDocument();
    expect(
      screen.getByRole("heading", { name: "Secure Sign In" }),
    ).toBeInTheDocument();
    expect(screen.queryByText("Project Overview")).not.toBeInTheDocument();
    expect(screen.queryByText("Quick Start")).not.toBeInTheDocument();
    expect(screen.queryByText("Cookie activity monitor")).not.toBeInTheDocument();
  });

  it("completes the three-step login flow", async () => {
    const user = userEvent.setup();
    authServiceMock.startLogin.mockResolvedValue({
      challengeId: "challenge-1",
      deliveryHint: "c*********r@forestapp.ro",
      expiresAt: "2026-05-14T10:00:00Z",
      demoOneTimeCode: "123456",
    });
    authServiceMock.verifyLogin.mockResolvedValue({
      userId: 1,
      name: "Mihai Contractor",
      email: "contractor@forestapp.ro",
      role: "CONTRACTOR",
      permissions: ["REQUEST_CREATE_OWN"],
      token: "token-1",
      sessionId: "session-1",
      issuedAt: "2026-05-14T09:00:00Z",
      expiresAt: "2026-05-14T12:00:00Z",
      lastActivityAt: "2026-05-14T09:00:00Z",
      idleTimeoutMs: 180000,
    });

    renderLoginPage();

    await user.click(screen.getByRole("button", { name: "Start secure sign-in" }));
    expect(authServiceMock.startLogin).toHaveBeenCalledWith({
      email: "contractor@forestapp.ro",
      password: "Password123!",
    });

    expect(await screen.findByText(/Demo one-time code/i)).toBeInTheDocument();
    await user.clear(screen.getByLabelText("One-time code"));
    await user.type(screen.getByLabelText("One-time code"), "123456");
    await user.clear(screen.getByLabelText("Security phrase"));
    await user.type(
      screen.getByLabelText("Security phrase"),
      "pine-ridge-echo",
    );
    await user.click(screen.getByRole("button", { name: "Verify and enter" }));

    await waitFor(() =>
      expect(authServiceMock.verifyLogin).toHaveBeenCalledWith({
        challengeId: "challenge-1",
        oneTimeCode: "123456",
        securityPhrase: "pine-ridge-echo",
      }),
    );
    expect(await screen.findByText("Contractor Dashboard")).toBeInTheDocument();
  });

  it("submits the secure registration form", async () => {
    const user = userEvent.setup();
    authServiceMock.registerAccount.mockResolvedValue({
      userId: 9,
      email: "ana.registered@forestapp.ro",
      role: "CONTRACTOR",
    });

    renderLoginPage();

    await user.click(screen.getByRole("button", { name: "Register" }));
    await user.type(screen.getByLabelText("Full name"), "Ana Registered");
    await user.clear(screen.getByLabelText("Email"));
    await user.type(
      screen.getByLabelText("Email"),
      "ana.registered@forestapp.ro",
    );
    await user.clear(screen.getByLabelText("Password"));
    await user.type(screen.getByLabelText("Password"), "ForestPass2026!");
    await user.clear(screen.getByLabelText("Confirm password"));
    await user.type(
      screen.getByLabelText("Confirm password"),
      "ForestPass2026!",
    );
    await user.clear(screen.getByLabelText("Security phrase"));
    await user.type(
      screen.getByLabelText("Security phrase"),
      "ana-secure-phrase",
    );
    await user.click(
      screen.getByRole("button", { name: "Create secure account" }),
    );

    await waitFor(() =>
      expect(authServiceMock.registerAccount).toHaveBeenCalledWith({
        name: "Ana Registered",
        email: "ana.registered@forestapp.ro",
        password: "ForestPass2026!",
        securityPhrase: "ana-secure-phrase",
        role: "CONTRACTOR",
        inviteCode: "FOREST-CONTRACTOR-2026",
      }),
    );
    expect(
      await screen.findByText(
        "Registration completed. Start sign-in now and finish the 3-step challenge.",
      ),
    ).toBeInTheDocument();
  });

  it("runs the password recovery challenge", async () => {
    const user = userEvent.setup();
    authServiceMock.requestPasswordRecovery.mockResolvedValue({
      recoveryId: "recovery-1",
      deliveryHint: "c*********r@forestapp.ro",
      expiresAt: "2026-05-14T11:00:00Z",
      demoRecoveryCode: "654321",
    });
    authServiceMock.resetPassword.mockResolvedValue({
      message: "Password updated. Sign in again with the new credentials.",
    });

    renderLoginPage();

    await user.click(screen.getByRole("button", { name: "Recover" }));
    await user.click(screen.getByRole("button", { name: "Request recovery code" }));
    expect(authServiceMock.requestPasswordRecovery).toHaveBeenCalledWith({
      email: "contractor@forestapp.ro",
    });

    await user.clear(screen.getByLabelText("Recovery code"));
    await user.type(screen.getByLabelText("Recovery code"), "654321");
    await user.clear(screen.getByLabelText("Security phrase"));
    await user.type(
      screen.getByLabelText("Security phrase"),
      "pine-ridge-echo",
    );
    await user.clear(screen.getByLabelText("New password"));
    await user.type(screen.getByLabelText("New password"), "RecoveredPass2026!");
    await user.clear(screen.getByLabelText("Confirm new password"));
    await user.type(
      screen.getByLabelText("Confirm new password"),
      "RecoveredPass2026!",
    );
    await user.click(screen.getByRole("button", { name: "Reset password" }));

    await waitFor(() =>
      expect(authServiceMock.resetPassword).toHaveBeenCalledWith({
        recoveryId: "recovery-1",
        recoveryCode: "654321",
        securityPhrase: "pine-ridge-echo",
        newPassword: "RecoveredPass2026!",
      }),
    );
    expect(
      await screen.findByText(
        "Password updated. You can now sign in with the new password.",
      ),
    ).toBeInTheDocument();
  });
});
