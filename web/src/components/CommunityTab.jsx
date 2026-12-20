import React, { useState } from 'react';
import { Bell, Plus, Image as ImageIcon, Users, LifeBuoy, Check } from 'lucide-react';
import { CAMPUS_CLUBS, DEFAULT_ANNOUNCEMENTS } from '../data/campusData';

export default function CommunityTab({
  joinedClubs,
  onToggleClub,
  lostFound,
  onAddLostFound,
  escalations,
}) {
  const [subTab, setSubTab] = useState('clubs');
  const [showForm, setShowForm] = useState(false);
  const [status, setStatus] = useState('LOST');
  const [itemName, setItemName] = useState('');
  const [location, setLocation] = useState('');
  const [contact, setContact] = useState('');
  const [photo, setPhoto] = useState(null);
  const [formError, setFormError] = useState('');

  function handlePhotoUpload(e) {
    const file = e.target.files?.[0];
    if (!file) return;
    if (!file.type.startsWith('image/')) {
      setFormError('Please select a valid image file.');
      return;
    }
    if (file.size > 1.5 * 1024 * 1024) {
      setFormError('Please choose an image smaller than 1.5 MB.');
      return;
    }
    const reader = new FileReader();
    reader.onload = () => setPhoto(reader.result);
    reader.readAsDataURL(file);
  }

  function submitPost(e) {
    e.preventDefault();
    const cleanItem = itemName.trim();
    const cleanLoc = location.trim();
    const cleanContact = contact.trim();
    if (!cleanItem || !cleanLoc) {
      setFormError('Item name and location are required.');
      return;
    }
    onAddLostFound({
      id: `lf_${Date.now()}`,
      status,
      item: cleanItem.slice(0, 80),
      location: cleanLoc.slice(0, 80),
      contact: (cleanContact || 'Campus Helpdesk').slice(0, 60),
      time: 'Just now',
      photo,
    });
    setItemName('');
    setLocation('');
    setContact('');
    setPhoto(null);
    setFormError('');
    setShowForm(false);
  }

  return (
    <div className="max-w-4xl mx-auto space-y-4">
      <div className="flex flex-wrap gap-2 bg-white border border-soft-outline p-1.5 rounded-3xl">
        {[
          { id: 'clubs', label: 'Clubs', icon: Users },
          { id: 'notices', label: 'Notices', icon: Bell },
          { id: 'lostfound', label: 'Lost & Found', icon: ImageIcon },
          { id: 'escalations', label: `Mentor Queue (${escalations.length})`, icon: LifeBuoy },
        ].map(({ id, label, icon: Icon }) => (
          <button
            key={id}
            type="button"
            onClick={() => setSubTab(id)}
            className={`flex-1 min-w-[110px] min-h-[44px] flex items-center justify-center gap-1.5 px-3 rounded-2xl text-xs sm:text-sm font-bold transition ${
              subTab === id
                ? 'bg-butter-yellow text-ink-amber shadow-sm'
                : 'text-ink-secondary hover:bg-lavender'
            }`}
          >
            <Icon className="w-4 h-4 shrink-0" />
            <span>{label}</span>
          </button>
        ))}
      </div>

      {subTab === 'clubs' && (
        <div className="grid sm:grid-cols-2 gap-3 animate-pop-in">
          {CAMPUS_CLUBS.map((club) => {
            const joined = joinedClubs.includes(club.id);
            return (
              <div key={club.id} className="bg-white border border-soft-outline rounded-3xl p-4 flex flex-col justify-between space-y-3">
                <div className="space-y-1.5">
                  <div className="flex items-center justify-between gap-2">
                    <span className="px-2.5 py-0.5 rounded-full bg-pastel-pink text-ink-pink text-[11px] font-bold">
                      {club.category}
                    </span>
                    <span className="text-[11px] font-bold text-poppy-mint">{club.deadline}</span>
                  </div>
                  <h3 className="font-bold text-ink-primary">{club.name}</h3>
                  <p className="text-xs text-ink-secondary">{club.desc}</p>
                  <p className="text-[11px] font-semibold text-ink-primary">
                    Lead: {club.lead} • {club.meeting}
                  </p>
                </div>
                <div className="flex items-center justify-between gap-2 pt-1">
                  <span className="text-xs font-bold text-poppy-indigo">{club.handle}</span>
                  <button
                    type="button"
                    onClick={() => onToggleClub(club.id)}
                    className={`min-h-[40px] inline-flex items-center gap-1.5 px-4 rounded-2xl text-xs font-bold transition ${
                      joined
                        ? 'bg-pastel-mint text-ink-mint'
                        : 'bg-butter-yellow text-ink-amber hover:brightness-95'
                    }`}
                  >
                    {joined && <Check className="w-3.5 h-3.5" />}
                    {joined ? 'Interested' : 'Join Interest'}
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {subTab === 'notices' && (
        <div className="space-y-3 animate-pop-in">
          {DEFAULT_ANNOUNCEMENTS.map((a) => (
            <div key={a.id} className="bg-white border border-soft-outline rounded-3xl p-4 space-y-1.5">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <span className="px-2.5 py-0.5 rounded-full bg-pastel-sky text-ink-sky text-[11px] font-bold">
                  {a.category} • {a.targetAudience}
                </span>
                <span className="text-xs font-bold text-poppy-coral">{a.eventTime}</span>
              </div>
              <h3 className="font-bold text-ink-primary">{a.title}</h3>
              <p className="text-sm text-ink-secondary">{a.body}</p>
              <p className="text-xs font-semibold text-poppy-indigo">📍 {a.venue}</p>
            </div>
          ))}
        </div>
      )}

      {subTab === 'lostfound' && (
        <div className="space-y-4 animate-pop-in">
          <div className="flex justify-between items-center">
            <h2 className="font-bold text-ink-primary">Lost &amp; Found Board</h2>
            <button
              type="button"
              onClick={() => setShowForm((v) => !v)}
              className="min-h-[42px] inline-flex items-center gap-1.5 px-4 rounded-2xl bg-butter-yellow text-ink-amber text-xs font-bold hover:brightness-95"
            >
              <Plus className="w-4 h-4" />
              {showForm ? 'Close Form' : 'Post Item'}
            </button>
          </div>

          {showForm && (
            <form onSubmit={submitPost} className="bg-white border border-soft-outline rounded-3xl p-4 space-y-3">
              <div className="flex gap-2">
                {['LOST', 'FOUND'].map((s) => (
                  <button
                    key={s}
                    type="button"
                    onClick={() => setStatus(s)}
                    className={`flex-1 min-h-[40px] rounded-2xl text-xs font-bold ${
                      status === s
                        ? s === 'LOST'
                          ? 'bg-poppy-coral text-white'
                          : 'bg-poppy-mint text-white'
                        : 'bg-lavender text-ink-secondary'
                    }`}
                  >
                    {s}
                  </button>
                ))}
              </div>
              <input
                type="text"
                value={itemName}
                onChange={(e) => setItemName(e.target.value)}
                maxLength={80}
                placeholder="Item name (e.g., Blue Earbuds Case)"
                className="w-full min-h-[44px] px-3.5 rounded-2xl bg-cream border border-soft-outline text-sm focus:outline-none"
              />
              <input
                type="text"
                value={location}
                onChange={(e) => setLocation(e.target.value)}
                maxLength={80}
                placeholder="Where was it lost/found?"
                className="w-full min-h-[44px] px-3.5 rounded-2xl bg-cream border border-soft-outline text-sm focus:outline-none"
              />
              <input
                type="text"
                value={contact}
                onChange={(e) => setContact(e.target.value)}
                maxLength={60}
                placeholder="Contact hint (optional)"
                className="w-full min-h-[44px] px-3.5 rounded-2xl bg-cream border border-soft-outline text-sm focus:outline-none"
              />
              <label className="inline-flex items-center gap-2 px-3 py-2 rounded-2xl bg-pastel-lavender text-ink-primary text-xs font-bold cursor-pointer">
                <ImageIcon className="w-4 h-4" />
                <span>{photo ? 'Change Photo' : 'Attach Photo (optional)'}</span>
                <input type="file" accept="image/*" onChange={handlePhotoUpload} className="hidden" />
              </label>
              {photo && <img src={photo} alt="Preview" className="h-28 rounded-2xl object-cover border border-soft-outline" />}
              {formError && <p className="text-xs text-poppy-coral font-medium">{formError}</p>}
              <button
                type="submit"
                className="w-full min-h-[46px] rounded-2xl bg-poppy-indigo text-white text-sm font-bold hover:brightness-95"
              >
                Publish Post (Saved Locally)
              </button>
            </form>
          )}

          <div className="grid sm:grid-cols-2 gap-3">
            {lostFound.map((entry) => (
              <div key={entry.id} className="bg-white border border-soft-outline rounded-3xl overflow-hidden">
                {entry.photo && (
                  <img src={entry.photo} alt={entry.item} className="w-full h-36 object-cover" />
                )}
                <div className="p-4 space-y-1.5">
                  <div className="flex justify-between items-center gap-2">
                    <span
                      className={`px-2.5 py-0.5 rounded-full text-[11px] font-bold ${
                        entry.status === 'LOST'
                          ? 'bg-pastel-peach text-ink-coral'
                          : 'bg-pastel-mint text-ink-mint'
                      }`}
                    >
                      {entry.status}
                    </span>
                    <span className="text-[11px] text-ink-secondary">{entry.time}</span>
                  </div>
                  <h3 className="font-bold text-ink-primary text-sm">{entry.item}</h3>
                  <p className="text-xs text-ink-secondary">📍 {entry.location}</p>
                  <p className="text-xs font-semibold text-poppy-indigo">{entry.contact}</p>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {subTab === 'escalations' && (
        <div className="space-y-3 animate-pop-in">
          {escalations.length === 0 ? (
            <div className="bg-white border border-soft-outline rounded-3xl p-6 text-center text-sm text-ink-secondary">
              No unanswered bot queries escalated yet. When the bot can&apos;t match a question, tap{' '}
              <strong>Escalate to Mentor</strong> in Chat and it will appear here for coordinators!
            </div>
          ) : (
            escalations.map((item) => (
              <div key={item.id} className="bg-white border border-soft-outline rounded-3xl p-4 space-y-1">
                <div className="flex justify-between items-center">
                  <span className="px-2.5 py-0.5 rounded-full bg-pastel-butter text-ink-amber text-[11px] font-bold">
                    OPEN TICKET
                  </span>
                  <span className="text-[11px] text-ink-secondary">{item.time}</span>
                </div>
                <p className="font-bold text-sm text-ink-primary">{item.query}</p>
                <p className="text-xs text-ink-secondary">
                  {item.branch} • Sec {item.section} • {item.housing}
                </p>
              </div>
            ))
          )}
        </div>
      )}
    </div>
  );
}
