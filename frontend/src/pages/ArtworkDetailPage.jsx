import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { api } from '../api/client.js';
import { useAuth } from '../context/AuthContext.jsx';

const TYPES = ['PAINTING', 'SCULPTURE', 'PHOTOGRAPHY', 'DRAWING', 'OTHER'];

const empty = {
  title: '',
  artistId: '',
  type: 'PAINTING',
  creationYear: '',
  price: { amount: '', currency: 'EUR' },
  description: '',
};

export default function ArtworkDetailPage() {
  const { t } = useTranslation();
  const { id } = useParams();
  const isNew = id === 'new';
  const navigate = useNavigate();
  const { hasRole } = useAuth();
  const canEdit = hasRole('EMPLOYEE', 'MANAGER');

  const [artists, setArtists] = useState([]);
  const [form, setForm] = useState(empty);
  const [status, setStatus] = useState(null);
  const [loading, setLoading] = useState(!isNew);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);

  useEffect(() => {
    api.get('/api/artists').then((r) => setArtists(r.data));
    if (!isNew) {
      api
        .get(`/api/artworks/${id}`)
        .then((r) => {
          setForm({
            title: r.data.title,
            artistId: r.data.artistId,
            type: r.data.type,
            creationYear: r.data.creationYear ?? '',
            price: r.data.price ?? { amount: '', currency: 'EUR' },
            description: r.data.description ?? '',
          });
          setStatus(r.data.status);
        })
        .catch(() => setError(t('common.error')))
        .finally(() => setLoading(false));
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  const update = (patch) => setForm((f) => ({ ...f, ...patch }));

  const onSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);
    const payload = {
      ...form,
      creationYear: form.creationYear === '' ? null : Number(form.creationYear),
      price: {
        amount: Number(form.price.amount),
        currency: form.price.currency,
      },
    };
    try {
      if (isNew) {
        const { data } = await api.post('/api/artworks', payload);
        navigate(`/artworks/${data.id}`, { replace: true });
      } else {
        await api.put(`/api/artworks/${id}`, payload);
      }
      setSuccess(t('artworks.saved'));
    } catch (err) {
      setError(err.response?.data?.message || t('common.error'));
    }
  };

  const onMarkSold = async () => {
    await api.post(`/api/sales`, { artworkId: id });
    setSuccess(t('artworks.sold'));
    setStatus('SOLD');
  };

  if (loading) return <div className="muted">{t('common.loading')}</div>;

  return (
    <div className="card" style={{ maxWidth: 720 }}>
      <h2>{isNew ? t('artworks.create') : form.title}</h2>
      <form onSubmit={onSubmit}>
        <div className="field">
          <label>{t('artworks.title_field')}</label>
          <input
            value={form.title}
            onChange={(e) => update({ title: e.target.value })}
            disabled={!canEdit}
            required
          />
        </div>
        <div className="field">
          <label>{t('artworks.artist')}</label>
          <select
            value={form.artistId}
            onChange={(e) => update({ artistId: e.target.value })}
            disabled={!canEdit}
            required
          >
            <option value="">—</option>
            {artists.map((a) => (
              <option key={a.id} value={a.id}>
                {a.name}
              </option>
            ))}
          </select>
        </div>
        <div className="field">
          <label>{t('artworks.type')}</label>
          <select
            value={form.type}
            onChange={(e) => update({ type: e.target.value })}
            disabled={!canEdit}
          >
            {TYPES.map((tp) => (
              <option key={tp} value={tp}>
                {tp}
              </option>
            ))}
          </select>
        </div>
        <div className="field">
          <label>{t('artworks.year')}</label>
          <input
            type="number"
            value={form.creationYear}
            onChange={(e) => update({ creationYear: e.target.value })}
            disabled={!canEdit}
          />
        </div>
        <div className="field" style={{ display: 'flex', gap: '0.5rem' }}>
          <div style={{ flex: 1 }}>
            <label>{t('artworks.price')}</label>
            <input
              type="number"
              step="0.01"
              value={form.price.amount}
              onChange={(e) =>
                update({ price: { ...form.price, amount: e.target.value } })
              }
              disabled={!canEdit}
              required
            />
          </div>
          <div style={{ width: 120 }}>
            <label>{t('artworks.currency')}</label>
            <input
              value={form.price.currency}
              onChange={(e) =>
                update({ price: { ...form.price, currency: e.target.value.toUpperCase() } })
              }
              disabled={!canEdit}
              maxLength={3}
              required
            />
          </div>
        </div>
        {status && (
          <div className="muted">
            {t('artworks.status')}: <strong>{status}</strong>
          </div>
        )}
        {error && <div className="error">{error}</div>}
        {success && <div className="success">{success}</div>}
        <div style={{ display: 'flex', gap: '0.5rem', marginTop: '1rem' }}>
          {canEdit && <button type="submit">{t('artworks.save')}</button>}
          {canEdit && !isNew && status === 'AVAILABLE' && (
            <button type="button" className="secondary" onClick={onMarkSold}>
              {t('artworks.markSold')}
            </button>
          )}
          <button type="button" className="secondary" onClick={() => navigate('/artworks')}>
            {t('common.back')}
          </button>
        </div>
      </form>
    </div>
  );
}
