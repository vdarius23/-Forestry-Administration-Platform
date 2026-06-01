import PlaceholderPage from "./PlaceholderPage";

function InspectionsPage() {
  return (
    <PlaceholderPage
      eyebrow="Authority shell"
      title="Inspections workspace"
      description="Inspection management remains a shell in the MVP so that oversight teams can grow into a fuller case-management flow later."
      bullets={[
        "Inspection planning can be attached to alerts or approved request patterns in a future phase.",
        "This screen preserves authority navigation and the intended workflow slot.",
        "Reports, findings, and district handoff details can be layered on without changing the surrounding layout.",
      ]}
    />
  );
}

export default InspectionsPage;
