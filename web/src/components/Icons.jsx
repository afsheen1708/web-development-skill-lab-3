import React from 'react';

export function CuteBotIcon({ className = 'w-7 h-7' }) {
  return (
    <svg viewBox="0 0 40 40" className={className} fill="none" aria-hidden="true">
      <line x1="20" y1="4" x2="20" y2="10" stroke="#5E5CE6" strokeWidth="3" strokeLinecap="round" />
      <circle cx="20" cy="4.5" r="3" fill="#FFC845" />
      <rect x="6" y="10" width="28" height="24" rx="10" fill="#5E5CE6" />
      <rect x="10" y="14" width="20" height="14" rx="6" fill="#E7E5FF" />
      <circle cx="15.5" cy="21" r="2.3" fill="#1E1B3A" />
      <circle cx="24.5" cy="21" r="2.3" fill="#1E1B3A" />
      <circle cx="12.5" cy="24" r="1.7" fill="#FF9B9B" opacity="0.8" />
      <circle cx="27.5" cy="24" r="1.7" fill="#FF9B9B" opacity="0.8" />
      <path d="M17 24.5C18.2 26 21.8 26 23 24.5" stroke="#1E1B3A" strokeWidth="2" strokeLinecap="round" />
    </svg>
  );
}

export function CuteMapPinIcon({ className = 'w-6 h-6' }) {
  return (
    <svg viewBox="0 0 36 36" className={className} fill="none" aria-hidden="true">
      <path
        d="M18 3C11.4 3 6 8.3 6 14.9C6 23.2 18 33 18 33C18 33 30 23.2 30 14.9C30 8.3 24.6 3 18 3Z"
        fill="#FF6B6B"
      />
      <circle cx="18" cy="14.5" r="6" fill="#FFF9F2" />
      <circle cx="18" cy="14.5" r="2.7" fill="#FFC845" />
    </svg>
  );
}

export function CuteSafetyHeartIcon({ className = 'w-6 h-6' }) {
  return (
    <svg viewBox="0 0 36 36" className={className} fill="none" aria-hidden="true">
      <path
        d="M18 31C18 31 6 23.2 6 13.7C6 9.4 9.3 6 13.3 6C15.7 6 17.2 7.2 18 8.7C18.8 7.2 20.3 6 22.7 6C26.7 6 30 9.4 30 13.7C30 23.2 18 31 18 31Z"
        fill="#0FA974"
      />
      <rect x="16" y="12.5" width="4" height="10" rx="2" fill="#D9FAEC" />
      <rect x="13" y="15.5" width="10" height="4" rx="2" fill="#D9FAEC" />
    </svg>
  );
}

export function CuteGuideIcon({ className = 'w-6 h-6' }) {
  return (
    <svg viewBox="0 0 36 36" className={className} fill="none" aria-hidden="true">
      <rect x="6" y="5" width="24" height="26" rx="6" fill="#FFC845" />
      <rect x="11" y="11" width="14" height="3" rx="1.5" fill="#422D00" opacity="0.85" />
      <rect x="11" y="17" width="10" height="3" rx="1.5" fill="#422D00" opacity="0.65" />
      <rect x="11" y="23" width="12" height="3" rx="1.5" fill="#422D00" opacity="0.5" />
    </svg>
  );
}

export function CuteStarIcon({ className = 'w-6 h-6' }) {
  return (
    <svg viewBox="0 0 36 36" className={className} fill="none" aria-hidden="true">
      <path
        d="M18 4L22.1 12.6L31.5 13.8L24.6 20.3L26.3 29.6L18 25L9.7 29.6L11.4 20.3L4.5 13.8L13.9 12.6L18 4Z"
        fill="#F45B9E"
        stroke="#4A102B"
        strokeWidth="1.2"
        strokeLinejoin="round"
      />
      <circle cx="15" cy="18" r="1.4" fill="#FFF9F2" />
      <circle cx="21" cy="18" r="1.4" fill="#FFF9F2" />
    </svg>
  );
}

export function BouncingPastelDots() {
  return (
    <div className="flex items-center gap-1.5 px-2 py-1" role="status" aria-label="CampusBuddy is typing">
      <span className="h-2.5 w-2.5 rounded-full bg-poppy-indigo dot-bounce-1" />
      <span className="h-2.5 w-2.5 rounded-full bg-poppy-coral dot-bounce-2" />
      <span className="h-2.5 w-2.5 rounded-full bg-butter-yellow dot-bounce-3" />
    </div>
  );
}
