import React, { useState } from 'react';
import './App.css';

const App = () => {
  const [currency, setCurrency] = useState('USD');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [selectedRange, setSelectedRange] = useState('daily');

  const fetchData = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    setData(null);

    try {
      const formatDate = (dateStr) => {
        if (!dateStr) return '';
        const date = new Date(dateStr);
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        return `${year}-${month}-${day}`;
      };

      const formattedStartDate = formatDate(startDate);
      const formattedEndDate = formatDate(endDate);

      const response = await fetch(`/api/rates?currency=${currency}&startDate=${formattedStartDate}&endDate=${formattedEndDate}`);
      
      let result;
      const contentType = response.headers.get('content-type');
      if (contentType && contentType.includes('application/json')) {
        result = await response.json();
      }

      if (!response.ok) {
        const errorMessage = result?.error || `Nie udało się pobrać kursów (Status: ${response.status})`;
        throw new Error(errorMessage);
      }

      if (!result) {
        throw new Error('Nieprawidłowa odpowiedź z serwera');
      }

      if (result && result.rates && result.rates.length > 0) {
        setData(processData(result.rates));
      } else {
        setError('Nie znaleziono danych dla wybranego okresu.');
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const processData = (rates) => {
    const daily = rates.map(r => ({
      date: r.effectiveDate,
      rate: r.mid,
      type: 'Dzienny'
    }));

    const groupedByYear = {};
    const groupedByQuarter = {};
    const groupedByMonth = {};

    rates.forEach(r => {
      const date = new Date(r.effectiveDate);
      const year = date.getFullYear();
      const month = date.getMonth();
      const quarter = Math.floor(month / 3) + 1;

      const yearKey = `${year}`;
      const quarterKey = `${year} Q${quarter}`;
      const monthKey = `${year}-${String(month + 1).padStart(2, '0')}`;

      if (!groupedByYear[yearKey]) groupedByYear[yearKey] = [];
      if (!groupedByQuarter[quarterKey]) groupedByQuarter[quarterKey] = [];
      if (!groupedByMonth[monthKey]) groupedByMonth[monthKey] = [];

      groupedByYear[yearKey].push(r.mid);
      groupedByQuarter[quarterKey].push(r.mid);
      groupedByMonth[monthKey].push(r.mid);
    });

    const average = arr => (arr.reduce((a, b) => a + b, 0) / arr.length).toFixed(4);

    const yearly = Object.keys(groupedByYear).map(key => ({
      date: key,
      rate: average(groupedByYear[key]),
      type: 'Roczny'
    }));

    const quarterly = Object.keys(groupedByQuarter).map(key => ({
      date: key,
      rate: average(groupedByQuarter[key]),
      type: 'Kwartalny'
    }));

    const monthly = Object.keys(groupedByMonth).map(key => ({
      date: key,
      rate: average(groupedByMonth[key]),
      type: 'Miesięczny'
    }));

    return { yearly, quarterly, monthly, daily };
  };

  return (
    <div className="App">
      <h1>Kursy Walut (PLN)</h1>
      <form onSubmit={fetchData} className="search-form">
        <div className="input-group">
          <label htmlFor="currency">Kod waluty (np. USD, EUR):</label>
          <input
            id="currency"
            type="text"
            value={currency}
            onChange={(e) => setCurrency(e.target.value.toUpperCase())}
            required
          />
        </div>
        <div className="input-group">
          <label htmlFor="startDate">Data rozpoczęcia:</label>
          <input
            id="startDate"
            type="date"
            value={startDate}
            onChange={(e) => setStartDate(e.target.value)}
            required
          />
        </div>
        <div className="input-group">
          <label htmlFor="endDate">Data zakończenia:</label>
          <input
            id="endDate"
            type="date"
            value={endDate}
            onChange={(e) => setEndDate(e.target.value)}
            required
          />
        </div>
        <button type="submit" disabled={loading}>
          {loading ? 'Ładowanie...' : 'Pobierz kursy'}
        </button>
      </form>

      {error && <div className="error">{error}</div>}

      {data && (
        <div className="results">
          <div className="range-selector">
            <button 
              type="button"
              className={selectedRange === 'daily' ? 'active' : ''} 
              onClick={() => setSelectedRange('daily')}
            >
              Dzienny
            </button>
            <button 
              type="button"
              className={selectedRange === 'monthly' ? 'active' : ''} 
              onClick={() => setSelectedRange('monthly')}
            >
              Miesięczny
            </button>
            <button 
              type="button"
              className={selectedRange === 'quarterly' ? 'active' : ''} 
              onClick={() => setSelectedRange('quarterly')}
            >
              Kwartalny
            </button>
            <button 
              type="button"
              className={selectedRange === 'yearly' ? 'active' : ''} 
              onClick={() => setSelectedRange('yearly')}
            >
              Roczny
            </button>
          </div>

          {selectedRange === 'yearly' && (
            <section>
              <h2>Kursy roczne</h2>
              <Table rates={data.yearly} />
            </section>
          )}
          {selectedRange === 'quarterly' && (
            <section>
              <h2>Kursy kwartalne</h2>
              <Table rates={data.quarterly} />
            </section>
          )}
          {selectedRange === 'monthly' && (
            <section>
              <h2>Kursy miesięczne</h2>
              <Table rates={data.monthly} />
            </section>
          )}
          {selectedRange === 'daily' && (
            <section>
              <h2>Kursy dzienne</h2>
              <Table rates={data.daily} />
            </section>
          )}
        </div>
      )}
    </div>
  );
};

const Table = ({ rates }) => {
  return (
    <table className="rates-table">
      <thead>
        <tr>
          <th>Okres/Data</th>
          <th>Typ</th>
          <th>Kurs (PLN)</th>
        </tr>
      </thead>
      <tbody>
        {rates.map((r, index) => (
          <tr key={index}>
            <td>{r.date}</td>
            <td>{r.type}</td>
            <td>{r.rate}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
};

export default App;
