import { useEffect, useState } from 'react';
import { Outlet, useLocation, useNavigate } from 'react-router-dom';
import Sidebar from '../components/Sidebar';
import Toast from '../components/Toast';
import TopBar from '../components/TopBar';
import AgentAssistantModal from '../components/ai/AgentAssistantModal';
import ApprovalInboxModal from '../components/ai/ApprovalInboxModal';
import { useAuth } from '../context/AuthContext';
import { useAiInbox, useAiModalListeners } from '../hooks/useAiInbox';
import { useReminders } from '../hooks/useReminders';

export default function AppShell() {
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [inboxOpen, setInboxOpen] = useState(false);
  const [agentOpen, setAgentOpen] = useState(false);
  const [aiToast, setAiToast] = useState({ message: '', type: 'info' });
  const [isOffline, setIsOffline] = useState(
    typeof navigator !== 'undefined' ? !navigator.onLine : false
  );
  const { user, logout } = useAuth();
  const isDemoUser = user?.role === 'DEMO' || user?.email === 'demo@pathpilot.local';
  const navigate = useNavigate();
  const location = useLocation();

  useEffect(() => {
    const path = location.pathname;
    let section = 'Workspace';
    if (path.startsWith('/app/dashboard')) section = 'Dashboard';
    else if (path.startsWith('/app/planner/daily')) section = 'Daily Planner';
    else if (path.startsWith('/app/planner/weekly')) section = 'Weekly Planner';
    else if (path.startsWith('/app/planner/monthly')) section = 'Monthly Planner';
    else if (path.startsWith('/app/planner')) section = 'Planner';
    else if (path.startsWith('/app/coding')) section = 'Coding Activity';
    else if (path.startsWith('/app/projects')) section = 'Projects & Jobs';
    else if (path.startsWith('/app/reports')) section = 'Monthly Report';
    else if (path.startsWith('/app/settings')) section = 'Settings';
    document.title = `${section} · PathPilot`;
  }, [location.pathname]);

  useEffect(() => {
    const goOffline = () => setIsOffline(true);
    const goOnline = () => setIsOffline(false);
    window.addEventListener('offline', goOffline);
    window.addEventListener('online', goOnline);
    return () => {
      window.removeEventListener('offline', goOffline);
      window.removeEventListener('online', goOnline);
    };
  }, []);

  const {
    pendingProposals,
    pendingCount,
    loading: inboxLoading,
    reloadInbox,
  } = useAiInbox(Boolean(user));

  useAiModalListeners({
    onOpenInbox: () => {
      reloadInbox();
      setInboxOpen(true);
    },
    onOpenAgent: () => setAgentOpen(true),
  });

  const {
    upcomingReminders,
    alerts,
    unreadCount,
    activeToast,
    dismissToast,
    markAllRead,
  } = useReminders();

  const handleLogoutClick = async () => {
    await logout();
    navigate('/login', { replace: true });
  };

  return (
    <div className="min-h-screen flex bg-canvas text-body print:block print:bg-white">
      <a
        href="#main-content"
        className="sr-only focus:not-sr-only focus:fixed focus:top-3 focus:left-3 focus:z-50 rounded-pill bg-primary px-4 py-2 text-xs font-semibold text-white shadow-card"
      >
        Skip to main content
      </a>

      <Sidebar
        open={drawerOpen}
        onClose={() => setDrawerOpen(false)}
        onLogoutClick={handleLogoutClick}
      />

      <div className="flex-1 min-w-0 flex flex-col print:block">
        <TopBar
          onOpenSidebar={() => setDrawerOpen(true)}
          alerts={alerts}
          upcomingReminders={upcomingReminders}
          unreadCount={unreadCount}
          onMarkAllRead={markAllRead}
          pendingProposalCount={pendingCount}
          onOpenAiInbox={() => {
            reloadInbox();
            setInboxOpen(true);
          }}
          onOpenAiAgent={() => setAgentOpen(true)}
        />
        {isOffline && (
          <div
            role="status"
            aria-live="polite"
            className="print:hidden border-b border-pending/30 bg-pending-soft px-4 sm:px-6 lg:px-8 py-2 text-xs font-medium text-amber-900"
          >
            You appear to be offline. Changes will not save until your connection is restored.
          </div>
        )}
        {isDemoUser && (
          <div
            role="status"
            aria-live="polite"
            className="print:hidden flex flex-wrap items-center gap-2 border-b border-slate-200 bg-slate-100 px-4 sm:px-6 lg:px-8 py-2 text-xs text-slate-700"
          >
            <span className="inline-flex items-center rounded-full bg-slate-800 px-2.5 py-0.5 text-[11px] font-semibold uppercase tracking-wide text-white">
              Demo data
            </span>
            <span>
              You are viewing a read-only fictional sample account. No real personal data is exposed; register your own account to save changes.
            </span>
          </div>
        )}
        <main id="main-content" className="flex-1 p-4 sm:p-6 lg:p-8 max-w-7xl w-full mx-auto print:p-0 print:max-w-none">
          <Outlet />
        </main>
      </div>

      <ApprovalInboxModal
        open={inboxOpen}
        proposals={pendingProposals}
        loading={inboxLoading}
        onClose={() => setInboxOpen(false)}
        onToast={(message, type = 'info') => setAiToast({ message, type })}
      />

      <AgentAssistantModal
        open={agentOpen}
        onClose={() => setAgentOpen(false)}
      />

      <Toast
        message={aiToast.message || activeToast.message}
        type={aiToast.message ? aiToast.type : activeToast.type}
        onDismiss={() => {
          if (aiToast.message) setAiToast({ message: '', type: 'info' });
          else dismissToast();
        }}
      />
    </div>
  );
}
