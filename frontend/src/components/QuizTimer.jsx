import React from 'react';
import { Clock } from 'lucide-react';

export default function QuizTimer({ secondsLeft }) {
  const safe = Math.max(0, Math.floor(secondsLeft));
  const mins = String(Math.floor(safe / 60)).padStart(2, '0');
  const secs = String(safe % 60).padStart(2, '0');
  const isUrgent = safe <= 120;
  const isCritical = safe <= 30;

  return (
    <div
      className={`inline-flex items-center gap-2 rounded-xl border px-3.5 py-2 font-mono text-sm font-bold tracking-wider transition sm:text-base ${
        isCritical
          ? 'animate-pulse border-red-400 bg-red-600 text-white'
          : isUrgent
          ? 'border-amber-400 bg-amber-500/20 text-amber-200'
          : 'border-gold-400/50 bg-navy-800 text-gold-300'
      }`}
      aria-label={`Time remaining: ${mins} minutes ${secs} seconds`}
    >
      <Clock className="h-4 w-4" />
      <span>
        {mins}:{secs}
      </span>
    </div>
  );
}
