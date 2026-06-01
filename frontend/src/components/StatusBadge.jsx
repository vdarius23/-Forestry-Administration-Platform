import Badge from "react-bootstrap/Badge";
import { STATUS_COLORS, STATUS_LABELS } from "../types/domain";
import { formatStatus } from "../utils/format";

function StatusBadge({ status }) {
  const variant = STATUS_COLORS[status] || "secondary";
  const label = STATUS_LABELS[status] || formatStatus(status);

  return (
    <Badge bg={variant === "forest-deep" ? undefined : variant} className={variant === "forest-deep" ? "badge-forest-deep" : ""}>
      {label}
    </Badge>
  );
}

export default StatusBadge;

