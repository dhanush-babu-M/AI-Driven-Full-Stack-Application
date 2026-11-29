import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { Navigate, useNavigate, useParams } from 'react-router-dom';
import { addMonths, format, parseISO, subMonths } from 'date-fns';
import { Cell, Pie, PieChart, ResponsiveContainer, Tooltip } from 'recharts';
import {
  exportMonthlyReport,
  fetchMonthlyReport,
  regenerateMonthlyReport,
  updateLearningTargets,
} from '../api/client';
import Card from '../components/Card';
import ErrorBanner from '../components/ErrorBanner';
import ProgressBar from '../components/ProgressBar';
import SourceTag from '../components/SourceTag';
import Toast from '../components/Toast';
import LearningTargetsModal from '../components/reports/LearningTargetsModal';
import ReportExtraSections from '../components/reports/ReportExtraSections';
import { useAuth } from '../context/AuthContext';

const PLATFORM_COLORS = {
  LeetCode: '#2563EB',
  CodingBat: '#0D9488',
  Others: '#F59E0B',
};

function getCurrentMonthInTimeZone(timeZone) {
  try {
    const parts = new Intl.DateTimeFormat('en-CA', {
      timeZone: timeZone || 'Asia/Kolkata',
      year: 'numeric',
      month: '2-digit',
    }).formatToParts(new Date());
    const y = parts.find((p) => p.type === 'year')?.value;
    const m = parts.find((p) => p.type === 'month')?.value;
    return `${y}-${m}`;
  } catch {
    return format(new Date(), 'yyyy-MM');
  }
}

function isValidYearMonth(value) {
  return /^\d{4}-(0[1-9]|1[0-2])$/.test(value || '');
}

function formatUtcTimestamp(iso) {
  if (!iso) return '—';
  try {
    return new Date(iso).toLocaleString();
  } catch {
    return iso;
  }
}

function ChangeChip({ delta, unit = '', prevMonth }) {
  if (delta === null || delta === undefined) {
    return (
      <span className="inline-flex items-center rounded-pill bg-slate-100 px-2.5 py-0.5 text-[11px] font-medium text-muted">
        No {prevMonth} data
      </span>
    );
  }
  const positive = delta >= 0;
  const formatted = positive ? `+${delta}${unit}` : `${delta}${unit}`;
  return (
    <span
      className={`inline-flex items-center rounded-pill px-2.5 py-0.5 text-[11px] font-semibold ${
        positive ? 'bg-completed-soft text-completed' : 'bg-skipped-soft text-skipped'
      }`}
    >
      {formatted} vs {prevMonth}
    </span>
  );
}

export function ReportsRedirect() {
  const { user } = useAuth();
  const currentMonth = useMemo(() => getCurrentMonthInTimeZone(user?.timeZone), [user?.timeZone]);
  return <Navigate to={`/app/reports/${currentMonth}`} replace />;
}

