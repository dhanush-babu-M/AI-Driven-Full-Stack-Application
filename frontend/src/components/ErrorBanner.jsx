export default function ErrorBanner({ message, onRetry }) {
  if (!message) return null;

  return (
    <div
      role="alert"
      className="flex flex-wrap items-center justify-between gap-3 rounded-card border border-skipped/30 bg-skipped-soft px-4 py-3 text-sm text-ink"
    >
      <div className="flex items-center gap-2.5 min-w-0">
        <span className="font-semibold text-skipped shrink-0">Unable to load:</span>
        <span className="text-body break-words">{message}</span>
      </div>
      {onRetry && (
        <button
          type="button"
          onClick={onRetry}
          className="rounded-pill bg-surface border border-skipped/40 px-3.5 py-1.5 text-xs font-semibold text-ink hover:bg-canvas focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary"
        >
          Retry
        </button>
      )}
    </div>
  );
}
