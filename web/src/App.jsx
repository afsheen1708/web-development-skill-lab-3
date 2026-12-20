import React, { useEffect, useState } from 'react';
import { ShieldAlert, UserCircle2, Home } from 'lucide-react';
import WelcomeView from './components/WelcomeView';
import ChatTab from './components/ChatTab';
import ExploreTab from './components/ExploreTab';
import GuideTab from './components/GuideTab';
import CommunityTab from './components/CommunityTab';
import SafetyProfileModal from './components/SafetyProfileModal';
import {
  CuteBotIcon,
  CuteGuideIcon,
  CuteMapPinIcon,
  CuteStarIcon,
} from './components/Icons';
import { DEFAULT_LOST_FOUND } from './data/campusData';

const STORAGE_KEY = 'campusbuddy_web_state_v1';

const INITIAL_PROFILE = {
  branch: 'CSE',
  section: 'A',
  housing: 'Day Scholar',
};

const INITIAL_MESSAGES = [
  {
    id: 'welcome_1',
    sender: 'bot',
    tag: 'Welcome',
    text: "Hey Fresher! 👋 I'm **CampusBuddy**. Tap a quick-reply chip below for **Today's Timetable**, **Canteen Menu**, **Bus Timings**, or **Exam Cell** — or ask me about any room code like **CS-304**!",
    time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
  },
];

const NAV_ITEMS = [
  { id: 'chat', label: 'Chat', icon: CuteBotIcon },
  { id: 'explore', label: 'Explore', icon: CuteMapPinIcon },
  { id: 'guide', label: 'Guide', icon: CuteGuideIcon },
  { id: 'community', label: 'Community', icon: CuteStarIcon },
];

function loadSavedState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return null;
    return JSON.parse(raw);
  } catch {
    return null;
  }
}

