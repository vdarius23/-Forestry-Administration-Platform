import Nav from "react-bootstrap/Nav";
import { NavLink } from "react-router-dom";
import forestLogo from "../assets/forest-logo.svg";
import { ROLES } from "../types/domain";
import { summarizeRole } from "../utils/format";

const menuByRole = {
  [ROLES.CONTRACTOR]: [
    { label: "Dashboard", to: "/dashboard/contractor" },
    { label: "Forests", to: "/forests" },
    { label: "Requests", to: "/requests" },
    { label: "Marking", to: "/marking" },
    { label: "Exploitation", to: "/exploitation" },
    { label: "SUMAL", to: "/sumal" },
    { label: "Statistics", to: "/statistics" },
  ],
  [ROLES.OCOL]: [
    { label: "Dashboard", to: "/dashboard/ocol" },
    { label: "Review Requests", to: "/review-requests" },
    { label: "Marking Scheduler", to: "/marking-scheduler" },
    { label: "Exploitation Monitoring", to: "/exploitation-monitoring" },
    { label: "SUMAL Verification", to: "/sumal-verification" },
    { label: "Statistics", to: "/statistics" },
  ],
  [ROLES.AUTHORITY]: [
    { label: "Dashboard", to: "/dashboard/authority" },
    { label: "Alerts", to: "/alerts" },
    { label: "Alert Settings", to: "/alerts/settings" },
    { label: "Inspections", to: "/inspections" },
    { label: "Statistics", to: "/statistics" },
  ],
};

const iconByLabel = {
  Dashboard: "dashboard",
  Forests: "forest",
  Requests: "document",
  Marking: "calendar",
  Exploitation: "truck",
  SUMAL: "shield",
  Statistics: "chart",
  "Review Requests": "document",
  "Marking Scheduler": "calendar",
  "Exploitation Monitoring": "truck",
  "SUMAL Verification": "shield",
  Alerts: "bell",
  "Alert Settings": "settings",
  Inspections: "search",
  Chat: "chat",
  "Admin Users": "users",
  "Admin Data": "database",
};

