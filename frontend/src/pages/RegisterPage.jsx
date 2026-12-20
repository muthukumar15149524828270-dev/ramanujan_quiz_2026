import React, { useEffect, useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { ArrowLeft, ArrowRight, AlertCircle, ShieldAlert, UserCheck } from 'lucide-react';
import { api, extractErrorMessage, setStudentSession } from '../api/client';
import BrandHeader from '../components/BrandHeader';
import Footer from '../components/Footer';

const YEARS = ['I Year', 'II Year', 'III Year', 'IV Year'];
const DEPARTMENTS = [
  'CSE',
  'IT',
  'AI & DS',
  'ECE',
  'EEE',
  'MECH',
  'CIVIL',
  'BME',
  'CHEM',
  'Mathematics / S&H',
  'Other',
];

export default function RegisterPage() {
  const navigate = useNavigate();
  const [info, setInfo] = useState(null);
  const [form, setForm] = useState({
    fullName: '',
    registerNumber: '',
    yearOfStudy: '',
    department: '',
    customDepartment: '',
  });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    api
      .get('/api/public/info')
      .then((res) => setInfo(res.data))
      .catch(() => {});
  }, []);

  const normalizedPreview = form.registerNumber.trim().replace(/\s+/g, '').toUpperCase();

  const handleChange = (e) => {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }));
    if (error) setError('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    const fullName = form.fullName.trim();
    const regNo = normalizedPreview;
    const yearOfStudy = form.yearOfStudy.trim();
    const department =
      form.department === 'Other' ? form.customDepartment.trim() : form.department.trim();

    if (!fullName || !regNo || !yearOfStudy || !department) {
      setError('All four fields are mandatory. Please fill in every detail.');
      return;
    }

    setSubmitting(true);
    try {
      const res = await api.post('/api/quiz/register', {
        fullName,
        registerNumber: regNo,
        yearOfStudy,
        department,
      });
      const session = res.data;
      setStudentSession(session.attemptToken, session.attemptUid);
      // Pass initial session in router state for instant load, while QuizPage guards reload
      navigate('/quiz', { replace: true, state: { initialSession: session } });
    } catch (err) {
      setError(extractErrorMessage(err, 'Unable to register. Please verify your details.'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="flex min-h-screen flex-col bg-slate-50">
      <BrandHeader collegeName={info?.collegeName} eventDate={info?.eventDate} />

      <main className="mx-auto flex w-full max-w-2xl flex-1 flex-col justify-center px-4 py-10 sm:px-6">
        <Link
          to="/"
          className="mb-5 inline-flex w-fit items-center gap-1.5 text-sm font-medium text-navy-700 hover:text-navy-900"
        >
          <ArrowLeft className="h-4 w-4" />
          Back to Home
        </Link>

        <div className="overflow-hidden rounded-3xl border border-slate-200 bg-white shadow-card">
          <div className="bg-navy-900 px-6 py-6 text-white sm:px-8">
            <div className="inline-flex items-center gap-2 rounded-full border border-gold-400/40 bg-navy-800 px-3 py-1 text-xs font-semibold text-gold-300">
              <UserCheck className="h-3.5 w-3.5" />
              Participant Registration • Set A
            </div>
            <h1 className="mt-3 font-display text-2xl font-bold sm:text-3xl">
              Register &amp; Begin Quiz
            </h1>
            <p className="mt-1 text-sm text-skyaccent-100/80">
              Once registered, your single attempt starts immediately and locks your register number.
            </p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-5 p-6 sm:p-8" noValidate>
            {error && (
              <div
                role="alert"
                className="flex items-start gap-2.5 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800"
              >
                <AlertCircle className="mt-0.5 h-5 w-5 shrink-0 text-red-600" />
                <span>{error}</span>
              </div>
            )}

            <div>
              <label htmlFor="fullName" className="mb-1.5 block text-sm font-semibold text-navy-900">
                Student Name <span className="text-red-600">*</span>
              </label>
              <input
                id="fullName"
                name="fullName"
                type="text"
                required
                maxLength={150}
                value={form.fullName}
                onChange={handleChange}
                placeholder="Enter your full name (used on certificate)"
                className="w-full rounded-xl border border-slate-300 px-4 py-3 text-sm text-navy-900 outline-none transition focus:border-navy-700 focus:ring-4 focus:ring-skyaccent-100"
              />
            </div>

            <div>
              <label
                htmlFor="registerNumber"
                className="mb-1.5 block text-sm font-semibold text-navy-900"
              >
                Register Number <span className="text-red-600">*</span>
              </label>
              <input
                id="registerNumber"
                name="registerNumber"
                type="text"
                required
                maxLength={50}
                value={form.registerNumber}
                onChange={handleChange}
                placeholder="e.g., 23CS1045"
                className="w-full rounded-xl border border-slate-300 px-4 py-3 font-mono text-sm uppercase tracking-wider text-navy-900 outline-none transition focus:border-navy-700 focus:ring-4 focus:ring-skyaccent-100"
              />
              {normalizedPreview && (
                <p className="mt-1.5 text-xs text-slate-500">
                  Normalized ID: <span className="font-mono font-bold text-navy-800">{normalizedPreview}</span>
                </p>
              )}
            </div>

            <div className="grid gap-5 sm:grid-cols-2">
              <div>
                <label
                  htmlFor="yearOfStudy"
                  className="mb-1.5 block text-sm font-semibold text-navy-900"
                >
                  Year of Study <span className="text-red-600">*</span>
                </label>
                <select
                  id="yearOfStudy"
                  name="yearOfStudy"
                  required
                  value={form.yearOfStudy}
                  onChange={handleChange}
                  className="w-full rounded-xl border border-slate-300 bg-white px-4 py-3 text-sm text-navy-900 outline-none transition focus:border-navy-700 focus:ring-4 focus:ring-skyaccent-100"
                >
                  <option value="">Select Year</option>
                  {YEARS.map((y) => (
                    <option key={y} value={y}>
                      {y}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label
                  htmlFor="department"
                  className="mb-1.5 block text-sm font-semibold text-navy-900"
                >
                  Department <span className="text-red-600">*</span>
                </label>
                <select
                  id="department"
                  name="department"
                  required
                  value={form.department}
                  onChange={handleChange}
                  className="w-full rounded-xl border border-slate-300 bg-white px-4 py-3 text-sm text-navy-900 outline-none transition focus:border-navy-700 focus:ring-4 focus:ring-skyaccent-100"
                >
                  <option value="">Select Department</option>
                  {DEPARTMENTS.map((d) => (
                    <option key={d} value={d}>
                      {d}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            {form.department === 'Other' && (
              <div>
                <label
                  htmlFor="customDepartment"
                  className="mb-1.5 block text-sm font-semibold text-navy-900"
                >
                  Specify Department <span className="text-red-600">*</span>
                </label>
                <input
                  id="customDepartment"
                  name="customDepartment"
                  type="text"
                  required
                  maxLength={100}
                  value={form.customDepartment}
                  onChange={handleChange}
                  placeholder="Enter department name"
                  className="w-full rounded-xl border border-slate-300 px-4 py-3 text-sm text-navy-900 outline-none transition focus:border-navy-700 focus:ring-4 focus:ring-skyaccent-100"
                />
              </div>
            )}

            <div className="flex items-start gap-2.5 rounded-xl border border-amber-200 bg-amber-50 px-4 py-3 text-xs leading-relaxed text-amber-900">
              <ShieldAlert className="mt-0.5 h-4 w-4 shrink-0 text-amber-600" />
              <span>
                <strong>Before clicking Start Quiz:</strong> Close all other tabs and apps. Switching
                tabs, reloading, minimizing, or leaving the quiz page immediately auto-submits your
                attempt with no warning or second chance.
              </span>
            </div>

            <button
              type="submit"
              disabled={submitting || (info && (!info.registrationEnabled || !info.quizOpen))}
              className="flex w-full items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-navy-900 to-navy-700 px-6 py-3.5 text-base font-bold text-gold-300 shadow-lg transition hover:from-navy-800 hover:to-navy-600 disabled:cursor-not-allowed disabled:opacity-60"
            >
              <span>{submitting ? 'Starting Your Attempt...' : 'Register & Start Quiz'}</span>
              {!submitting && <ArrowRight className="h-5 w-5" />}
            </button>
          </form>
        </div>
      </main>

      <Footer collegeName={info?.collegeName} />
    </div>
  );
}
