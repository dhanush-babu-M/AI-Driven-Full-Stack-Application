import { fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import LoginPage from '../pages/LoginPage';

const mockNavigate = vi.fn();
const mockLogin = vi.fn();
const mockRegister = vi.fn();
const mockFetchHealth = vi.fn();

vi.mock('react-router-dom', async () => {
  const actual = await vi.importActual('react-router-dom');
  return {
    ...actual,
    useNavigate: () => mockNavigate,
  };
});

vi.mock('../context/AuthContext', () => ({
  useAuth: () => ({
    login: (...args) => mockLogin(...args),
    register: (...args) => mockRegister(...args),
  }),
}));

vi.mock('../api/client', async () => {
  const actual = await vi.importActual('../api/client');
  return {
    ...actual,
    fetchHealth: (...args) => mockFetchHealth(...args),
  };
});

describe('LoginPage authentication and validation', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    mockFetchHealth.mockResolvedValue({ status: 'UP', demoEnabled: true });
    mockLogin.mockResolvedValue({ id: 1, email: 'alex@example.com' });
  });

  it('shows validation error on empty login submit and signs in with rememberMe', async () => {
    render(
      <MemoryRouter>
        <LoginPage />
      </MemoryRouter>
    );

    await screen.findByRole('button', { name: /Try Read-Only Demo Account/i });
    const loginPanel = document.getElementById('panel-login');
    const loginBtn = within(loginPanel).getByRole('button', { name: /^Login$/i });
    fireEvent.click(loginBtn);
    expect(await screen.findByRole('alert')).toHaveTextContent(/enter your email or phone and password/i);
    expect(mockLogin).not.toHaveBeenCalled();

    fireEvent.change(screen.getByLabelText(/Email or Phone/i), {
      target: { value: 'alex@example.com' },
    });
    fireEvent.change(document.getElementById('login-password'), {
      target: { value: 'SecurePass123' },
    });
    fireEvent.click(screen.getByLabelText(/Remember me/i));
    fireEvent.click(loginBtn);

    await waitFor(() => {
      expect(mockLogin).toHaveBeenCalledWith('alex@example.com', 'SecurePass123', true);
      expect(mockNavigate).toHaveBeenCalledWith('/welcome', { replace: true });
    });
  });

  it('validates registration fields and reveals demo button when health reports demoEnabled', async () => {
    render(
      <MemoryRouter>
        <LoginPage />
      </MemoryRouter>
    );

    expect(
      await screen.findByRole('button', { name: /Try Read-Only Demo Account/i })
    ).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: /Create Account/i }));
    expect(await screen.findByText(/Full name is required\./i)).toBeInTheDocument();
    expect(screen.getByText(/Phone number is required\./i)).toBeInTheDocument();
    expect(screen.getByText(/Email address is required\./i)).toBeInTheDocument();
    expect(mockRegister).not.toHaveBeenCalled();
  });
});
