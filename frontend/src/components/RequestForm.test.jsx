import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import RequestForm from "./RequestForm";

const forests = [
  {
    id: 1,
    code: "RO-BV-001",
    name: "Padurea Ciucas",
    stands: [
      {
        id: 11,
        species: "Molid",
        interventionType: "Conservation thinning",
        allowedVolume: 320,
      },
    ],
  },
];

describe("RequestForm", () => {
  it("prevents submission when the requested volume exceeds the stand maximum", async () => {
    const user = userEvent.setup();
    const onSubmit = vi.fn();

    render(<RequestForm forests={forests} onSubmit={onSubmit} loading={false} />);

    await user.clear(screen.getByLabelText("Requested volume (mc)"));
    await user.type(screen.getByLabelText("Requested volume (mc)"), "500");
    await user.type(screen.getByLabelText("Reason"), "This is a valid explanation for the requested intervention.");
    await user.click(screen.getByRole("button", { name: "Save request" }));

    expect(onSubmit).not.toHaveBeenCalled();
    expect(
      screen.getByText("Requested volume cannot exceed 320 mc for this stand.")
    ).toBeInTheDocument();
  });
});
