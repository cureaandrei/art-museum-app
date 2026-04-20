import { Link, Outlet, useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../context/AuthContext.jsx';

export default function Layout() {
  const { t, i18n } = useTranslation();
  const { isAuthenticated, role, username, logout, hasRole } = useAuth();
  const navigate = useNavigate();

  const onLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <div className="layout">
      <nav className="navbar">
        <div>
          <Link to="/">{t('app.title')}</Link>
          <span style={{ marginLeft: '1.5rem' }}>
            <Link to="/artworks">{t('nav.artworks')}</Link>
            <Link to="/artists">{t('nav.artists')}</Link>
            {hasRole('MANAGER') && <Link to="/statistics">{t('nav.statistics')}</Link>}
            {hasRole('EMPLOYEE', 'MANAGER', 'ADMINISTRATOR') && (
              <Link to="/export">{t('nav.export')}</Link>
            )}
            {hasRole('ADMINISTRATOR') && <Link to="/users">{t('nav.users')}</Link>}
          </span>
        </div>
        <div className="right">
          <select
            aria-label={t('nav.language')}
            value={i18n.language.split('-')[0]}
            onChange={(e) => i18n.changeLanguage(e.target.value)}
          >
            <option value="en">EN</option>
            <option value="de">DE</option>
            <option value="fr">FR</option>
          </select>
          {isAuthenticated ? (
            <>
              <span className="muted" style={{ color: '#cbd5e1' }}>
                {username} ({role})
              </span>
              <button onClick={onLogout} className="secondary">
                {t('nav.logout')}
              </button>
            </>
          ) : (
            <Link to="/login" style={{ color: 'white' }}>
              {t('nav.login')}
            </Link>
          )}
        </div>
      </nav>
      <main className="container">
        <Outlet />
      </main>
    </div>
  );
}
