import { Navigate, Route, Routes } from "react-router-dom";
import PermissionGuard from "../components/PermissionGuard";
import RoleGuard from "../components/RoleGuard";
import { useActivityTracker } from "../hooks/useActivityTracker";
import { useAuth } from "../hooks/useAuth";
import MainLayout from "../layouts/MainLayout";
import AdminDataPage from "../pages/AdminDataPage";
import AdminUsersPage from "../pages/AdminUsersPage";
import DashboardPage from "../pages/DashboardPage";
import ChatPage from "../pages/ChatPage";
import ExploitationWorkspacePage from "../pages/ExploitationWorkspacePage";
import LoginPage from "../pages/LoginPage";
import PlaceholderPage from "../pages/PlaceholderPage";
import StatisticsPage from "../pages/StatisticsPage";
import AlertsPage from "../pages/AlertsPage";
import AlertSettingsPage from "../pages/AlertSettingsPage";
import ForestDetailsPage from "../pages/ForestDetailsPage";
import ForestsPage from "../pages/ForestsPage";
import InspectionsPage from "../pages/InspectionsPage";
import MarkingPage from "../pages/MarkingPage";
import RequestDetailsPage from "../pages/RequestDetailsPage";
import RequestEditorPage from "../pages/RequestEditorPage";
import RequestsPage from "../pages/RequestsPage";
import ReviewRequestsPage from "../pages/ReviewRequestsPage";

function HomeRedirect() {
  const { user } = useAuth();
  if (user?.role === "CONTRACTOR") return <Navigate to="/dashboard/contractor" replace />;
  if (user?.role === "OCOL") return <Navigate to="/dashboard/ocol" replace />;
  if (user?.role === "AUTHORITY") return <Navigate to="/dashboard/authority" replace />;
  return <Navigate to="/login" replace />;
}

function AppRoutes() {
  const { user } = useAuth();
  useActivityTracker(user);

  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<RoleGuard />}>
        <Route element={<MainLayout />}>
          <Route index element={<HomeRedirect />} />

          <Route element={<RoleGuard allowedRoles={["CONTRACTOR"]} />}>
            <Route
              path="/dashboard/contractor"
              element={
                <DashboardPage
                  title="Contractor dashboard"
                  subtitle="Track your owned forests, live requests, marking visits, and approved exploitation volume."
                />
              }
            />
            <Route path="/forests" element={<ForestsPage />} />
            <Route path="/forests/:id" element={<ForestDetailsPage />} />
            <Route path="/requests" element={<RequestsPage />} />
            <Route path="/requests/new" element={<RequestEditorPage />} />
            <Route path="/requests/:id" element={<RequestDetailsPage />} />
            <Route path="/requests/:id/edit" element={<RequestEditorPage />} />
            <Route path="/marking" element={<MarkingPage title="Marking visits" description="Review scheduled marking visits and their execution status." />} />
            <Route
              path="/exploitation"
              element={
                <ExploitationWorkspacePage
                  title="Contractor exploitation view"
                  description="Monitor approved lots, deadlines, and source records generated from reviewed requests."
                />
              }
            />
            <Route
              path="/sumal"
              element={
                <PlaceholderPage
                  eyebrow="Integration placeholder"
                  title="SUMAL reference records"
                  description="The MVP keeps SUMAL as a structured placeholder until live verification endpoints are integrated."
                  bullets={[
                    "Transport references can be surfaced here from a database-backed mock table in the next iteration.",
                    "Contractor users will reconcile permit references against exploitation lots.",
                    "UI space is reserved for vehicle, aviz, and transport validation fields.",
                  ]}
                />
              }
            />
          </Route>

          <Route element={<RoleGuard allowedRoles={["OCOL"]} />}>
            <Route
              path="/dashboard/ocol"
              element={
                <DashboardPage
                  title="District dashboard"
                  subtitle="Review request load, upcoming field visits, and exploitation activity across your assigned forests."
                />
              }
            />
            <Route path="/review-requests" element={<ReviewRequestsPage />} />
            <Route path="/marking-scheduler" element={<MarkingPage title="Marking scheduler" description="View upcoming field visits and the requests they support." />} />
            <Route
              path="/exploitation-monitoring"
              element={
                <ExploitationWorkspacePage
                  title="Exploitation monitoring"
                  description="Keep district-level visibility on approved lots, deadlines, and volume commitments."
                />
              }
            />
            <Route
              path="/sumal-verification"
              element={
                <PlaceholderPage
                  eyebrow="Verification placeholder"
                  title="SUMAL verification"
                  description="District teams will use this workspace to verify transport references against local approvals."
                  bullets={[
                    "Transport documents will be matched against approved volume and district ownership.",
                    "Mock records can be added in the next phase without changing the route structure.",
                    "The current shell preserves navigation and role-based access for the future integration.",
                  ]}
                />
              }
            />
          </Route>

          <Route element={<RoleGuard allowedRoles={["AUTHORITY"]} />}>
            <Route
              path="/dashboard/authority"
              element={
                <DashboardPage
                  title="Authority oversight dashboard"
                  subtitle="Inspect alert distribution, request approvals, and approved volume trends across the wider system."
                />
              }
            />
            <Route path="/alerts" element={<AlertsPage />} />
            <Route path="/alerts/settings" element={<AlertSettingsPage />} />
            <Route path="/inspections" element={<InspectionsPage />} />
          </Route>

          <Route path="/statistics" element={<StatisticsPage />} />
          <Route element={<PermissionGuard requiredPermission="ACCESS_GLOBAL_CHAT" />}>
            <Route path="/chat" element={<ChatPage />} />
          </Route>
          <Route element={<PermissionGuard requiredPermission="MANAGE_USERS" />}>
            <Route path="/admin/users" element={<AdminUsersPage />} />
          </Route>
          <Route element={<PermissionGuard requiredPermission="MANAGE_SYSTEM_DATA" />}>
            <Route path="/admin/data" element={<AdminDataPage />} />
          </Route>
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export default AppRoutes;
