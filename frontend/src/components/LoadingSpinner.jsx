import React from 'react';

export default function LoadingSpinner({ label = 'Loading...' }) {
  return (
    <div className="flex flex-col items-center justify-center gap-3 py-16 text-navy-800">
      <div className="h-10 w-10 animate-spin rounded-full border-4 border-skyaccent-100 border-t-gold-500" />
      <p className="text-sm font-medium text-navy-700">{label}</p>
    </div>
  );
}
