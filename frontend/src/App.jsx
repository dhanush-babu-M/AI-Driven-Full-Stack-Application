import { Suspense, lazy } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { ProtectedRoute, PublicOnlyRoute } from './components/RouteGuards';
import PlannerChooser from './components/PlannerChooser';
import { AuthProvider } from './context/AuthContext';
import AppShell from './layouts/AppShell';
import LoginPage from './pages/LoginPage';
import WelcomePage from './pages/WelcomePage';

const DashboardPage = lazy(() => import('./pages/DashboardPage'));
const DailyPlannerPage = lazy(() => import('./pages/DailyPlannerPage'));
const WeeklyPlannerPage = lazy(() => import('./pages/WeeklyPlannerPage'));
const MonthlyPlannerPage = lazy(() => import('./pages/MonthlyPlannerPage'));
const CodingActivityPage = lazy(() => import('./pages/CodingActivityPage'));
const ProjectsPage = lazy(() => import('./pages/ProjectsPage'));
const MonthlyReportPage = lazy(() => import('./pages/MonthlyReportPage'));
const ReportsRedirect = lazy(() =>
  import('./pages/MonthlyReportPage').then((mod) => ({ default: mod.ReportsRedirect }))
);
const SettingsPage = lazy(() => import('./pages/SettingsPage'));

function RouteLoadingFallback() {
  return (
    <div
      role="status"
      aria-live="polite"
      className="flex min-h-[240px] items-center justify-center rounded-card border border-border bg-surface p-8 text-sm text-muted"
    >
      Loading page...
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <Suspense fallback={<RouteLoadingFallback />}>
        <Routes>
          <Route
            path="/login"
            element={
              <PublicOnlyRoute>
                <LoginPage />
              </PublicOnlyRoute>
            }
          />
          <Route
            path="/welcome"
            element={
              <ProtectedRoute>
                <WelcomePage />
              </ProtectedRoute>
            }
          />

          <Route
            path="/app"
            element={
              <ProtectedRoute>
                <AppShell />
              </ProtectedRoute>
            }
          >
            <Route index element={<Navigate to="dashboard" replace />} />
            <Route path="dashboard" element={<DashboardPage />} />

            <Route path="planner" element={<PlannerChooser />} />
            <Route path="planner/daily" element={<DailyPlannerPage />} />
            <Route path="planner/weekly" element={<WeeklyPlannerPage />} />
            <Route path="planner/monthly" element={<MonthlyPlannerPage />} />

            <Route path="coding" element={<CodingActivityPage />} />
            <Route path="projects" element={<ProjectsPage />} />
            <Route path="projects/:projectId" element={<ProjectsPage />} />
            <Route path="reports" element={<ReportsRedirect />} />
            <Route path="reports/:yearMonth" element={<MonthlyReportPage />} />
            <Route path="settings" element={<SettingsPage />} />
          </Route>

          <Route path="/" element={<Navigate to="/app/dashboard" replace />} />
          <Route path="*" element={<Navigate to="/app/dashboard" replace />} />
        </Routes>
      </Suspense>
    </AuthProvider>
  );
}
