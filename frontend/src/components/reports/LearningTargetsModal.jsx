import { useEffect, useState } from 'react';
import Modal from '../Modal';

export default function LearningTargetsModal({
  open,
  onClose,
  initialTargets = [],
  discoveredTopics = [],
  onSave,
  saving,
}) {
  const [rows, setRows] = useState([]);
  const [newTopic, setNewTopic] = useState('');
  const [newHours, setNewHours] = useState('10');
  const [error, setError] = useState('');

  useEffect(() => {
    if (!open) return;
    setError('');
    const map = new Map();
    for (const t of initialTargets || []) {
      if (t?.topic) {
        map.set(t.topic.trim().toLowerCase(), {
          topic: t.topic.trim(),
          targetHours: String(t.targetHours ?? ''),
        });
      }
    }
    for (const topic of discoveredTopics || []) {
      const key = String(topic).trim().toLowerCase();
      if (key && !map.has(key)) {
        map.set(key, { topic: String(topic).trim(), targetHours: '' });
      }
    }
    setRows(Array.from(map.values()));
  }, [open, initialTargets, discoveredTopics]);

  const handleAddRow = () => {
    const cleanTopic = newTopic.trim();
    const num = Number(newHours);
    if (!cleanTopic) {
      setError('Enter a technology or topic name.');
      return;
    }
    if (!Number.isFinite(num) || num < 0.5) {
      setError('Target hours must be at least 0.5.');
      return;
    }
    setError('');
    setRows((prev) => {
      const idx = prev.findIndex((r) => r.topic.toLowerCase() === cleanTopic.toLowerCase());
      if (idx >= 0) {
        const copy = [...prev];
        copy[idx] = { topic: cleanTopic, targetHours: String(num) };
        return copy;
      }
      return [...prev, { topic: cleanTopic, targetHours: String(num) }];
    });
    setNewTopic('');
    setNewHours('10');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const cleaned = [];
    for (const row of rows) {
      if (!row.targetHours || String(row.targetHours).trim() === '') {
        continue;
      }
      const val = Number(row.targetHours);
      if (!Number.isFinite(val) || val < 0.5 || val > 1000) {
        setError(`Target hours for "${row.topic}" must be between 0.5 and 1000.`);
        return;
      }
      cleaned.push({ topic: row.topic.trim(), targetHours: val });
    }
    setError('');
    await onSave(cleaned);
  };

  return (
    <Modal open={open} onClose={onClose} title="Set Learning Target Hours">
      <form onSubmit={handleSubmit} className="space-y-4">
        <p className="text-xs text-muted leading-relaxed">
          Percentages on Learning Progress bars are shown only for technologies where you define a monthly
          target in hours. Leave blank to show plain recorded hours without a percentage.
        </p>

        {rows.length > 0 && (
          <div className="space-y-2 max-h-60 overflow-y-auto pr-1">
            {rows.map((row, idx) => (
              <div
                key={row.topic}
                className="flex items-center justify-between gap-3 rounded-xl border border-border bg-canvas/50 px-3 py-2"
              >
                <span className="text-xs font-semibold text-ink truncate">{row.topic}</span>
                <div className="flex items-center gap-2 shrink-0">
                  <input
                    type="number"
                    min="0.5"
                    max="1000"
                    step="0.5"
                    placeholder="No target"
                    value={row.targetHours}
                    onChange={(e) =>
                      setRows((prev) =>
                        prev.map((item, i) => (i === idx ? { ...item, targetHours: e.target.value } : item))
                      )
                    }
                    className="w-24 rounded-lg border border-border bg-surface px-2.5 py-1 text-xs text-ink focus:border-primary focus:outline-none"
                  />
                  <span className="text-[11px] text-muted">hrs</span>
                </div>
              </div>
            ))}
          </div>
        )}

        <div className="rounded-xl border border-border bg-canvas/40 p-3 space-y-2">
          <p className="text-[11px] font-semibold uppercase tracking-wider text-muted">
            Add Another Technology Target
          </p>
          <div className="flex flex-wrap items-center gap-2">
            <input
              type="text"
              placeholder="e.g. Spring Boot"
              value={newTopic}
              onChange={(e) => setNewTopic(e.target.value)}
              className="flex-1 min-w-[140px] rounded-lg border border-border bg-surface px-3 py-1.5 text-xs text-ink focus:border-primary focus:outline-none"
            />
            <input
              type="number"
              min="0.5"
              max="1000"
              step="0.5"
              value={newHours}
              onChange={(e) => setNewHours(e.target.value)}
              className="w-20 rounded-lg border border-border bg-surface px-2.5 py-1.5 text-xs text-ink focus:border-primary focus:outline-none"
            />
            <button
              type="button"
              onClick={handleAddRow}
              className="rounded-pill border border-border bg-surface px-3 py-1.5 text-xs font-semibold text-primary hover:bg-primary-soft"
            >
              + Add
            </button>
          </div>
        </div>

        {error && <p className="text-xs font-medium text-skipped">{error}</p>}

        <div className="flex justify-end gap-2 pt-2">
          <button
            type="button"
            onClick={onClose}
            className="rounded-pill border border-border bg-surface px-4 py-2 text-xs font-semibold text-body hover:bg-canvas"
          >
            Cancel
          </button>
          <button
            type="submit"
            disabled={saving}
            className="rounded-pill bg-primary px-4 py-2 text-xs font-semibold text-white hover:bg-primary-hover disabled:opacity-60"
          >
            {saving ? 'Saving...' : 'Save Targets'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
