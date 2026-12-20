import React from 'react';
import { Phone, X, ShieldAlert, UserCheck } from 'lucide-react';
import { BRANCHES, EMERGENCY_CONTACTS, SECTIONS } from '../data/campusData';

export default function SafetyProfileModal({ mode, onClose, profile, setProfile }) {
  if (!mode) return null;

  return (
    <div
      className="fixed inset-0 z-50 bg-ink-primary/40 backdrop-blur-sm flex items-end sm:items-center justify-center p-0 sm:p-4"
      onClick={onClose}
    >
      <div
        className="w-full sm:max-w-lg max-h-[88vh] overflow-y-auto bg-cream border border-soft-outline rounded-t-4xl sm:rounded-4xl p-5 space-y-4 shadow-2xl animate-pop-in"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            {mode === 'sos' ? (
              <ShieldAlert className="w-6 h-6 text-poppy-coral" />
            ) : (
              <UserCheck className="w-6 h-6 text-poppy-indigo" />
            )}
            <h2 className="text-xl font-bold text-ink-primary">
              {mode === 'sos' ? 'Safety, Health & SOS Hub' : 'Fresher Context Profile'}
            </h2>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close modal"
            className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-2xl bg-white border border-soft-outline text-ink-primary"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {mode === 'sos' ? (
          <div className="space-y-2.5">
            {EMERGENCY_CONTACTS.map((c) => (
              <div
                key={c.id}
                className={`flex items-center justify-between gap-3 p-4 rounded-3xl border ${
                  c.primary
                    ? 'bg-pastel-peach border-poppy-coral/30'
                    : 'bg-white border-soft-outline'
                }`}
              >
                <div>
                  <h3 className={`font-bold text-sm ${c.primary ? 'text-ink-coral' : 'text-ink-primary'}`}>
                    {c.title}
                  </h3>
                  <p className="text-xs text-ink-secondary">{c.subtitle}</p>
                  <p className="text-[11px] font-bold text-poppy-mint mt-0.5">{c.hours}</p>
                </div>
                <a
                  href={`tel:${c.phone}`}
                  aria-label={`Call ${c.title}`}
                  className="min-h-[48px] min-w-[48px] shrink-0 flex items-center justify-center rounded-2xl bg-poppy-coral text-white hover:brightness-95 transition"
                >
                  <Phone className="w-5 h-5" />
                </a>
              </div>
            ))}
          </div>
        ) : (
          <div className="space-y-4">
            <p className="text-xs text-ink-secondary">
              CampusBuddy tailors your timetable, chatbot answers, bus routes, and onboarding checklist to this context.
            </p>
            <label className="block space-y-1.5 text-xs font-bold text-ink-secondary">
              <span>Branch</span>
              <select
                value={profile.branch}
                onChange={(e) => setProfile({ ...profile, branch: e.target.value })}
                className="w-full min-h-[46px] px-3 rounded-2xl bg-white border border-soft-outline text-sm font-semibold text-ink-primary"
              >
                {BRANCHES.map((b) => (
                  <option key={b} value={b}>
                    {b}
                  </option>
                ))}
              </select>
            </label>

            <div className="space-y-1.5">
              <span className="text-xs font-bold text-ink-secondary">Section</span>
              <div className="grid grid-cols-3 gap-2">
                {SECTIONS.map((sec) => (
                  <button
                    key={sec}
                    type="button"
                    onClick={() => setProfile({ ...profile, section: sec })}
                    className={`min-h-[44px] rounded-2xl text-sm font-bold border transition ${
                      profile.section === sec
                        ? 'bg-butter-yellow text-ink-amber border-butter-yellow'
                        : 'bg-white text-ink-secondary border-soft-outline'
                    }`}
                  >
                    Sec {sec}
                  </button>
                ))}
              </div>
            </div>

            <div className="space-y-1.5">
              <span className="text-xs font-bold text-ink-secondary">Living Status</span>
              <div className="grid grid-cols-2 gap-2">
                {['Day Scholar', 'Hosteler'].map((h) => (
                  <button
                    key={h}
                    type="button"
                    onClick={() => setProfile({ ...profile, housing: h })}
                    className={`min-h-[44px] rounded-2xl text-sm font-bold border transition ${
                      profile.housing === h
                        ? 'bg-pastel-mint text-ink-mint border-poppy-mint/40'
                        : 'bg-white text-ink-secondary border-soft-outline'
                    }`}
                  >
                    {h}
                  </button>
                ))}
              </div>
            </div>

            <button
              type="button"
              onClick={onClose}
              className="w-full min-h-[48px] rounded-2xl bg-poppy-indigo text-white font-bold text-sm hover:brightness-95"
            >
              Save &amp; Apply
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
