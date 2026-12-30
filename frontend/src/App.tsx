import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ToastProvider } from './context/ToastContext';
import Layout from './components/Layout';
import { LoadingState } from './components/ui';
import { RoleName } from './types';

import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/DashboardPage';
import SamplesPage from './pages/SamplesPage';
import RegisterSamplePage from './pages/RegisterSamplePage';
import AssignmentsPage from './pages/AssignmentsPage';
import TestResultsPage from './pages/TestResultsPage';
import ApprovalsPage from './pages/ApprovalsPage';
import ReportsPage from './pages/ReportsPage';
import AuditLogsPage from './pages/AuditLogsPage';
import UserManagementPage from './pages/UserManagementPage';
import SettingsPage from './pages/SettingsPage';

function ProtectedRoute({ children, roles }: { children: React.ReactNode; roles?: RoleName[] }) {
  const { user, loading, hasRole } = useAuth();
  if (loading) return <LoadingState message="Verifying session..." />;
  if (!user) return <Navigate to="/login" replace />;
  if (roles && !hasRole(...roles)) {
    return (
      <div className="mx-auto mt-16 max-w-md rounded-xl border border-rose-200 bg-rose-50 p-6 text-center" data-testid="access-denied-banner">
        <h2 className="text-lg font-bold text-rose-900">Access Restricted</h2>
        <p className="mt-2 text-sm text-rose-700">
          Your role ({user.roles.join(', ')}) does not have permission to view this section.
        </p>
      </div>
    );
  }
  return <>{children}</>;
}

function AppRoutes() {
  const { user } = useAuth();
  return (
    <Routes>
      <Route path="/login" element={user ? <Navigate to="/" replace /> : <LoginPage />} />
      <Route
        path="/"
        element={
          <ProtectedRoute>
            <Layout />
          </ProtectedRoute>
        }
      >
        <Route index element={<DashboardPage />} />
        <Route path="samples" element={<SamplesPage />} />
        <Route
          path="samples/register"
          element={
            <ProtectedRoute roles={['ADMIN']}>
              <RegisterSamplePage />
            </ProtectedRoute>
          }
        />
        <Route
          path="assignments"
          element={
            <ProtectedRoute roles={['ADMIN', 'TECHNICIAN', 'REVIEWER']}>
              <AssignmentsPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="results"
          element={
            <ProtectedRoute roles={['ADMIN', 'TECHNICIAN', 'REVIEWER']}>
              <TestResultsPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="approvals"
          element={
            <ProtectedRoute roles={['ADMIN', 'REVIEWER', 'TECHNICIAN']}>
              <ApprovalsPage />
            </ProtectedRoute>
          }
        />
        <Route path="reports" element={<ReportsPage />} />
        <Route
          path="audit-logs"
          element={
            <ProtectedRoute roles={['ADMIN', 'REVIEWER']}>
              <AuditLogsPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="users"
          element={
            <ProtectedRoute roles={['ADMIN']}>
              <UserManagementPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="settings"
          element={
            <ProtectedRoute roles={['ADMIN']}>
              <SettingsPage />
            </ProtectedRoute>
          }
        />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <ToastProvider>
        <AuthProvider>
          <AppRoutes />
        </AuthProvider>
      </ToastProvider>
    </BrowserRouter>
  );
}
