import React, { useCallback, useEffect, useState } from 'react';
import { ChevronLeft, ChevronRight, Search } from 'lucide-react';
import { auditApi } from '../api/services';
import { AuditLog, PageResponse } from '../types';
import { EmptyState, LoadingState, PageHeader, StatusBadge } from '../components/ui';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage } from '../api/client';

export default function AuditLogsPage() {
  const { notify } = useToast();
  const [data, setData] = useState<PageResponse<AuditLog> | null>(null);
  const [loading, setLoading] = useState(true);
  const [entityFilter, setEntityFilter] = useState('');
  const [actionFilter, setActionFilter] = useState('');
  const [userFilter, setUserFilter] = useState('');
  const [page, setPage] = useState(0);

  const loadLogs = useCallback(async () => {
    setLoading(true);
    try {
      const res = await auditApi.list({
        entityName: entityFilter,
        action: actionFilter.trim(),
        username: userFilter.trim(),
        page,
        size: 15,
      });
      setData(res);
    } catch (err) {
      notify('error', extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [entityFilter, actionFilter, userFilter, page, notify]);

  useEffect(() => {
    loadLogs();
  }, [loadLogs]);

  return (
    <div>
      <PageHeader
        title="Audit Trail & Activity Logs"
        subtitle="Immutable record of sample registrations, assignments, results, approvals, reports, and admin actions."
      />

      <div className="card mb-5 p-4">
        <div className="grid grid-cols-1 gap-3 md:grid-cols-3">
          <select
            className="input-field"
            data-testid="audit-entity-filter"
            value={entityFilter}
            onChange={(e) => {
              setEntityFilter(e.target.value);
              setPage(0);
            }}
          >
            <option value="">All Entities</option>
            <option value="SAMPLE">SAMPLE</option>
            <option value="ASSIGNMENT">ASSIGNMENT</option>
            <option value="TEST_RESULT">TEST_RESULT</option>
            <option value="APPROVAL">APPROVAL</option>
            <option value="REPORT">REPORT</option>
            <option value="USER">USER</option>
            <option value="SETTING">SETTING</option>
            <option value="AUTH">AUTH</option>
          </select>
          <div className="relative">
            <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-slate-400" />
            <input
              type="text"
              className="input-field pl-9"
              placeholder="Filter by action (e.g. APPROVED)..."
              value={actionFilter}
              onChange={(e) => {
                setActionFilter(e.target.value);
                setPage(0);
              }}
            />
          </div>
          <input
            type="text"
            className="input-field"
            placeholder="Filter by username..."
            value={userFilter}
            onChange={(e) => {
              setUserFilter(e.target.value);
              setPage(0);
            }}
          />
        </div>
      </div>

      {loading ? (
        <LoadingState message="Loading audit trail..." />
      ) : !data || data.content.length === 0 ? (
        <EmptyState title="No audit events match" description="Try clearing filters to view the full activity history." />
      ) : (
        <div className="card overflow-hidden">
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-slate-200 text-left text-xs" data-testid="audit-table">
              <thead className="bg-slate-50 font-semibold uppercase tracking-wide text-slate-500">
                <tr>
                  <th className="px-4 py-3">Timestamp</th>
                  <th className="px-4 py-3">User</th>
                  <th className="px-4 py-3">Entity</th>
                  <th className="px-4 py-3">Action</th>
                  <th className="px-4 py-3">Entity ID</th>
                  <th className="px-4 py-3">Updated Snapshot</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 bg-white">
                {data.content.map((log) => (
                  <tr key={log.id} className="hover:bg-slate-50/70">
                    <td className="tabular-nums whitespace-nowrap px-4 py-3 text-slate-500">
                      {new Date(log.createdAt).toLocaleString()}
                    </td>
                    <td className="px-4 py-3 font-medium text-slate-800">{log.username || 'SYSTEM'}</td>
                    <td className="px-4 py-3"><StatusBadge value={log.entityName} /></td>
                    <td className="px-4 py-3 font-semibold text-slate-700">{log.action}</td>
                    <td className="tabular-nums px-4 py-3 text-slate-500">#{log.entityId}</td>
                    <td className="max-w-xs truncate px-4 py-3 font-mono text-[11px] text-slate-600" title={log.updatedValue || ''}>
                      {log.updatedValue || '—'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <div className="flex items-center justify-between border-t border-slate-200 bg-slate-50 px-4 py-3 text-xs text-slate-600">
            <span>
              Page <strong>{data.page + 1}</strong> of <strong>{Math.max(1, data.totalPages)}</strong> ({data.totalElements} events)
            </span>
            <div className="flex items-center gap-2">
              <button disabled={data.page === 0} onClick={() => setPage((p) => p - 1)} className="btn-secondary px-2.5 py-1.5 text-xs">
                <ChevronLeft className="h-3.5 w-3.5" /> Prev
              </button>
              <button disabled={data.last} onClick={() => setPage((p) => p + 1)} className="btn-secondary px-2.5 py-1.5 text-xs">
                Next <ChevronRight className="h-3.5 w-3.5" />
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
