import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { RegisterForm } from '@/components/auth/RegisterForm';
import { AuthProvider } from '@/contexts/AuthContext';

const mockPush = jest.fn();

jest.mock('next/navigation', () => ({
  useRouter: () => ({
    push: mockPush,
  }),
}));

jest.mock('@/services/api', () => ({
  __esModule: true,
  default: {
    register: jest.fn(),
    setToken: jest.fn(),
  },
}));

const renderWithAuth = (component: React.ReactNode) => {
  return render(<AuthProvider>{component}</AuthProvider>);
};

describe('RegisterForm', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('renders registration form with all required fields', () => {
    renderWithAuth(<RegisterForm />);
    
    expect(screen.getByLabelText(/^username$/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/^password$/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/re-enter password/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/^name$/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /register/i })).toBeInTheDocument();
  });

  it('shows error when passwords do not match', async () => {
    renderWithAuth(<RegisterForm />);
    
    fireEvent.change(screen.getByLabelText(/^username$/i), { target: { value: 'testuser' } });
    fireEvent.change(screen.getByLabelText(/^password$/i), { target: { value: 'password123' } });
    fireEvent.change(screen.getByLabelText(/re-enter password/i), { target: { value: 'password456' } });
    fireEvent.change(screen.getByLabelText(/^name$/i), { target: { value: 'Test User' } });
    
    const submitButton = screen.getByRole('button', { name: /register/i });
    fireEvent.click(submitButton);
    
    await waitFor(() => {
      expect(screen.getByText(/passwords are not the same/i)).toBeInTheDocument();
    });
  });

  it('has a link to login page', () => {
    renderWithAuth(<RegisterForm />);
    
    const signInLink = screen.getByRole('link', { name: /sign in/i });
    expect(signInLink).toHaveAttribute('href', '/login');
  });

  it('has a reset button', () => {
    renderWithAuth(<RegisterForm />);
    
    expect(screen.getByRole('button', { name: /reset/i })).toBeInTheDocument();
  });
});
