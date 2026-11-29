import { useEffect, useMemo, useRef, useState } from 'react';
import { format } from 'date-fns';
import { useNavigate } from 'react-router-dom';
import { searchWorkspace } from '../api/client';

const TYPE_STYLES = {
  PAGE: 'bg-slate-100 text-slate-700 border-slate-200',
  ACTION: 'bg-primary-soft text-primary border-primary/25',
  TASK: 'bg-amber-50 text-amber-800 border-amber-200',
  PROJECT: 'bg-completed-soft text-completed border-completed/25',
  JOB: 'bg-indigo-50 text-indigo-700 border-indigo-200',
  CODING: 'bg-emerald-50 text-emerald-700 border-emerald-200',
};

export default function CommandPalette({
  open,
  onClose,
  onOpenAiAgent,
  onOpenAiInbox,
}) {
  const navigate = useNavigate();
  const inputRef = useRef(null);
  const seqRef = useRef(0);

  const [query, setQuery] = useState('');
  const [remoteItems, setRemoteItems] = useState([]);
  const [searching, setSearching] = useState(false);
  const [searchError, setSearchError] = useState('');
  const [activeIndex, setActiveIndex] = useState(0);

  const currentMonth = format(new Date(), 'yyyy-MM');

  const quickCommands = useMemo(
    () => [
      { id: 'cmd-home', type: 'PAGE', title: 'Dashboard Home', subtitle: 'Overview rings, streaks & daily focus', path: '/app/dashboard' },
      { id: 'cmd-daily', type: 'PAGE', title: 'Daily Planner', subtitle: 'Tasks, carry-forward & learning log', path: '/app/planner/daily' },
      { id: 'cmd-weekly', type: 'PAGE', title: 'Weekly Planner', subtitle: 'Weekly goals & reflection review', path: '/app/planner/weekly' },
      { id: 'cmd-monthly', type: 'PAGE', title: 'Monthly Planner', subtitle: 'Calendar completions & month goals', path: '/app/planner/monthly' },
      { id: 'cmd-coding', type: 'PAGE', title: 'Coding & GitHub Activity', subtitle: 'Practice log, heatmap & GitHub sync', path: '/app/coding' },
      { id: 'cmd-projects', type: 'PAGE', title: 'Projects & Milestones', subtitle: 'Portfolio progress, worklogs & media', path: '/app/projects' },
      { id: 'cmd-jobs', type: 'PAGE', title: 'Job Applications', subtitle: 'Pipeline, follow-ups & AI JD gap analysis', path: '/app/projects?tab=applications' },
      { id: 'cmd-report', type: 'PAGE', title: 'Monthly Report', subtitle: `Snapshot metrics & PDF export (${currentMonth})`, path: `/app/reports/${currentMonth}` },
      { id: 'cmd-settings', type: 'PAGE', title: 'Settings & Notifications', subtitle: 'Timezone, links, reminders & preferences', path: '/app/settings' },
      { id: 'cmd-ai-agent', type: 'ACTION', title: 'Ask PathPilot AI Assistant', subtitle: 'Query your records or propose tasks', action: onOpenAiAgent },
      { id: 'cmd-ai-inbox', type: 'ACTION', title: 'Open AI Approval Inbox', subtitle: 'Review pending AI task proposals', action: onOpenAiInbox },
    ],
    [currentMonth, onOpenAiAgent, onOpenAiInbox]
  );

  useEffect(() => {
    if (!open) {
      setQuery('');
      setRemoteItems([]);
      setSearchError('');
      setActiveIndex(0);
      return undefined;
    }
    const timer = setTimeout(() => {
      inputRef.current?.focus();
    }, 10);
    return () => clearTimeout(timer);
  }, [open]);

  useEffect(() => {
    if (!open) return undefined;
    const trimmed = query.trim();
    if (trimmed.length < 2) {
      setRemoteItems([]);
      setSearching(false);
      setSearchError('');
      return undefined;
    }

    const requestId = ++seqRef.current;
    setSearching(true);
    setSearchError('');

    const debounce = setTimeout(async () => {
      try {
        const res = await searchWorkspace(trimmed);
        if (seqRef.current !== requestId) return;
        setRemoteItems(res?.items || []);
      } catch (err) {
        if (seqRef.current !== requestId) return;
        setRemoteItems([]);
        setSearchError(err?.message || 'Search temporarily unavailable.');
      } finally {
        if (seqRef.current === requestId) {
          setSearching(false);
        }
      }
    }, 200);

    return () => clearTimeout(debounce);
  }, [open, query]);

  const filteredCommands = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return quickCommands;
    return quickCommands.filter(
      (cmd) =>
        cmd.title.toLowerCase().includes(q) ||
        cmd.subtitle.toLowerCase().includes(q) ||
        cmd.type.toLowerCase().includes(q)
    );
  }, [query, quickCommands]);

  const combinedItems = useMemo(() => {
    const mappedRemote = remoteItems.map((item) => ({
      id: `remote-${item.type}-${item.id}`,
      type: item.type,
      title: item.title,
      subtitle: item.subtitle,
      status: item.status,
      path: item.path,
    }));
    return [...mappedRemote, ...filteredCommands];
  }, [remoteItems, filteredCommands]);

  useEffect(() => {
    setActiveIndex(0);
  }, [combinedItems.length, query]);

  const handleSelect = (item) => {
    if (!item) return;
    onClose?.();
    if (typeof item.action === 'function') {
      item.action();
    } else if (item.path) {
      navigate(item.path);
    }
  };

  const handleKeyDown = (event) => {
    if (event.key === 'Escape') {
      event.preventDefault();
      onClose?.();
      return;
    }
    if (event.key === 'ArrowDown') {
      event.preventDefault();
      setActiveIndex((prev) =>
        combinedItems.length === 0 ? 0 : (prev + 1) % combinedItems.length
      );
      return;
    }
    if (event.key === 'ArrowUp') {
      event.preventDefault();
      setActiveIndex((prev) =>
        combinedItems.length === 0
          ? 0
          : (prev - 1 + combinedItems.length) % combinedItems.length
      );
      return;
    }
    if (event.key === 'Enter' && combinedItems[activeIndex]) {
      event.preventDefault();
      handleSelect(combinedItems[activeIndex]);
    }
  };

  if (!open) return null;

  return (
    <div
      className="fixed inset-0 z-50 flex items-start justify-center bg-ink/45 backdrop-blur-[2px] px-4 pt-16 sm:pt-24"
      role="dialog"
      aria-modal="true"
      aria-label="Search workspace and commands"
      onClick={onClose}
    >
      <div
        className="w-full max-w-xl overflow-hidden rounded-card-lg border border-border bg-surface shadow-drawer"
        onClick={(e) => e.stopPropagation()}
        onKeyDown={handleKeyDown}
      >
        <div className="flex items-center gap-2.5 border-b border-border px-4 py-3">
          <svg
            className="h-4 w-4 shrink-0 text-muted"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            strokeWidth="2"
            aria-hidden="true"
          >
            <circle cx="11" cy="11" r="8" />
            <path strokeLinecap="round" d="m21 21-4.35-4.35" />
          </svg>
          <input
            ref={inputRef}
            type="search"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search tasks, projects, jobs, coding logs, or jump to a page..."
            aria-label="Command palette search"
            className="w-full bg-transparent text-sm text-ink placeholder:text-slate-400 focus:outline-none"
          />
          <kbd className="hidden sm:inline-block rounded border border-border bg-canvas px-1.5 py-0.5 text-[10px] font-semibold text-muted">
            ESC
          </kbd>
        </div>

        <div className="max-h-[55vh] overflow-y-auto p-2">
          {searching && (
            <div className="px-3 py-2 text-xs text-muted">Searching workspace records...</div>
          )}

          {searchError && (
            <div className="mx-2 my-1 rounded-xl border border-skipped/30 bg-skipped-soft px-3 py-2 text-xs text-skipped">
              {searchError}
            </div>
          )}

          {combinedItems.length === 0 ? (
            <div className="px-4 py-8 text-center">
              <p className="text-sm font-semibold text-ink">No matching results</p>
              <p className="mt-1 text-xs text-muted">
                Try searching by task title, project tech stack, company name, or page name.
              </p>
            </div>
          ) : (
            <ul role="listbox" aria-label="Search results" className="space-y-1">
              {combinedItems.map((item, idx) => {
                const isSelected = idx === activeIndex;
                return (
                  <li key={item.id} role="option" aria-selected={isSelected}>
                    <button
                      type="button"
                      onClick={() => handleSelect(item)}
                      onMouseEnter={() => setActiveIndex(idx)}
                      className={`w-full flex items-center justify-between gap-3 rounded-xl px-3 py-2.5 text-left transition-colors duration-fast ${
                        isSelected ? 'bg-primary-soft/90' : 'hover:bg-canvas'
                      }`}
                    >
                      <div className="min-w-0 flex-1">
                        <div className="flex items-center gap-2">
                          <span
                            className={`inline-flex items-center rounded-pill border px-2 py-0.5 text-[10px] font-bold uppercase tracking-wide shrink-0 ${
                              TYPE_STYLES[item.type] || TYPE_STYLES.PAGE
                            }`}
                          >
                            {item.type}
                          </span>
                          <span className="truncate text-sm font-semibold text-ink">
                            {item.title}
                          </span>
                        </div>
                        {item.subtitle && (
                          <p className="mt-0.5 truncate pl-1 text-xs text-muted">
                            {item.subtitle}
                          </p>
                        )}
                      </div>
                      {item.status && (
                        <span className="shrink-0 rounded-pill border border-border bg-surface px-2 py-0.5 text-[10px] font-semibold text-muted">
                          {item.status}
                        </span>
                      )}
                    </button>
                  </li>
                );
              })}
            </ul>
          )}
        </div>

        <div className="flex items-center justify-between border-t border-border bg-canvas/60 px-4 py-2 text-[11px] text-muted">
          <span>Use ↑ ↓ to navigate · Enter to open</span>
          <span className="hidden sm:inline">Shortcut: Ctrl/Cmd + K</span>
        </div>
      </div>
    </div>
  );
}
