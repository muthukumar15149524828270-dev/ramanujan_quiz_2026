import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Award,
  BookOpen,
  Calendar,
  CheckCircle2,
  Clock,
  ShieldAlert,
  Sparkles,
  ArrowRight,
  Sigma,
} from 'lucide-react';
import { api } from '../api/client';
import BrandHeader from '../components/BrandHeader';
import Footer from '../components/Footer';

const PORTRAIT_SOURCES = [
  '/ramanujan-portrait.jpg',
  '/ramanujan-portrait.png',
  'https://upload.wikimedia.org/wikipedia/commons/c/c1/Srinivasa_Ramanujan_-_OPC_-_1.jpg',
];

export default function HomePage() {
  const [info, setInfo] = useState(null);
  const [imgIdx, setImgIdx] = useState(0);
  const [imgFailed, setImgFailed] = useState(false);

  useEffect(() => {
    api
      .get('/api/public/info')
      .then((res) => setInfo(res.data))
      .catch(() => {});
  }, []);

  const handleImgError = () => {
    if (imgIdx + 1 < PORTRAIT_SOURCES.length) {
      setImgIdx((i) => i + 1);
    } else {
      setImgFailed(true);
    }
  };

  const collegeName = info?.collegeName || 'Department of Mathematics & Engineering';
  const eventTitle = info?.eventTitle || 'Ramanujan Birthday Mathematics Quiz 2026';
  const eventSubtitle =
    info?.eventSubtitle || 'Engineering Mathematics – Matrix and Calculus (Set A)';
  const eventDate = info?.eventDate || '22 December 2026';
  const totalQuestions = info?.totalQuestions ?? 25;
  const durationMinutes = info?.durationMinutes ?? 25;
  const qualificationMin = info?.qualificationMinimumScore ?? 21;
  const canStart = info ? info.registrationEnabled && info.quizOpen : true;

  return (
    <div className="flex min-h-screen flex-col bg-slate-50">
      <BrandHeader collegeName={collegeName} eventDate={eventDate} />

      {/* Hero Section */}
      <section className="relative overflow-hidden bg-navy-900 text-white math-grid-bg">
        <div className="absolute -right-24 -top-24 h-80 w-80 rounded-full bg-skyaccent-400/10 blur-3xl" />
        <div className="absolute -left-24 bottom-0 h-72 w-72 rounded-full bg-gold-500/10 blur-3xl" />

        <div className="relative mx-auto grid max-w-7xl items-center gap-10 px-4 py-14 sm:px-6 lg:grid-cols-12 lg:py-20">
          {/* Left Copy */}
          <div className="lg:col-span-7">
            <div className="mb-5 inline-flex items-center gap-2 rounded-full border border-gold-400/40 bg-navy-800/80 px-4 py-1.5 text-xs font-semibold uppercase tracking-widest text-gold-300">
              <Sparkles className="h-3.5 w-3.5" />
              <span>National Mathematics Day • Set A</span>
            </div>

            <p className="text-sm font-medium uppercase tracking-[0.18em] text-skyaccent-200 sm:text-base">
              {collegeName}
            </p>

            <h1 className="mt-2 font-display text-3xl font-bold leading-tight text-white sm:text-5xl lg:text-[3.4rem]">
              {eventTitle}
            </h1>

            <p className="mt-3 text-base font-medium text-skyaccent-100/90 sm:text-lg">
              {eventSubtitle}
            </p>

            <div className="mt-6 flex flex-wrap gap-3 text-sm">
              <span className="inline-flex items-center gap-2 rounded-xl border border-skyaccent-200/20 bg-navy-800/80 px-3.5 py-2 text-skyaccent-100">
                <Calendar className="h-4 w-4 text-gold-400" />
                {eventDate}
              </span>
              <span className="inline-flex items-center gap-2 rounded-xl border border-skyaccent-200/20 bg-navy-800/80 px-3.5 py-2 text-skyaccent-100">
                <BookOpen className="h-4 w-4 text-gold-400" />
                {totalQuestions} Questions • {totalQuestions} Marks
              </span>
              <span className="inline-flex items-center gap-2 rounded-xl border border-skyaccent-200/20 bg-navy-800/80 px-3.5 py-2 text-skyaccent-100">
                <Clock className="h-4 w-4 text-gold-400" />
                {durationMinutes} Minutes
              </span>
            </div>

            <div className="mt-8 flex flex-wrap items-center gap-4">
              {canStart ? (
                <Link
                  to="/register"
                  className="inline-flex items-center gap-2 rounded-xl bg-gradient-to-r from-gold-400 to-gold-500 px-7 py-3.5 text-base font-bold text-navy-950 shadow-gold transition hover:from-gold-300 hover:to-gold-400 focus:outline-none focus:ring-4 focus:ring-gold-400/40"
                >
                  <span>Start Quiz</span>
                  <ArrowRight className="h-5 w-5" />
                </Link>
              ) : (
                <div className="inline-flex items-center gap-2 rounded-xl border border-amber-400/40 bg-amber-500/15 px-6 py-3 text-sm font-semibold text-amber-200">
                  <ShieldAlert className="h-5 w-5" />
                  <span>
                    {info && !info.registrationEnabled
                      ? 'Registration is currently closed'
                      : 'Quiz is currently closed by the coordinator'}
                  </span>
                </div>
              )}

              <a
                href="#instructions"
                className="inline-flex items-center gap-2 rounded-xl border border-skyaccent-200/30 bg-white/5 px-5 py-3.5 text-sm font-semibold text-white transition hover:bg-white/10"
              >
                Read Instructions
              </a>
            </div>

            {/* Decorative math quote */}
            <p className="mt-8 border-l-2 border-gold-400/70 pl-4 font-display text-sm italic text-skyaccent-100/80">
              “An equation for me has no meaning, unless it expresses a thought of God.” — Srinivasa
              Ramanujan
            </p>
          </div>

          {/* Right Portrait Card */}
          <div className="lg:col-span-5 flex justify-center">
            <div className="relative w-full max-w-sm rounded-3xl border border-gold-400/40 bg-gradient-to-b from-navy-800 to-navy-950 p-4 shadow-2xl">
              <div className="absolute -inset-0.5 -z-10 rounded-3xl bg-gradient-to-tr from-gold-500/30 via-transparent to-skyaccent-400/30 blur-lg" />
              <div className="overflow-hidden rounded-2xl border border-gold-400/30 bg-navy-950 aspect-[3/4] flex items-center justify-center">
                {!imgFailed ? (
                  <img
                    src={PORTRAIT_SOURCES[imgIdx]}
                    alt="Srinivasa Ramanujan portrait"
                    onError={handleImgError}
                    className="h-full w-full object-cover object-top"
                  />
                ) : (
                  <div className="flex flex-col items-center justify-center gap-4 p-8 text-center">
                    <div className="flex h-28 w-28 items-center justify-center rounded-full border-2 border-gold-400/60 bg-navy-800 font-display text-5xl font-bold text-gold-300">
                      <Sigma className="h-14 w-14" />
                    </div>
                    <p className="font-display text-xl font-bold text-gold-300">
                      Srinivasa Ramanujan
                    </p>
                    <p className="text-xs text-skyaccent-200/80">
                      1887 – 1920 • FRS, Trinity College, Cambridge
                    </p>
                  </div>
                )}
              </div>
              <div className="mt-4 flex items-center justify-between px-1">
                <div>
                  <h2 className="font-display text-lg font-bold text-white">
                    Srinivasa Ramanujan
                  </h2>
                  <p className="text-xs text-skyaccent-200/80">22 Dec 1887 – 26 Apr 1920</p>
                </div>
                <span className="rounded-lg border border-gold-400/40 bg-gold-500/15 px-2.5 py-1 font-mono text-xs font-bold text-gold-300">
                  1729
                </span>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Highlight Strip */}
      <section className="mx-auto -mt-6 w-full max-w-6xl px-4 sm:px-6 z-10">
        <div className="grid gap-4 rounded-2xl border border-slate-200 bg-white p-5 shadow-card sm:grid-cols-2 lg:grid-cols-4">
          {[
            {
              label: 'Total Questions',
              value: `${totalQuestions} MCQs`,
              sub: 'Set A (Fixed Order)',
              icon: BookOpen,
            },
            {
              label: 'Marking Scheme',
              value: '+1 / 0 / 0',
              sub: 'No negative marking',
              icon: CheckCircle2,
            },
            {
              label: 'Certificate Eligibility',
              value: `Score ${qualificationMin} – ${totalQuestions}`,
              sub: 'Strictly above 20 qualifies',
              icon: Award,
            },
            {
              label: 'Attempt Policy',
              value: '1 Attempt Only',
              sub: 'Strict anti-cheat active',
              icon: ShieldAlert,
            },
          ].map((item) => (
            <div key={item.label} className="flex items-start gap-3">
              <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-skyaccent-50 text-navy-800">
                <item.icon className="h-5 w-5 text-gold-600" />
              </div>
              <div>
                <p className="text-xs font-semibold uppercase tracking-wide text-slate-500">
                  {item.label}
                </p>
                <p className="text-lg font-extrabold text-navy-900">{item.value}</p>
                <p className="text-xs text-slate-500">{item.sub}</p>
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* Instructions Section */}
      <main id="instructions" className="mx-auto w-full max-w-6xl flex-1 px-4 py-12 sm:px-6">
        <div className="grid gap-6 lg:grid-cols-3">
          <div className="lg:col-span-2 rounded-2xl border border-slate-200 bg-white p-6 shadow-sm sm:p-8">
            <h2 className="font-display text-2xl font-bold text-navy-900">
              Official Quiz Instructions
            </h2>
            <p className="mt-1 text-sm text-slate-600">
              Read all rules carefully before starting your single attempt.
            </p>

            <ol className="mt-6 space-y-3.5 text-sm text-slate-700">
              {[
                'All four registration details (Student Name, Register Number, Year of Study, and Department) are mandatory.',
                'Each register number is allowed strictly ONE attempt. Duplicate registrations are automatically blocked.',
                `The quiz consists of ${totalQuestions} multiple-choice questions (1 mark each, maximum ${totalQuestions} marks). Wrong and unanswered questions carry 0 marks.`,
                'All answers are automatically saved to the server as you select them. You may navigate freely using Previous, Next, or the Question Palette (1–25).',
                `Only participants scoring strictly above 20 (${qualificationMin} to ${totalQuestions}) qualify for the official merit certificate PDF.`,
                'The quiz automatically submits when the timer reaches 00:00 or when you click Submit Quiz.',
              ].map((rule, i) => (
                <li key={i} className="flex items-start gap-3">
                  <span className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-navy-900 text-xs font-bold text-gold-300">
                    {i + 1}
                  </span>
                  <span className="leading-relaxed">{rule}</span>
                </li>
              ))}
            </ol>
          </div>

          {/* Anti-Cheat Notice */}
          <div className="flex flex-col justify-between rounded-2xl border border-red-200 bg-red-50/70 p-6">
            <div>
              <div className="inline-flex items-center gap-2 rounded-lg bg-red-100 px-3 py-1 text-xs font-bold uppercase tracking-wide text-red-800">
                <ShieldAlert className="h-4 w-4" />
                Strict Anti-Cheating Rule
              </div>
              <h3 className="mt-4 font-display text-xl font-bold text-navy-900">
                Immediate Auto-Submission
              </h3>
              <p className="mt-2 text-sm leading-relaxed text-slate-700">
                Once your quiz begins, your attempt will be{' '}
                <strong className="text-red-700">immediately submitted without any warning or confirmation dialog</strong>{' '}
                if you:
              </p>
              <ul className="mt-3 space-y-1.5 text-sm font-medium text-red-900">
                <li>• Switch to another browser tab</li>
                <li>• Minimize the browser window</li>
                <li>• Reload the quiz page</li>
                <li>• Navigate away or press Back</li>
              </ul>
            </div>

            <div className="mt-6">
              {canStart ? (
                <Link
                  to="/register"
                  className="flex w-full items-center justify-center gap-2 rounded-xl bg-navy-900 px-5 py-3 text-sm font-bold text-gold-300 transition hover:bg-navy-800"
                >
                  <span>Proceed to Registration</span>
                  <ArrowRight className="h-4 w-4" />
                </Link>
              ) : (
                <p className="rounded-xl bg-slate-200 px-4 py-2.5 text-center text-xs font-semibold text-slate-600">
                  Quiz currently unavailable
                </p>
              )}
            </div>
          </div>
        </div>
      </main>

      <Footer collegeName={collegeName} />
    </div>
  );
}
