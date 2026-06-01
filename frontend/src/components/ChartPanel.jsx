import Card from "react-bootstrap/Card";
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";

const COLORS = ["#336f1c", "#f9680b", "#2ab0c5", "#99a884", "#182711", "#7f8f55"];

function ChartPanel({ title, data, type = "bar", dataKey = "value", nameKey = "name" }) {
  return (
    <Card className="surface-card chart-panel h-100">
      <Card.Body>
        <div className="d-flex justify-content-between align-items-center mb-3">
          <h4 className="section-title mb-0">{title}</h4>
        </div>
        <div style={{ width: "100%", height: 280 }}>
          <ResponsiveContainer>
            {type === "pie" ? (
              <PieChart>
                <Pie data={data} dataKey={dataKey} nameKey={nameKey} outerRadius={92} innerRadius={54}>
                  {data.map((entry, index) => (
                    <Cell key={entry[nameKey]} fill={COLORS[index % COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
              </PieChart>
            ) : (
              <BarChart data={data}>
                <CartesianGrid strokeDasharray="2 10" vertical={false} stroke="#e8ede2" />
                <XAxis dataKey={nameKey} axisLine={false} tickLine={false} />
                <YAxis axisLine={false} tickLine={false} />
                <Tooltip />
                <Bar dataKey={dataKey} radius={[12, 12, 0, 0]}>
                  {data.map((entry, index) => (
                    <Cell key={entry[nameKey]} fill={COLORS[index % COLORS.length]} />
                  ))}
                </Bar>
              </BarChart>
            )}
          </ResponsiveContainer>
        </div>
      </Card.Body>
    </Card>
  );
}

export default ChartPanel;
