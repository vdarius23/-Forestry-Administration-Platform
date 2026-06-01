import { describe, expect, it } from "vitest";
import {
  getActivitySnapshot,
  recordLandingPreference,
  recordPageVisit,
  recordRolePreference,
} from "./activityCookies";

describe("activityCookies", () => {
  it("stores route activity and preferences in browser cookies", () => {
    recordPageVisit("/login", null);
    recordLandingPreference("Quick Start");
    recordRolePreference({
      role: "CONTRACTOR",
      email: "contractor@forestapp.ro",
    });

    const snapshot = getActivitySnapshot();

    expect(snapshot.activity.visitCount).toBe(1);
    expect(snapshot.activity.lastRoute).toBe("/login");
    expect(snapshot.preferences.preferredLandingSection).toBe("Quick Start");
    expect(snapshot.preferences.preferredRole).toBe("CONTRACTOR");
    expect(snapshot.preferences.lastLoginEmail).toBe("contractor@forestapp.ro");
  });
});
