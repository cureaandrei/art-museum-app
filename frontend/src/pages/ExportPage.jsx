import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { api } from '../api/client.js';

const FORMATS = ['CSV', 'JSON', 'XML', 'DOC'];
const EXT = { CSV: 'csv', JSON: 'json', XML: 'xml', DOC: 'docx' };

export default function ExportPage() {
  const { t } = useTranslation();
  const [format, setFormat] = useState('CSV');
  const [busy, setBusy] = useState(false);
  const [artworks, setArtworks] = useState([]);
  const [error, setError] = useState(null);

  useEffect(() => {
    api.get('/api/artworks').then((r) => setArtworks(r.data));
  }, []);

  const onDownload = async () => {
    setError(null);
    if (!artworks.length) {
      setError(t('export.noData'));
      return;
    }
    setBusy(true);
    try {
      const rows = artworks.map((a) => ({
        id: a.id,
        title: a.title,
        artistName: a.artistName,
        type: a.type,
        status: a.status,
        creationYear: a.creationYear,
        price: a.price?.amount,
        currency: a.price?.currency,
        addedOn: a.addedOn,
      }));
      const resp = await api.post(
        '/api/export/artworks',
        { format, artworks: rows },
        { responseType: 'blob' }
      );
      const blob = new Blob([resp.data]);
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `artworks.${EXT[format]}`;
      link.click();
      URL.revokeObjectURL(url);
    } catch (e) {
      setError(t('common.error'));
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="card" style={{ maxWidth: 480 }}>
      <h2>{t('export.title')}</h2>
      <div className="field">
        <label>{t('export.format')}</label>
        <select value={format} onChange={(e) => setFormat(e.target.value)}>
          {FORMATS.map((f) => (
            <option key={f} value={f}>
              {f}
            </option>
          ))}
        </select>
      </div>
      <div className="muted">
        {artworks.length} {t('artworks.title').toLowerCase()}
      </div>
      {error && <div className="error">{error}</div>}
      <button onClick={onDownload} disabled={busy} style={{ marginTop: '1rem' }}>
        {busy ? t('export.preparing') : t('export.download')}
      </button>
    </div>
  );
}