function SidebarIcon({ kind }) {
  const commonProps = {
    viewBox: "0 0 24 24",
    fill: "none",
    stroke: "currentColor",
    strokeWidth: "1.8",
    strokeLinecap: "round",
    strokeLinejoin: "round",
    className: "sidebar-icon",
    "aria-hidden": "true",
  };

  switch (kind) {
    case "forest":
      return (
        <svg {...commonProps}>
          <path d="M12 22V11" />
          <path d="m7 13 5-9 5 9" />
          <path d="m6 18 6-8 6 8" />
        </svg>
      );
    case "document":
      return (
        <svg {...commonProps}>
          <path d="M8 3h6l4 4v14H8a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2Z" />
          <path d="M14 3v4h4" />
          <path d="M10 12h6" />
          <path d="M10 16h6" />
        </svg>
      );
    case "calendar":
      return (
        <svg {...commonProps}>
          <path d="M4 7a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v11a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2Z" />
          <path d="M8 3v4" />
          <path d="M16 3v4" />
          <path d="M4 10h16" />
        </svg>
      );
    case "truck":
      return (
        <svg {...commonProps}>
          <path d="M3 7h11v8H3Z" />
          <path d="M14 10h3l3 3v2h-6" />
          <circle cx="7" cy="18" r="2" />
          <circle cx="17" cy="18" r="2" />
        </svg>
      );
    case "shield":
      return (
        <svg {...commonProps}>
          <path d="M12 3 6 5.5v5.7c0 4.1 2.5 7.8 6 9.8 3.5-2 6-5.7 6-9.8V5.5Z" />
          <path d="m9.5 12 1.8 1.8 3.7-4.1" />
        </svg>
      );
    case "chart":
      return (
        <svg {...commonProps}>
          <path d="M4 20h16" />
          <path d="M7 16v-4" />
          <path d="M12 16V8" />
          <path d="M17 16v-7" />
        </svg>
      );
    case "bell":
      return (
        <svg {...commonProps}>
          <path d="M15 17H5.5a1.5 1.5 0 0 1-1.2-2.4L6 12V9a6 6 0 1 1 12 0v3l1.7 2.6a1.5 1.5 0 0 1-1.2 2.4H15" />
          <path d="M10 20a2 2 0 0 0 4 0" />
        </svg>
      );
    case "settings":
      return (
        <svg {...commonProps}>
          <circle cx="12" cy="12" r="3" />
          <path d="M19.4 15a1 1 0 0 0 .2 1.1l.1.1a2 2 0 0 1-2.8 2.8l-.1-.1a1 1 0 0 0-1.1-.2 1 1 0 0 0-.6.9V20a2 2 0 0 1-4 0v-.2a1 1 0 0 0-.6-.9 1 1 0 0 0-1.1.2l-.1.1a2 2 0 0 1-2.8-2.8l.1-.1a1 1 0 0 0 .2-1.1 1 1 0 0 0-.9-.6H4a2 2 0 0 1 0-4h.2a1 1 0 0 0 .9-.6 1 1 0 0 0-.2-1.1l-.1-.1a2 2 0 1 1 2.8-2.8l.1.1a1 1 0 0 0 1.1.2 1 1 0 0 0 .6-.9V4a2 2 0 0 1 4 0v.2a1 1 0 0 0 .6.9 1 1 0 0 0 1.1-.2l.1-.1a2 2 0 0 1 2.8 2.8l-.1.1a1 1 0 0 0-.2 1.1 1 1 0 0 0 .9.6h.2a2 2 0 0 1 0 4h-.2a1 1 0 0 0-.9.6Z" />
        </svg>
      );
    case "search":
      return (
        <svg {...commonProps}>
          <circle cx="11" cy="11" r="6" />
          <path d="m20 20-4.2-4.2" />
        </svg>
      );
    case "chat":
      return (
        <svg {...commonProps}>
          <path d="M5 6a3 3 0 0 1 3-3h8a3 3 0 0 1 3 3v7a3 3 0 0 1-3 3H9l-4 4v-4a3 3 0 0 1-3-3V6a3 3 0 0 1 3-3Z" />
        </svg>
      );
    case "users":
      return (
        <svg {...commonProps}>
          <path d="M16 21v-2a4 4 0 0 0-4-4H7a4 4 0 0 0-4 4v2" />
          <circle cx="9.5" cy="8" r="3" />
          <path d="M20 21v-2a4 4 0 0 0-3-3.9" />
          <path d="M16.5 5.2a3 3 0 0 1 0 5.6" />
        </svg>
      );
    case "database":
      return (
        <svg {...commonProps}>
          <ellipse cx="12" cy="5" rx="7" ry="3" />
          <path d="M5 5v6c0 1.7 3.1 3 7 3s7-1.3 7-3V5" />
          <path d="M5 11v6c0 1.7 3.1 3 7 3s7-1.3 7-3v-6" />
        </svg>
      );
    case "dashboard":
    default:
      return (
        <svg {...commonProps}>
          <rect x="4" y="4" width="6" height="6" rx="1.5" />
          <rect x="14" y="4" width="6" height="6" rx="1.5" />
          <rect x="4" y="14" width="6" height="6" rx="1.5" />
          <rect x="14" y="14" width="6" height="6" rx="1.5" />
        </svg>
      );
  }
}

function AppSidebar({ user }) {
  const role = user?.role;
  const items = menuByRole[role] || [];
  const permissionExtras = [
    user?.permissions?.includes("ACCESS_GLOBAL_CHAT")
      ? { label: "Chat", to: "/chat" }
      : null,
    user?.permissions?.includes("MANAGE_USERS")
      ? { label: "Admin Users", to: "/admin/users" }
      : null,
    user?.permissions?.includes("MANAGE_SYSTEM_DATA")
      ? { label: "Admin Data", to: "/admin/data" }
      : null,
  ].filter(Boolean);
  const navigationItems = [...items, ...permissionExtras];

  return (
    <aside className="app-sidebar">
      <div className="sidebar-brand">
        <div className="sidebar-brand-top">
          <img src={forestLogo} alt="Forestry Administration logo" className="brand-logo" />
          <div>
            <div className="eyebrow-text">Silvicultura Romania</div>
            <div className="brand-title">Forestry Platform</div>
          </div>
        </div>
        <div className="sidebar-user-card">
          <div className="sidebar-user-role">
            {summarizeRole(role) || "Protected workspace"}
          </div>
          <div className="sidebar-user-copy">
            {user?.email || "Role-aware access to forests, requests, and oversight flows."}
          </div>
        </div>
      </div>
      <Nav className="sidebar-nav flex-column gap-1 mt-4">
        {navigationItems.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            className={({ isActive }) =>
              `sidebar-link ${isActive ? "sidebar-link-active" : ""}`
            }
          >
            <SidebarIcon kind={iconByLabel[item.label]} />
            {item.label}
          </NavLink>
        ))}
      </Nav>
    </aside>
  );
}

export default AppSidebar;
