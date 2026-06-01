import { useEffect } from "react";
import Container from "react-bootstrap/Container";
import { Outlet } from "react-router-dom";
import AppSidebar from "../components/AppSidebar";
import TopNavbar from "../components/TopNavbar";
import { useAuth } from "../hooks/useAuth";
import { connectRequestRealtime } from "../services/requestRealtimeService";

function MainLayout() {
  const { user } = useAuth();

  useEffect(() => {
    if (user) {
      connectRequestRealtime();
    }
  }, [user]);

  return (
    <div className="app-shell">
      <AppSidebar user={user} />
      <div className="app-main">
        <div className="app-main-shell">
          <TopNavbar />
          <Container fluid className="content-shell">
            <Outlet />
          </Container>
        </div>
      </div>
    </div>
  );
}

export default MainLayout;
