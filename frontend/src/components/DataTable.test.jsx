import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import DataTable from "./DataTable";

describe("DataTable", () => {
  it("paginates the master table rows", async () => {
    const user = userEvent.setup();
    const rows = Array.from({ length: 5 }, (_, index) => ({
      id: index + 1,
      name: `Request ${index + 1}`,
    }));

    render(
      <DataTable
        columns={[{ key: "name", label: "Name" }]}
        rows={rows}
        paginated
        pageSize={2}
      />
    );

    expect(screen.getByText("Request 1")).toBeInTheDocument();
    expect(screen.getByText("Request 2")).toBeInTheDocument();
    expect(screen.queryByText("Request 3")).not.toBeInTheDocument();
    expect(screen.getByText("Page 1 of 3")).toBeInTheDocument();

    await user.click(screen.getByRole("button", { name: "Next" }));

    expect(screen.getByText("Request 3")).toBeInTheDocument();
    expect(screen.getByText("Request 4")).toBeInTheDocument();
    expect(screen.queryByText("Request 1")).not.toBeInTheDocument();
  });
});
