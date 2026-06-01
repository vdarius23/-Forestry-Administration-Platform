import { useEffect } from "react";
import { useLocation } from "react-router-dom";
import { recordPageVisit } from "../utils/activityCookies";

export function useActivityTracker(user) {
  const location = useLocation();

  useEffect(() => {
    recordPageVisit(location.pathname, user);
  }, [location.pathname, user?.role]);
}
