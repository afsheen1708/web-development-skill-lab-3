import React, { useEffect, useRef, useState } from 'react';
import { Send, LifeBuoy, Trash2, Sparkles, Mail, MessageCircle } from 'lucide-react';
import { BouncingPastelDots, CuteBotIcon } from './Icons';
import { QUICK_REPLIES, generateCampusReply } from '../utils/botEngine';

function renderFormattedText(text) {
  return text.split('\n').map((line, lineIdx) => {
    const parts = line.split(/(\*\*[^*]+\*\*)/g);
    return (
      <p key={lineIdx} className={lineIdx > 0 ? 'mt-1.5' : ''}>
        {parts.map((part, i) => {
          if (part.startsWith('**') && part.endsWith('**')) {
            return (
              <strong key={i} className="font-bold">
                {part.slice(2, -2)}
              </strong>
            );
          }
          return <React.Fragment key={i}>{part}</React.Fragment>;
        })}
      </p>
    );
  });
}

const SUPPORT_EMAIL = import.meta.env.VITE_SUPPORT_EMAIL || 'helpdesk@campus.edu';
const SUPPORT_WHATSAPP = import.meta.env.VITE_SUPPORT_WHATSAPP || '9118001029911';

export default function ChatTab({ profile, messages, setMessages, onEscalateQuery, onOpenProfile }) {
  const [input, setInput] = useState('');
  const [isTyping, setIsTyping] = useState(false);
  const [inputError, setInputError] = useState('');
  const [escalatedNote, setEscalatedNote] = useState('');
  const bottomRef = useRef(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, isTyping]);

  function sendMessage(rawText) {
    const text = rawText.trim();
    if (!text) {
      setInputError('Please enter a question first.');
      return;
    }
    if (text.length > 300) {
      setInputError('Please keep your question under 300 characters.');
      return;
    }
    setInputError('');
    setInput('');
    setEscalatedNote('');

    const userMsg = {
      id: `u_${Date.now()}`,
      sender: 'user',
      text,
      time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
    };

    setMessages((prev) => [...prev, userMsg]);
    setIsTyping(true);

    setTimeout(() => {
      const reply = generateCampusReply(text, profile);
      const botMsg = {
        id: `b_${Date.now()}`,
        sender: 'bot',
        text: reply.text,
        tag: reply.tag,
        needsEscalation: reply.needsEscalation,
        originalQuery: text,
        time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
      };
      setMessages((prev) => [...prev, botMsg]);
      setIsTyping(false);
    }, 450);
  }

  function handleEscalate(queryText) {
    onEscalateQuery(queryText);
    setEscalatedNote(`Ticket logged for a senior mentor: "${queryText}"`);
  }

  return (
    <div className="flex flex-col h-[calc(100vh-148px)] md:h-[calc(100vh-108px)] max-w-3xl mx-auto">
      {/* Context Banner */}
      <div className="flex flex-wrap items-center justify-between gap-2 mb-3 p-3 rounded-3xl bg-white border border-soft-outline">
        <div className="flex items-center gap-2.5">
          <CuteBotIcon className="w-8 h-8" />
          <div>
            <div className="flex items-center gap-1.5">
              <span className="font-display font-bold text-ink-primary">CampusBuddy Bot</span>
              <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[11px] font-bold bg-pastel-mint text-ink-mint">
                24/7
              </span>
            </div>
            <p className="text-xs text-ink-secondary">
              Tailored for <strong>{profile.branch}</strong> • Sec <strong>{profile.section}</strong> •{' '}
              <strong>{profile.housing}</strong>
            </p>
          </div>
        </div>
        <div className="flex items-center gap-1.5">
          <button
            type="button"
            onClick={onOpenProfile}
            className="min-h-[40px] px-3 rounded-2xl bg-pastel-lavender text-ink-primary text-xs font-semibold hover:brightness-95 transition"
          >
            Edit Context
          </button>
          <button
            type="button"
            onClick={() => setMessages(messages.slice(0, 1))}
            title="Reset chat"
            aria-label="Reset chat"
            className="min-h-[40px] min-w-[40px] flex items-center justify-center rounded-2xl bg-blush text-ink-coral hover:brightness-95 transition"
          >
            <Trash2 className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* Messages */}
      <div className="flex-1 overflow-y-auto space-y-3 pr-1 pb-2">
        {messages.map((msg) => {
          const isUser = msg.sender === 'user';
          return (
            <div
              key={msg.id}
              className={`flex ${isUser ? 'justify-end' : 'justify-start'} animate-pop-in`}
            >
              <div
                className={`max-w-[88%] sm:max-w-[78%] rounded-3xl px-4 py-3 text-sm leading-relaxed border ${
                  isUser
                    ? 'bg-poppy-indigo text-white border-poppy-indigo rounded-br-lg'
                    : 'bg-white text-ink-primary border-soft-outline rounded-bl-lg shadow-sm'
                }`}
              >
                {!isUser && msg.tag && (
                  <span className="inline-flex items-center gap-1 mb-1.5 px-2 py-0.5 rounded-full text-[11px] font-bold bg-pastel-butter text-ink-amber">
                    <Sparkles className="w-3 h-3" />
                    {msg.tag}
                  </span>
                )}
                <div>{renderFormattedText(msg.text)}</div>
                {msg.needsEscalation && (
                  <div className="mt-3 pt-2.5 border-t border-soft-outline flex flex-wrap gap-2">
                    <button
                      type="button"
                      onClick={() => handleEscalate(msg.originalQuery)}
                      className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-butter-yellow text-ink-amber text-xs font-bold hover:brightness-95"
                    >
                      <LifeBuoy className="w-3.5 h-3.5" />
                      Escalate to Mentor
                    </button>
                    <a
                      href={`https://wa.me/${SUPPORT_WHATSAPP}?text=${encodeURIComponent(`CampusBuddy Help: ${msg.originalQuery}`)}`}
                      target="_blank"
                      rel="noreferrer"
                      className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-pastel-mint text-ink-mint text-xs font-bold hover:brightness-95"
                    >
                      <MessageCircle className="w-3.5 h-3.5" />
                      WhatsApp
                    </a>
                    <a
                      href={`mailto:${SUPPORT_EMAIL}?subject=${encodeURIComponent('Freshers Help Ticket')}&body=${encodeURIComponent(msg.originalQuery)}`}
                      className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-pastel-sky text-ink-sky text-xs font-bold hover:brightness-95"
                    >
                      <Mail className="w-3.5 h-3.5" />
                      Email Desk
                    </a>
                  </div>
                )}
                <div className={`mt-1 text-[10px] ${isUser ? 'text-white/75 text-right' : 'text-ink-secondary'}`}>
                  {msg.time}
                </div>
              </div>
            </div>
          );
        })}

        {isTyping && (
          <div className="flex justify-start animate-pop-in">
            <div className="bg-white border border-soft-outline rounded-3xl rounded-bl-lg px-4 py-2.5 shadow-sm">
              <BouncingPastelDots />
            </div>
          </div>
        )}

        {escalatedNote && (
          <div className="mx-auto max-w-md text-center px-3 py-2 rounded-2xl bg-pastel-mint text-ink-mint text-xs font-semibold animate-pop-in">
            {escalatedNote} (View in Community → Escalations)
          </div>
        )}
        <div ref={bottomRef} />
      </div>

      {/* Quick Reply Chips */}
      <div className="flex gap-2 overflow-x-auto no-scrollbar py-2">
        {QUICK_REPLIES.map((chip) => (
          <button
            key={chip.id}
            type="button"
            onClick={() => sendMessage(chip.prompt)}
            className="shrink-0 min-h-[42px] px-3.5 py-2 rounded-full bg-pastel-butter text-ink-amber border border-butter-yellow/60 text-xs font-bold hover:bg-butter-yellow transition active:scale-95"
          >
            {chip.label}
          </button>
        ))}
      </div>

      {/* Input Bar */}
      <form
        onSubmit={(e) => {
          e.preventDefault();
          sendMessage(input);
        }}
        className="space-y-1"
      >
        <div className="flex items-center gap-2 bg-white border border-soft-outline rounded-3xl p-1.5 shadow-sm">
          <input
            type="text"
            value={input}
            onChange={(e) => {
              setInput(e.target.value);
              if (inputError) setInputError('');
            }}
            maxLength={300}
            placeholder="Ask about CS-304, Wi-Fi, grading, canteen..."
            aria-label="Ask CampusBuddy"
            className="flex-1 bg-transparent px-3 py-2.5 text-sm text-ink-primary placeholder:text-ink-secondary/70 focus:outline-none"
          />
          <button
            type="submit"
            aria-label="Send message"
            className="min-h-[46px] min-w-[46px] flex items-center justify-center rounded-2xl bg-butter-yellow text-ink-amber font-bold hover:brightness-95 transition active:scale-95"
          >
            <Send className="w-5 h-5" />
          </button>
        </div>
        {inputError && <p className="text-xs text-poppy-coral px-3 font-medium">{inputError}</p>}
      </form>
    </div>
  );
}
