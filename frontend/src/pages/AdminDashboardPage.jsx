import React, { useCallback, useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Activity,
  Award,
  BookOpen,
  CheckCircle2,
  Download,
  FileSpreadsheet,
  FileText,
  Image as ImageIcon,
  LogOut,
  RefreshCw,
  Save,
  Search,
  Settings,
  TrendingUp,
  Trophy,
  Upload,
  Users,
  XCircle,
  AlertCircle,
} from 'lucide-react';
import {
  adminHeaders,
  api,
  clearAdminAuth,
  extractErrorMessage,
  getAdminProfile,
} from '../api/client';

const TABS = [
  { id: 'overview', label: 'Participants & Stats', icon: Users },
  { id: 'questions', label: 'Manage 25 Questions', icon: BookOpen },
  { id: 'controls', label: 'Quiz Controls', icon: Settings },
  { id: 'certificate', label: 'Certificate Template', icon: ImageIcon },
];

export default function AdminDashboardPage() {
  const navigate = useNavigate();
  const profile = getAdminProfile();

  const [tab, setTab] = useState('overview');
  const [stats, setStats] = useState(null);
  const [students, setStudents] = useState([]);
  const [questions, setQuestions] = useState([]);
  const [settings, setSettings] = useState(null);
  const [templatePreviewUrl, setTemplatePreviewUrl] = useState('');
  const [editingQuestion, setEditingQuestion] = useState(null);

  const [filters, setFilters] = useState({
    search: '',
    department: '',
    yearOfStudy: '',
    status: '',
    qualified: '',
  });
  const [loading, setLoading] = useState(true);
  const [toast, setToast] = useState({ type: '', text: '' });
  const [uploading, setUploading] = useState(false);
  const [draggingField, setDraggingField] = useState(null);
  const [activeField, setActiveField] = useState('name');
  const previewContainerRef = useRef(null);

  const certFields = settings
    ? [
        { id: 'name', label: 'Student Name', text: 'SRINIVASA RAMANUJAN', xKey: 'certNameXPct', yKey: 'certNameYPct', sizeKey: 'certNameFontSize', showKey: null, show: true, bold: true },
        { id: 'reg', label: 'Register Number', text: 'Register No: 72072xxxxxxx', xKey: 'certRegXPct', yKey: 'certRegYPct', sizeKey: 'certRegFontSize', showKey: 'certShowRegNo', show: settings.certShowRegNo, bold: false },
        { id: 'dept', label: 'Department & Year', text: 'CSE | III Year', xKey: 'certDeptXPct', yKey: 'certDeptYPct', sizeKey: 'certDeptFontSize', showKey: 'certShowDept', show: settings.certShowDept, bold: false },
        { id: 'score', label: 'Score', text: 'Score Achieved: 23 / 25 (Qualified)', xKey: 'certScoreXPct', yKey: 'certScoreYPct', sizeKey: 'certScoreFontSize', showKey: 'certShowScore', show: settings.certShowScore, bold: true },
        { id: 'event', label: 'Event Title', text: settings.eventTitle, xKey: 'certEventXPct', yKey: 'certEventYPct', sizeKey: 'certEventFontSize', showKey: 'certShowEvent', show: settings.certShowEvent, bold: false },
        { id: 'date', label: 'Event Date', text: `Date: ${settings.eventDate}`, xKey: 'certDateXPct', yKey: 'certDateYPct', sizeKey: 'certDateFontSize', showKey: 'certShowDate', show: settings.certShowDate, bold: false },
        { id: 'certId', label: 'Certificate ID', text: 'Certificate ID: RMQ2026-SAMPLE99', xKey: 'certIdXPct', yKey: 'certIdYPct', sizeKey: 'certIdFontSize', showKey: 'certShowId', show: settings.certShowId, bold: false },
      ]
    : [];

  const updateFieldFromPointer = (field, clientX, clientY) => {
    const rect = previewContainerRef.current?.getBoundingClientRect();
    if (!rect || rect.width === 0 || rect.height === 0) return;

    let xPct = (clientX - rect.left) / rect.width;
    let yPct = (clientY - rect.top) / rect.height;

    xPct = Math.max(0.03, Math.min(0.97, xPct));
    yPct = Math.max(0.03, Math.min(0.97, yPct));

    // Gentle center snap so aligning names/scores horizontally is effortless
    if (Math.abs(xPct - 0.5) < 0.015) xPct = 0.5;
    if (Math.abs(yPct - 0.5) < 0.015) yPct = 0.5;

    xPct = Math.round(xPct * 1000) / 1000;
    yPct = Math.round(yPct * 1000) / 1000;

    setSettings((prev) => ({
      ...prev,
      [field.xKey]: xPct,
      [field.yKey]: yPct,
    }));
  };

  const handleFieldPointerDown = (e, field) => {
    e.preventDefault();
    e.stopPropagation();
    e.currentTarget.setPointerCapture?.(e.pointerId);
    setActiveField(field.id);
    setDraggingField(field);
    updateFieldFromPointer(field, e.clientX, e.clientY);
  };

  const handlePreviewPointerMove = (e) => {
    if (!draggingField) return;
    e.preventDefault();
    updateFieldFromPointer(draggingField, e.clientX, e.clientY);
  };

  const handlePreviewPointerUp = () => {
    if (draggingField) {
      setDraggingField(null);
    }
  };

  const showToast = (type, text) => {
    setToast({ type, text });
    setTimeout(() => setToast({ type: '', text: '' }), 4000);
  };

  const handleAuthError = useCallback(
    (err) => {
      if (err?.response?.status === 401 || err?.response?.status === 403) {
        clearAdminAuth();
        navigate('/admin/login', { replace: true });
        return true;
      }
      return false;
    },
    [navigate]
  );

  const loadStatsAndStudents = useCallback(async () => {
    try {
      const params = {};
      if (filters.search.trim()) params.search = filters.search.trim();
      if (filters.department) params.department = filters.department;
      if (filters.yearOfStudy) params.yearOfStudy = filters.yearOfStudy;
      if (filters.status) params.status = filters.status;
      if (filters.qualified !== '') params.qualified = filters.qualified === 'true';

      const [statsRes, studentsRes] = await Promise.all([
        api.get('/api/admin/stats', { headers: adminHeaders() }),
        api.get('/api/admin/students', { headers: adminHeaders(), params }),
      ]);
      setStats(statsRes.data);
      setStudents(studentsRes.data);
    } catch (err) {
      if (!handleAuthError(err)) {
        showToast('error', extractErrorMessage(err, 'Failed to refresh dashboard data.'));
      }
    } finally {
      setLoading(false);
    }
  }, [filters, handleAuthError]);

  const loadQuestions = useCallback(async () => {
    try {
      const res = await api.get('/api/admin/questions', { headers: adminHeaders() });
      setQuestions(res.data);
    } catch (err) {
      handleAuthError(err);
    }
  }, [handleAuthError]);

  const loadSettings = useCallback(async () => {
    try {
      const res = await api.get('/api/admin/settings', { headers: adminHeaders() });
      setSettings(res.data);
      if (res.data.templateUploaded) {
        const previewRes = await api.get('/api/admin/certificate-template', {
          headers: adminHeaders(),
          responseType: 'blob',
        });
        setTemplatePreviewUrl((old) => {
          if (old) URL.revokeObjectURL(old);
          return URL.createObjectURL(previewRes.data);
        });
      }
    } catch (err) {
      if (err?.response?.status !== 404) {
        handleAuthError(err);
      }
    }
  }, [handleAuthError]);

  useEffect(() => {
    loadStatsAndStudents();
  }, [loadStatsAndStudents]);

  useEffect(() => {
    loadQuestions();
    loadSettings();
  }, [loadQuestions, loadSettings]);

  // Poll live stats every 15 seconds when on overview tab
  useEffect(() => {
    if (tab !== 'overview') return;
    const t = setInterval(loadStatsAndStudents, 15000);
    return () => clearInterval(t);
  }, [tab, loadStatsAndStudents]);

  const handleExport = async (type) => {
    try {
      const params = {};
      if (filters.search.trim()) params.search = filters.search.trim();
      if (filters.department) params.department = filters.department;
      if (filters.yearOfStudy) params.yearOfStudy = filters.yearOfStudy;
      if (filters.status) params.status = filters.status;
      if (filters.qualified !== '') params.qualified = filters.qualified === 'true';

      const endpoint = type === 'csv' ? '/api/admin/export/csv' : '/api/admin/export/excel';
      const res = await api.get(endpoint, {
        headers: adminHeaders(),
        params,
        responseType: 'blob',
      });
      const url = URL.createObjectURL(res.data);
      const a = document.createElement('a');
      a.href = url;
      a.download = type === 'csv' ? 'ramanujan-quiz-2026-results.csv' : 'ramanujan-quiz-2026-results.xlsx';
      document.body.appendChild(a);
      a.click();
      a.remove();
      URL.revokeObjectURL(url);
      showToast('success', `Exported ${type.toUpperCase()} report successfully.`);
    } catch (err) {
      showToast('error', extractErrorMessage(err, 'Export failed.'));
    }
  };

  const handleDownloadCert = async (attemptId, regNo) => {
    try {
      const res = await api.get(`/api/admin/certificates/${attemptId}`, {
        headers: adminHeaders(),
        responseType: 'blob',
      });
      const url = URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }));
      const a = document.createElement('a');
      a.href = url;
      a.download = `Ramanujan_Quiz_Certificate_${regNo}.pdf`;
      document.body.appendChild(a);
      a.click();
      a.remove();
      URL.revokeObjectURL(url);
    } catch (err) {
      showToast('error', extractErrorMessage(err, 'Certificate download failed.'));
    }
  };

  const handleSaveSettings = async (override = null) => {
    const payload = override || settings;
    try {
      const res = await api.put('/api/admin/settings', payload, { headers: adminHeaders() });
      setSettings(res.data);
      loadStatsAndStudents();
      showToast('success', 'Settings saved and applied immediately.');
    } catch (err) {
      showToast('error', extractErrorMessage(err, 'Failed to save settings.'));
    }
  };

  const handleUploadTemplate = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const formData = new FormData();
    formData.append('file', file);
    setUploading(true);
    try {
      const res = await api.post('/api/admin/certificate-template', formData, {
        headers: { ...adminHeaders(), 'Content-Type': 'multipart/form-data' },
      });
      setSettings(res.data);
      showToast('success', 'College certificate template uploaded successfully.');
      loadSettings();
      loadStatsAndStudents();
    } catch (err) {
      showToast('error', extractErrorMessage(err, 'Template upload failed.'));
    } finally {
      setUploading(false);
      e.target.value = '';
    }
  };

  const handleSaveQuestion = async () => {
    if (!editingQuestion) return;
    try {
      const payload = {
        questionNumber: Number(editingQuestion.questionNumber),
        sectionTitle: editingQuestion.sectionTitle,
        questionText: editingQuestion.questionText,
        marks: Number(editingQuestion.marks),
        active: editingQuestion.active,
        options: editingQuestion.options.map((o) => ({
          optionKey: o.optionKey,
          optionText: o.optionText,
          sortOrder: o.sortOrder,
          correct: o.correct,
        })),
      };
      const res = await api.put(`/api/admin/questions/${editingQuestion.id}`, payload, {
        headers: adminHeaders(),
      });
      setQuestions((prev) => prev.map((q) => (q.id === res.data.id ? res.data : q)));
      setEditingQuestion(null);
      showToast('success', `Question ${res.data.questionNumber} updated & cache refreshed.`);
    } catch (err) {
      showToast('error', extractErrorMessage(err, 'Failed to update question.'));
    }
  };

  const logout = () => {
    clearAdminAuth();
    navigate('/admin/login', { replace: true });
  };

  return (
    <div className="min-h-screen bg-slate-100">
      {/* Top Bar */}
      <header className="sticky top-0 z-30 border-b border-gold-500/30 bg-navy-900 text-white shadow">
        <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-3 px-4 py-3 sm:px-6">
          <div className="flex items-center gap-3">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl border border-gold-400/60 bg-navy-800 font-display text-lg font-bold text-gold-300">
              π
            </div>
            <div>
              <h1 className="font-display text-base font-bold text-gold-300 sm:text-lg">
                Admin Dashboard — Ramanujan Quiz 2026
              </h1>
              <p className="text-xs text-skyaccent-100/75">
                Signed in as {profile?.fullName || profile?.username || 'Administrator'}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={loadStatsAndStudents}
              className="inline-flex items-center gap-1.5 rounded-lg border border-skyaccent-200/25 bg-navy-800 px-3 py-1.5 text-xs font-semibold text-skyaccent-100 hover:border-gold-400/60"
            >
              <RefreshCw className="h-3.5 w-3.5" />
              Refresh
            </button>
            <button
              type="button"
              onClick={logout}
              className="inline-flex items-center gap-1.5 rounded-lg border border-red-400/40 bg-red-500/15 px-3 py-1.5 text-xs font-semibold text-red-200 hover:bg-red-500/25"
            >
              <LogOut className="h-3.5 w-3.5" />
              Sign Out
            </button>
          </div>
        </div>

        {/* Navigation Tabs */}
        <div className="mx-auto flex max-w-7xl gap-1 overflow-x-auto px-4 sm:px-6">
          {TABS.map((t) => {
            const active = tab === t.id;
            return (
              <button
                key={t.id}
                type="button"
                onClick={() => setTab(t.id)}
                className={`inline-flex shrink-0 items-center gap-2 border-b-2 px-4 py-2.5 text-xs font-semibold transition sm:text-sm ${
                  active
                    ? 'border-gold-400 text-gold-300'
                    : 'border-transparent text-skyaccent-200/75 hover:text-white'
                }`}
              >
                <t.icon className="h-4 w-4" />
                {t.label}
              </button>
            );
          })}
        </div>
      </header>

      <main className="mx-auto max-w-7xl px-4 py-6 sm:px-6">
        {toast.text && (
          <div
            className={`mb-5 flex items-center gap-2 rounded-xl border px-4 py-3 text-sm font-medium ${
              toast.type === 'error'
                ? 'border-red-200 bg-red-50 text-red-800'
                : 'border-emerald-200 bg-emerald-50 text-emerald-800'
            }`}
          >
            {toast.type === 'error' ? (
              <AlertCircle className="h-4 w-4 shrink-0" />
            ) : (
              <CheckCircle2 className="h-4 w-4 shrink-0" />
            )}
            <span>{toast.text}</span>
          </div>
        )}

        {/* TAB 1: OVERVIEW & STUDENTS */}
        {tab === 'overview' && (
          <div className="space-y-6">
            {/* KPI Cards */}
            <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4 xl:grid-cols-7">
              {[
                { label: 'Registrations', value: stats?.totalRegistrations ?? 0, icon: Users, accent: 'text-navy-900' },
                { label: 'Active Now', value: stats?.currentlyActiveParticipants ?? 0, icon: Activity, accent: 'text-sky-600' },
                { label: 'Completed', value: stats?.completedQuizzes ?? 0, icon: CheckCircle2, accent: 'text-blue-700' },
                { label: 'Qualified (21–25)', value: stats?.qualifiedStudents ?? 0, icon: Award, accent: 'text-emerald-700' },
                { label: 'Not Qualified', value: stats?.nonQualifiedStudents ?? 0, icon: XCircle, accent: 'text-red-600' },
                { label: 'Average Score', value: stats ? `${stats.averageScore}` : '0', icon: TrendingUp, accent: 'text-amber-700' },
                { label: 'Highest Score', value: stats ? `${stats.highestScore}/${stats.maxMarks}` : '0', icon: Trophy, accent: 'text-gold-600' },
              ].map((card) => (
                <div
                  key={card.label}
                  className="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm"
                >
                  <div className="flex items-center justify-between">
                    <span className="text-[11px] font-bold uppercase tracking-wide text-slate-500">
                      {card.label}
                    </span>
                    <card.icon className={`h-4 w-4 ${card.accent}`} />
                  </div>
                  <p className={`mt-2 text-2xl font-extrabold ${card.accent}`}>{card.value}</p>
                </div>
              ))}
            </div>

            {/* Filters & Export Bar */}
            <div className="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
              <div className="flex flex-wrap items-center gap-3">
                <div className="relative min-w-[220px] flex-1">
                  <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
                  <input
                    type="text"
                    placeholder="Search register number or name..."
                    value={filters.search}
                    onChange={(e) => setFilters((f) => ({ ...f, search: e.target.value }))}
                    className="w-full rounded-xl border border-slate-300 py-2 pl-9 pr-3 text-sm outline-none focus:border-navy-800"
                  />
                </div>

                <select
                  value={filters.department}
                  onChange={(e) => setFilters((f) => ({ ...f, department: e.target.value }))}
                  className="rounded-xl border border-slate-300 bg-white px-3 py-2 text-sm"
                >
                  <option value="">All Departments</option>
                  {(stats?.departments || []).map((d) => (
                    <option key={d} value={d}>{d}</option>
                  ))}
                </select>

                <select
                  value={filters.yearOfStudy}
                  onChange={(e) => setFilters((f) => ({ ...f, yearOfStudy: e.target.value }))}
                  className="rounded-xl border border-slate-300 bg-white px-3 py-2 text-sm"
                >
                  <option value="">All Years</option>
                  {(stats?.years || []).map((y) => (
                    <option key={y} value={y}>{y}</option>
                  ))}
                </select>

                <select
                  value={filters.qualified}
                  onChange={(e) => setFilters((f) => ({ ...f, qualified: e.target.value }))}
                  className="rounded-xl border border-slate-300 bg-white px-3 py-2 text-sm"
                >
                  <option value="">All Results</option>
                  <option value="true">Qualified (21–25)</option>
                  <option value="false">Not Qualified (0–20)</option>
                </select>

                <button
                  type="button"
                  onClick={() => handleExport('csv')}
                  className="inline-flex items-center gap-1.5 rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-xs font-bold text-navy-900 hover:bg-slate-50"
                >
                  <FileText className="h-4 w-4 text-navy-700" />
                  Export CSV
                </button>
                <button
                  type="button"
                  onClick={() => handleExport('excel')}
                  className="inline-flex items-center gap-1.5 rounded-xl bg-emerald-700 px-3.5 py-2 text-xs font-bold text-white hover:bg-emerald-600"
                >
                  <FileSpreadsheet className="h-4 w-4" />
                  Export Excel
                </button>
              </div>
            </div>

            {/* Students Table */}
            <div className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">
              <div className="overflow-x-auto">
                <table className="w-full min-w-[900px] text-left text-sm">
                  <thead className="bg-navy-900 text-xs uppercase tracking-wider text-skyaccent-100">
                    <tr>
                      <th className="px-4 py-3">Reg No</th>
                      <th className="px-4 py-3">Student Name</th>
                      <th className="px-4 py-3">Dept / Year</th>
                      <th className="px-4 py-3">Status</th>
                      <th className="px-4 py-3 text-center">C / W / U</th>
                      <th className="px-4 py-3 text-center">Score</th>
                      <th className="px-4 py-3">Reason</th>
                      <th className="px-4 py-3 text-right">Certificate</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100">
                    {!loading && students.length === 0 && (
                      <tr>
                        <td colSpan={8} className="px-4 py-10 text-center text-slate-500">
                          No participants match the current filters.
                        </td>
                      </tr>
                    )}
                    {students.map((s) => (
                      <tr key={s.attemptId} className="hover:bg-slate-50">
                        <td className="px-4 py-3 font-mono font-bold text-navy-900">{s.registerNumber}</td>
                        <td className="px-4 py-3 font-medium text-navy-900">{s.fullName}</td>
                        <td className="px-4 py-3 text-slate-600">{s.department} • {s.yearOfStudy}</td>
                        <td className="px-4 py-3">
                          {s.status === 'SUBMITTED' ? (
                            <span
                              className={`inline-flex rounded-full px-2.5 py-0.5 text-xs font-bold ${
                                s.qualified
                                  ? 'bg-emerald-100 text-emerald-800'
                                  : 'bg-red-100 text-red-700'
                              }`}
                            >
                              {s.qualified ? 'Qualified' : 'Not Qualified'}
                            </span>
                          ) : (
                            <span className="inline-flex rounded-full bg-sky-100 px-2.5 py-0.5 text-xs font-bold text-sky-800">
                              Active
                            </span>
                          )}
                        </td>
                        <td className="px-4 py-3 text-center font-mono text-xs text-slate-600">
                          {s.correctAnswers} / {s.wrongAnswers} / {s.unansweredQuestions}
                        </td>
                        <td className="px-4 py-3 text-center font-extrabold text-navy-900">
                          {s.score}/{s.totalQuestions}
                        </td>
                        <td className="px-4 py-3 text-xs font-semibold text-slate-600">
                          {s.submissionReason || '—'}
                        </td>
                        <td className="px-4 py-3 text-right">
                          {s.status === 'SUBMITTED' && s.qualified ? (
                            <button
                              type="button"
                              onClick={() => handleDownloadCert(s.attemptId, s.registerNumber)}
                              className="inline-flex items-center gap-1 rounded-lg bg-navy-900 px-2.5 py-1.5 text-xs font-semibold text-gold-300 hover:bg-navy-800"
                            >
                              <Download className="h-3.5 w-3.5" />
                              PDF
                            </button>
                          ) : (
                            <span className="text-xs text-slate-400">—</span>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}

        {/* TAB 2: MANAGE 25 QUESTIONS */}
        {tab === 'questions' && (
          <div className="space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <h2 className="font-display text-xl font-bold text-navy-900">
                Question Bank ({questions.length} Questions)
              </h2>
              <span className="rounded-lg bg-skyaccent-100 px-3 py-1 text-xs font-semibold text-navy-800">
                Answer key is protected and never sent to students
              </span>
            </div>

            {editingQuestion && (
              <div className="fixed inset-0 z-50 flex items-center justify-center bg-navy-950/60 p-4">
                <div className="max-h-[90vh] w-full max-w-2xl overflow-y-auto rounded-2xl bg-white p-6 shadow-2xl">
                  <h3 className="font-display text-lg font-bold text-navy-900">
                    Edit Question #{editingQuestion.questionNumber}
                  </h3>
                  <div className="mt-4 space-y-3">
                    <div>
                      <label className="text-xs font-bold uppercase text-slate-500">Question Text</label>
                      <textarea
                        rows={3}
                        value={editingQuestion.questionText}
                        onChange={(e) => setEditingQuestion({ ...editingQuestion, questionText: e.target.value })}
                        className="mt-1 w-full rounded-xl border border-slate-300 p-3 text-sm"
                      />
                    </div>
                    <div className="space-y-2">
                      <label className="text-xs font-bold uppercase text-slate-500">Options (select exact correct answer)</label>
                      {editingQuestion.options.map((opt, idx) => (
                        <div key={opt.optionKey} className="flex items-center gap-2">
                          <input
                            type="radio"
                            name="correctOption"
                            checked={opt.correct}
                            onChange={() =>
                              setEditingQuestion({
                                ...editingQuestion,
                                options: editingQuestion.options.map((o, i) => ({
                                  ...o,
                                  correct: i === idx,
                                })),
                              })
                            }
                          />
                          <span className="w-6 font-bold text-navy-900">{opt.optionKey})</span>
                          <input
                            type="text"
                            value={opt.optionText}
                            onChange={(e) =>
                              setEditingQuestion({
                                ...editingQuestion,
                                options: editingQuestion.options.map((o, i) =>
                                  i === idx ? { ...o, optionText: e.target.value } : o
                                ),
                              })
                            }
                            className="flex-1 rounded-lg border border-slate-300 px-3 py-1.5 text-sm"
                          />
                        </div>
                      ))}
                    </div>
                  </div>
                  <div className="mt-6 flex justify-end gap-2">
                    <button
                      type="button"
                      onClick={() => setEditingQuestion(null)}
                      className="rounded-xl border border-slate-300 px-4 py-2 text-sm font-semibold text-slate-700"
                    >
                      Cancel
                    </button>
                    <button
                      type="button"
                      onClick={handleSaveQuestion}
                      className="inline-flex items-center gap-1.5 rounded-xl bg-navy-900 px-5 py-2 text-sm font-bold text-gold-300"
                    >
                      <Save className="h-4 w-4" />
                      Save Changes
                    </button>
                  </div>
                </div>
              </div>
            )}

            <div className="grid gap-3">
              {questions.map((q) => (
                <div key={q.id} className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
                  <div className="flex flex-wrap items-start justify-between gap-2">
                    <div>
                      <span className="inline-block rounded-full bg-navy-900 px-2.5 py-0.5 text-xs font-bold text-gold-300">
                        Q{q.questionNumber}
                      </span>
                      <span className="ml-2 text-xs text-slate-500">{q.sectionTitle}</span>
                      <h3 className="mt-2 font-semibold text-navy-900">{q.questionText}</h3>
                    </div>
                    <button
                      type="button"
                      onClick={() => setEditingQuestion(JSON.parse(JSON.stringify(q)))}
                      className="rounded-lg border border-slate-300 px-3 py-1.5 text-xs font-semibold text-navy-800 hover:bg-slate-50"
                    >
                      Edit
                    </button>
                  </div>
                  <div className="mt-3 grid gap-2 sm:grid-cols-2">
                    {q.options.map((opt) => (
                      <div
                        key={opt.id}
                        className={`rounded-lg border px-3 py-2 text-xs ${
                          opt.correct
                            ? 'border-emerald-400 bg-emerald-50 font-bold text-emerald-900'
                            : 'border-slate-200 bg-slate-50 text-slate-700'
                        }`}
                      >
                        {opt.optionKey}) {opt.optionText} {opt.correct && '✓'}
                      </div>
                    ))}
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* TAB 3: QUIZ CONTROLS */}
        {tab === 'controls' && settings && (
          <div className="grid gap-6 lg:grid-cols-2">
            <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm space-y-5">
              <h2 className="font-display text-xl font-bold text-navy-900">Live Quiz Controls</h2>

              {[
                {
                  key: 'registrationEnabled',
                  title: 'Student Registration',
                  desc: 'Allow new students to register and start an attempt.',
                },
                {
                  key: 'quizOpen',
                  title: 'Quiz Open Status',
                  desc: 'When closed, no new attempts can begin. Close before releasing answer key.',
                },
                {
                  key: 'answerKeyVisible',
                  title: 'Publish Answer Key After Quiz Closes',
                  desc: 'Students can only view the answer key once Quiz Open is turned OFF.',
                },
              ].map((toggle) => (
                <div
                  key={toggle.key}
                  className="flex items-center justify-between gap-4 rounded-xl border border-slate-200 p-4"
                >
                  <div>
                    <p className="text-sm font-bold text-navy-900">{toggle.title}</p>
                    <p className="text-xs text-slate-500">{toggle.desc}</p>
                  </div>
                  <button
                    type="button"
                    onClick={() => {
                      const next = { ...settings, [toggle.key]: !settings[toggle.key] };
                      setSettings(next);
                      handleSaveSettings(next);
                    }}
                    className={`rounded-full px-4 py-1.5 text-xs font-bold transition ${
                      settings[toggle.key]
                        ? 'bg-emerald-600 text-white'
                        : 'bg-slate-300 text-slate-700'
                    }`}
                  >
                    {settings[toggle.key] ? 'ENABLED' : 'DISABLED'}
                  </button>
                </div>
              ))}
            </div>

            <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm space-y-4">
              <h2 className="font-display text-xl font-bold text-navy-900">Event Details</h2>
              <div>
                <label className="text-xs font-bold uppercase text-slate-500">College Name</label>
                <input
                  type="text"
                  value={settings.collegeName}
                  onChange={(e) => setSettings({ ...settings, collegeName: e.target.value })}
                  className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="text-xs font-bold uppercase text-slate-500">Event Title</label>
                <input
                  type="text"
                  value={settings.eventTitle}
                  onChange={(e) => setSettings({ ...settings, eventTitle: e.target.value })}
                  className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm"
                />
              </div>
              <div className="grid gap-3 sm:grid-cols-2">
                <div>
                  <label className="text-xs font-bold uppercase text-slate-500">Event Date</label>
                  <input
                    type="text"
                    value={settings.eventDate}
                    onChange={(e) => setSettings({ ...settings, eventDate: e.target.value })}
                    className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm"
                  />
                </div>
                <div>
                  <label className="text-xs font-bold uppercase text-slate-500">Duration (Minutes)</label>
                  <input
                    type="number"
                    min={1}
                    max={180}
                    value={settings.durationMinutes}
                    onChange={(e) => setSettings({ ...settings, durationMinutes: Number(e.target.value) })}
                    className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm"
                  />
                </div>
              </div>
              <button
                type="button"
                onClick={() => handleSaveSettings()}
                className="inline-flex items-center gap-2 rounded-xl bg-navy-900 px-5 py-2.5 text-sm font-bold text-gold-300 hover:bg-navy-800"
              >
                <Save className="h-4 w-4" />
                Save Event Settings
              </button>
            </div>
          </div>
        )}

        {/* TAB 4: CERTIFICATE TEMPLATE */}
        {tab === 'certificate' && settings && (
          <div className="grid gap-6 lg:grid-cols-12">
            <div className="lg:col-span-5 space-y-4">
              <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
                <h2 className="font-display text-xl font-bold text-navy-900">
                  Original College Certificate Template
                </h2>
                <p className="mt-1 text-xs text-slate-600 leading-relaxed">
                  Upload your original PNG, JPG, or single-page PDF certificate. Dimensions and
                  design are preserved untouched while qualified student details are overlaid cleanly.
                </p>

                <label className="mt-4 flex cursor-pointer items-center justify-center gap-2 rounded-xl border-2 border-dashed border-navy-700/40 bg-skyaccent-50 px-4 py-6 text-sm font-semibold text-navy-900 transition hover:border-gold-500">
                  <Upload className="h-5 w-5 text-gold-600" />
                  <span>{uploading ? 'Uploading...' : 'Upload Certificate Template (PNG/JPG/PDF)'}</span>
                  <input
                    type="file"
                    accept="image/png,image/jpeg,application/pdf"
                    onChange={handleUploadTemplate}
                    className="hidden"
                  />
                </label>

                {settings.templateUploaded && (
                  <p className="mt-3 text-xs text-emerald-700 font-medium">
                    Active template: {settings.templateFilename} ({settings.templateWidthPx}×{settings.templateHeightPx}px)
                  </p>
                )}
              </div>

              <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm space-y-3">
                <h3 className="text-sm font-bold text-navy-900">Text Position &amp; Field Controls</h3>
                <div className="flex items-center justify-between">
                  <span className="text-xs font-semibold text-slate-600">Text Color</span>
                  <input
                    type="color"
                    value={settings.certTextColorHex}
                    onChange={(e) => setSettings({ ...settings, certTextColorHex: e.target.value })}
                    className="h-8 w-14 rounded border border-slate-300"
                  />
                </div>

                {certFields.map((f) => (
                  <div
                    key={f.id}
                    onClick={() => setActiveField(f.id)}
                    className={`rounded-xl border p-3 text-xs transition ${
                      activeField === f.id
                        ? 'border-gold-500 bg-gold-100/35 ring-1 ring-gold-400/50'
                        : 'border-slate-100 bg-slate-50'
                    }`}
                  >
                    <div className="flex items-center justify-between font-bold text-navy-900">
                      <span>{f.label}</span>
                      {f.showKey && (
                        <label className="inline-flex items-center gap-1 font-medium">
                          <input
                            type="checkbox"
                            checked={settings[f.showKey]}
                            onChange={(e) => setSettings({ ...settings, [f.showKey]: e.target.checked })}
                          />
                          Show
                        </label>
                      )}
                    </div>
                    <div className="mt-2 grid grid-cols-3 gap-2">
                      <label>
                        X ({Math.round(settings[f.xKey] * 100)}%)
                        <input
                          type="range" min="0.03" max="0.97" step="0.005"
                          value={settings[f.xKey]}
                          onChange={(e) => setSettings({ ...settings, [f.xKey]: Number(e.target.value) })}
                          className="w-full"
                        />
                      </label>
                      <label>
                        Y ({Math.round(settings[f.yKey] * 100)}%)
                        <input
                          type="range" min="0.03" max="0.97" step="0.005"
                          value={settings[f.yKey]}
                          onChange={(e) => setSettings({ ...settings, [f.yKey]: Number(e.target.value) })}
                          className="w-full"
                        />
                      </label>
                      <label>
                        Size ({settings[f.sizeKey]}pt)
                        <input
                          type="number" min="8" max="60"
                          value={settings[f.sizeKey]}
                          onChange={(e) => setSettings({ ...settings, [f.sizeKey]: Number(e.target.value) })}
                          className="w-full rounded border border-slate-300 px-1.5 py-0.5"
                        />
                      </label>
                    </div>
                  </div>
                ))}

                <button
                  type="button"
                  onClick={() => handleSaveSettings()}
                  className="flex w-full items-center justify-center gap-2 rounded-xl bg-navy-900 py-2.5 text-sm font-bold text-gold-300 hover:bg-navy-800"
                >
                  <Save className="h-4 w-4" />
                  Save Alignment Settings
                </button>
              </div>
            </div>

            <div className="lg:col-span-7">
              <div className="sticky top-28 rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div>
                    <h3 className="text-sm font-bold text-navy-900">
                      Interactive Certificate Preview
                    </h3>
                    <p className="text-xs text-slate-500">
                      Drag any text field directly onto your certificate to position it (auto-snaps to center), then click <strong>Save Alignment Settings</strong>.
                    </p>
                  </div>
                  <button
                    type="button"
                    onClick={() => handleSaveSettings()}
                    className="inline-flex items-center gap-1.5 rounded-lg bg-navy-900 px-3 py-1.5 text-xs font-bold text-gold-300 hover:bg-navy-800"
                  >
                    <Save className="h-3.5 w-3.5" />
                    Save
                  </button>
                </div>

                <div
                  ref={previewContainerRef}
                  onPointerMove={handlePreviewPointerMove}
                  onPointerUp={handlePreviewPointerUp}
                  onPointerCancel={handlePreviewPointerUp}
                  onPointerLeave={handlePreviewPointerUp}
                  className="relative mt-3 select-none touch-none overflow-hidden rounded-xl border border-slate-300 bg-slate-100"
                  style={{
                    aspectRatio:
                      settings.templateWidthPx && settings.templateHeightPx
                        ? `${settings.templateWidthPx} / ${settings.templateHeightPx}`
                        : '1.414 / 1',
                  }}
                >
                  {templatePreviewUrl && settings.templateContentType !== 'application/pdf' ? (
                    <img
                      src={templatePreviewUrl}
                      alt="Certificate template"
                      draggable={false}
                      className="pointer-events-none h-full w-full object-fill"
                    />
                  ) : (
                    <div className="pointer-events-none flex h-full w-full flex-col items-center justify-center border-8 border-navy-900 bg-white p-6 text-center">
                      <p className="font-display text-sm uppercase tracking-widest text-navy-900">
                        {settings.collegeName}
                      </p>
                      <p className="font-display text-2xl font-bold text-gold-600">
                        {settings.templateUploaded ? 'PDF Template Active' : 'Certificate of Merit (Default Preview)'}
                      </p>
                    </div>
                  )}

                  {/* Alignment center guides while dragging */}
                  {draggingField && (
                    <>
                      <div
                        className={`pointer-events-none absolute inset-y-0 left-1/2 -translate-x-1/2 border-l border-dashed ${
                          settings[draggingField.xKey] === 0.5 ? 'border-emerald-500 border-l-2' : 'border-navy-700/35'
                        }`}
                      />
                      <div
                        className={`pointer-events-none absolute inset-x-0 top-1/2 -translate-y-1/2 border-t border-dashed ${
                          settings[draggingField.yKey] === 0.5 ? 'border-emerald-500 border-t-2' : 'border-navy-700/35'
                        }`}
                      />
                    </>
                  )}

                  {/* Draggable Overlay Fields */}
                  {certFields
                    .filter((f) => f.show)
                    .map((f) => {
                      const isDragging = draggingField?.id === f.id;
                      const isSelected = activeField === f.id;
                      return (
                        <div
                          key={f.id}
                          role="button"
                          tabIndex={0}
                          onPointerDown={(e) => handleFieldPointerDown(e, f)}
                          title={`Drag to move ${f.label} (${Math.round(settings[f.xKey] * 100)}%, ${Math.round(settings[f.yKey] * 100)}%)`}
                          className={`absolute -translate-x-1/2 -translate-y-1/2 whitespace-nowrap rounded px-2 py-0.5 transition-shadow ${
                            isDragging
                              ? 'z-20 cursor-grabbing border-2 border-gold-500 bg-white/85 shadow-lg ring-2 ring-gold-400/50'
                              : isSelected
                              ? 'z-10 cursor-grab border border-dashed border-navy-800 bg-white/65 shadow-sm'
                              : 'z-10 cursor-grab border border-dashed border-transparent bg-white/40 hover:border-navy-700/60 hover:bg-white/70'
                          } ${f.bold ? 'font-bold' : 'font-medium'}`}
                          style={{
                            left: `${settings[f.xKey] * 100}%`,
                            top: `${settings[f.yKey] * 100}%`,
                            color: settings.certTextColorHex,
                            fontSize: `${Math.max(8, Math.round(settings[f.sizeKey] * 0.55))}px`,
                          }}
                        >
                          {f.text}
                          {isDragging && (
                            <span className="ml-1.5 rounded bg-navy-900 px-1 py-0.5 font-mono text-[9px] font-bold text-gold-300">
                              {Math.round(settings[f.xKey] * 100)}%, {Math.round(settings[f.yKey] * 100)}%
                            </span>
                          )}
                        </div>
                      );
                    })}
                </div>
              </div>
            </div>
          </div>
        )}
      </main>
    </div>
  );
}
