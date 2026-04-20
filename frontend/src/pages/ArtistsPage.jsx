import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { api } from '../api/client.js';
import { useAuth } from '../context/AuthContext.jsx';

const empty = { name: '', country: '', birthYear: '', deathYear: '' };

export default function ArtistsPage() {
  const { t } = useTranslation();
  const { hasRole } = useAuth();
  const canEdit = hasRole('EMPLOYEE', 'MANAGER');
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [form, setForm] = useState(empty);
  const [error, setError] = useState(null);

  const load = async () => {
    setLoading(true);
    try {
      const { data } = await api.get('/api/artists');
      setItems(data);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const onCreate = async (e) => {
    e.preventDefault();
    setError(null);
    try {
      await api.post('/api/artists', {
        name: form.name,
        country: form.country || null,
        birthYear: form.birthYear ? Number(form.birthYear) : null,
        deathYear: form.deathYear ? Number(form.deathYear) : null,
      });
      setForm(empty);
      load();
    } catch (err) {
      setError(err.response?.data?.message || t('common.error'));
    }
  };

  return (
    <div>
      <h2>{t('artists.title')}</h2>
      {canEdit && (
        <form className="card" onSubmit={onCreate}>
          <h3>{t('artists.create')}</h3>
          <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr 1fr 1fr auto', gap: '0.5rem' }}>
            <input
              placeholder={t('artists.name')}
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
              required
            />
            <input
              placeholder={t('artists.country')}
              value={form.country}
              onChange={(e) => setForm({ ...form, country: e.target.value })}
            />
            <input
              placeholder={t('artists.birthYear')}
              type="number"
              value={form.birthYear}
              onChange={(e) => setForm({ ...form, birthYear: e.target.value })}
            />
            <input
              placeholder={t('artists.deathYear')}
              type="number"
              value={form.deathYear}
              onChange={(e) => setForm({ ...form, deathYear: e.target.value })}
            />
            <button type="submit">{t('artworks.save')}</button>
          </div>
          {error && <div className="error">{error}</div>}
        </form>
      )}
      {loading ? (
        <div className="muted">{t('common.loading')}</div>
      ) : (
        <div className="card" style={{ padding: 0 }}>
          <table>
            <thead>
              <tr>
                <th>{t('artists.name')}</th>
                <th>{t('artists.country')}</th>
                <th>{t('artists.birthYear')}</th>
                <th>{t('artists.deathYear')}</th>
              </tr>
            </thead>
            <tbody>
              {items.map((a) => (
                <tr key={a.id}>
                  <td>{a.name}</td>
                  <td>{a.country}</td>
                  <td>{a.birthYear}</td>
                  <td>{a.deathYear}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
