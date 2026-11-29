import { useMemo } from 'react';
import { getDay, parseISO } from 'date-fns';
import {
  Bar,
  BarChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import Card from '../Card';
import ProgressRing from '../ProgressRing';
import SourceTag from '../SourceTag';

export default function ReportExtraSections({ report }) {
  const learningActivity = report.learningActivity;
  const tasksSummary = report.tasksSummary;
  const githubActivity = report.githubActivity;
  const followupsAndInterviews = report.followupsAndInterviews;
  const priorities = report.nextMonthPriorities || [];
  const formulas = report.formulasFootnote || [];

  const miniCalendarCells = useMemo(() => {
    const days = learningActivity?.calendarDays || [];
    if (days.length === 0) return [];
    const first = parseISO(days[0].date);
    const leadingBlanks = (getDay(first) + 6) % 7;
    const cells = [];
    for (let i = 0; i < leadingBlanks; i++) {
      cells.push({ empty: true, key: `blank-${i}` });
    }
    for (const d of days) {
      cells.push({
        empty: false,
        key: d.date,
        dayNum: Number(d.date.slice(8, 10)),
        ...d,
      });
    }
    return cells;
  }, [learningActivity]);

  return (
    <div className="space-y-6">
      {/* Learning Days + Mini Calendar & Tasks Planned vs Completed */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 print-page-break">
        <Card className="lg:col-span-7 print-avoid-break">
          <div className="flex flex-wrap items-center justify-between gap-2 pb-3 border-b border-border/70">
            <div>
              <h2 className="text-base font-bold text-ink">Days with Recorded Learning</h2>
              <p className="text-xs text-muted mt-0.5">
                {learningActivity?.learningDaysCount ?? 0} of {learningActivity?.daysInMonth ?? 0} days with learning logs (
                {learningActivity?.totalHours ?? 0} hrs total)
              </p>
            </div>
            <SourceTag source={learningActivity?.source || 'CALCULATED'} />
          </div>

          <div className="mt-4 grid grid-cols-7 gap-1.5 text-center text-[11px] font-semibold text-muted">
            {['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'].map((d) => (
              <div key={d} className="py-1">
                {d}
              </div>
            ))}
          </div>

          <div className="grid grid-cols-7 gap-1.5">
            {miniCalendarCells.map((cell) => {
              if (cell.empty) {
                return <div key={cell.key} className="h-11 rounded-xl" />;
              }
              const isRecorded = cell.learningEntries > 0 || cell.dayStatus === 'RECORDED';
              const isRest = !isRecorded && cell.dayStatus === 'REST_DAY';
              const hours = cell.learningMinutes > 0 ? `${(cell.learningMinutes / 60).toFixed(1)}h` : '';
              return (
                <div
                  key={cell.key}
                  title={
                    cell.learningEntries > 0
                      ? `${cell.date}: ${cell.learningMinutes} mins (${(cell.topics || []).join(', ')})`
                      : isRest
                      ? `${cell.date}: Confirmed rest day`
                      : `${cell.date}: Unrecorded`
                  }
                  className={`h-11 rounded-xl border flex flex-col items-center justify-center text-[11px] ${
                    cell.learningEntries > 0
                      ? 'bg-primary-soft border-primary/30 text-primary font-bold'
                      : isRest
                      ? 'bg-pending-soft border-pending/30 text-amber-800 font-medium'
                      : 'bg-canvas/50 border-border/60 text-muted'
                  }`}
                >
                  <span>{cell.dayNum}</span>
                  {hours ? (
                    <span className="text-[9px] font-semibold leading-none mt-0.5">{hours}</span>
                  ) : isRest ? (
                    <span className="text-[9px] leading-none mt-0.5">Rest</span>
                  ) : null}
                </div>
              );
            })}
          </div>

          <div className="mt-4 flex flex-wrap items-center gap-4 text-[11px] text-muted">
            <span className="inline-flex items-center gap-1.5">
              <span className="h-2.5 w-2.5 rounded-sm bg-primary-soft border border-primary/40" />
              Recorded learning
            </span>
            <span className="inline-flex items-center gap-1.5">
              <span className="h-2.5 w-2.5 rounded-sm bg-pending-soft border border-pending/40" />
              Confirmed rest day
            </span>
            <span className="inline-flex items-center gap-1.5">
              <span className="h-2.5 w-2.5 rounded-sm bg-canvas border border-border" />
              Unrecorded (not failed)
            </span>
          </div>
        </Card>

        <Card className="lg:col-span-5 flex flex-col justify-between print-avoid-break">
          <div>
            <div className="flex items-center justify-between gap-2 pb-3 border-b border-border/70">
              <h2 className="text-base font-bold text-ink">Tasks Planned vs Completed</h2>
              <SourceTag source={tasksSummary?.source || 'CALCULATED'} />
            </div>

            {tasksSummary?.plannedCount > 0 ? (
              <div className="mt-5 flex flex-col sm:flex-row items-center gap-6">
                <ProgressRing
                  percentage={tasksSummary.completionRate ?? 0}
                  size={104}
                  label="Completion Rate"
                  color="var(--color-completed)"
                  formulaText={tasksSummary.formula}
                />
                <dl className="grid grid-cols-2 gap-x-6 gap-y-2.5 text-xs flex-1 w-full">
                  <div>
                    <dt className="text-muted">Planned</dt>
                    <dd className="text-base font-bold text-ink">{tasksSummary.plannedCount}</dd>
                  </div>
                  <div>
                    <dt className="text-muted">Completed</dt>
                    <dd className="text-base font-bold text-completed">{tasksSummary.completedCount}</dd>
                  </div>
                  <div>
                    <dt className="text-muted">Pending</dt>
                    <dd className="text-base font-bold text-pending">{tasksSummary.pendingCount}</dd>
                  </div>
                  <div>
                    <dt className="text-muted">Skipped</dt>
                    <dd className="text-base font-bold text-skipped">{tasksSummary.skippedCount}</dd>
                  </div>
                </dl>
              </div>
            ) : (
              <div className="py-8 text-center">
                <p className="text-sm font-medium text-ink">No tasks planned this month</p>
                <p className="mt-1 text-xs text-muted">
                  Tasks added in the Daily or Weekly Planner for {report.monthLabel} will appear here.
                </p>
              </div>
            )}
          </div>

          <div className="mt-4 pt-3 border-t border-border/70 text-[11px] text-muted space-y-1">
            <p>{tasksSummary?.formula}</p>
            {tasksSummary?.rescheduledCount > 0 && (
              <p>{tasksSummary.rescheduledCount} rescheduled task(s) excluded from both numerator and denominator.</p>
            )}
          </div>
        </Card>
      </div>

      {/* GitHub Activity Imported + Follow-ups & Interviews Recorded */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        <Card className="lg:col-span-6 print-avoid-break">
          <div className="flex flex-wrap items-center justify-between gap-2 pb-3 border-b border-border/70">
            <div>
              <h2 className="text-base font-bold text-ink">GitHub Activity Imported</h2>
              <p className="text-xs text-muted mt-0.5">
                {githubActivity?.totalCommits ?? 0} commit(s) across {githubActivity?.totalEvents ?? 0} imported event(s)
              </p>
            </div>
            <SourceTag source={githubActivity?.source || 'IMPORTED'} />
          </div>

          {!githubActivity?.totalEvents ? (
            <div className="py-8 text-center">
              <p className="text-sm font-medium text-ink">No imported GitHub activity this month</p>
              <p className="mt-1 text-xs text-muted">
                Sync your public GitHub username on Coding Activity to import weekly commits.
              </p>
            </div>
          ) : (
            <div
              role="img"
              aria-label={`GitHub weekly commits bar chart: ${githubActivity.totalCommits} commits across ${githubActivity.totalEvents} imported events.`}
              className="mt-4 h-52 w-full"
            >
              <ResponsiveContainer width="100%" height="100%">
                <BarChart
                  data={githubActivity.weeklyCommits || []}
                  margin={{ top: 8, right: 8, left: -20, bottom: 0 }}
                >
                  <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" vertical={false} />
                  <XAxis dataKey="label" tick={{ fontSize: 10, fill: '#64748B' }} />
                  <YAxis allowDecimals={false} tick={{ fontSize: 11, fill: '#64748B' }} />
                  <Tooltip
                    contentStyle={{
                      borderRadius: '12px',
                      borderColor: '#E2E8F0',
                      fontSize: '12px',
                    }}
                  />
                  <Bar dataKey="commits" name="Commits" fill="#0D9488" radius={[6, 6, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          )}
        </Card>

        <Card className="lg:col-span-6 print-avoid-break">
          <div className="flex flex-wrap items-center justify-between gap-2 pb-3 border-b border-border/70">
            <div>
              <h2 className="text-base font-bold text-ink">Follow-ups &amp; Interviews Recorded</h2>
              <p className="text-xs text-muted mt-0.5">
                {followupsAndInterviews?.totalFollowups ?? 0} follow-up(s) ·{' '}
                {followupsAndInterviews?.interviewsRecorded ?? 0} interview(s)
              </p>
            </div>
            <SourceTag source={followupsAndInterviews?.source || 'MANUAL'} />
          </div>

          {!followupsAndInterviews?.totalFollowups && !followupsAndInterviews?.interviewsRecorded ? (
            <div className="py-8 text-center">
              <p className="text-sm font-medium text-ink">No follow-ups or interviews recorded this month</p>
              <p className="mt-1 text-xs text-muted">
                Manual follow-up dates and interview stages logged in Job Applications appear here.
              </p>
            </div>
          ) : (
            <div className="mt-4 space-y-4 text-xs">
              <div className="grid grid-cols-3 gap-2">
                <div className="rounded-xl border border-border bg-canvas/50 p-2.5">
                  <div className="text-[11px] text-muted">Follow-ups Done</div>
                  <div className="mt-1 text-base font-bold text-completed">
                    {followupsAndInterviews.completedFollowups}
                  </div>
                </div>
                <div className="rounded-xl border border-border bg-canvas/50 p-2.5">
                  <div className="text-[11px] text-muted">Follow-ups Pending</div>
                  <div className="mt-1 text-base font-bold text-pending">
                    {followupsAndInterviews.pendingFollowups}
                  </div>
                </div>
                <div className="rounded-xl border border-border bg-canvas/50 p-2.5">
                  <div className="text-[11px] text-muted">Interviews</div>
                  <div className="mt-1 text-base font-bold text-primary">
                    {followupsAndInterviews.interviewsRecorded}
                  </div>
                </div>
              </div>

              {followupsAndInterviews.interviews?.length > 0 && (
                <div>
                  <h3 className="text-[11px] font-bold uppercase tracking-wider text-muted mb-1.5">
                    Interviews ({followupsAndInterviews.interviews.length})
                  </h3>
                  <ul className="space-y-1.5">
                    {followupsAndInterviews.interviews.map((item) => (
                      <li
                        key={item.jobApplicationId}
                        className="flex items-center justify-between gap-2 rounded-lg border border-border/70 bg-canvas/50 px-3 py-1.5"
                      >
                        <span className="font-semibold text-ink truncate">
                          {item.companyName} — {item.roleTitle}
                        </span>
                        <span className="text-muted shrink-0">{item.interviewDate}</span>
                      </li>
                    ))}
                  </ul>
                </div>
              )}

              {followupsAndInterviews.followups?.length > 0 && (
                <div>
                  <h3 className="text-[11px] font-bold uppercase tracking-wider text-muted mb-1.5">
                    Follow-ups ({followupsAndInterviews.followups.length})
                  </h3>
                  <ul className="space-y-1.5 max-h-36 overflow-y-auto pr-1">
                    {followupsAndInterviews.followups.map((f) => (
                      <li
                        key={f.id}
                        className="flex items-center justify-between gap-2 rounded-lg border border-border/70 bg-canvas/50 px-3 py-1.5"
                      >
                        <div className="min-w-0">
                          <span className="font-semibold text-ink truncate block">
                            {f.companyName} — {f.roleTitle}
                          </span>
                          {f.note && <span className="text-[11px] text-muted truncate block">{f.note}</span>}
                        </div>
                        <span
                          className={`shrink-0 rounded-pill px-2 py-0.5 text-[10px] font-semibold ${
                            f.status === 'DONE'
                              ? 'bg-completed-soft text-completed'
                              : 'bg-pending-soft text-amber-800'
                          }`}
                        >
                          {f.status} · {f.dueDate}
                        </span>
                      </li>
                    ))}
                  </ul>
                </div>
              )}
            </div>
          )}
        </Card>
      </div>

      {/* Suggested Next-Month Priorities */}
      <Card className="print-avoid-break">
        <div className="flex flex-wrap items-center justify-between gap-2 pb-3 border-b border-border/70">
          <div>
            <h2 className="text-base font-bold text-ink">Suggested Next-Month Priorities</h2>
            <p className="text-xs text-muted mt-0.5">
              Deterministic rules based on your saved gaps, plus optional AI suggestions clearly labelled.
            </p>
          </div>
          <div className="flex items-center gap-1.5">
            <SourceTag source="RULE" />
            {priorities.some((p) => p.source === 'AI') && <SourceTag source="AI" />}
          </div>
        </div>

        <ul className="mt-4 space-y-2.5">
          {priorities.map((item, idx) => (
            <li
              key={`${item.source}-${idx}`}
              className="flex flex-wrap items-start justify-between gap-3 rounded-xl border border-border/70 bg-canvas/50 px-3.5 py-2.5 text-xs"
            >
              <div className="min-w-0 flex-1">
                <p className="font-semibold text-ink">{item.text}</p>
                {item.rationale && <p className="mt-0.5 text-[11px] text-muted">{item.rationale}</p>}
              </div>
              <SourceTag source={item.source || 'RULE'} />
            </li>
          ))}
        </ul>
      </Card>

      {/* Footnote: Formulas & Data Source Legend */}
      <Card className="print-avoid-break bg-canvas/40">
        <div className="flex flex-wrap items-center justify-between gap-2 pb-3 border-b border-border/70">
          <h2 className="text-sm font-bold text-ink">Formulas &amp; Data Sources Footnote</h2>
          <div className="flex flex-wrap items-center gap-1.5">
            <SourceTag source="MANUAL" />
            <SourceTag source="IMPORTED" />
            <SourceTag source="CALCULATED" />
            <SourceTag source="AI" />
            <SourceTag source="RULE" />
          </div>
        </div>

        <dl className="mt-3 grid grid-cols-1 md:grid-cols-2 gap-3 text-xs">
          {formulas.map((f) => (
            <div key={f.metric} className="rounded-xl border border-border/70 bg-surface px-3 py-2">
              <div className="flex items-center justify-between gap-2">
                <dt className="font-semibold text-ink">{f.metric}</dt>
                <SourceTag source={f.source} />
              </div>
              <dd className="mt-1 text-[11px] text-muted">{f.formula}</dd>
            </div>
          ))}
        </dl>
      </Card>
    </div>
  );
}
