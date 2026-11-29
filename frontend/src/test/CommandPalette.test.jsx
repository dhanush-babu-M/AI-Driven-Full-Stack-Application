import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import TopBar from '../components/TopBar';

const mockNavigate = vi.fn();

vi.mock('react-router-dom', async () => {
  const actual = await vi.importActual('react-router-dom');
  return {
    ...actual,
    useNavigate: () => mockNavigate,
  };
});

vi.mock('../context/AuthContext', () => ({
  useAuth: () => ({
    user: { id: 1, fullName: 'Alex Johnson', targetRole: 'Backend Engineer' },
    logout: vi.fn(),
  }),
}));

const searchWorkspaceMock = vi.fn();

vi.mock('../api/client', async () => {
  const actual = await vi.importActual('../api/client');
  return {
    ...actual,
    searchWorkspace: (...args) => searchWorkspaceMock(...args),
  };
});

describe('TopBar & CommandPalette', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    searchWorkspaceMock.mockResolvedValue({
      query: 'Spring',
      items: [
        {
          type: 'TASK',
          id: 9,
          title: 'Finish Spring Security tests',
          subtitle: '2026-11-29 · Java learning',
          status: 'PENDING',
          path: '/app/planner/daily?date=2026-11-29',
        },
      ],
    });
  });

  it('opens workspace search command palette and navigates to a backend search hit', async () => {
    render(
      <MemoryRouter>
        <TopBar onOpenSidebar={vi.fn()} />
      </MemoryRouter>
    );

    fireEvent.click(screen.getByRole('button', { name: /search workspace or run command/i }));

    const input = await screen.findByLabelText('Command palette search');
    fireEvent.change(input, { target: { value: 'Spring' } });

    await waitFor(() => {
      expect(searchWorkspaceMock).toHaveBeenCalledWith('Spring');
    });

    const hitButton = await screen.findByText('Finish Spring Security tests');
    fireEvent.click(hitButton);

    expect(mockNavigate).toHaveBeenCalledWith('/app/planner/daily?date=2026-11-29');
  });
});
