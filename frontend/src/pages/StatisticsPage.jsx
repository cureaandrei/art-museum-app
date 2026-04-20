import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Legend,
  Line,
  LineChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { api } from '../api/client.js';

const COLORS = ['#1a73e8', '#16a34a', '#dc2626', '#f59e0b', '#7c3aed'];

function ChartCard({ report, color }) {
  const isTimeSeries = report.type === 'SALES_PER_MONTH';
  return (
    <div className="card">
      <h3>{report.label}</h3>
      <ResponsiveContainer width="100%" height={260}>
        {isTimeSeries ? (
          <LineChart data={report.points}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="label" />
            <YAxis />
            <Tooltip />
            <Legend />
            <Line type="monotone" dataKey="value" stroke={color} dot />
          </LineChart>
        ) : (
          <BarChart data={report.points}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="label" />
            <YAxis />
            <Tooltip />
            <Bar dataKey="value" fill={color} />
          </BarChart>
        )}
      </ResponsiveContainer>
    </div>
  );
}

export default function StatisticsPage() {
  const { t } = useTranslation();
  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    api
      .get('/api/statistics')
      .then((r) => setReports(r.data))
      .catch(() => setError(t('common.error')))
      .finally(() => setLoading(false));
  }, [t]);

  return (
    <div>
      <h2>{t('statistics.title')}</h2>
      {loading && <div className="muted">{t('statistics.loading')}</div>}
      {error && <div className="error">{error}</div>}
      <div className="grid" style={{ gridTemplateColumns: 'repeat(auto-fill, minmax(420px, 1fr))' }}>
        {reports.map((r, i) => (
          <ChartCard key={r.type} report={r} color={COLORS[i % COLORS.length]} />
        ))}
      </div>
    </div>
  );
}
