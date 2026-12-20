import React, { useMemo, useState } from 'react';
import { CheckCircle2, Circle, Search, Calendar, Bus, Utensils, BookOpen, GraduationCap } from 'lucide-react';
import {
  ACADEMIC_CALENDAR,
  BUS_ROUTES,
  CHECKLIST_TEMPLATES,
  FACULTY_DIRECTORY,
  FIRST_DAY_ESSENTIALS,
  MEAL_MENUS,
  ORIENTATION_SCHEDULE,
  findNextClassIndex,
  getTimetableFor,
} from '../data/campusData';

export default function GuideTab({ profile, checkedIds, onToggleCheck }) {
  const [section, setSection] = useState('checklist');
  const [acadTab, setAcadTab] = useState('timetable');
  const [facultyQuery, setFacultyQuery] = useState('');

  const isHosteler = profile.housing === 'Hosteler';

  const visibleChecklist = useMemo(
    () =>
      CHECKLIST_TEMPLATES.filter((item) => {
        if (item.hostelerOnly && !isHosteler) return false;
        if (item.dayScholarOnly && isHosteler) return false;
        return true;
      }),
    [isHosteler]
  );

  const completedCount = visibleChecklist.filter((i) => checkedIds.includes(i.id)).length;
  const pct = visibleChecklist.length ? Math.round((completedCount / visibleChecklist.length) * 100) : 0;

  const timetable = useMemo(
    () => getTimetableFor(profile.branch, profile.section),
    [profile.branch, profile.section]
  );
  const nextClassIdx = useMemo(() => findNextClassIndex(timetable), [timetable]);

  const filteredFaculty = useMemo(() => {
    const q = facultyQuery.trim().toLowerCase();
    if (!q) return FACULTY_DIRECTORY;
    return FACULTY_DIRECTORY.filter(
      (f) =>
        f.name.toLowerCase().includes(q) ||
        f.dept.toLowerCase().includes(q) ||
        f.role.toLowerCase().includes(q) ||
        f.cabin.toLowerCase().includes(q)
    );
  }, [facultyQuery]);

  return (
    <div className="max-w-4xl mx-auto space-y-4">
      <div className="flex flex-wrap gap-2 bg-white border border-soft-outline p-1.5 rounded-3xl">
        {[
          { id: 'checklist', label: 'Checklist', icon: CheckCircle2 },
          { id: 'orientation', label: 'Orientation', icon: Calendar },
          { id: 'essentials', label: 'Essentials', icon: BookOpen },
          { id: 'academics', label: 'Academics & Daily', icon: GraduationCap },
        ].map(({ id, label, icon: Icon }) => (
          <button
            key={id}
            type="button"
            onClick={() => setSection(id)}
            className={`flex-1 min-w-[110px] min-h-[44px] flex items-center justify-center gap-1.5 px-3 rounded-2xl text-xs sm:text-sm font-bold transition ${
              section === id
                ? 'bg-butter-yellow text-ink-amber shadow-sm'
                : 'text-ink-secondary hover:bg-lavender'
            }`}
          >
            <Icon className="w-4 h-4 shrink-0" />
            <span>{label}</span>
          </button>
        ))}
      </div>

      {section === 'checklist' && (
        <div className="space-y-4 animate-pop-in">
          <div className="bg-white border border-soft-outline rounded-4xl p-5 space-y-3">
            <div className="flex items-center justify-between gap-2">
              <div>
                <h2 className="text-lg font-bold text-ink-primary">Fresher Onboarding Checklist</h2>
                <p className="text-xs text-ink-secondary">
                  Filtered for <strong>{profile.housing}</strong> • Saved automatically on this device
                </p>
              </div>
              <span className="px-3 py-1 rounded-full bg-pastel-mint text-ink-mint text-sm font-extrabold">
                {pct}%
              </span>
            </div>
            <div className="w-full h-3 rounded-full bg-lavender overflow-hidden">
              <div
                className="h-full rounded-full bg-poppy-mint transition-all duration-300"
                style={{ width: `${pct}%` }}
              />
            </div>
          </div>

          <div className="space-y-2.5">
            {visibleChecklist.map((item) => {
              const done = checkedIds.includes(item.id);
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => onToggleCheck(item.id)}
                  className={`w-full text-left flex items-start gap-3 p-4 rounded-3xl border transition ${
                    done
                      ? 'bg-pastel-mint/45 border-poppy-mint/40'
                      : 'bg-white border-soft-outline hover:border-poppy-indigo/40'
                  }`}
                >
                  {done ? (
                    <CheckCircle2 className="w-6 h-6 text-poppy-mint shrink-0 mt-0.5" />
                  ) : (
                    <Circle className="w-6 h-6 text-ink-secondary/60 shrink-0 mt-0.5" />
                  )}
                  <div className="flex-1 min-w-0">
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <span
                        className={`font-bold text-sm ${
                          done ? 'line-through text-ink-mint' : 'text-ink-primary'
                        }`}
                      >
                        {item.title}
                      </span>
                      <span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-pastel-butter text-ink-amber">
                        {item.category}
                      </span>
                    </div>
                    <p className="text-xs text-ink-secondary mt-0.5">{item.detail}</p>
                    <p className="text-[11px] font-semibold text-poppy-indigo mt-1">📍 {item.spot}</p>
                  </div>
                </button>
              );
            })}
          </div>
        </div>
      )}

      {section === 'orientation' && (
        <div className="space-y-3 animate-pop-in">
          {ORIENTATION_SCHEDULE.map((s) => (
            <div
              key={`${s.day}-${s.time}`}
              className="bg-white border border-soft-outline rounded-3xl p-4 space-y-1.5"
            >
              <div className="flex flex-wrap items-center justify-between gap-2">
                <span className="px-2.5 py-0.5 rounded-full bg-pastel-lavender text-ink-primary text-xs font-bold">
                  {s.day}
                </span>
                <span className="text-xs font-bold text-poppy-coral">{s.time}</span>
              </div>
              <h3 className="font-bold text-ink-primary">{s.title}</h3>
              <p className="text-xs text-ink-secondary">
                <strong>{s.speaker}</strong> • 📍 {s.venue}
              </p>
              <p className="text-xs bg-pastel-butter/60 text-ink-amber rounded-2xl px-3 py-1.5">
                Tip: {s.tip}
              </p>
            </div>
          ))}
        </div>
      )}

      {section === 'essentials' && (
        <div className="space-y-3 animate-pop-in">
          {FIRST_DAY_ESSENTIALS.map((topic) => (
            <div
              key={topic.id}
              className="bg-white border border-soft-outline rounded-3xl p-5 space-y-2.5"
            >
              <div className="flex flex-wrap items-center justify-between gap-2">
                <h3 className="text-lg font-bold text-ink-primary">{topic.title}</h3>
                <span className="px-2.5 py-1 rounded-full bg-pastel-sky text-ink-sky text-xs font-bold">
                  {topic.badge}
                </span>
              </div>
              <p className="text-sm text-ink-secondary">{topic.summary}</p>
              <ul className="space-y-1.5 text-xs text-ink-primary">
                {topic.bullets.map((b) => (
                  <li key={b} className="px-3 py-2 rounded-2xl bg-cream border border-soft-outline">
                    • {b}
                  </li>
                ))}
              </ul>
            </div>
          ))}
        </div>
      )}

      {section === 'academics' && (
        <div className="space-y-4 animate-pop-in">
          <div className="flex gap-2 overflow-x-auto no-scrollbar">
            {[
              { id: 'timetable', label: 'Timetable' },
              { id: 'faculty', label: 'Faculty' },
              { id: 'bus', label: 'Bus & Transport' },
              { id: 'menu', label: 'Canteen & Mess' },
              { id: 'calendar', label: 'Calendar' },
            ].map((t) => (
              <button
                key={t.id}
                type="button"
                onClick={() => setAcadTab(t.id)}
                className={`shrink-0 min-h-[40px] px-4 rounded-full text-xs font-bold transition ${
                  acadTab === t.id
                    ? 'bg-poppy-indigo text-white'
                    : 'bg-white border border-soft-outline text-ink-secondary hover:bg-pastel-lavender'
                }`}
              >
                {t.label}
              </button>
            ))}
          </div>

          {acadTab === 'timetable' && (
            <div className="space-y-2.5">
              <p className="text-xs font-semibold text-ink-secondary px-1">
                Showing <strong>{profile.branch} • Section {profile.section}</strong> (next class highlighted)
              </p>
              {timetable.map((slot, idx) => {
                const isNext = idx === nextClassIdx;
                return (
                  <div
                    key={slot.time}
                    className={`flex items-center justify-between gap-3 p-4 rounded-3xl border ${
                      isNext
                        ? 'bg-pastel-butter/75 border-butter-yellow shadow-sm'
                        : 'bg-white border-soft-outline'
                    }`}
                  >
                    <div className="space-y-0.5">
                      <div className="flex items-center gap-2">
                        <span className="text-xs font-bold text-poppy-indigo">{slot.time}</span>
                        {isNext && (
                          <span className="px-2 py-0.5 rounded-full bg-butter-yellow text-ink-amber text-[10px] font-extrabold">
                            NEXT UP
                          </span>
                        )}
                      </div>
                      <h3 className="font-bold text-ink-primary text-sm">{slot.subject}</h3>
                      <p className="text-xs text-ink-secondary">
                        {slot.faculty} • 📍 {slot.room}
                      </p>
                    </div>
                    <span className="shrink-0 px-2.5 py-1 rounded-full bg-lavender text-ink-primary text-[11px] font-bold">
                      {slot.type}
                    </span>
                  </div>
                );
              })}
            </div>
          )}

          {acadTab === 'faculty' && (
            <div className="space-y-3">
              <div className="flex items-center gap-2 bg-white border border-soft-outline rounded-3xl px-4 py-2">
                <Search className="w-4 h-4 text-ink-secondary" />
                <input
                  type="text"
                  value={facultyQuery}
                  onChange={(e) => setFacultyQuery(e.target.value)}
                  placeholder="Search faculty by name, dept, or cabin..."
                  className="flex-1 bg-transparent py-1 text-sm focus:outline-none"
                />
              </div>
              <div className="grid sm:grid-cols-2 gap-3">
                {filteredFaculty.map((f) => (
                  <div key={f.id} className="bg-white border border-soft-outline rounded-3xl p-4 space-y-1">
                    <div className="flex justify-between items-start gap-2">
                      <h3 className="font-bold text-ink-primary text-sm">{f.name}</h3>
                      <span className="px-2 py-0.5 rounded-full bg-pastel-lavender text-ink-primary text-[10px] font-bold">
                        {f.cabin}
                      </span>
                    </div>
                    <p className="text-xs font-semibold text-poppy-indigo">{f.role}</p>
                    <p className="text-xs text-ink-secondary">{f.hours}</p>
                    <a
                      href={`mailto:${f.email}`}
                      className="inline-block text-xs font-bold text-poppy-mint underline pt-1"
                    >
                      {f.email}
                    </a>
                  </div>
                ))}
              </div>
            </div>
          )}

          {acadTab === 'bus' && (
            <div className="space-y-3">
              {BUS_ROUTES.map((r) => (
                <div key={r.name} className="bg-white border border-soft-outline rounded-3xl p-4 space-y-2">
                  <div className="flex flex-wrap justify-between items-center gap-2">
                    <div className="flex items-center gap-2 font-bold text-ink-primary text-sm">
                      <Bus className="w-4 h-4 text-poppy-indigo" />
                      <span>{r.name}</span>
                    </div>
                    <span className="px-2.5 py-0.5 rounded-full bg-pastel-mint text-ink-mint text-[11px] font-bold">
                      {r.status}
                    </span>
                  </div>
                  <p className="text-xs text-ink-secondary">
                    {r.summary} • Morning {r.morning} / Return {r.evening}
                  </p>
                  <div className="flex flex-wrap gap-1.5">
                    {r.stops.map((s) => (
                      <span key={s} className="px-2.5 py-1 rounded-full bg-cream border border-soft-outline text-[11px] font-semibold">
                        {s}
                      </span>
                    ))}
                  </div>
                </div>
              ))}
            </div>
          )}

          {acadTab === 'menu' && (
            <div className="grid sm:grid-cols-2 gap-3">
              {MEAL_MENUS.map((m) => (
                <div key={m.meal} className="bg-white border border-soft-outline rounded-3xl p-4 space-y-2">
                  <div className="flex justify-between items-center">
                    <span className="flex items-center gap-1.5 font-bold text-ink-primary">
                      <Utensils className="w-4 h-4 text-poppy-coral" />
                      {m.meal}
                    </span>
                    <span className="text-xs font-semibold text-ink-secondary">{m.time}</span>
                  </div>
                  <div>
                    <p className="text-[11px] font-bold uppercase text-ink-amber">Starlight Canteen</p>
                    <p className="text-xs text-ink-primary">{m.canteen.join(' • ')}</p>
                  </div>
                  <div>
                    <p className="text-[11px] font-bold uppercase text-ink-mint">Hosteler Mess</p>
                    <p className="text-xs text-ink-primary">{m.mess.join(' • ')}</p>
                  </div>
                </div>
              ))}
            </div>
          )}

          {acadTab === 'calendar' && (
            <div className="space-y-2.5">
              {ACADEMIC_CALENDAR.map((ev) => (
                <div key={ev.title} className="bg-white border border-soft-outline rounded-3xl p-4 flex items-center justify-between gap-3">
                  <div>
                    <p className="text-xs font-bold text-poppy-coral">{ev.date}</p>
                    <h3 className="font-bold text-ink-primary text-sm">{ev.title}</h3>
                    <p className="text-xs text-ink-secondary">{ev.note}</p>
                  </div>
                  <span className="shrink-0 px-2.5 py-1 rounded-full bg-pastel-sky text-ink-sky text-[10px] font-extrabold">
                    {ev.type}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  );
}
