import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { WithdrawForm } from '@/components/banking/WithdrawForm';
import apiService from '@/services/api';

jest.mock('@/services/api', () => ({
  __esModule: true,
  default: {
    withdraw: jest.fn(),
  },
}));

describe('WithdrawForm', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('renders withdraw form with account type and amount fields', () => {
    render(<WithdrawForm />);
    
    expect(screen.getByLabelText(/withdraw from/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/amount to withdraw/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /make withdrawal/i })).toBeInTheDocument();
  });

  it('shows error when amount is empty', async () => {
    render(<WithdrawForm />);
    
    const submitButton = screen.getByRole('button', { name: /make withdrawal/i });
    fireEvent.click(submitButton);
    
    await waitFor(() => {
      expect(screen.getByText(/please enter a valid amount/i)).toBeInTheDocument();
    });
  });

  it('shows success message on successful withdrawal', async () => {
    (apiService.withdraw as jest.Mock).mockResolvedValueOnce({
      transactionNumber: '12345',
    });
    
    render(<WithdrawForm />);
    
    fireEvent.change(screen.getByLabelText(/amount to withdraw/i), { target: { value: '50' } });
    
    const submitButton = screen.getByRole('button', { name: /make withdrawal/i });
    fireEvent.click(submitButton);
    
    await waitFor(() => {
      expect(screen.getByText(/successfully withdrew/i)).toBeInTheDocument();
    });
  });
});
