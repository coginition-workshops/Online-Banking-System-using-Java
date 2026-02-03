import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { DepositForm } from '@/components/banking/DepositForm';
import apiService from '@/services/api';

jest.mock('@/services/api', () => ({
  __esModule: true,
  default: {
    deposit: jest.fn(),
  },
}));

describe('DepositForm', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('renders deposit form with account type and amount fields', () => {
    render(<DepositForm />);
    
    expect(screen.getByLabelText(/deposit to/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/amount to deposit/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /deposit/i })).toBeInTheDocument();
  });

  it('shows error when amount is empty', async () => {
    render(<DepositForm />);
    
    const submitButton = screen.getByRole('button', { name: /deposit/i });
    fireEvent.click(submitButton);
    
    await waitFor(() => {
      expect(screen.getByText(/please enter a valid amount/i)).toBeInTheDocument();
    });
  });

  it('shows success message on successful deposit', async () => {
    (apiService.deposit as jest.Mock).mockResolvedValueOnce({
      transactionNumber: '12345',
    });
    
    render(<DepositForm />);
    
    fireEvent.change(screen.getByLabelText(/amount to deposit/i), { target: { value: '100' } });
    
    const submitButton = screen.getByRole('button', { name: /deposit/i });
    fireEvent.click(submitButton);
    
    await waitFor(() => {
      expect(screen.getByText(/successfully deposited/i)).toBeInTheDocument();
    });
  });

  it('has checking and savings account options', () => {
    render(<DepositForm />);
    
    const select = screen.getByLabelText(/deposit to/i);
    expect(select).toContainHTML('Checking');
    expect(select).toContainHTML('Savings');
  });
});
