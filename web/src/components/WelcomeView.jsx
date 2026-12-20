import React from 'react';
import { Sparkles, ArrowRight } from 'lucide-react';
import { CuteBotIcon, CuteMapPinIcon, CuteSafetyHeartIcon } from './Icons';

export default function WelcomeView({ onEnterApp, onQuickJump }) {
  return (
    <div className="min-h-screen bg-gradient-to-b from-cream via-pastel-lavender/40 to-pastel-peach/40 flex items-center justify-center p-5">
      <div className="w-full max-w-xl bg-white/80 backdrop-blur-md border border-soft-outline rounded-4xl p-6 sm:p-9 shadow-[0_20px_60px_-20px_rgba(94,92,230,0.2)] text-center space-y-6 animate-pop-in">
        <div className="flex items-center justify-center gap-2.5">
          <CuteBotIcon className="w-9 h-9 animate-float-slow" />
          <span className="inline-flex items-center px-3 py-1 rounded-full text-xs font-bold tracking-wide bg-pastel-mint text-ink-mint">
            FRESHERS’ GUIDE BOT
          </span>
        </div>

        <div className="relative overflow-hidden rounded-3xl bg-gradient-to-br from-pastel-lavender via-cream to-pastel-butter p-6 border border-soft-outline">
          <div className="flex justify-center items-center gap-5 animate-float-slow">
            <div className="p-3 bg-white rounded-2xl shadow-sm rotate-[-6deg]">
              <CuteMapPinIcon className="w-10 h-10" />
            </div>
            <div className="p-4 bg-white rounded-3xl shadow-md">
              <CuteBotIcon className="w-14 h-14" />
            </div>
            <div className="p-3 bg-white rounded-2xl shadow-sm rotate-[6deg]">
              <CuteSafetyHeartIcon className="w-10 h-10" />
            </div>
          </div>
          <p className="mt-4 text-xs font-semibold uppercase tracking-widest text-ink-secondary">
            Zero setup • Offline-ready campus handbook
          </p>
        </div>

        <div className="space-y-2.5">
          <h1 className="text-3xl sm:text-4xl font-bold text-ink-primary leading-tight">
            Hey Fresher, Welcome to CampusBuddy!
          </h1>
          <p className="text-sm sm:text-base text-ink-secondary max-w-md mx-auto">
            Your friendly 24/7 campus sidekick for rooms, Wi-Fi, grading, canteens, bus routes, clubs, and instant SOS safety.
          </p>
        </div>

        <div className="grid grid-cols-3 gap-2.5">
          <button
            type="button"
            onClick={() => onQuickJump('chat')}
            className="min-h-[48px] flex items-center justify-center gap-1.5 px-2.5 py-2.5 rounded-2xl bg-pastel-lavender text-ink-primary text-xs sm:text-sm font-semibold hover:brightness-95 transition active:scale-95"
          >
            <CuteBotIcon className="w-5 h-5 shrink-0" />
            <span>AI Chat</span>
          </button>
          <button
            type="button"
            onClick={() => onQuickJump('explore')}
            className="min-h-[48px] flex items-center justify-center gap-1.5 px-2.5 py-2.5 rounded-2xl bg-pastel-peach text-ink-coral text-xs sm:text-sm font-semibold hover:brightness-95 transition active:scale-95"
          >
            <CuteMapPinIcon className="w-5 h-5 shrink-0" />
            <span>Campus Map</span>
          </button>
          <button
            type="button"
            onClick={() => onQuickJump('sos')}
            className="min-h-[48px] flex items-center justify-center gap-1.5 px-2.5 py-2.5 rounded-2xl bg-pastel-mint text-ink-mint text-xs sm:text-sm font-semibold hover:brightness-95 transition active:scale-95"
          >
            <CuteSafetyHeartIcon className="w-5 h-5 shrink-0" />
            <span>SOS Hub</span>
          </button>
        </div>

        <div className="space-y-3 pt-1">
          <button
            type="button"
            onClick={onEnterApp}
            className="w-full min-h-[54px] flex items-center justify-center gap-2.5 px-5 py-3.5 rounded-3xl bg-butter-yellow text-ink-amber font-bold text-base shadow-[0_8px_20px_-6px_rgba(255,200,69,0.75)] hover:brightness-95 transition active:scale-[0.98]"
          >
            <CuteBotIcon className="w-6 h-6" />
            <span>Browse as Guest (Open 4 Tabs)</span>
            <ArrowRight className="w-4 h-4" />
          </button>
          <div className="flex items-center justify-center gap-1.5 text-xs text-ink-secondary">
            <Sparkles className="w-3.5 h-3.5 text-poppy-indigo" />
            <span>Checklists, profile & Lost &amp; Found save automatically on your device.</span>
          </div>
        </div>
      </div>
    </div>
  );
}