export default function MonthlyReportPage() {
  const { yearMonth } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const currentMonth = useMemo(() => getCurrentMonthInTimeZone(user?.timeZone), [user?.timeZone]);

  const [report, setReport] = useState(null);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');
  const [regenerating, setRegenerating] = useState(false);
  const [exportMenuOpen, setExportMenuOpen] = useState(false);
  const [targetsModalOpen, setTargetsModalOpen] = useState(false);
  const [savingTargets, setSavingTargets] = useState(false);
  const [toast, setToast] = useState({ message: '', type: 'info' });
  const exportMenuRef = useRef(null);

  const validMonth = isValidYearMonth(yearMonth);

  useEffect(() => {
    if (!validMonth) {
      navigate(`/app/reports/${currentMonth}`, { replace: true });
    }
  }, [validMonth, currentMonth, navigate]);

  useEffect(() => {
    const handleOutside = (e) => {
      if (exportMenuRef.current && !exportMenuRef.current.contains(e.target)) {
        setExportMenuOpen(false);
      }
    };
    document.addEventListener('mousedown', handleOutside);
    return () => document.removeEventListener('mousedown', handleOutside);
  }, []);

  const loadReport = useCallback(async () => {
    if (!validMonth) return;
    setLoading(true);
    setLoadError('');
    try {
      const data = await fetchMonthlyReport(yearMonth);
      setReport(data);
    } catch (err) {
      const msg = err?.message || 'Unable to load monthly report.';
      setLoadError(msg);
      setToast({ message: msg, type: 'error' });
    } finally {
      setLoading(false);
    }
  }, [yearMonth, validMonth]);

  useEffect(() => {
    loadReport();
  }, [loadReport]);

  const shiftMonth = (delta) => {
    if (!validMonth) return;
    const base = parseISO(`${yearMonth}-01`);
    const next = delta > 0 ? addMonths(base, delta) : subMonths(base, Math.abs(delta));
    navigate(`/app/reports/${format(next, 'yyyy-MM')}`);
  };

  const handleRegenerate = async () => {
    if (regenerating || !validMonth) return;
    setRegenerating(true);
    try {
      const updated = await regenerateMonthlyReport(yearMonth);
      setReport(updated);
      setToast({
        message:
          updated?.aiSummary?.source === 'AI'
            ? 'AI summary regenerated from your saved monthly snapshot.'
            : updated?.aiSummary?.notice || 'Updated calculated summary from your saved records.',
        type: updated?.aiSummary?.source === 'AI' ? 'success' : 'info',
      });
    } catch (err) {
      setToast({
        message:
          err?.status === 429
            ? err.message || 'Rate limit reached. Please wait a moment before regenerating.'
            : err?.message || 'Could not regenerate summary.',
        type: err?.status === 429 ? 'warning' : 'error',
      });
    } finally {
      setRegenerating(false);
    }
  };

  const handleDownloadJson = async () => {
    setExportMenuOpen(false);
    try {
      const payload = await exportMonthlyReport(yearMonth);
      const blob = new Blob([JSON.stringify(payload, null, 2)], { type: 'application/json' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `pathpilot-monthly-report-${yearMonth}.json`;
      document.body.appendChild(a);
      a.click();
      a.remove();
      URL.revokeObjectURL(url);
      setToast({ message: `Exported ${yearMonth} JSON snapshot.`, type: 'success' });
    } catch (err) {
      setToast({ message: err?.message || 'Failed to export report JSON.', type: 'error' });
    }
  };

  const handlePrintPdf = () => {
    setExportMenuOpen(false);
    window.print();
  };

  const handleSaveLearningTargets = async (targets) => {
    setSavingTargets(true);
    try {
      await updateLearningTargets(targets);
      setTargetsModalOpen(false);
      await loadReport();
      setToast({ message: 'Learning target hours updated.', type: 'success' });
    } catch (err) {
      setToast({ message: err?.message || 'Could not save learning targets.', type: 'error' });
    } finally {
      setSavingTargets(false);
    }
  };

  if (!validMonth) {
    return null;
  }

  const statCards = report?.statCards;
  const codingPractice = report?.codingPractice;
  const donutData = (codingPractice?.platforms || []).filter((p) => p.entriesCount > 0);
  const aiSummary = report?.aiSummary;
  const monthlyGoals = report?.monthlyGoals;
  const availableMonths = report?.availableMonths || [];
  const discoveredTopics = (report?.learningProgress || []).map((l) => l.topic);

  return (
    <div className="space-y-6">
      {/* Print-Only A4 Report Header */}
      <div className="hidden print:block border-b-2 border-ink pb-4 mb-4">
        <div className="flex items-start justify-between gap-4">
          <div>
            <p className="text-xs font-semibold uppercase tracking-wider text-muted">PathPilot Monthly Report</p>
            <h1 className="text-2xl font-bold text-ink">{report?.monthLabel || yearMonth}</h1>
            <p className="text-xs text-body mt-1">
              Prepared for <span className="font-semibold text-ink">{report?.userFullName || user?.fullName}</span> · Time zone:{' '}
              {report?.timeZone || user?.timeZone || 'Asia/Kolkata'}
            </p>
          </div>
          <div className="text-right text-xs text-muted">
            <p>Generated: {formatUtcTimestamp(report?.lastRecomputedAtUtc || new Date().toISOString())}</p>
            <p className="mt-1">Reproducible snapshot from saved records</p>
          </div>
        </div>
        <div className="mt-3 flex flex-wrap items-center gap-2 text-[10px] text-muted">
          <span className="font-semibold text-ink">Source Legend:</span>
          <SourceTag source="MANUAL" />
          <SourceTag source="IMPORTED" />
          <SourceTag source="CALCULATED" />
          <SourceTag source="AI" />
          <SourceTag source="RULE" />
        </div>
      </div>

      {/* Screen Header */}
      <header className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between print:hidden">
        <div>
          <p className="text-xs font-medium uppercase tracking-wider text-muted mb-1">Reports</p>
          <div className="flex flex-wrap items-center gap-2.5">
            <h1 className="text-2xl font-bold text-ink tracking-tight">Monthly Report</h1>
            {report?.updatedJustNow && (
              <span className="rounded-pill bg-completed-soft border border-completed/30 px-2.5 py-0.5 text-[11px] font-semibold text-completed">
                Updated just now
              </span>
            )}
            {report?.snapshotClosed && (
              <span className="rounded-pill bg-slate-100 border border-border px-2.5 py-0.5 text-[11px] font-medium text-muted">
                Snapshot closed
              </span>
            )}
          </div>
          <p className="text-sm text-muted mt-1">Your progress, achievements and insights for the month.</p>
          {report?.lastRecomputedAtUtc && (
            <p className="text-[11px] text-muted mt-1">
              Last recomputed: {formatUtcTimestamp(report.lastRecomputedAtUtc)}
            </p>
          )}
        </div>

        <div className="flex flex-wrap items-center gap-2">
          {/* Month selector: prev/next + months-with-data picker */}
          <div className="inline-flex items-center rounded-pill border border-border bg-surface p-1 shadow-sm">
            <button
              type="button"
              onClick={() => shiftMonth(-1)}
              aria-label="Previous month"
              className="rounded-pill px-2.5 py-1 text-sm font-semibold text-body hover:bg-canvas hover:text-ink"
            >
              ‹
            </button>

            <select
              aria-label="Choose month with data"
              value={yearMonth}
              onChange={(e) => e.target.value && navigate(`/app/reports/${e.target.value}`)}
              className="bg-transparent px-2 py-1 text-xs sm:text-sm font-semibold text-ink focus:outline-none cursor-pointer"
            >
              {availableMonths.length === 0 ? (
                <option value={yearMonth}>{yearMonth}</option>
              ) : (
                availableMonths.map((m) => (
                  <option key={m.month} value={m.month}>
                    {m.label}
                  </option>
                ))
              )}
            </select>

            <button
              type="button"
              onClick={() => shiftMonth(1)}
              aria-label="Next month"
              className="rounded-pill px-2.5 py-1 text-sm font-semibold text-body hover:bg-canvas hover:text-ink"
            >
              ›
            </button>
          </div>

          <button
            type="button"
            onClick={handlePrintPdf}
            className="rounded-pill border border-border bg-surface px-3.5 py-2 text-xs sm:text-sm font-semibold text-ink hover:bg-canvas"
          >
            Print / Save as PDF
          </button>

          <div className="relative" ref={exportMenuRef}>
            <button
              type="button"
              onClick={() => setExportMenuOpen((prev) => !prev)}
              className="inline-flex items-center gap-1.5 rounded-pill bg-primary px-4 py-2 text-xs sm:text-sm font-semibold text-white hover:bg-primary-hover shadow-sm"
            >
              <span>Export Report</span>
              <span aria-hidden="true">▾</span>
            </button>

            {exportMenuOpen && (
              <div className="absolute right-0 mt-2 w-56 rounded-card border border-border bg-surface p-1.5 shadow-card-hover z-30">
                <button
                  type="button"
                  onClick={handlePrintPdf}
                  className="w-full text-left rounded-xl px-3 py-2 text-xs font-semibold text-ink hover:bg-canvas"
                >
                  Print / Save as PDF (A4)
                </button>
                <button
                  type="button"
                  onClick={handleDownloadJson}
                  className="w-full text-left rounded-xl px-3 py-2 text-xs font-semibold text-ink hover:bg-canvas"
                >
                  Download JSON Snapshot
                </button>
              </div>
            )}
          </div>
        </div>
      </header>

      {loading ? (
        <Card>
          <p className="text-sm text-muted py-6 text-center">Loading monthly report for {yearMonth}...</p>
        </Card>
      ) : !report ? (
        <ErrorBanner message={loadError || `Could not load report for ${yearMonth}.`} onRetry={loadReport} />
      ) : (
        <>
          {!report.hasAnyData && (
            <Card className="border-dashed bg-canvas/50 print-avoid-break">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                  <h2 className="text-sm font-bold text-ink">No records logged in {report.monthLabel}</h2>
                  <p className="text-xs text-muted mt-0.5">
                    Every section below shows an honest empty state — PathPilot never invents missing activity.
                  </p>
                </div>
                <SourceTag source="CALCULATED" />
              </div>
            </Card>
          )}

          {/* ROW 1: Four Stat Cards */}
          <section aria-label="Monthly Highlights" className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
            <Card className="flex flex-col justify-between gap-3 print-avoid-break">
              <div className="flex items-start justify-between gap-2">
                <div className="flex items-center gap-2">
                  <span className="flex h-8 w-8 items-center justify-center rounded-xl bg-primary-soft text-primary">
                    <svg className="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                      <path strokeLinecap="round" strokeLinejoin="round" d="M12 6v6l4 2M12 22a10 10 0 1 0 0-20 10 10 0 0 0 0 20z" />
                    </svg>
                  </span>
                  <span className="text-xs font-semibold uppercase tracking-wider text-muted">Learning Hours</span>
                </div>
                <SourceTag source="MANUAL" />
              </div>
              <div>
                <div className="text-2xl font-bold text-ink tracking-tight">{statCards?.learningHours ?? 0} hrs</div>
                <p className="text-xs text-muted mt-0.5">
                  {statCards?.learningMinutes ?? 0} mins across {statCards?.learningEntriesCount ?? 0} entry(ies)
                </p>
              </div>
              <div>
                <ChangeChip
                  delta={statCards?.learningHoursChangeVsPrev}
                  unit="h"
                  prevMonth={report.prevMonth}
                />
              </div>
            </Card>

            <Card className="flex flex-col justify-between gap-3 print-avoid-break">
              <div className="flex items-start justify-between gap-2">
                <div className="flex items-center gap-2">
                  <span className="flex h-8 w-8 items-center justify-center rounded-xl bg-completed-soft text-completed">
                    <svg className="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                      <path strokeLinecap="round" strokeLinejoin="round" d="M8 9l-4 3 4 3M16 9l4 3-4 3M13 6l-2 12" />
                    </svg>
                  </span>
                  <span className="text-xs font-semibold uppercase tracking-wider text-muted">Coding Problems</span>
                </div>
                <SourceTag source="MANUAL" />
              </div>
              <div>
                <div className="text-2xl font-bold text-ink tracking-tight">
                  {statCards?.codingSolvedCount ?? 0} solved
                </div>
                <p className="text-xs text-muted mt-0.5">
                  {statCards?.codingAttemptedTotal ?? 0} total ({statCards?.codingInProgressCount ?? 0} attempted ·{' '}
                  {statCards?.codingPracticedCount ?? 0} practiced)
                </p>
              </div>
              <div>
                <ChangeChip delta={statCards?.codingSolvedChangeVsPrev} prevMonth={report.prevMonth} />
              </div>
            </Card>

            <Card className="flex flex-col justify-between gap-3 print-avoid-break">
              <div className="flex items-start justify-between gap-2">
                <div className="flex items-center gap-2">
                  <span className="flex h-8 w-8 items-center justify-center rounded-xl bg-pending-soft text-amber-700">
                    <svg className="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                      <path strokeLinecap="round" strokeLinejoin="round" d="M4 21V5a1 1 0 0 1 1-1h11l-2 4 2 4H5" />
                    </svg>
                  </span>
                  <span className="text-xs font-semibold uppercase tracking-wider text-muted">Project Milestones</span>
                </div>
                <SourceTag source="CALCULATED" />
              </div>
              <div>
                <div className="text-2xl font-bold text-ink tracking-tight">
                  {statCards?.milestonesCompletedInMonth ?? 0}
                </div>
                <p className="text-xs text-muted mt-0.5">
                  completed ({statCards?.milestonesPlannedInMonth ?? 0} in month)
                </p>
              </div>
              <div>
                <ChangeChip delta={statCards?.milestonesCompletedChangeVsPrev} prevMonth={report.prevMonth} />
              </div>
            </Card>

            <Card className="flex flex-col justify-between gap-3 print-avoid-break">
              <div className="flex items-start justify-between gap-2">
                <div className="flex items-center gap-2">
                  <span className="flex h-8 w-8 items-center justify-center rounded-xl bg-indigo-50 text-indigo-700">
                    <svg className="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                      <rect x="2" y="7" width="20" height="14" rx="2" />
                      <path strokeLinecap="round" d="M16 7V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v2" />
                    </svg>
                  </span>
                  <span className="text-xs font-semibold uppercase tracking-wider text-muted">Job Applications</span>
                </div>
                <SourceTag source="MANUAL" />
              </div>
              <div>
                <div className="text-2xl font-bold text-ink tracking-tight">
                  {statCards?.jobApplicationsSubmitted ?? 0}
                </div>
                <p className="text-xs text-muted mt-0.5">submitted in {report.monthLabel}</p>
              </div>
              <div>
                <ChangeChip delta={statCards?.jobApplicationsChangeVsPrev} prevMonth={report.prevMonth} />
              </div>
            </Card>
          </section>

          {/* ROW 2: Learning Progress, Coding Practice Donut, Projects Progress, Technologies Learned */}
          <section className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            {/* Learning Progress */}
            <Card className="print-avoid-break">
              <div className="flex flex-wrap items-center justify-between gap-2 pb-3 border-b border-border/70">
                <div>
                  <h2 className="text-base font-bold text-ink">Learning Progress</h2>
                  <p className="text-xs text-muted mt-0.5">
                    Shows recorded / target % only when you define a target for that technology.
                  </p>
                </div>
                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={() => setTargetsModalOpen(true)}
                    className="print:hidden rounded-pill border border-border bg-surface px-3 py-1 text-[11px] font-semibold text-primary hover:bg-primary-soft"
                  >
                    Set targets
                  </button>
                  <SourceTag source="MANUAL" />
                </div>
              </div>

              {!report.learningProgress?.length ? (
                <div className="py-8 text-center">
                  <p className="text-sm font-medium text-ink">No learning records this month</p>
                  <p className="mt-1 text-xs text-muted">
                    Log topics and minutes in Daily Planner → What I learned today.
                  </p>
                </div>
              ) : (
                <ul className="mt-4 space-y-3.5">
                  {report.learningProgress.map((item) => (
                    <li key={item.topic} className="space-y-1.5">
                      <div className="flex items-center justify-between gap-2 text-xs">
                        <span className="font-semibold text-ink truncate">{item.topic}</span>
                        {item.targetHours != null && item.percent != null ? (
                          <span className="font-semibold text-primary shrink-0">
                            {item.recordedHours} / {item.targetHours} hrs ({item.percent}%)
                          </span>
                        ) : (
                          <span className="font-medium text-body shrink-0">
                            {item.recordedHours} hrs <span className="text-muted">(no target set)</span>
                          </span>
                        )}
                      </div>

                      {item.targetHours != null && item.percent != null ? (
                        <ProgressBar value={item.percent} />
                      ) : (
                        <div className="h-2 rounded-pill bg-slate-100 overflow-hidden">
                          <div className="h-full w-full bg-primary/25 rounded-pill" />
                        </div>
                      )}
                    </li>
                  ))}
                </ul>
              )}
            </Card>

            {/* Coding Practice Donut */}
            <Card className="print-avoid-break">
              <div className="flex flex-wrap items-center justify-between gap-2 pb-3 border-b border-border/70">
                <div>
                  <h2 className="text-base font-bold text-ink">Coding Practice</h2>
                  <p className="text-xs text-muted mt-0.5">
                    Counted strictly from manual practice records (Manual)
                  </p>
                </div>
                <SourceTag source={codingPractice?.source || 'MANUAL'} />
              </div>

              {!codingPractice?.totalEntries ? (
                <div className="py-8 text-center">
                  <p className="text-sm font-medium text-ink">No coding records this month</p>
                  <p className="mt-1 text-xs text-muted">
                    Log manual problem practice on the Coding Activity page to see your breakdown.
                  </p>
                </div>
              ) : (
                <div className="mt-4 flex flex-col sm:flex-row items-center gap-6">
                  <div
                    role="img"
                    aria-label={`Coding practice donut chart: ${codingPractice.totalEntries} manual entries (${codingPractice.solvedCount} solved)`}
                    className="relative h-48 w-48 shrink-0"
                  >
                    <ResponsiveContainer width="100%" height="100%">
                      <PieChart>
                        <Pie
                          data={donutData}
                          dataKey="entriesCount"
                          nameKey="platform"
                          cx="50%"
                          cy="50%"
                          innerRadius={52}
                          outerRadius={78}
                          paddingAngle={3}
                        >
                          {donutData.map((entry) => (
                            <Cell
                              key={entry.platform}
                              fill={PLATFORM_COLORS[entry.platform] || '#64748B'}
                            />
                          ))}
                        </Pie>
                        <Tooltip />
                      </PieChart>
                    </ResponsiveContainer>
                    <div className="pointer-events-none absolute inset-0 flex flex-col items-center justify-center text-center">
                      <span className="text-2xl font-bold text-ink leading-none">
                        {codingPractice.totalEntries}
                      </span>
                      <span className="text-[11px] font-medium text-muted mt-1">Manual</span>
                    </div>
                  </div>

                  <div className="flex-1 w-full space-y-2.5">
                    {(codingPractice.platforms || []).map((slice) => (
                      <div
                        key={slice.platform}
                        className="flex items-center justify-between rounded-xl border border-border/70 bg-canvas/50 px-3 py-2 text-xs"
                      >
                        <div className="flex items-center gap-2">
                          <span
                            className="h-2.5 w-2.5 rounded-full"
                            style={{ backgroundColor: PLATFORM_COLORS[slice.platform] || '#64748B' }}
                          />
                          <span className="font-semibold text-ink">{slice.platform}</span>
                        </div>
                        <span className="text-body font-medium">
                          {slice.entriesCount} entry(ies) · {slice.solvedCount} solved
                        </span>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </Card>

            {/* Projects Progress */}
            <Card className="print-avoid-break">
              <div className="flex items-center justify-between gap-2 pb-3 border-b border-border/70">
                <div>
                  <h2 className="text-base font-bold text-ink">Projects Progress</h2>
                  <p className="text-xs text-muted mt-0.5">Completed / planned milestones per project</p>
                </div>
                <SourceTag source="CALCULATED" />
              </div>

              {!report.projectsProgress?.length ? (
                <div className="py-8 text-center">
                  <p className="text-sm font-medium text-ink">No projects created yet</p>
                  <p className="mt-1 text-xs text-muted">
                    Add projects and milestones on the Projects page to track milestone progress.
                  </p>
                </div>
              ) : (
                <ul className="mt-4 space-y-3.5">
                  {report.projectsProgress.map((proj) => (
                    <li key={proj.projectId} className="space-y-1.5">
                      <div className="flex items-center justify-between gap-2 text-xs">
                        <span className="font-semibold text-ink truncate">{proj.title}</span>
                        {proj.progressPercent != null ? (
                          <span className="font-semibold text-ink shrink-0">
                            {proj.completedMilestones}/{proj.plannedMilestones} milestones ({proj.progressPercent}%)
                          </span>
                        ) : (
                          <span className="text-muted shrink-0">No milestones yet</span>
                        )}
                      </div>
                      {proj.progressPercent != null && (
                        <ProgressBar value={proj.progressPercent} colorClass="bg-completed" />
                      )}
                      {proj.worklogsInMonth > 0 && (
                        <p className="text-[11px] text-muted">
                          {proj.worklogsInMonth} work log(s) this month ({Math.round((proj.worklogMinutesInMonth / 60) * 10) / 10} hrs)
                        </p>
                      )}
                    </li>
                  ))}
                </ul>
              )}
            </Card>

            {/* Technologies Learned */}
            <Card className="print-avoid-break">
              <div className="flex items-center justify-between gap-2 pb-3 border-b border-border/70">
                <div>
                  <h2 className="text-base font-bold text-ink">Technologies Learned</h2>
                  <p className="text-xs text-muted mt-0.5">
                    Derived strictly from learning records and completed task categories
                  </p>
                </div>
                <SourceTag source="CALCULATED" />
              </div>

              {!report.technologiesLearned?.length ? (
                <div className="py-8 text-center">
                  <p className="text-sm font-medium text-ink">No completed technologies recorded this month</p>
                  <p className="mt-1 text-xs text-muted">
                    Complete learning tasks or log learning records to see verified technology chips.
                  </p>
                </div>
              ) : (
                <div className="mt-4 flex flex-wrap gap-2">
                  {report.technologiesLearned.map((tech) => (
                    <span
                      key={tech}
                      className="inline-flex items-center rounded-pill border border-primary/25 bg-primary-soft px-3 py-1 text-xs font-semibold text-primary"
                    >
                      {tech}
                    </span>
                  ))}
                </div>
              )}
            </Card>
          </section>

          {/* ROW 3: AI Summary & Monthly Goals */}
          <section className="grid grid-cols-1 lg:grid-cols-2 gap-6 print-page-break">
            {/* AI Summary Card */}
            <Card className="flex flex-col justify-between print-avoid-break">
              <div>
                <div className="flex flex-wrap items-center justify-between gap-2 pb-3 border-b border-border/70">
                  <div className="flex items-center gap-2">
                    <h2 className="text-base font-bold text-ink">AI Summary</h2>
                    {aiSummary?.source === 'AI' ? (
                      <>
                        <span className="rounded-pill bg-pending-soft border border-pending/30 px-2 py-0.5 text-[11px] font-semibold text-amber-800">
                          AI-generated
                        </span>
                        <SourceTag source="AI" />
                      </>
                    ) : (
                      <SourceTag source={aiSummary?.source || 'CALCULATED'} />
                    )}
                  </div>

                  <button
                    type="button"
                    disabled={regenerating}
                    onClick={handleRegenerate}
                    className="print:hidden rounded-pill bg-primary px-3.5 py-1.5 text-xs font-semibold text-white hover:bg-primary-hover disabled:opacity-60"
                  >
                    {regenerating ? 'Regenerating...' : 'Regenerate'}
                  </button>
                </div>

                <div className="mt-4 space-y-3 text-xs text-body">
                  {aiSummary?.notice && (
                    <p className="rounded-xl border border-amber-300/70 bg-amber-50 px-3 py-2 text-[11px] text-amber-900">
                      {aiSummary.notice}
                    </p>
                  )}

                  {(aiSummary?.summaryParagraphs || []).map((para, idx) => (
                    <p key={idx} className="leading-relaxed text-sm text-ink">
                      {para}
                    </p>
                  ))}

                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-1">
                    <div className="rounded-xl border border-border bg-canvas/50 p-3">
                      <p className="font-bold text-completed mb-1.5">Highlights</p>
                      <ul className="list-disc pl-4 space-y-1">
                        {(aiSummary?.wentWell || []).map((item, i) => (
                          <li key={i}>{item}</li>
                        ))}
                      </ul>
                    </div>

                    <div className="rounded-xl border border-border bg-canvas/50 p-3">
                      <p className="font-bold text-ink mb-1.5">Unfinished</p>
                      <ul className="list-disc pl-4 space-y-1">
                        {(aiSummary?.unfinished || []).map((item, i) => (
                          <li key={i}>{item}</li>
                        ))}
                      </ul>
                    </div>
                  </div>
                </div>
              </div>

              <p className="mt-4 pt-3 border-t border-border/70 text-[11px] text-muted">
                {aiSummary?.disclaimer || 'Grounded strictly in your saved monthly snapshot.'}
              </p>
            </Card>

            {/* Monthly Goals Checklist + Goals Not Completed */}
            <Card className="print-avoid-break">
              <div className="flex flex-wrap items-center justify-between gap-2 pb-3 border-b border-border/70">
                <div>
                  <h2 className="text-base font-bold text-ink">Monthly Goals</h2>
                  <p className="text-xs text-muted mt-0.5">
                    {monthlyGoals?.completedCount ?? 0} of {monthlyGoals?.totalGoals ?? 0} completed
                  </p>
                </div>
                <SourceTag source={monthlyGoals?.source || 'CALCULATED'} />
              </div>

              {!monthlyGoals?.totalGoals ? (
                <div className="py-8 text-center">
                  <p className="text-sm font-medium text-ink">No monthly goals set for {report.monthLabel}</p>
                  <p className="mt-1 text-xs text-muted">
                    Add monthly targets in Planner → Monthly Planner to track goal completion here.
                  </p>
                </div>
              ) : (
                <div className="mt-4 space-y-4">
                  <ul className="space-y-2">
                    {(monthlyGoals.goals || []).map((goal) => (
                      <li
                        key={goal.id}
                        className="flex items-center justify-between gap-3 rounded-xl border border-border/70 bg-canvas/50 px-3 py-2 text-xs"
                      >
                        <div className="flex items-center gap-2.5 min-w-0">
                          <span
                            className={`flex h-5 w-5 shrink-0 items-center justify-center rounded-full text-[11px] font-bold ${
                              goal.completed
                                ? 'bg-completed text-white'
                                : 'border border-border bg-surface text-muted'
                            }`}
                          >
                            {goal.completed ? '✓' : '○'}
                          </span>
                          <div className="min-w-0">
                            <p className="font-semibold text-ink truncate">{goal.title}</p>
                            <p className="text-[11px] text-muted">{goal.categoryLabel}</p>
                          </div>
                        </div>
                        <div className="flex items-center gap-2 shrink-0">
                          <span className="font-bold text-ink">
                            {goal.doneCount}/{goal.targetCount}
                          </span>
                          <SourceTag source={goal.source} />
                        </div>
                      </li>
                    ))}
                  </ul>

                  <div className="rounded-xl border border-border bg-canvas/40 p-3">
                    <h3 className="text-xs font-bold uppercase tracking-wider text-muted mb-2">
                      Goals not completed ({monthlyGoals.goalsNotCompleted?.length ?? 0})
                    </h3>
                    {!monthlyGoals.goalsNotCompleted?.length ? (
                      <p className="text-xs text-completed font-medium">
                        All monthly goals for {report.monthLabel} reached their targets.
                      </p>
                    ) : (
                      <ul className="space-y-1.5 text-xs">
                        {monthlyGoals.goalsNotCompleted.map((g) => (
                          <li key={g.id} className="flex items-center justify-between gap-2 text-ink">
                            <span className="truncate">{g.title}</span>
                            <span className="text-amber-800 font-semibold shrink-0">
                              {g.doneCount}/{g.targetCount} (not done)
                            </span>
                          </li>
                        ))}
                      </ul>
                    )}
                  </div>
                </div>
              )}
            </Card>
          </section>

          {/* Extra Brief Sections + Footnote */}
          <ReportExtraSections report={report} />
        </>
      )}

      <LearningTargetsModal
        open={targetsModalOpen}
        onClose={() => setTargetsModalOpen(false)}
        initialTargets={report?.learningTargets || []}
        discoveredTopics={discoveredTopics}
        onSave={handleSaveLearningTargets}
        saving={savingTargets}
      />

      <Toast
        message={toast.message}
        type={toast.type}
        onDismiss={() => setToast({ message: '', type: 'info' })}
      />
    </div>
  );
}
