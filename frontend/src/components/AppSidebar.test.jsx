import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { describe, expect, it } from "vitest";
import AppSidebar from "./AppSidebar";

describe("AppSidebar", () => {
  it("shows permission-based admin and chat links when permissions are present", () => {
    render(
      <MemoryRouter>
        <AppSidebar
          user={{
            role: "AUTHORITY",
            permissions: [
              "ACCESS_GLOBAL_CHAT",
              "MANAGE_USERS",
              "MANAGE_SYSTEM_DATA",
            ],
          }}
        />
      </MemoryRouter>,
    );

    expect(screen.getByText("Chat")).toBeInTheDocument();
    expect(screen.getByText("Admin Users")).toBeInTheDocument();
    expect(screen.getByText("Admin Data")).toBeInTheDocument();
  });
});
