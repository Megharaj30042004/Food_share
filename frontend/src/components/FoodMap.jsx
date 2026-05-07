import { MapContainer, Marker, Popup, TileLayer } from 'react-leaflet';
import L from 'leaflet';
import markerIcon2x from 'leaflet/dist/images/marker-icon-2x.png';
import markerIcon from 'leaflet/dist/images/marker-icon.png';
import markerShadow from 'leaflet/dist/images/marker-shadow.png';

L.Icon.Default.mergeOptions({
  iconRetinaUrl: markerIcon2x,
  iconUrl: markerIcon,
  shadowUrl: markerShadow
});

export default function FoodMap({ foodItems }) {
  const first = foodItems[0];
  const center = first ? [first.locationLat, first.locationLong] : [12.9716, 77.5946];

  return (
    <div className="map-panel">
      <MapContainer center={center} zoom={12} scrollWheelZoom className="food-map">
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        {foodItems.map((item) => (
          <Marker key={item.id} position={[item.locationLat, item.locationLong]}>
            <Popup>
              <strong>{item.title}</strong>
              <br />
              {item.quantity}
              <br />
              {item.address}
            </Popup>
          </Marker>
        ))}
      </MapContainer>
    </div>
  );
}

