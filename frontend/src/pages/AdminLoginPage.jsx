import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { AlertCircle, ArrowLeft, Lock, ShieldCheck } from 'lucide-react';
import { api, extractErrorMessage, setAdminAuth } from '../api/client';
import BrandHeader from '../components/BrandHeader';

export default function AdminLoginPage() {
  const navigate = useNavigate();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const res = await api.post('/api/admin/auth/login', { username, password });
      setAdminAuth(res.data);
      navigate('/admin', { replace: true });
    } catch (err) {
      setError(extractErrorMessage(err, 'Invalid administrator credentials.'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex min-h-screen flex-col bg-navy-950 math-grid-bg text-white">
      <BrandHeader showAdminLink={false} />

      <main className="mx-auto flex w-full max-w-md flex-1 flex-col justify-center px-4 py-12">
        <Link
          to="/"
          className="mb-5 inline-flex w-fit items-center gap-1.5 text-sm text-skyaccent-200 hover:text-gold-300"
        >
          <ArrowLeft className="h-4 w-4" />
          Back to Quiz Homepage
        </Link>

        <div className="rounded-3xl border border-gold-400/30 bg-white p-7 text-navy-900 shadow-2xl sm:p-8">
          <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-navy-900 text-gold-300">
            <ShieldCheck className="h-6 w-6" />
          </div>
          <h1 className="mt-4 font-display text-2xl font-bold text-navy-900">
            Admin Portal Sign In
          </h1>
          <p className="mt-1 text-sm text-slate-500">
            Authorized coordinators only • Secured by Spring Security &amp; JWT
          </p>

          <form onSubmit={handleSubmit} className="mt-6 space-y-4">
            {error && (
              <div className="flex items-center gap-2 rounded-xl border border-red-200 bg-red-50 px-3.5 py-2.5 text-xs font-medium text-red-700">
                <AlertCircle className="h-4 w-4 shrink-0" />
                <span>{error}</span>
              </div>
            )}

            <div>
              <label className="mb-1 block text-xs font-bold uppercase tracking-wide text-slate-600">
                Username
              </label>
              <input
                type="text"
                required
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                autoComplete="username"
                className="w-full rounded-xl border border-slate-300 px-4 py-2.5 text-sm outline-none focus:border-navy-800 focus:ring-4 focus:ring-skyaccent-100"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-bold uppercase tracking-wide text-slate-600">
                Password
              </label>
              <input
                type="password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                autoComplete="current-password"
                className="w-full rounded-xl border border-slate-300 px-4 py-2.5 text-sm outline-none focus:border-navy-800 focus:ring-4 focus:ring-skyaccent-100"
              />
            </div>

            <button
              type="submit"
              disabled={loading}
              className="flex w-full items-center justify-center gap-2 rounded-xl bg-navy-900 px-5 py-3 text-sm font-bold text-gold-300 transition hover:bg-navy-800 disabled:opacity-60"
            >
              <Lock className="h-4 w-4" />
              <span>{loading ? 'Signing In...' : 'Sign In to Dashboard'}</span>
            </button>
          </form>
        </div>
      </main>
    </div>
  );
}
