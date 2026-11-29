import { describe, expect, it } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import ActivitySummarySection from '../components/coding/ActivitySummarySection';
import ProgressRing from '../components/ProgressRing';

describe('Chart and ProgressRing components', () => {
  it('renders ActivitySummarySection empty chart state and populated stats honestly', () => {
    const { rerender } = render(
      <ActivitySummarySection
        loading={false}
        summary={{
          totalSolved: 0,
          totalAttempted: 0,
          totalPracticed: 0,
          currentStreak: 0,
          longestStreak: 0,
          practiceDays: 0,
          daysInPeriod: 30,
          practiceActivityPercent: null,
          inactivePeriods: [],
          chartSeries: [{ label: 'Nov 1', solved: 0, attempted: 0, practiced: 0, total: 0 }],
          banner: { message: 'No practice entries recorded in this range yet.', source: 'RULE' },
        }}
      />
    );

    expect(screen.getByText(/no practice entries in this date range to plot yet/i)).toBeInTheDocument();
    expect(screen.getByText('RULE')).toBeInTheDocument();

    rerender(
      <ActivitySummarySection
        loading={false}
        summary={{
          totalSolved: 3,
          totalAttempted: 1,
          totalPracticed: 0,
          currentStreak: 2,
          longestStreak: 4,
          practiceDays: 2,
          daysInPeriod: 30,
          practiceActivityPercent: 6.7,
          inactivePeriods: [],
          chartSeries: [
            { label: 'Nov 20', solved: 2, attempted: 1, practiced: 0, total: 3 },
            { label: 'Nov 21', solved: 1, attempted: 0, practiced: 0, total: 1 },
          ],
          banner: { message: 'Logged 4 practice entry(ies) across 2 day(s).', source: 'RULE' },
        }}
      />
    );

    expect(screen.getByText('6.7%')).toBeInTheDocument();
    expect(screen.getByText('2 / 30 days')).toBeInTheDocument();
    expect(screen.queryByText(/no practice entries in this date range to plot yet/i)).not.toBeInTheDocument();
  });

  it('exposes accessible ProgressRing role/aria-label and formula tooltip', async () => {
    const user = userEvent.setup();
    render(
      <ProgressRing
        percentage={75}
        label="Task Completion"
        formulaText="Completed tasks / planned tasks × 100"
      />
    );

    const ring = screen.getByRole('img', { name: /task completion: 75 percent/i });
    expect(ring).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /how is this calculated\?/i }));
    expect(screen.getByRole('tooltip')).toHaveTextContent('Completed tasks / planned tasks × 100');
  });
});
