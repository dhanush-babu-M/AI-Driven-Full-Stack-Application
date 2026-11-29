import { describe, expect, it, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import PracticeFormModal from '../components/coding/PracticeFormModal';

describe('PracticeFormModal form validation and submission', () => {
  it('shows validation message when problem title is blank and submits valid payload', async () => {
    const user = userEvent.setup();
    const handleSubmit = vi.fn().mockResolvedValue(undefined);

    render(
      <PracticeFormModal
        open={true}
        defaultDate="2026-11-28"
        onClose={() => {}}
        onSubmit={handleSubmit}
        saving={false}
      />
    );

    const submitBtn = screen.getByRole('button', { name: /save practice/i });
    await user.click(submitBtn);

    expect(screen.getByText(/problem title is required\./i)).toBeInTheDocument();
    expect(handleSubmit).not.toHaveBeenCalled();

    const titleInput = screen.getByLabelText(/problem title/i);
    await user.type(titleInput, '  Two Sum  ');
    await user.selectOptions(screen.getByLabelText(/platform/i), 'LeetCode');
    await user.click(submitBtn);

    expect(handleSubmit).toHaveBeenCalledTimes(1);
    expect(handleSubmit).toHaveBeenCalledWith(
      expect.objectContaining({
        problemTitle: 'Two Sum',
        platform: 'LeetCode',
        activityDate: '2026-11-28',
        result: 'Solved',
        problemsSolved: 1,
      })
    );
  });
});
