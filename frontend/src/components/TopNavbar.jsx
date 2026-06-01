import Button from "react-bootstrap/Button";
import { useLocation } from "react-router-dom";
import { useAuth } from "../hooks/useAuth";
import { summarizeRole } from "../utils/format";

function titleFromPath(pathname) {
  const segment = pathname.split("/").filter(Boolean).slice(-1)[0] || "dashboard";
  return segment
    .replace(/-/g, " ")
    .replace(/^\w/, (char) => char.toUpperCase());
}

function ToolbarIcon({ kind }) {
  const commonProps = {
    viewBox: "0 0 24 24",
    fill: "none",
    stroke: "currentColor",
    strokeWidth: "1.8",
    strokeLinecap: "round",
    strokeLinejoin: "round",
    className: "top-navbar-icon-svg",
    "aria-hidden": "true",
  };

  if (kind === "user") {
    return (
      <svg {...commonProps}>
        <circle cx="12" cy="8" r="3.5" />
        <path d="M5 20a7 7 0 0 1 14 0" />
      </svg>
    );
  }

  return (
    <svg {...commonProps}>
      <path d="M15 17H5.5a1.5 1.5 0 0 1-1.2-2.4L6 12V9a6 6 0 1 1 12 0v3l1.7 2.6a1.5 1.5 0 0 1-1.2 2.4H15" />
      <path d="M10 20a2 2 0 0 0 4 0" />
    </svg>
  );
}

function TopNavbar() {
  const location = useLocation();
  const { user, logout } = useAuth();
  const displayName = user?.name || "Protected user";

  return (
    <header className="top-navbar">
      <div>
        <div className="top-navbar-overline">Secure workspace</div>
        <div className="top-navbar-title">{titleFromPath(location.pathname)}</div>
      </div>
      <div className="top-navbar-actions">
        <div className="top-navbar-icon-shell" aria-hidden="true">
          <ToolbarIcon kind="bell" />
        </div>
        <div className="top-navbar-user">
          <div className="user-avatar">{displayName.charAt(0).toUpperCase()}</div>
          <div>
            <div className="top-navbar-user-name">{displayName}</div>
            <div className="muted-copy">
              {summarizeRole(user?.role)}
            </div>
          </div>
          {user?.accessRoles?.length ? (
            <div className="top-navbar-chip">
              {user.accessRoles.join(" / ")}
            </div>
          ) : null}
        </div>
        <div className="top-navbar-icon-shell top-navbar-icon-shell-mobile" aria-hidden="true">
          <ToolbarIcon kind="user" />
        </div>
        <Button variant="outline-light" className="workspace-logout" onClick={logout}>
          Log out
        </Button>
      </div>
    </header>
  );
}

export default TopNavbar;
