import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { api } from '../api/client.js';
import { useAuth } from '../context/AuthContext.jsx';

const TYPES = ['', 'PAINTING', 'SCULPTURE', 'PHOTOGRAPHY', 'DRAWING', 'OTHER'];
const STATUSES = ['', 'AVAILABLE', 'SOLD', 'LOANED', 'RESERVED'];

export default function ArtworksPage() {
  const { t } = useTranslation();
  const { hasRole } = useAuth();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [search, setSearch] = useState('');
  const [type, setType] = useState('');
  const [status, setStatus] = useState('');

  const canEdit = hasRole('EMPLOYEE', 'MANAGER');

  const load = async () => {
    setLoading(true);
    setError(null);
    try {
      const params = {};
      if (search) params.title = search;
      if (type) params.type = type;
      if (status) params.status = status;
      const { data } = await api.get('/api/artworks', { params });
      setItems(data);
    } catch (e) {
      setError(t('common.error'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const onDelete = async (id) => {
    if (!confirm(t('artworks.confirmDelete'))) return;
    await api.delete(`/api/artworks/${id}`);
    load();
  };

  return (
    <div>
      <h2>{t('artworks.title')}</h2>
      <div className="toolbar">
        <input
          placeholder={t('artworks.search')}
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          style={{ maxWidth: 240 }}
        />
        <select value={type} onChange={(e) => setType(e.target.value)} style={{ maxWidth: 180 }}>
          {TYPES.map((tp) => (
            <option key={tp} value={tp}>
              {tp || t('artworks.all')}
            </option>
          ))}
        </select>
        <select value={status} onChange={(e) => setStatus(e.target.value)} style={{ maxWidth: 180 }}>
          {STATUSES.map((s) => (
            <option key={s} value={s}>
              {s || t('artworks.all')}
            </option>
          ))}
        </select>
        <button onClick={load}>{t('artworks.search')}</button>
        {canEdit && (
          <Link to="/artworks/new" style={{ marginLeft: 'auto' }}>
            <button>{t('artworks.create')}</button>
          </Link>
        )}
      </div>

      {error && <div className="error">{error}</div>}
      {loading ? (
        <div className="muted">{t('common.loading')}</div>
      ) : (
        <div className="card" style={{ padding: 0 }}>
          <table>
            <thead>
              <tr>
                <th>{t('artworks.title_field')}</th>
                <th>{t('artworks.artist')}</th>
                <th>{t('artworks.type')}</th>
                <th>{t('artworks.status')}</th>
                <th>{t('artworks.year')}</th>
                <th>{t('artworks.price')}</th>
                <th>{t('artworks.actions')}</th>
              </tr>
            </thead>
            <tbody>
              {items.map((a) => (
                <tr key={a.id}>
                  <td>
                    <Link to={`/artworks/${a.id}`}>{a.title}</Link>
                  </td>
                  <td>{a.artistName}</td>
                  <td>{a.type}</td>
                  <td>{a.status}</td>
                  <td>{a.creationYear}</td>
                  <td>
                    {a.price?.amount} {a.price?.currency}
                  </td>
                  <td>
                    <Link to={`/artworks/${a.id}`}>
                      <button className="secondary">{t('artworks.edit')}</button>
                    </Link>
                    {canEdit && (
                      <button
                        className="danger"
                        style={{ marginLeft: 4 }}
                        onClick={() => onDelete(a.id)}
                      >
                        {t('artworks.delete')}
                      </button>
                    )}
                  </td>
                </tr>
              ))}
              {items.length === 0 && (
                <tr>
                  <td colSpan={7} className="muted" style={{ textAlign: 'center' }}>
                    —
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