export default function App() {
  const saved = loadSavedState();
  const [entered, setEntered] = useState(false);
  const [activeTab, setActiveTab] = useState('chat');
  const [modalMode, setModalMode] = useState(null);
  const [profile, setProfile] = useState(saved?.profile || INITIAL_PROFILE);
  const [checkedIds, setCheckedIds] = useState(saved?.checkedIds || []);
  const [joinedClubs, setJoinedClubs] = useState(saved?.joinedClubs || []);
  const [lostFound, setLostFound] = useState(saved?.lostFound || DEFAULT_LOST_FOUND);
  const [escalations, setEscalations] = useState(saved?.escalations || []);
  const [messages, setMessages] = useState(INITIAL_MESSAGES);

  useEffect(() => {
    try {
      localStorage.setItem(
        STORAGE_KEY,
        JSON.stringify({ profile, checkedIds, joinedClubs, lostFound, escalations })
      );
    } catch {
      // Ignore storage quota errors safely
    }
  }, [profile, checkedIds, joinedClubs, lostFound, escalations]);

  function handleQuickJump(target) {
    setEntered(true);
    if (target === 'sos') {
      setModalMode('sos');
    } else {
      setActiveTab(target);
    }
  }

  function handleToggleCheck(id) {
    setCheckedIds((prev) =>
      prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id]
    );
  }

  function handleToggleClub(id) {
    setJoinedClubs((prev) =>
      prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id]
    );
  }

  function handleAddLostFound(entry) {
    setLostFound((prev) => [entry, ...prev]);
  }

  function handleEscalateQuery(query) {
    setEscalations((prev) => [
      {
        id: `esc_${Date.now()}`,
        query,
        branch: profile.branch,
        section: profile.section,
        housing: profile.housing,
        time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
      },
      ...prev,
    ]);
  }

  if (!entered) {
    return (
      <>
        <WelcomeView onEnterApp={() => setEntered(true)} onQuickJump={handleQuickJump} />
        <SafetyProfileModal
          mode={modalMode}
          onClose={() => setModalMode(null)}
          profile={profile}
          setProfile={setProfile}
        />
      </>
    );
  }

  return (
    <div className="min-h-screen bg-cream flex flex-col md:flex-row">
      {/* Desktop Navigation Rail */}
      <aside className="hidden md:flex md:flex-col md:w-24 lg:w-60 shrink-0 bg-white border-r border-soft-outline p-3 lg:p-4 justify-between">
        <div className="space-y-6">
          <button
            type="button"
            onClick={() => setEntered(false)}
            className="flex items-center gap-2.5 px-2 py-1 rounded-2xl hover:bg-lavender transition w-full"
          >
            <CuteBotIcon className="w-9 h-9 shrink-0" />
            <div className="hidden lg:block text-left">
              <div className="font-display font-bold text-ink-primary leading-tight">CampusBuddy</div>
              <div className="text-[11px] font-semibold text-ink-secondary">Freshers’ Web Guide</div>
            </div>
          </button>

          <nav className="space-y-2" aria-label="Main navigation">
            {NAV_ITEMS.map(({ id, label, icon: Icon }) => {
              const active = activeTab === id;
              return (
                <button
                  key={id}
                  type="button"
                  onClick={() => setActiveTab(id)}
                  className={`w-full min-h-[48px] flex flex-col lg:flex-row items-center justify-center lg:justify-start gap-1 lg:gap-3 px-3 py-2.5 rounded-2xl font-bold text-xs lg:text-sm transition ${
                    active
                      ? 'bg-pastel-butter text-ink-amber shadow-sm border border-butter-yellow/60'
                      : 'text-ink-secondary hover:bg-lavender'
                  }`}
                >
                  <Icon className="w-6 h-6 shrink-0" />
                  <span>{label}</span>
                </button>
              );
            })}
          </nav>
        </div>

        <button
          type="button"
          onClick={() => setModalMode('sos')}
          className="w-full min-h-[48px] flex items-center justify-center gap-2 px-3 rounded-2xl bg-pastel-peach text-ink-coral font-extrabold text-xs lg:text-sm hover:brightness-95 transition"
        >
          <ShieldAlert className="w-5 h-5 text-poppy-coral shrink-0" />
          <span className="hidden lg:inline">Emergency SOS</span>
        </button>
      </aside>

      {/* Main Content Area */}
      <div className="flex-1 flex flex-col min-w-0">
        {/* Top Bar */}
        <header className="sticky top-0 z-30 bg-cream/90 backdrop-blur-md border-b border-soft-outline px-4 py-2.5 flex items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() => setEntered(false)}
              aria-label="Back to welcome screen"
              className="md:hidden min-h-[44px] min-w-[44px] flex items-center justify-center rounded-2xl bg-white border border-soft-outline text-ink-primary"
            >
              <Home className="w-4 h-4" />
            </button>
            <div>
              <h1 className="text-lg font-bold text-ink-primary leading-tight">
                {NAV_ITEMS.find((n) => n.id === activeTab)?.label}
              </h1>
              <p className="text-[11px] font-semibold text-ink-secondary">
                {profile.branch} • Sec {profile.section} • {profile.housing}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() => setModalMode('profile')}
              className="min-h-[44px] inline-flex items-center gap-1.5 px-3 rounded-2xl bg-white border border-soft-outline text-xs font-bold text-ink-primary hover:bg-lavender transition"
            >
              <UserCircle2 className="w-4 h-4 text-poppy-indigo" />
              <span className="hidden sm:inline">Profile</span>
            </button>
            <button
              type="button"
              onClick={() => setModalMode('sos')}
              className="min-h-[44px] inline-flex items-center gap-1.5 px-3 rounded-2xl bg-poppy-coral text-white text-xs font-extrabold hover:brightness-95 transition"
            >
              <ShieldAlert className="w-4 h-4" />
              <span>SOS</span>
            </button>
          </div>
        </header>

        <main className="flex-1 p-4 pb-24 md:pb-6 overflow-y-auto">
          {activeTab === 'chat' && (
            <ChatTab
              profile={profile}
              messages={messages}
              setMessages={setMessages}
              onEscalateQuery={handleEscalateQuery}
              onOpenProfile={() => setModalMode('profile')}
            />
          )}
          {activeTab === 'explore' && <ExploreTab />}
          {activeTab === 'guide' && (
            <GuideTab
              profile={profile}
              checkedIds={checkedIds}
              onToggleCheck={handleToggleCheck}
            />
          )}
          {activeTab === 'community' && (
            <CommunityTab
              joinedClubs={joinedClubs}
              onToggleClub={handleToggleClub}
              lostFound={lostFound}
              onAddLostFound={handleAddLostFound}
              escalations={escalations}
            />
          )}
        </main>
      </div>

      {/* Mobile Bottom Navigation Bar */}
      <nav
        className="md:hidden fixed bottom-0 inset-x-0 z-30 bg-white/95 backdrop-blur-md border-t border-soft-outline px-2 py-1.5 grid grid-cols-4 gap-1"
        aria-label="Mobile navigation"
      >
        {NAV_ITEMS.map(({ id, label, icon: Icon }) => {
          const active = activeTab === id;
          return (
            <button
              key={id}
              type="button"
              onClick={() => setActiveTab(id)}
              className={`min-h-[54px] flex flex-col items-center justify-center gap-0.5 rounded-2xl text-[11px] font-bold transition ${
                active ? 'bg-pastel-butter text-ink-amber' : 'text-ink-secondary'
              }`}
            >
              <Icon className="w-6 h-6" />
              <span>{label}</span>
            </button>
          );
        })}
      </nav>

      <SafetyProfileModal
        mode={modalMode}
        onClose={() => setModalMode(null)}
        profile={profile}
        setProfile={setProfile}
      />
    </div>
  );
}
