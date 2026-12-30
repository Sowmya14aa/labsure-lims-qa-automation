import React, { useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  LayoutDashboard,
  FlaskConical,
  PlusCircle,
  ClipboardList,
  Activity,
  CheckSquare,
  FileText,
  History,
  Users,
  Settings,
  LogOut,
  Menu,
  X,
  ShieldCheck,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { RoleName } from '../types';

interface NavItem {
  label: string;
  to: string;
  icon: React.ElementType;
  roles: RoleName[];
  testId: string;
}

const NAV_ITEMS: NavItem[] = [
  { label: 'Dashboard', to: '/', icon: LayoutDashboard, roles: ['ADMIN', 'TECHNICIAN', 'REVIEWER', 'VIEWER'], testId: 'nav-dashboard' },
  { label: 'Samples', to: '/samples', icon: FlaskConical, roles: ['ADMIN', 'TECHNICIAN', 'REVIEWER', 'VIEWER'], testId: 'nav-samples' },
  { label: 'Register Sample', to: '/samples/register', icon: PlusCircle, roles: ['ADMIN'], testId: 'nav-register-sample' },
  { label: 'Test Assignments', to: '/assignments', icon: ClipboardList, roles: ['ADMIN', 'TECHNICIAN', 'REVIEWER'], testId: 'nav-assignments' },
  { label: 'Test Results', to: '/results', icon: Activity, roles: ['ADMIN', 'TECHNICIAN', 'REVIEWER'], testId: 'nav-results' },
  { label: 'Approvals', to: '/approvals', icon: CheckSquare, roles: ['ADMIN', 'REVIEWER', 'TECHNICIAN'], testId: 'nav-approvals' },
  { label: 'Laboratory Reports', to: '/reports', icon: FileText, roles: ['ADMIN', 'TECHNICIAN', 'REVIEWER', 'VIEWER'], testId: 'nav-reports' },
  { label: 'Audit Logs', to: '/audit-logs', icon: History, roles: ['ADMIN', 'REVIEWER'], testId: 'nav-audit-logs' },
  { label: 'User Management', to: '/users', icon: Users, roles: ['ADMIN'], testId: 'nav-users' },
  { label: 'Settings', to: '/settings', icon: Settings, roles: ['ADMIN'], testId: 'nav-settings' },
];

export default function Layout() {
  const { user, logout, hasRole } = useAuth();
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(false);

  const visibleItems = NAV_ITEMS.filter((item) => hasRole(...item.roles));

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  const primaryRole = user?.roles[0] || 'VIEWER';

  return (
    <div className="flex min-h-screen bg-slate-50">
      {/* Mobile Overlay */}
      {sidebarOpen && (
        <div
          className="fixed inset-0 z-30 bg-slate-900/50 lg:hidden"
          onClick={() => setSidebarOpen(false)}
        />
      )}

      {/* Sidebar */}
      <aside
        className={`fixed inset-y-0 left-0 z-40 flex w-64 flex-col bg-lab-navy text-white transition-transform duration-200 lg:static lg:translate-x-0 ${
          sidebarOpen ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <div className="flex h-16 items-center justify-between border-b border-white/10 px-5">
          <div className="flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-sky-500/20 ring-1 ring-sky-400/40">
              <FlaskConical className="h-5 w-5 text-sky-300" />
            </div>
            <div>
              <div className="text-base font-bold leading-tight tracking-tight">LabSure</div>
              <div className="text-[10px] font-medium uppercase tracking-widest text-sky-300/80">
                LIMS Platform
              </div>
            </div>
          </div>
          <button
            className="rounded p-1 text-slate-300 hover:bg-white/10 lg:hidden"
            onClick={() => setSidebarOpen(false)}
            aria-label="Close navigation"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <nav className="flex-1 space-y-1 overflow-y-auto px-3 py-4" aria-label="Main navigation">
          {visibleItems.map((item) => {
            const Icon = item.icon;
            return (
              <NavLink
                key={item.to}
                to={item.to}
                end={item.to === '/'}
                data-testid={item.testId}
                onClick={() => setSidebarOpen(false)}
                className={({ isActive }) =>
                  `flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition ${
                    isActive
                      ? 'bg-sky-500/20 text-white ring-1 ring-sky-400/30'
                      : 'text-slate-300 hover:bg-white/5 hover:text-white'
                  }`
                }
              >
                <Icon className="h-4 w-4 shrink-0" />
                <span>{item.label}</span>
              </NavLink>
            );
          })}
        </nav>

        <div className="border-t border-white/10 p-4">
          <div className="mb-3 rounded-lg bg-white/5 px-3 py-2.5">
            <div className="truncate text-sm font-semibold text-white" data-testid="sidebar-user-name">
              {user?.fullName}
            </div>
            <div className="mt-0.5 flex items-center gap-1.5 text-xs text-sky-300" data-testid="sidebar-user-role">
              <ShieldCheck className="h-3.5 w-3.5" />
              <span>{primaryRole}</span>
            </div>
          </div>
          <button
            onClick={handleLogout}
            data-testid="logout-button"
            className="flex w-full items-center justify-center gap-2 rounded-lg border border-white/15 px-3 py-2 text-sm font-medium text-slate-200 transition hover:bg-white/10 hover:text-white"
          >
            <LogOut className="h-4 w-4" />
            <span>Sign Out</span>
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <div className="flex min-w-0 flex-1 flex-col">
        <header className="sticky top-0 z-20 flex h-16 items-center justify-between border-b border-slate-200 bg-white px-4 sm:px-6">
          <div className="flex items-center gap-3">
            <button
              className="rounded-lg p-2 text-slate-600 hover:bg-slate-100 lg:hidden"
              onClick={() => setSidebarOpen(true)}
              aria-label="Open navigation"
            >
              <Menu className="h-5 w-5" />
            </button>
            <span className="hidden text-xs font-medium text-slate-500 sm:inline">
              Enterprise Laboratory Quality Management • Synthetic Demonstration Environment
            </span>
          </div>
          <div className="flex items-center gap-3 text-sm">
            <span className="hidden text-slate-600 sm:inline">{user?.email}</span>
            <span className="rounded-full bg-lab-mist px-2.5 py-1 text-xs font-semibold text-lab-blue ring-1 ring-inset ring-sky-200">
              {primaryRole}
            </span>
          </div>
        </header>

        <main className="flex-1 p-4 sm:p-6 lg:p-8">
          <div className="mx-auto max-w-7xl">
            <Outlet />
          </div>
        </main>
      </div>
    </div>
  );
}
