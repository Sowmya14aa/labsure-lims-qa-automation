import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  FlaskConical,
  Clock,
  Activity,
  FileCheck2,
  CheckCircle2,
  XCircle,
  PlusCircle,
  ArrowRight,
} from 'lucide-react';
import {
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
  Tooltip,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Legend,
} from 'recharts';
import { dashboardApi } from '../api/services';
import { DashboardSummary } from '../types';
import { LoadingState, PageHeader, StatusBadge } from '../components/ui';
import { useAuth } from '../context/AuthContext';
import { extractErrorMessage } from '../api/client';

const STATUS_COLORS: Record<string, string> = {
  REGISTERED: '#64748b',
  ASSIGNED: '#0284c7',
  IN_PROGRESS: '#4f46e5',
  SUBMITTED_FOR_REVIEW: '#d97706',
  APPROVED: '#10b981',
  REJECTED: '#e11d48',
  COMPLETED: '#0f766e',
};

export default function DashboardPage() {
  const { hasRole } = useAuth();
  const [data, setData] = useState<DashboardSummary | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    dashboardApi
      .summary()
      .then(setData)
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingState message="Loading live laboratory metrics..." />;
  if (error || !data) {
    return (
      <div className="rounded-xl border border-rose-200 bg-rose-50 p-6 text-sm text-rose-800">
        {error || 'Unable to load dashboard summary.'}
      </div>
    );
  }

  const kpis = [
    { label: 'Total Samples', value: data.totalSamples, icon: FlaskConical, accent: 'text-lab-blue bg-sky-50', testId: 'kpi-total-samples' },
    { label: 'Pending Intake', value: data.pendingSamples, icon: Clock, accent: 'text-slate-700 bg-slate-100', testId: 'kpi-pending-samples' },
    { label: 'In Progress', value: data.inProgressSamples, icon: Activity, accent: 'text-indigo-700 bg-indigo-50', testId: 'kpi-in-progress' },
    { label: 'Submitted Results', value: data.submittedResults, icon: FileCheck2, accent: 'text-amber-700 bg-amber-50', testId: 'kpi-submitted-results' },
    { label: 'Approved Results', value: data.approvedResults, icon: CheckCircle2, accent: 'text-emerald-700 bg-emerald-50', testId: 'kpi-approved-results' },
    { label: 'Rejected Results', value: data.rejectedResults, icon: XCircle, accent: 'text-rose-700 bg-rose-50', testId: 'kpi-rejected-results' },
  ];

  const pieData = Object.entries(data.statusDistribution)
    .filter(([, v]) => v > 0)
    .map(([key, value]) => ({ name: key.replace(/_/g, ' '), rawKey: key, value }));

  return (
    <div>
      <PageHeader
        title="Laboratory Dashboard"
        subtitle="Live operational metrics fetched directly from the LabSure database."
        actions={
          hasRole('ADMIN') && (
            <Link to="/samples/register" className="btn-primary" data-testid="dash-register-btn">
              <PlusCircle className="h-4 w-4" />
              Register Sample
            </Link>
          )
        }
      />

      {/* KPI Cards */}
      <div className="grid grid-cols-2 gap-4 md:grid-cols-3 xl:grid-cols-6">
        {kpis.map((kpi) => {
          const Icon = kpi.icon;
          return (
            <div key={kpi.label} className="card p-4" data-testid={kpi.testId}>
              <div className="flex items-center justify-between">
                <span className="text-xs font-medium text-slate-500">{kpi.label}</span>
                <div className={`rounded-lg p-1.5 ${kpi.accent}`}>
                  <Icon className="h-4 w-4" />
                </div>
              </div>
              <div className="tabular-nums mt-2 text-2xl font-bold text-slate-900">{kpi.value}</div>
            </div>
          );
        })}
      </div>

      {/* Charts Row */}
      <div className="mt-6 grid grid-cols-1 gap-6 lg:grid-cols-2">
        <div className="card p-5">
          <h2 className="text-sm font-semibold text-slate-900">Sample Status Distribution</h2>
          <p className="text-xs text-slate-500">Breakdown across active workflow stages</p>
          <div className="mt-4 h-72">
            {pieData.length === 0 ? (
              <div className="flex h-full items-center justify-center text-sm text-slate-400">No samples recorded</div>
            ) : (
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie data={pieData} dataKey="value" nameKey="name" cx="50%" cy="50%" innerRadius={58} outerRadius={92} paddingAngle={2}>
                    {pieData.map((entry) => (
                      <Cell key={entry.rawKey} fill={STATUS_COLORS[entry.rawKey] || '#94a3b8'} />
                    ))}
                  </Pie>
                  <Tooltip />
                  <Legend wrapperStyle={{ fontSize: '12px' }} />
                </PieChart>
              </ResponsiveContainer>
            )}
          </div>
        </div>

        <div className="card p-5">
          <h2 className="text-sm font-semibold text-slate-900">Monthly Sample Registrations</h2>
          <p className="text-xs text-slate-500">Aggregated by sample received date</p>
          <div className="mt-4 h-72">
            {data.monthlyRegistrations.length === 0 ? (
              <div className="flex h-full items-center justify-center text-sm text-slate-400">No monthly data yet</div>
            ) : (
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={data.monthlyRegistrations}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                  <XAxis dataKey="month" tick={{ fontSize: 12 }} />
                  <YAxis allowDecimals={false} tick={{ fontSize: 12 }} />
                  <Tooltip />
                  <Bar dataKey="count" name="Registered Samples" fill="#155e95" radius={[6, 6, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            )}
          </div>
        </div>
      </div>

      {/* Workload & Recent Activities */}
      <div className="mt-6 grid grid-cols-1 gap-6 lg:grid-cols-2">
        <div className="card p-5">
          <h2 className="text-sm font-semibold text-slate-900">Technician Workload</h2>
          <p className="text-xs text-slate-500">Assignments grouped by completion state</p>
          <div className="mt-4 space-y-3">
            {data.technicianWorkload.length === 0 ? (
              <p className="py-6 text-center text-sm text-slate-400">No assignments yet.</p>
            ) : (
              data.technicianWorkload.map((w) => (
                <div key={w.technicianId} className="rounded-lg border border-slate-100 bg-slate-50 p-3">
                  <div className="flex items-center justify-between text-sm">
                    <span className="font-semibold text-slate-800">{w.technicianName}</span>
                    <span className="tabular-nums text-xs font-medium text-slate-500">{w.total} total</span>
                  </div>
                  <div className="mt-2 grid grid-cols-3 gap-2 text-center text-xs">
                    <div className="rounded bg-white py-1.5 ring-1 ring-slate-200">
                      <div className="tabular-nums font-bold text-indigo-700">{w.active}</div>
                      <div className="text-slate-500">Active</div>
                    </div>
                    <div className="rounded bg-white py-1.5 ring-1 ring-slate-200">
                      <div className="tabular-nums font-bold text-amber-700">{w.submitted}</div>
                      <div className="text-slate-500">Submitted</div>
                    </div>
                    <div className="rounded bg-white py-1.5 ring-1 ring-slate-200">
                      <div className="tabular-nums font-bold text-emerald-700">{w.completed}</div>
                      <div className="text-slate-500">Completed</div>
                    </div>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>

        <div className="card p-5">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-sm font-semibold text-slate-900">Recent Audit Activity</h2>
              <p className="text-xs text-slate-500">Latest recorded system events</p>
            </div>
            {hasRole('ADMIN', 'REVIEWER') && (
              <Link to="/audit-logs" className="inline-flex items-center gap-1 text-xs font-medium text-lab-blue hover:underline">
                View all <ArrowRight className="h-3.5 w-3.5" />
              </Link>
            )}
          </div>
          <div className="mt-4 divide-y divide-slate-100">
            {data.recentActivities.slice(0, 7).map((act) => (
              <div key={act.id} className="flex items-start justify-between gap-3 py-2.5 text-sm">
                <div className="min-w-0">
                  <div className="flex flex-wrap items-center gap-1.5">
                    <StatusBadge value={act.entityName} />
                    <span className="font-medium text-slate-800">{act.action.replace(/_/g, ' ')}</span>
                  </div>
                  <div className="mt-0.5 text-xs text-slate-500">
                    By <span className="font-medium text-slate-700">{act.username || 'SYSTEM'}</span> • Ref #{act.entityId}
                  </div>
                </div>
                <span className="shrink-0 text-[11px] text-slate-400">
                  {new Date(act.createdAt).toLocaleDateString()}
                </span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
