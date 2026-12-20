import React, { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import {
  Award,
  CheckCircle2,
  Download,
  Home,
  MinusCircle,
  XCircle,
  AlertCircle,
  BookOpenCheck,
} from 'lucide-react';
import { api, extractErrorMessage, getStudentToken, studentHeaders } from '../api/client';
import BrandHeader from '../components/BrandHeader';
import Footer from '../components/Footer';
import LoadingSpinner from '../components/LoadingSpinner';

const REASON_LABELS = {
  MANUAL: 'Submitted Manually',
  TIMEOUT: 'Auto-submitted (Time Expired)',
  TAB_SWITCH: 'Auto-submitted (Tab Switch Detected)',
  NAVIGATION: 'Auto-submitted (Page Leave / Reload Detected)',
};

export default function ResultPage() {
  const location = useLocation();
  const navigate = useNavigate();
  const [result, setResult] = useState(location.state?.result || null);
  const [info, setInfo] = useState(null);
  const [answerKey, setAnswerKey] = useState([]);
  const [loading, setLoading] = useState(!location.state?.result);
  const [downloading, setDownloading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    api
      .get('/api/public/info')
      .then((res) => setInfo(res.data))
      .catch(() => {});

    if (result) {
      setLoading(false);
      return;
    }

    if (!getStudentToken()) {
      navigate('/', { replace: true });
      return;
    }

    api
      .get('/api/quiz/result', { headers: studentHeaders() })
      .then((res) => setResult(res.data))
      .catch((err) => setError(extractErrorMessage(err, 'Unable to load quiz result.')))
      .finally(() => setLoading(false));
  }, [result, navigate]);

  useEffect(() => {
    if (result?.answerKeyVisible) {
      api
        .get('/api/public/answer-key')
        .then((res) => setAnswerKey(res.data))
        .catch(() => {});
    }
  }, [result]);

  const handleDownloadCertificate = async () => {
    setError('');
    setDownloading(true);
    try {
      const res = await api.get('/api/certificates/my-certificate', {
        headers: studentHeaders(),
        responseType: 'blob',
      });
      const blob = new Blob([res.data], { type: 'application/pdf' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `Ramanujan_Quiz_Certificate_${result.registerNumber}.pdf`;
      document.body.appendChild(a);
      a.click();
      a.remove();
      URL.revokeObjectURL(url);
    } catch (err) {
      setError('Certificate download denied or unavailable. Only scores 21–25 qualify.');
    } finally {
      setDownloading(false);
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-slate-50">
        <BrandHeader />
        <LoadingSpinner label="Calculating and loading your official result..." />
      </div>
    );
  }

  return (
    <div className="flex min-h-screen flex-col bg-slate-50">
      <BrandHeader collegeName={info?.collegeName} eventDate={info?.eventDate} />

      <main className="mx-auto w-full max-w-4xl flex-1 px-4 py-10 sm:px-6">
        {error && (
          <div className="mb-5 flex items-center gap-2 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800">
            <AlertCircle className="h-5 w-5 shrink-0 text-red-600" />
            <span>{error}</span>
          </div>
        )}

        {result && (
          <div className="space-y-6">
            {/* Hero Result Banner */}
            <div
              className={`overflow-hidden rounded-3xl border shadow-card ${
                result.qualified
                  ? 'border-gold-400 bg-gradient-to-br from-navy-900 via-navy-800 to-navy-950 text-white'
                  : 'border-slate-200 bg-white text-navy-900'
              }`}
            >
              <div className="p-6 sm:p-10 text-center">
                <div
                  className={`mx-auto flex h-16 w-16 items-center justify-center rounded-2xl ${
                    result.qualified
                      ? 'bg-gold-500/20 text-gold-300 ring-2 ring-gold-400/50'
                      : 'bg-slate-100 text-slate-500'
                  }`}
                >
                  {result.qualified ? (
                    <Award className="h-9 w-9" />
                  ) : (
                    <XCircle className="h-9 w-9" />
                  )}
                </div>

                <span
                  className={`mt-4 inline-block rounded-full px-4 py-1 text-xs font-bold uppercase tracking-widest ${
                    result.qualified
                      ? 'bg-emerald-500/20 text-emerald-300 border border-emerald-400/40'
                      : 'bg-red-100 text-red-800 border border-red-200'
                  }`}
                >
                  {result.qualificationStatus}
                </span>

                <h1 className="mt-3 font-display text-3xl font-bold sm:text-4xl">
                  Final Score: {result.score} / {result.maxMarks}
                </h1>

                <p
                  className={`mt-2 text-sm ${
                    result.qualified ? 'text-skyaccent-100/85' : 'text-slate-600'
                  }`}
                >
                  {result.qualified
                    ? 'Congratulations! You scored above 20 and qualified for the official merit certificate.'
                    : 'Certificate eligibility requires a score strictly above 20 (21 to 25).'}
                </p>

                {result.submissionReason && (
                  <p
                    className={`mt-3 text-xs font-medium ${
                      result.qualified ? 'text-gold-300' : 'text-slate-500'
                    }`}
                  >
                    {REASON_LABELS[result.submissionReason] || result.submissionReason}
                  </p>
                )}

                {result.certificateEligible && (
                  <div className="mt-6 flex flex-col items-center gap-2">
                    <button
                      type="button"
                      disabled={downloading}
                      onClick={handleDownloadCertificate}
                      className="inline-flex items-center gap-2 rounded-xl bg-gradient-to-r from-gold-400 to-gold-500 px-7 py-3.5 text-sm font-bold text-navy-950 shadow-gold transition hover:from-gold-300 hover:to-gold-400 disabled:opacity-60"
                    >
                      <Download className="h-5 w-5" />
                      <span>{downloading ? 'Generating PDF...' : 'Download Certificate (PDF)'}</span>
                    </button>
                    {result.certificateCode && (
                      <span className="font-mono text-xs text-skyaccent-200/80">
                        Certificate ID: {result.certificateCode}
                      </span>
                    )}
                  </div>
                )}
              </div>
            </div>

            {/* Score Breakdown */}
            <div className="grid gap-4 sm:grid-cols-3">
              <div className="rounded-2xl border border-emerald-200 bg-emerald-50 p-5 text-center">
                <CheckCircle2 className="mx-auto h-6 w-6 text-emerald-600" />
                <p className="mt-2 text-2xl font-extrabold text-emerald-800">
                  {result.correctAnswers}
                </p>
                <p className="text-xs font-semibold uppercase tracking-wide text-emerald-700">
                  Correct Answers
                </p>
              </div>
              <div className="rounded-2xl border border-red-200 bg-red-50 p-5 text-center">
                <XCircle className="mx-auto h-6 w-6 text-red-600" />
                <p className="mt-2 text-2xl font-extrabold text-red-800">{result.wrongAnswers}</p>
                <p className="text-xs font-semibold uppercase tracking-wide text-red-700">
                  Wrong Answers
                </p>
              </div>
              <div className="rounded-2xl border border-amber-200 bg-amber-50 p-5 text-center">
                <MinusCircle className="mx-auto h-6 w-6 text-amber-600" />
                <p className="mt-2 text-2xl font-extrabold text-amber-800">
                  {result.unansweredQuestions}
                </p>
                <p className="text-xs font-semibold uppercase tracking-wide text-amber-700">
                  Unanswered
                </p>
              </div>
            </div>

            {/* Student Details */}
            <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
              <h2 className="font-display text-lg font-bold text-navy-900">Participant Summary</h2>
              <dl className="mt-4 grid gap-4 text-sm sm:grid-cols-2">
                <div>
                  <dt className="text-xs font-semibold uppercase text-slate-500">Student Name</dt>
                  <dd className="mt-0.5 font-bold text-navy-900">{result.studentName}</dd>
                </div>
                <div>
                  <dt className="text-xs font-semibold uppercase text-slate-500">Register Number</dt>
                  <dd className="mt-0.5 font-mono font-bold text-navy-900">
                    {result.registerNumber}
                  </dd>
                </div>
                <div>
                  <dt className="text-xs font-semibold uppercase text-slate-500">Department</dt>
                  <dd className="mt-0.5 font-semibold text-navy-800">{result.department}</dd>
                </div>
                <div>
                  <dt className="text-xs font-semibold uppercase text-slate-500">Year of Study</dt>
                  <dd className="mt-0.5 font-semibold text-navy-800">{result.yearOfStudy}</dd>
                </div>
              </dl>
            </div>

            {/* Answer Key (strictly only after quiz closes and admin enables it) */}
            {result.answerKeyVisible && answerKey.length > 0 && (
              <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
                <div className="flex items-center gap-2 text-navy-900">
                  <BookOpenCheck className="h-5 w-5 text-gold-600" />
                  <h2 className="font-display text-lg font-bold">Official Answer Key (Set A)</h2>
                </div>
                <div className="mt-4 divide-y divide-slate-100">
                  {answerKey.map((item) => (
                    <div key={item.questionNumber} className="py-3 text-sm">
                      <p className="font-semibold text-navy-900">
                        {item.questionNumber}. {item.questionText}
                      </p>
                      <p className="mt-1 text-emerald-700 font-medium">
                        Correct: {item.correctOptionKey}) {item.correctOptionText}
                      </p>
                    </div>
                  ))}
                </div>
              </div>
            )}

            <div className="flex justify-center pt-2">
              <Link
                to="/"
                className="inline-flex items-center gap-2 rounded-xl border border-slate-300 bg-white px-5 py-2.5 text-sm font-semibold text-navy-900 transition hover:bg-slate-100"
              >
                <Home className="h-4 w-4" />
                Return to Home
              </Link>
            </div>
          </div>
        )}
      </main>

      <Footer collegeName={info?.collegeName} />
    </div>
  );
}
