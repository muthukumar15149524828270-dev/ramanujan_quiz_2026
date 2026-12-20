import React from 'react';
import { Link } from 'react-router-dom';
import { ShieldCheck } from 'lucide-react';

export default function BrandHeader({ collegeName, eventDate, showAdminLink = true, compact = false }) {
  return (
    <header className="sticky top-0 z-30 border-b border-gold-500/30 bg-navy-900/95 backdrop-blur text-white">
      <div className="mx-auto flex max-w-7xl items-center justify-between gap-4 px-4 py-3 sm:px-6">
        <Link to="/" className="flex items-center gap-3 min-w-0">
          <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl border border-gold-400/60 bg-navy-800 font-display text-xl font-bold text-gold-300 shadow-inner">
            π
          </div>
          <div className="min-w-0">
            <p className="truncate font-display text-sm font-bold tracking-wide text-gold-300 sm:text-base">
              {collegeName || 'Department of Mathematics & Engineering'}
            </p>
            {!compact && (
              <p className="truncate text-xs text-skyaccent-100/80">
                National Mathematics Day Celebration • {eventDate || '22 December 2026'}
              </p>
            )}
          </div>
        </Link>

        {showAdminLink && (
          <Link
            to="/admin/login"
            className="inline-flex shrink-0 items-center gap-1.5 rounded-lg border border-skyaccent-200/25 bg-navy-800 px-3 py-1.5 text-xs font-medium text-skyaccent-100 transition hover:border-gold-400/60 hover:text-gold-300"
          >
            <ShieldCheck className="h-3.5 w-3.5" />
            <span>Admin Portal</span>
          </Link>
        )}
      </div>
    </header>
  );
}
