import React, { useCallback, useEffect, useRef, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import {
  ChevronLeft,
  ChevronRight,
  CheckCircle2,
  Cloud,
  CloudOff,
  Loader2,
  Send,
  ShieldCheck,
} from 'lucide-react';
import {
  api,
  beaconSubmitQuiz,
  clearActiveAttemptFlag,
  getStudentToken,
  STUDENT_ATTEMPT_KEY,
  studentHeaders,
} from '../api/client';
import LoadingSpinner from '../components/LoadingSpinner';
import QuestionPalette from '../components/QuestionPalette';
import QuizTimer from '../components/QuizTimer';

const ENTERED_FLAG_KEY = 'rmq2026_quiz_entered';

export default function QuizPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const initialSession = location.state?.initialSession || null;

  const [session, setSession] = useState(initialSession);
  const [loading, setLoading] = useState(!initialSession);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [answers, setAnswers] = useState(() => initialSession?.savedAnswers || {});
  const [saveState, setSaveState] = useState('idle'); // idle | saving | saved | error
  const [secondsLeft, setSecondsLeft] = useState(0);
  const [submitting, setSubmitting] = useState(false);

  const submittedRef = useRef(false);
  const expiresAtMsRef = useRef(null);
  const clockOffsetMsRef = useRef(0);
  const saveQueueRef = useRef(new Map());
  const saveTimerRef = useRef(null);

  /**
   * Idempotent immediate auto-submission.
   * ZERO confirmation dialogs, ZERO warnings, ZERO popups.
   */
  const forceSubmit = useCallback(
    async (reason) => {
      if (submittedRef.current) return;
      submittedRef.current = true;
      setSubmitting(true);

      if (saveTimerRef.current) {
        clearTimeout(saveTimerRef.current);
      }
      sessionStorage.removeItem(ENTERED_FLAG_KEY);
      clearActiveAttemptFlag();

      const token = getStudentToken();
      if (!token) {
        navigate('/register', { replace: true });
        return;
      }

      try {
        const res = await api.post(
          '/api/quiz/submit',
          { reason, attemptToken: token },
          { headers: studentHeaders(), timeout: 10000 }
        );
        navigate('/result', { replace: true, state: { result: res.data } });
      } catch {
        // Ensure submission beacon fires even on flaky connection
        beaconSubmitQuiz(reason);
        navigate('/result', { replace: true });
      }
    },
    [navigate]
  );

  // Initialize session & detect reload during active attempt
  useEffect(() => {
    const token = getStudentToken();
    if (!token) {
      navigate('/register', { replace: true });
      return;
    }

    const wasAlreadyEntered = sessionStorage.getItem(ENTERED_FLAG_KEY) === 'true';
    const hasActiveFlag = Boolean(sessionStorage.getItem(STUDENT_ATTEMPT_KEY));

    // Requirement 8: reloading during an active attempt immediately auto-submits (no warning/dialog)
    if (!initialSession && wasAlreadyEntered && hasActiveFlag) {
      forceSubmit('NAVIGATION');
      return;
    }

    const applySession = (data) => {
      if (data.status === 'SUBMITTED') {
        submittedRef.current = true;
        sessionStorage.removeItem(ENTERED_FLAG_KEY);
        clearActiveAttemptFlag();
        navigate('/result', { replace: true });
        return;
      }
      setSession(data);
      setAnswers(data.savedAnswers || {});
      const serverNowMs = new Date(data.serverNow).getTime();
      clockOffsetMsRef.current = serverNowMs - Date.now();
      expiresAtMsRef.current = new Date(data.expiresAt).getTime();
      const remaining = Math.max(0, Math.floor((expiresAtMsRef.current - serverNowMs) / 1000));
      setSecondsLeft(remaining);
      sessionStorage.setItem(ENTERED_FLAG_KEY, 'true');
      setLoading(false);
    };

    if (initialSession) {
      applySession(initialSession);
      return;
    }

    api
      .get('/api/quiz/session', { headers: studentHeaders() })
      .then((res) => applySession(res.data))
      .catch(() => {
        navigate('/register', { replace: true });
      });
  }, [initialSession, navigate, forceSubmit]);

  // Countdown timer synced to backend server clock
  useEffect(() => {
    if (!session || loading) return;
    const interval = setInterval(() => {
      if (submittedRef.current || !expiresAtMsRef.current) return;
      const estimatedServerNow = Date.now() + clockOffsetMsRef.current;
      const rem = Math.max(0, Math.floor((expiresAtMsRef.current - estimatedServerNow) / 1000));
      setSecondsLeft(rem);
      if (rem <= 0) {
        clearInterval(interval);
        forceSubmit('TIMEOUT');
      }
    }, 500);
    return () => clearInterval(interval);
  }, [session, loading, forceSubmit]);

  // Lightweight heartbeat so admin monitors concurrent active participants
  useEffect(() => {
    if (!session || loading) return;
    const hb = setInterval(() => {
      if (submittedRef.current) return;
      api.post('/api/quiz/heartbeat', {}, { headers: studentHeaders() }).catch(() => {});
    }, 45000);
    return () => clearInterval(hb);
  }, [session, loading]);

  // STRICT ANTI-CHEATING LISTENERS (No warnings, no confirmation popups, immediate submit)
  useEffect(() => {
    if (!session || loading) return;

    // Push a dummy history state so browser Back triggers popstate -> immediate submit
    window.history.pushState({ rmqQuizGuard: true }, '', window.location.href);

    const handleVisibilityChange = () => {
      if (document.hidden && !submittedRef.current) {
        beaconSubmitQuiz('TAB_SWITCH');
        forceSubmit('TAB_SWITCH');
      }
    };

    const handlePageHide = () => {
      if (!submittedRef.current) {
        submittedRef.current = true;
        sessionStorage.removeItem(ENTERED_FLAG_KEY);
        clearActiveAttemptFlag();
        beaconSubmitQuiz('NAVIGATION');
      }
    };

    const handlePopState = () => {
      if (!submittedRef.current) {
        beaconSubmitQuiz('NAVIGATION');
        forceSubmit('NAVIGATION');
      }
    };

    const handleKeyGuard = (e) => {
      // Discourage copy/print/devtools shortcuts silently during exam
      if ((e.ctrlKey || e.metaKey) && ['c', 'u', 'p', 's'].includes(e.key.toLowerCase())) {
        e.preventDefault();
      }
    };

    document.addEventListener('visibilitychange', handleVisibilityChange);
    window.addEventListener('pagehide', handlePageHide);
    window.addEventListener('popstate', handlePopState);
    window.addEventListener('keydown', handleKeyGuard);

    return () => {
      document.removeEventListener('visibilitychange', handleVisibilityChange);
      window.removeEventListener('pagehide', handlePageHide);
      window.removeEventListener('popstate', handlePopState);
      window.removeEventListener('keydown', handleKeyGuard);
    };
  }, [session, loading, forceSubmit]);

  const flushAnswer = useCallback(async (questionId, optionKey) => {
    setSaveState('saving');
    try {
      await api.post(
        '/api/quiz/answer',
        { questionId, selectedOptionKey: optionKey },
        { headers: studentHeaders() }
      );
      setSaveState('saved');
    } catch (err) {
      const code = err?.response?.data?.code;
      if (code === 'ATTEMPT_ALREADY_SUBMITTED' || code === 'ATTEMPT_EXPIRED') {
        submittedRef.current = true;
        sessionStorage.removeItem(ENTERED_FLAG_KEY);
        clearActiveAttemptFlag();
        navigate('/result', { replace: true });
        return;
      }
      setSaveState('error');
    }
  }, [navigate]);

  const handleSelectOption = (questionId, optionKey) => {
    if (submittedRef.current || submitting) return;
    setAnswers((prev) => ({ ...prev, [questionId]: optionKey }));
    saveQueueRef.current.set(questionId, optionKey);

    // Immediate quick debounce (150ms) so rapid clicking coalesces cleanly for 600 concurrent students
    setSaveState('saving');
    if (saveTimerRef.current) clearTimeout(saveTimerRef.current);
    saveTimerRef.current = setTimeout(() => {
      const entries = Array.from(saveQueueRef.current.entries());
      saveQueueRef.current.clear();
      entries.forEach(([qId, optKey]) => flushAnswer(qId, optKey));
    }, 150);
  };

  if (loading || !session) {
    return (
      <div className="min-h-screen bg-slate-50 flex items-center justify-center">
        <LoadingSpinner label="Loading your quiz session..." />
      </div>
    );
  }

  const questions = session.questions || [];
  const currentQ = questions[currentIndex];
  const selectedKey = currentQ ? answers[currentQ.id] : null;
  const answeredCount = questions.filter((q) => Boolean(answers[q.id])).length;

  return (
    <div
      className="flex min-h-screen flex-col bg-slate-100 no-select"
      onContextMenu={(e) => e.preventDefault()}
    >
      {/* Top Quiz Header */}
      <header className="sticky top-0 z-30 border-b border-gold-500/30 bg-navy-900 text-white shadow-md">
        <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-3 px-4 py-3 sm:px-6">
          <div className="min-w-0">
            <p className="truncate font-display text-sm font-bold text-gold-300 sm:text-base">
              Ramanujan Birthday Quiz 2026 • Set A
            </p>
            <p className="truncate text-xs text-skyaccent-100/80">
              {session.studentName} • <span className="font-mono">{session.registerNumber}</span> •{' '}
              {session.department}
            </p>
          </div>

          <div className="flex items-center gap-3">
            {/* Autosave Status */}
            <div className="hidden items-center gap-1.5 rounded-lg bg-navy-800 px-2.5 py-1.5 text-xs sm:inline-flex">
              {saveState === 'saving' && (
                <>
                  <Loader2 className="h-3.5 w-3.5 animate-spin text-skyaccent-300" />
                  <span className="text-skyaccent-100">Saving...</span>
                </>
              )}
              {saveState === 'saved' && (
                <>
                  <Cloud className="h-3.5 w-3.5 text-emerald-400" />
                  <span className="text-emerald-300">Saved</span>
                </>
              )}
              {saveState === 'error' && (
                <>
                  <CloudOff className="h-3.5 w-3.5 text-amber-400" />
                  <span className="text-amber-200">Retrying</span>
                </>
              )}
              {saveState === 'idle' && (
                <>
                  <ShieldCheck className="h-3.5 w-3.5 text-gold-400" />
                  <span className="text-skyaccent-100">Protected</span>
                </>
              )}
            </div>

            <QuizTimer secondsLeft={secondsLeft} />

            <button
              type="button"
              disabled={submitting}
              onClick={() => forceSubmit('MANUAL')}
              className="inline-flex items-center gap-1.5 rounded-xl bg-gradient-to-r from-gold-400 to-gold-500 px-4 py-2 text-xs font-bold text-navy-950 transition hover:from-gold-300 hover:to-gold-400 disabled:opacity-60 sm:text-sm"
            >
              <Send className="h-3.5 w-3.5" />
              <span>{submitting ? 'Submitting...' : 'Submit Quiz'}</span>
            </button>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="mx-auto grid w-full max-w-7xl flex-1 gap-6 px-4 py-6 sm:px-6 lg:grid-cols-12">
        {/* Question Card */}
        <section className="lg:col-span-8 xl:col-span-9">
          {currentQ && (
            <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-card sm:p-8">
              <div className="flex flex-wrap items-center justify-between gap-2 border-b border-slate-100 pb-4">
                <span className="inline-flex items-center gap-2 rounded-full bg-navy-900 px-3.5 py-1 text-xs font-bold text-gold-300">
                  Question {currentQ.questionNumber} of {questions.length}
                </span>
                {currentQ.sectionTitle && (
                  <span className="text-xs font-semibold text-navy-700">
                    {currentQ.sectionTitle}
                  </span>
                )}
              </div>

              <h2 className="mt-6 text-lg font-bold leading-relaxed text-navy-900 sm:text-xl">
                {currentQ.questionText}
              </h2>

              <div className="mt-6 space-y-3">
                {currentQ.options.map((opt) => {
                  const isSelected = selectedKey === opt.optionKey;
                  return (
                    <button
                      key={opt.id}
                      type="button"
                      onClick={() => handleSelectOption(currentQ.id, opt.optionKey)}
                      className={`group flex w-full items-start gap-3.5 rounded-xl border-2 p-4 text-left transition focus:outline-none focus:ring-2 focus:ring-gold-400 ${
                        isSelected
                          ? 'border-navy-900 bg-skyaccent-50 shadow-sm'
                          : 'border-slate-200 bg-white hover:border-skyaccent-400 hover:bg-slate-50'
                      }`}
                    >
                      <span
                        className={`flex h-8 w-8 shrink-0 items-center justify-center rounded-lg border text-sm font-bold transition ${
                          isSelected
                            ? 'border-navy-900 bg-navy-900 text-gold-300'
                            : 'border-slate-300 bg-slate-50 text-navy-800 group-hover:border-skyaccent-400'
                        }`}
                      >
                        {opt.optionKey}
                      </span>
                      <span
                        className={`pt-1 text-sm leading-relaxed sm:text-base ${
                          isSelected ? 'font-semibold text-navy-950' : 'text-slate-700'
                        }`}
                      >
                        {opt.optionText}
                      </span>
                      {isSelected && (
                        <CheckCircle2 className="ml-auto mt-1 h-5 w-5 shrink-0 text-navy-900" />
                      )}
                    </button>
                  );
                })}
              </div>

              {/* Navigation Footer */}
              <div className="mt-8 flex flex-wrap items-center justify-between gap-3 border-t border-slate-100 pt-5">
                <button
                  type="button"
                  disabled={currentIndex === 0}
                  onClick={() => setCurrentIndex((i) => Math.max(0, i - 1))}
                  className="inline-flex items-center gap-1.5 rounded-xl border border-slate-300 bg-white px-4 py-2.5 text-sm font-semibold text-navy-900 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-40"
                >
                  <ChevronLeft className="h-4 w-4" />
                  Previous
                </button>

                <span className="text-xs font-semibold text-slate-500">
                  Answered {answeredCount} of {questions.length}
                </span>

                {currentIndex < questions.length - 1 ? (
                  <button
                    type="button"
                    onClick={() => setCurrentIndex((i) => Math.min(questions.length - 1, i + 1))}
                    className="inline-flex items-center gap-1.5 rounded-xl bg-navy-900 px-5 py-2.5 text-sm font-semibold text-gold-300 transition hover:bg-navy-800"
                  >
                    Next
                    <ChevronRight className="h-4 w-4" />
                  </button>
                ) : (
                  <button
                    type="button"
                    disabled={submitting}
                    onClick={() => forceSubmit('MANUAL')}
                    className="inline-flex items-center gap-1.5 rounded-xl bg-gradient-to-r from-emerald-600 to-emerald-700 px-5 py-2.5 text-sm font-bold text-white transition hover:from-emerald-500 hover:to-emerald-600 disabled:opacity-60"
                  >
                    <Send className="h-4 w-4" />
                    Submit Final Quiz
                  </button>
                )}
              </div>
            </div>
          )}
        </section>

        {/* Sidebar Palette */}
        <aside className="lg:col-span-4 xl:col-span-3 space-y-4">
          <QuestionPalette
            questions={questions}
            currentIndex={currentIndex}
            answers={answers}
            onSelect={(idx) => setCurrentIndex(idx)}
          />

          <div className="rounded-2xl border border-navy-800/15 bg-navy-900 p-4 text-xs text-skyaccent-100/85">
            <p className="font-bold text-gold-300">Active Proctoring</p>
            <p className="mt-1 leading-relaxed">
              Do not switch tabs, minimize, reload, or navigate back. Any exit event immediately
              submits your saved answers.
            </p>
          </div>
        </aside>
      </main>
    </div>
  );
}
