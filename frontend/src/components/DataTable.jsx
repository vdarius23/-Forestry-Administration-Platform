import { useEffect, useState } from "react";
import Button from "react-bootstrap/Button";
import Table from "react-bootstrap/Table";

function DataTable({
  columns,
  rows,
  emptyText = "No records found.",
  rowKey = "id",
  paginated = false,
  pageSize = 5,
  onRowClick,
  selectedRowKey = null,
}) {
  const [page, setPage] = useState(1);
  const totalPages = Math.max(1, Math.ceil(rows.length / pageSize));

  useEffect(() => {
    setPage((current) => Math.min(current, totalPages));
  }, [totalPages]);

  const visibleRows = paginated
    ? rows.slice((page - 1) * pageSize, page * pageSize)
    : rows;

  return (
    <div className="table-shell">
      <Table responsive hover className="align-middle mb-0 forestry-table">
        <thead>
          <tr>
            {columns.map((column) => (
              <th key={column.key}>{column.label}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {!rows.length ? (
            <tr>
              <td colSpan={columns.length} className="text-center py-5 text-muted">
                {emptyText}
              </td>
            </tr>
          ) : (
            visibleRows.map((row) => (
              <tr
                key={row[rowKey]}
                className={selectedRowKey === row[rowKey] ? "table-row-selected" : ""}
                onClick={onRowClick ? () => onRowClick(row) : undefined}
                style={onRowClick ? { cursor: "pointer" } : undefined}
              >
                {columns.map((column) => (
                  <td key={column.key}>
                    {column.render ? column.render(row) : row[column.key]}
                  </td>
                ))}
              </tr>
            ))
          )}
        </tbody>
      </Table>
      {paginated && rows.length > 0 ? (
        <div className="table-pagination">
          <div className="muted-copy">
            Page {page} of {totalPages}
          </div>
          <div className="d-flex gap-2">
            <Button
              variant="outline-secondary"
              size="sm"
              onClick={() => setPage((current) => Math.max(1, current - 1))}
              disabled={page === 1}
            >
              Previous
            </Button>
            <Button
              variant="outline-secondary"
              size="sm"
              onClick={() => setPage((current) => Math.min(totalPages, current + 1))}
              disabled={page === totalPages}
            >
              Next
            </Button>
          </div>
        </div>
      ) : null}
    </div>
  );
}

export default DataTable;
