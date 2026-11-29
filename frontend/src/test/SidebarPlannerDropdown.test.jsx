import { describe, expect, it, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import Sidebar from '../components/Sidebar';

vi.mock('../context/AuthContext', () => ({
  useAuth: () => ({
    user: { fullName: 'Riya Patel', email: 'riya@pathpilot.local', timeZone: 'Asia/Kolkata' },
  }),
}));

describe('Sidebar Planner dropdown', () => {
  it('expands and collapses the Planner submenu when clicked', async () => {
    const user = userEvent.setup();
    render(
      <MemoryRouter initialEntries={['/app/dashboard']}>
        <Sidebar open={true} onClose={() => {}} onLogoutClick={() => {}} />
      </MemoryRouter>
    );

    const plannerToggle = screen.getAllByRole('button', { name: /planner/i })[0];
    expect(plannerToggle).toHaveAttribute('aria-expanded', 'false');

    await user.click(plannerToggle);
    expect(plannerToggle).toHaveAttribute('aria-expanded', 'true');

    expect(screen.getAllByRole('link', { name: /daily planner/i })[0]).toHaveAttribute(
      'href',
      '/app/planner/daily'
    );
    expect(screen.getAllByRole('link', { name: /weekly planner/i })[0]).toHaveAttribute(
      'href',
      '/app/planner/weekly'
    );
    expect(screen.getAllByRole('link', { name: /monthly planner/i })[0]).toHaveAttribute(
      'href',
      '/app/planner/monthly'
    );

    await user.click(plannerToggle);
    expect(plannerToggle).toHaveAttribute('aria-expanded', 'false');
  });

  it('auto-opens when navigating directly to a planner child route', () => {
    render(
      <MemoryRouter initialEntries={['/app/planner/weekly']}>
        <Sidebar open={true} onClose={() => {}} onLogoutClick={() => {}} />
      </MemoryRouter>
    );

    const plannerToggle = screen.getAllByRole('button', { name: /planner/i })[0];
    expect(plannerToggle).toHaveAttribute('aria-expanded', 'true');
  });
});
