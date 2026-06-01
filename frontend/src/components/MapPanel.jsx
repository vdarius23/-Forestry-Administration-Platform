import Card from "react-bootstrap/Card";
import { CircleMarker, MapContainer, Popup, TileLayer } from "react-leaflet";

function MapPanel({ title, points = [], center = [45.8, 24.9], zoom = 6 }) {
  return (
    <Card className="surface-card map-panel h-100">
      <Card.Body>
        <h4 className="section-title mb-3">{title}</h4>
        <div className="map-frame">
          <MapContainer center={center} zoom={zoom} scrollWheelZoom={false} style={{ height: "100%", width: "100%" }}>
            <TileLayer
              attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
              url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
            />
            {points.map((point) => (
              <CircleMarker
                key={`${point.label}-${point.lat}-${point.lng}`}
                center={[point.lat, point.lng]}
                radius={10}
                pathOptions={{ color: point.color || "#bc6c25", fillOpacity: 0.75 }}
              >
                <Popup>
                  <strong>{point.label}</strong>
                  <div>{point.meta}</div>
                </Popup>
              </CircleMarker>
            ))}
          </MapContainer>
        </div>
      </Card.Body>
    </Card>
  );
}

export default MapPanel;
