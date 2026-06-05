import { FormEvent, useEffect, useState } from 'react';
import { PageShell } from '../components/Layout';
import { api, Place } from '../api/client';

export default function MapPage() {
  const [places, setPlaces] = useState<Place[]>([]);
  const [selected, setSelected] = useState<Place | null>(null);
  const [showModal, setShowModal] = useState(false);
  const [reviewText, setReviewText] = useState('');
  const [rating, setRating] = useState(5);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    if (!navigator.geolocation) {
      setError('Geolocation not supported. Showing demo locations.');
      loadPlaces(45.42, -75.67);
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => loadPlaces(pos.coords.latitude, pos.coords.longitude),
      () => {
        setError('Could not get location. Showing demo locations.');
        loadPlaces(45.42, -75.67);
      }
    );
  }, []);

  function loadPlaces(lat: number, lng: number) {
    api.nearbyPlaces(lat, lng).then(setPlaces).catch((e) => setError(e.message));
  }

  async function submitReview(e: FormEvent) {
    e.preventDefault();
    if (!selected) return;
    try {
      await api.submitReview({
        placeId: selected.id,
        placeName: selected.name,
        reviewText,
        rating,
      });
      setMessage('Review submitted!');
      setShowModal(false);
      setReviewText('');
    } catch (err) {
      setMessage(err instanceof Error ? err.message : 'Failed to submit');
    }
  }

  return (
    <PageShell title="Nearby Wellness" backTo="/home">
      {error && <p className="error">{error}</p>}
      <div className="map-layout">
        <div>
          <p style={{ color: 'var(--muted)' }}>
            Select a gym or studio to leave a review. Map markers use lat/lng from the API.
          </p>
          {places.length > 0 && (
            <p>
              Center: {places[0].lat.toFixed(4)}, {places[0].lng.toFixed(4)}
            </p>
          )}
        </div>
        <ul className="place-list">
          {places.map((p) => (
            <li
              key={p.id}
              className={`place-item ${selected?.id === p.id ? 'selected' : ''}`}
              onClick={() => {
                setSelected(p);
                setShowModal(true);
              }}
            >
              <strong>{p.name}</strong>
              <br />
              <span style={{ fontSize: '0.85rem', color: 'var(--muted)' }}>
                {p.lat.toFixed(4)}, {p.lng.toFixed(4)}
              </span>
            </li>
          ))}
        </ul>
      </div>
      {message && <p style={{ marginTop: 12 }}>{message}</p>}

      {showModal && selected && (
        <div className="modal-overlay" onClick={() => setShowModal(false)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <h2>Review: {selected.name}</h2>
            <form onSubmit={submitReview} className="form" style={{ maxWidth: '100%' }}>
              <label>
                Your review
                <textarea
                  value={reviewText}
                  onChange={(e) => setReviewText(e.target.value)}
                  required
                  rows={3}
                />
              </label>
              <label>
                Rating (1–5)
                <input
                  type="number"
                  min={1}
                  max={5}
                  value={rating}
                  onChange={(e) => setRating(Number(e.target.value))}
                />
              </label>
              <button type="submit" className="btn btn-primary">
                Submit
              </button>
              <button type="button" className="btn" onClick={() => setShowModal(false)}>
                Cancel
              </button>
            </form>
          </div>
        </div>
      )}
    </PageShell>
  );
}
