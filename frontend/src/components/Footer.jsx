import React from 'react';

export default function Footer({ collegeName }) {
  return (
    <footer className="border-t border-navy-800/10 bg-navy-950 text-skyaccent-100/70">
      <div className="mx-auto flex max-w-7xl flex-col items-center justify-between gap-2 px-4 py-6 text-center text-xs sm:flex-row sm:px-6 sm:text-left">
        <p>
          <span className="font-semibold text-gold-300">Ramanujan Birthday Mathematics Quiz 2026</span>
          {' '}• Set A • {collegeName || 'Department of Mathematics & Engineering'}
        </p>
        <p className="text-skyaccent-200/60">
          Commemorating Srinivasa Ramanujan (22 Dec 1887 – 26 Apr 1920) • Taxicab Number 1729
        </p>
      </div>
    </footer>
  );
}
