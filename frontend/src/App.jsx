import { Routes, Route, Navigate } from 'react-router-dom';
import Layout from './components/Layout.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import LoginPage from './pages/LoginPage.jsx';
import ArtworksPage from './pages/ArtworksPage.jsx';
import ArtworkDetailPage from './pages/ArtworkDetailPage.jsx';
import ArtistsPage from './pages/ArtistsPage.jsx';
import StatisticsPage from './pages/StatisticsPage.jsx';
import ExportPage from './pages/ExportPage.jsx';
import UsersPage from './pages/UsersPage.jsx';
import NotFoundPage from './pages/NotFoundPage.jsx';

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<Navigate to="/artworks" replace />} />
        <Route path="login" element={<LoginPage />} />
        <Route path="artworks" element={<ArtworksPage />} />
        <Route path="artworks/:id" element={<ArtworkDetailPage />} />
        <Route path="artists" element={<ArtistsPage />} />
        <Route
          path="statistics"
          element={
            <ProtectedRoute roles={['MANAGER']}>
              <StatisticsPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="export"
          element={
            <ProtectedRoute roles={['EMPLOYEE', 'MANAGER', 'ADMINISTRATOR']}>
              <ExportPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="users"
          element={
            <ProtectedRoute roles={['ADMINISTRATOR']}>
              <UsersPage />
            </ProtectedRoute>
          }
        />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  );
}
