import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { TransferForm } from '@/components/banking/TransferForm';
import apiService from '@/services/api';

jest.mock('@/services/api', () => ({
  __esModule: true,
  default: {
    transfer: jest.fn(),
  },
}));

describe('TransferForm', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('renders transfer form with from/to account and amount fields', () => {
    render(<TransferForm />);
    
    expect(screen.getByLabelText(/transfer from/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/transfer to/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/amount to transfer/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /make transfer/i })).toBeInTheDocument();
  });

  it('shows error when same account is selected for from and to', async () => {
    render(<TransferForm />);
    
    fireEvent.change(screen.getByLabelText(/transfer from/i), { target: { value: 'CHECKING' } });
    fireEvent.change(screen.getByLabelText(/transfer to/i), { target: { value: 'CHECKING' } });
    fireEvent.change(screen.getByLabelText(/amount to transfer/i), { target: { value: '100' } });
    
    const submitButton = screen.getByRole('button', { name: /make transfer/i });
    fireEvent.click(submitButton);
    
    await waitFor(() => {
      expect(screen.getByText(/please select different accounts/i)).toBeInTheDocument();
    });
  });

  it('shows success message on successful transfer', async () => {
    (apiService.transfer as jest.Mock).mockResolvedValueOnce({
      transactionNumber: '12345',
    });
    
    render(<TransferForm />);
    
    fireEvent.change(screen.getByLabelText(/transfer from/i), { target: { value: 'CHECKING' } });
    fireEvent.change(screen.getByLabelText(/transfer to/i), { target: { value: 'SAVINGS' } });
    fireEvent.change(screen.getByLabelText(/amount to transfer/i), { target: { value: '100' } });
    
    const submitButton = screen.getByRole('button', { name: /make transfer/i });
    fireEvent.click(submitButton);
    
    await waitFor(() => {
      expect(screen.getByText(/successfully transferred/i)).toBeInTheDocument();
    });
  });
});
