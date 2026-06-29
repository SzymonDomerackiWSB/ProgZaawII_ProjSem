import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import '@testing-library/jest-dom';
import App from './App';

beforeEach(() => {
  global.fetch = jest.fn();
});

afterEach(() => {
  jest.resetAllMocks();
});

test('renders heading and form fields', () => {
  render(<App />);
  expect(screen.getByText(/Kursy Walut \(PLN\)/i)).toBeInTheDocument();
  expect(screen.getByLabelText(/Kod waluty/i)).toBeInTheDocument();
  expect(screen.getByLabelText(/Data rozpoczęcia/i)).toBeInTheDocument();
  expect(screen.getByLabelText(/Data zakończenia/i)).toBeInTheDocument();
});

test('updates input values on change', () => {
  render(<App />);
  const currencyInput = screen.getByLabelText(/Kod waluty/i);
  fireEvent.change(currencyInput, { target: { value: 'eur' } });
  expect(currencyInput.value).toBe('EUR');

  const startDateInput = screen.getByLabelText(/Data rozpoczęcia/i);
  fireEvent.change(startDateInput, { target: { value: '2023-01-01' } });
  expect(startDateInput.value).toBe('2023-01-01');
});

test('fetches and displays data on form submit', async () => {
  const mockData = {
    rates: [
      { effectiveDate: '2023-01-02', mid: 4.5 }
    ]
  };

  global.fetch.mockResolvedValueOnce({
    ok: true,
    headers: { get: () => 'application/json' },
    json: async () => mockData,
  });

  render(<App />);
  
  fireEvent.change(screen.getByLabelText(/Kod waluty/i), { target: { value: 'USD' } });
  fireEvent.change(screen.getByLabelText(/Data rozpoczęcia/i), { target: { value: '2023-01-01' } });
  fireEvent.change(screen.getByLabelText(/Data zakończenia/i), { target: { value: '2023-01-02' } });
  
  fireEvent.click(screen.getByText(/Pobierz kursy/i));

  await waitFor(() => {
    expect(screen.getByText(/2023-01-02/)).toBeInTheDocument();
    expect(screen.getByText(/4.5/)).toBeInTheDocument();
  });
});

test('displays error message on fetch failure', async () => {
  global.fetch.mockResolvedValueOnce({
    ok: false,
    status: 404,
    headers: { get: () => 'application/json' },
    json: async () => ({ error: 'Not Found' }),
  });

  render(<App />);
  
  fireEvent.change(screen.getByLabelText(/Kod waluty/i), { target: { value: 'USD' } });
  fireEvent.change(screen.getByLabelText(/Data rozpoczęcia/i), { target: { value: '2023-01-01' } });
  fireEvent.change(screen.getByLabelText(/Data zakończenia/i), { target: { value: '2023-01-02' } });
  
  fireEvent.click(screen.getByText(/Pobierz kursy/i));

  await waitFor(() => {
    expect(screen.getByText(/Not Found/i)).toBeInTheDocument();
  });
});

test('switches between different data ranges', async () => {
  const mockData = {
    rates: [
      { effectiveDate: '2023-01-02', mid: 4.5 }
    ]
  };

  global.fetch.mockResolvedValueOnce({
    ok: true,
    headers: { get: () => 'application/json' },
    json: async () => mockData,
  });

  render(<App />);
  
  fireEvent.change(screen.getByLabelText(/Kod waluty/i), { target: { value: 'USD' } });
  fireEvent.change(screen.getByLabelText(/Data rozpoczęcia/i), { target: { value: '2023-01-01' } });
  fireEvent.change(screen.getByLabelText(/Data zakończenia/i), { target: { value: '2023-01-02' } });
  fireEvent.click(screen.getByText(/Pobierz kursy/i));

  await waitFor(() => {
    expect(screen.getByText(/Kursy dzienne/i)).toBeInTheDocument();
  });

  fireEvent.click(screen.getByText(/Miesięczny/i));
  expect(screen.getByText(/Kursy miesięczne/i)).toBeInTheDocument();

  fireEvent.click(screen.getByText(/Kwartalny/i));
  expect(screen.getByText(/Kursy kwartalne/i)).toBeInTheDocument();

  fireEvent.click(screen.getByText(/Roczny/i));
  expect(screen.getByText(/Kursy roczne/i)).toBeInTheDocument();
});
