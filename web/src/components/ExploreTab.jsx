import React, { useMemo, useState } from 'react';
import { Search, QrCode, Clock, MapPin, Compass } from 'lucide-react';
import { MAP_PINS, QR_WAYPOINTS, ROOMS } from '../data/campusData';

const CATEGORY_COLORS = {
  ACADEMIC: { bg: 'bg-poppy-indigo', badge: 'bg-pastel-lavender text-ink-primary' },
  LAB: { bg: 'bg-sky-blue', badge: 'bg-pastel-sky text-ink-sky' },
  FOOD: { bg: 'bg-butter-yellow', badge: 'bg-pastel-butter text-ink-amber' },
  AUDITORIUM: { bg: 'bg-cotton-pink', badge: 'bg-pastel-pink text-ink-pink' },
  HOSTEL: { bg: 'bg-poppy-mint', badge: 'bg-pastel-mint text-ink-mint' },
  AMENITY: { bg: 'bg-poppy-coral', badge: 'bg-pastel-peach text-ink-coral' },
};

const CATEGORIES = ['ALL', 'ACADEMIC', 'LAB', 'FOOD', 'HOSTEL', 'AUDITORIUM', 'AMENITY'];

export default function ExploreTab() {
  const [subTab, setSubTab] = useState('map');
  const [category, setCategory] = useState('ALL');
  const [selectedPin, setSelectedPin] = useState(MAP_PINS[0]);
  const [roomQuery, setRoomQuery] = useState('');
  const [selectedQr, setSelectedQr] = useState(QR_WAYPOINTS[0]);
  const [qrDest, setQrDest] = useState('CS-304');

  const filteredPins = useMemo(
    () => (category === 'ALL' ? MAP_PINS : MAP_PINS.filter((p) => p.category === category)),
    [category]
  );

  const filteredRooms = useMemo(() => {
    const q = roomQuery.trim().toLowerCase();
    if (!q) return ROOMS;
    return ROOMS.filter(
      (r) =>
        r.code.toLowerCase().includes(q) ||
        r.name.toLowerCase().includes(q) ||
        r.building.toLowerCase().includes(q) ||
        r.floor.toLowerCase().includes(q)
    );
  }, [roomQuery]);

  const qrRoute = selectedQr.routes[qrDest] || 'Follow the central quad signage toward your target block.';

  return (
    <div className="max-w-4xl mx-auto space-y-4">
      {/* Sub-navigation */}
      <div className="flex flex-wrap gap-2 bg-white border border-soft-outline p-1.5 rounded-3xl">
        {[
          { id: 'map', label: 'Campus Map', icon: MapPin },
          { id: 'rooms', label: 'Room Finder', icon: Search },
          { id: 'qr', label: 'QR Wayfinder', icon: QrCode },
        ].map(({ id, label, icon: Icon }) => (
          <button
            key={id}
            type="button"
            onClick={() => setSubTab(id)}
            className={`flex-1 min-h-[44px] flex items-center justify-center gap-2 px-3 rounded-2xl text-sm font-bold transition ${
              subTab === id
                ? 'bg-butter-yellow text-ink-amber shadow-sm'
                : 'text-ink-secondary hover:bg-lavender'
            }`}
          >
            <Icon className="w-4 h-4" />
            <span>{label}</span>
          </button>
        ))}
      </div>

      {subTab === 'map' && (
        <div className="space-y-4 animate-pop-in">
          <div className="flex gap-2 overflow-x-auto no-scrollbar pb-1">
            {CATEGORIES.map((cat) => (
              <button
                key={cat}
                type="button"
                onClick={() => setCategory(cat)}
                className={`shrink-0 min-h-[40px] px-3.5 rounded-full text-xs font-bold transition ${
                  category === cat
                    ? 'bg-poppy-indigo text-white'
                    : 'bg-white border border-soft-outline text-ink-secondary hover:bg-pastel-lavender'
                }`}
              >
                {cat === 'ALL' ? 'All Spots' : cat}
              </button>
            ))}
          </div>

          <div className="grid md:grid-cols-5 gap-4">
            {/* Interactive Stylized Campus Map */}
            <div className="md:col-span-3 relative aspect-[4/3] w-full rounded-4xl overflow-hidden border border-soft-outline bg-gradient-to-br from-pastel-mint/70 via-cream to-pastel-sky/60 shadow-sm">
              {/* Campus paths */}
              <svg viewBox="0 0 100 100" className="absolute inset-0 w-full h-full" aria-hidden="true">
                <path d="M 27 30 L 50 44 L 72 26" stroke="#FFFFFF" strokeWidth="3.5" strokeLinecap="round" fill="none" opacity="0.85" />
                <path d="M 22 62 L 50 44 L 53 67 L 80 58" stroke="#FFFFFF" strokeWidth="3.5" strokeLinecap="round" fill="none" opacity="0.85" />
                <path d="M 48 18 L 50 44" stroke="#FFFFFF" strokeWidth="3" strokeLinecap="round" fill="none" opacity="0.85" />
                <path d="M 53 67 L 75 82" stroke="#FFFFFF" strokeWidth="2.8" strokeLinecap="round" fill="none" opacity="0.85" />
                <circle cx="50" cy="44" r="10" fill="#D9FAEC" stroke="#FFFFFF" strokeWidth="2" opacity="0.7" />
                <circle cx="38" cy="52" r="4" fill="#0FA974" opacity="0.2" />
                <circle cx="65" cy="42" r="5" fill="#0FA974" opacity="0.18" />
                <circle cx="16" cy="45" r="4.5" fill="#0FA974" opacity="0.18" />
              </svg>

              {filteredPins.map((pin) => {
                const style = CATEGORY_COLORS[pin.category] || CATEGORY_COLORS.ACADEMIC;
                const active = selectedPin.id === pin.id;
                return (
                  <button
                    key={pin.id}
                    type="button"
                    onClick={() => setSelectedPin(pin)}
                    style={{ left: `${pin.mapX}%`, top: `${pin.mapY}%` }}
                    className={`absolute -translate-x-1/2 -translate-y-1/2 min-h-[44px] min-w-[44px] px-2.5 rounded-2xl text-xs font-extrabold border-2 border-white shadow-md transition transform ${
                      style.bg
                    } ${pin.category === 'FOOD' ? 'text-ink-amber' : 'text-white'} ${
                      active ? 'scale-125 ring-4 ring-butter-yellow/70 z-20' : 'hover:scale-110 z-10'
                    }`}
                    aria-label={pin.name}
                  >
                    {pin.shortCode}
                  </button>
                );
              })}

              <div className="absolute bottom-3 left-3 px-3 py-1 rounded-full bg-white/90 text-[11px] font-bold text-ink-secondary border border-soft-outline">
                Tap a pin to inspect floors &amp; amenities • Offline Ready
              </div>
            </div>

            {/* Pin Details */}
            <div className="md:col-span-2 bg-white border border-soft-outline rounded-4xl p-5 flex flex-col justify-between space-y-4">
              <div className="space-y-3">
                <span
                  className={`inline-flex px-2.5 py-1 rounded-full text-xs font-bold ${
                    (CATEGORY_COLORS[selectedPin.category] || CATEGORY_COLORS.ACADEMIC).badge
                  }`}
                >
                  {selectedPin.category}
                </span>
                <h2 className="text-xl font-bold text-ink-primary">{selectedPin.name}</h2>
                <p className="text-sm text-ink-secondary">{selectedPin.summary}</p>
                <div className="flex items-center gap-1.5 text-xs font-semibold text-ink-primary">
                  <Clock className="w-4 h-4 text-poppy-indigo" />
                  <span>{selectedPin.hours}</span>
                </div>

                <div>
                  <h3 className="text-xs font-bold uppercase tracking-wider text-ink-secondary mb-1.5">
                    Floor Guide
                  </h3>
                  <ul className="space-y-1 text-xs text-ink-primary">
                    {selectedPin.floors.map((f) => (
                      <li key={f} className="px-2.5 py-1.5 rounded-xl bg-lavender/70">
                        {f}
                      </li>
                    ))}
                  </ul>
                </div>
              </div>

              <div className="flex flex-wrap gap-1.5 pt-2">
                {selectedPin.amenities.map((a) => (
                  <span
                    key={a}
                    className="px-2.5 py-1 rounded-full text-[11px] font-bold bg-pastel-mint text-ink-mint"
                  >
                    {a}
                  </span>
                ))}
              </div>
            </div>
          </div>
        </div>
      )}

      {subTab === 'rooms' && (
        <div className="space-y-4 animate-pop-in">
          <div className="flex items-center gap-2 bg-white border border-soft-outline rounded-3xl px-4 py-2">
            <Search className="w-5 h-5 text-ink-secondary" />
            <input
              type="text"
              value={roomQuery}
              onChange={(e) => setRoomQuery(e.target.value)}
              placeholder="Search room code (e.g., CS-304, AI-401, EXM-105)..."
              aria-label="Search room code"
              className="flex-1 bg-transparent py-1.5 text-sm text-ink-primary focus:outline-none"
            />
          </div>

          <div className="grid sm:grid-cols-2 gap-3">
            {filteredRooms.length === 0 ? (
              <div className="sm:col-span-2 p-6 text-center rounded-3xl bg-white border border-soft-outline text-sm text-ink-secondary">
                No room matched “{roomQuery}”. Try <strong>CS-304</strong>, <strong>LIB-02</strong>, or{' '}
                <strong>EXM-105</strong>.
              </div>
            ) : (
              filteredRooms.map((room) => (
                <div
                  key={room.code}
                  className="bg-white border border-soft-outline rounded-3xl p-4 space-y-2 hover:border-poppy-indigo/40 transition"
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="px-3 py-1 rounded-full bg-pastel-lavender text-ink-primary font-display font-bold text-sm">
                      {room.code}
                    </span>
                    <span className="text-[11px] font-bold px-2 py-0.5 rounded-full bg-pastel-peach text-ink-coral">
                      {room.type}
                    </span>
                  </div>
                  <h3 className="font-bold text-ink-primary">{room.name}</h3>
                  <p className="text-xs font-semibold text-ink-secondary">
                    {room.building} • {room.floor}
                  </p>
                  <p className="text-xs text-ink-primary bg-cream rounded-2xl p-2.5 border border-soft-outline">
                    {room.directions}
                  </p>
                </div>
              ))
            )}
          </div>
        </div>
      )}

      {subTab === 'qr' && (
        <div className="bg-white border border-soft-outline rounded-4xl p-5 space-y-4 animate-pop-in">
          <div className="flex items-center gap-2.5">
            <div className="p-2.5 rounded-2xl bg-pastel-butter text-ink-amber">
              <QrCode className="w-6 h-6" />
            </div>
            <div>
              <h2 className="text-lg font-bold text-ink-primary">GPS-Free Indoor QR Wayfinding</h2>
              <p className="text-xs text-ink-secondary">
                Pick the QR plaque nearest to you and your destination room for step-by-step indoor directions.
              </p>
            </div>
          </div>

          <div className="grid sm:grid-cols-2 gap-3">
            <label className="space-y-1.5 text-xs font-bold text-ink-secondary">
              <span>Current QR Spot</span>
              <select
                value={selectedQr.qrCode}
                onChange={(e) =>
                  setSelectedQr(QR_WAYPOINTS.find((q) => q.qrCode === e.target.value) || QR_WAYPOINTS[0])
                }
                className="w-full min-h-[46px] px-3 rounded-2xl bg-lavender border border-soft-outline text-sm font-semibold text-ink-primary"
              >
                {QR_WAYPOINTS.map((q) => (
                  <option key={q.qrCode} value={q.qrCode}>
                    {q.qrCode} — {q.spotName}
                  </option>
                ))}
              </select>
            </label>

            <label className="space-y-1.5 text-xs font-bold text-ink-secondary">
              <span>Destination Room</span>
              <select
                value={qrDest}
                onChange={(e) => setQrDest(e.target.value)}
                className="w-full min-h-[46px] px-3 rounded-2xl bg-lavender border border-soft-outline text-sm font-semibold text-ink-primary"
              >
                {Object.keys(selectedQr.routes).map((code) => (
                  <option key={code} value={code}>
                    {code}
                  </option>
                ))}
              </select>
            </label>
          </div>

          <div className="p-4 rounded-3xl bg-pastel-mint/60 border border-poppy-mint/20 space-y-2">
            <div className="flex items-center gap-2 text-ink-mint font-bold text-sm">
              <Compass className="w-4 h-4" />
              <span>
                Route: {selectedQr.spotName} → {qrDest}
              </span>
            </div>
            <p className="text-sm text-ink-mint leading-relaxed">{qrRoute}</p>
            <p className="text-xs text-ink-mint/80">
              Nearby landmark: {selectedQr.nearbyStairs} ({selectedQr.floor})
            </p>
          </div>
        </div>
      )}
    </div>
  );
}
