import React, { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Search, PlusCircle, Edit3, Archive, Eye, ChevronLeft, ChevronRight } from 'lucide-react';
import { referenceApi, sampleApi } from '../api/services';
import { Laboratory, PageResponse, Sample, SamplePriority, SampleStatus } from '../types';
import { EmptyState, LoadingState, Modal, PageHeader, StatusBadge } from '../components/ui';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage } from '../api/client';

const ALL_STATUSES: SampleStatus[] = [
  'REGISTERED',
  'ASSIGNED',
  'IN_PROGRESS',
  'SUBMITTED_FOR_REVIEW',
  'APPROVED',
  'REJECTED',
  'COMPLETED',
];

export default function SamplesPage() {
  const { hasRole } = useAuth();
  const { notify } = useToast();

  const [data, setData] = useState<PageResponse<Sample> | null>(null);
  const [labs, setLabs] = useState<Laboratory[]>([]);
  const [types, setTypes] = useState<string[]>([]);
  const [loading, setLoading] = useState(true);

  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState<SampleStatus | ''>('');
  const [typeFilter, setTypeFilter] = useState('');
  const [fromDate, setFromDate] = useState('');
  const [page, setPage] = useState(0);

  const [selected, setSelected] = useState<Sample | null>(null);
  const [editing, setEditing] = useState<Sample | null>(null);
  const [archiving, setArchiving] = useState<Sample | null>(null);

  const [editForm, setEditForm] = useState({
    sampleName: '',
    sampleType: '',
    clientReference: '',
    receivedDate: '',
    description: '',
    priority: 'MEDIUM' as SamplePriority,
    laboratoryId: 0,
  });

  const loadSamples = useCallback(async () => {
    setLoading(true);
    try {
      const res = await sampleApi.list({
        search: search.trim(),
        status: statusFilter,
        sampleType: typeFilter,
        fromDate,
        page,
        size: 10,
      });
      setData(res);
    } catch (err) {
      notify('error', extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [search, statusFilter, typeFilter, fromDate, page, notify]);

  useEffect(() => {
    loadSamples();
  }, [loadSamples]);

  useEffect(() => {
    referenceApi.laboratories().then(setLabs).catch(() => {});
    sampleApi.types().then(setTypes).catch(() => {});
  }, []);

  const openEdit = (s: Sample) => {
    setEditing(s);
    setEditForm({
      sampleName: s.sampleName,
      sampleType: s.sampleType,
      clientReference: s.clientReference,
      receivedDate: s.receivedDate,
      description: s.description || '',
      priority: s.priority,
      laboratoryId: s.laboratoryId,
    });
  };

  const handleUpdate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!editing) return;
    try {
      await sampleApi.update(editing.id, editForm);
      notify('success', `Sample ${editing.sampleCode} updated.`);
      setEditing(null);
      loadSamples();
    } catch (err) {
      notify('error', extractErrorMessage(err));
    }
  };

  const handleArchive = async () => {
    if (!archiving) return;
    try {
      await sampleApi.archive(archiving.id);
      notify('success', `Sample ${archiving.sampleCode} archived.`);
      setArchiving(null);
      loadSamples();
    } catch (err) {
      notify('error', extractErrorMessage(err));
    }
  };

  return (
    <div>
      <PageHeader
        title="Laboratory Samples"
        subtitle="Search, filter, inspect, and manage registered laboratory samples."
        actions={
          hasRole('ADMIN') && (
            <Link to="/samples/register" className="btn-primary" data-testid="samples-register-btn">
              <PlusCircle className="h-4 w-4" />
              Register Sample
            </Link>
          )
        }
      />

      {/* Filter Bar */}
      <div className="card mb-5 p-4">
        <div className="grid grid-cols-1 gap-3 md:grid-cols-4">
          <div className="relative md:col-span-2">
            <Search className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-slate-400" />
            <input
              type="text"
              placeholder="Search by sample ID, name, or client..."
              className="input-field pl-9"
              data-testid="samples-search-input"
              value={search}
              onChange={(e) => {
                setSearch(e.target.value);
                setPage(0);
              }}
            />
          </div>
          <select
            className="input-field"
            data-testid="samples-status-filter"
            value={statusFilter}
            onChange={(e) => {
              setStatusFilter(e.target.value as SampleStatus | '');
              setPage(0);
            }}
          >
            <option value="">All Statuses</option>
            {ALL_STATUSES.map((st) => (
              <option key={st} value={st}>
                {st.replace(/_/g, ' ')}
              </option>
            ))}
          </select>
          <select
            className="input-field"
            data-testid="samples-type-filter"
            value={typeFilter}
            onChange={(e) => {
              setTypeFilter(e.target.value);
              setPage(0);
            }}
          >
            <option value="">All Types</option>
            {types.map((t) => (
              <option key={t} value={t}>
                {t}
              </option>
            ))}
          </select>
        </div>
        <div className="mt-3 flex flex-wrap items-center gap-3">
          <div className="flex items-center gap-2 text-xs text-slate-600">
            <label htmlFor="fromDate">Received From:</label>
            <input
              id="fromDate"
              type="date"
              className="input-field w-auto py-1.5"
              value={fromDate}
              onChange={(e) => {
                setFromDate(e.target.value);
                setPage(0);
              }}
            />
          </div>
          {(search || statusFilter || typeFilter || fromDate) && (
            <button
              type="button"
              onClick={() => {
                setSearch('');
                setStatusFilter('');
                setTypeFilter('');
                setFromDate('');
                setPage(0);
              }}
              className="text-xs font-medium text-lab-blue hover:underline"
              data-testid="samples-clear-filters"
            >
              Clear filters
            </button>
          )}
        </div>
      </div>

      {/* Table */}
      {loading ? (
        <LoadingState message="Fetching samples..." />
      ) : !data || data.content.length === 0 ? (
        <EmptyState
          title="No samples found"
          description="Try adjusting your search query or filters, or register a new sample."
          action={
            hasRole('ADMIN') && (
              <Link to="/samples/register" className="btn-primary">
                Register Sample
              </Link>
            )
          }
        />
      ) : (
        <div className="card overflow-hidden">
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-slate-200 text-left text-sm" data-testid="samples-table">
              <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wide text-slate-500">
                <tr>
                  <th className="px-4 py-3">Sample ID</th>
                  <th className="px-4 py-3">Name &amp; Client</th>
                  <th className="px-4 py-3">Type</th>
                  <th className="px-4 py-3">Laboratory</th>
                  <th className="px-4 py-3">Priority</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3">Received</th>
                  <th className="px-4 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 bg-white">
                {data.content.map((s) => (
                  <tr key={s.id} className="hover:bg-slate-50/70" data-testid={`sample-row-${s.sampleCode}`}>
                    <td className="tabular-nums whitespace-nowrap px-4 py-3 font-semibold text-lab-blue">
                      {s.sampleCode}
                    </td>
                    <td className="px-4 py-3">
                      <div className="font-medium text-slate-900">{s.sampleName}</div>
                      <div className="text-xs text-slate-500">{s.clientReference}</div>
                    </td>
                    <td className="whitespace-nowrap px-4 py-3 text-slate-600">{s.sampleType}</td>
                    <td className="px-4 py-3 text-xs text-slate-600">{s.laboratoryName}</td>
                    <td className="whitespace-nowrap px-4 py-3">
                      <StatusBadge value={s.priority} />
                    </td>
                    <td className="whitespace-nowrap px-4 py-3">
                      <StatusBadge value={s.status} />
                    </td>
                    <td className="tabular-nums whitespace-nowrap px-4 py-3 text-xs text-slate-500">
                      {s.receivedDate}
                    </td>
                    <td className="whitespace-nowrap px-4 py-3 text-right">
                      <div className="inline-flex items-center gap-1">
                        <button
                          onClick={() => setSelected(s)}
                          className="rounded p-1.5 text-slate-500 hover:bg-slate-100 hover:text-lab-blue"
                          title="View Details"
                          data-testid={`view-sample-${s.sampleCode}`}
                        >
                          <Eye className="h-4 w-4" />
                        </button>
                        {hasRole('ADMIN') && s.status !== 'COMPLETED' && (
                          <button
                            onClick={() => openEdit(s)}
                            className="rounded p-1.5 text-slate-500 hover:bg-slate-100 hover:text-amber-700"
                            title="Edit Sample"
                            data-testid={`edit-sample-${s.sampleCode}`}
                          >
                            <Edit3 className="h-4 w-4" />
                          </button>
                        )}
                        {hasRole('ADMIN') && (
                          <button
                            onClick={() => setArchiving(s)}
                            className="rounded p-1.5 text-slate-500 hover:bg-rose-50 hover:text-rose-700"
                            title="Archive Sample"
                            data-testid={`archive-sample-${s.sampleCode}`}
                          >
                            <Archive className="h-4 w-4" />
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {/* Pagination */}
          <div className="flex items-center justify-between border-t border-slate-200 bg-slate-50 px-4 py-3 text-xs text-slate-600">
            <span>
              Showing page <strong>{data.page + 1}</strong> of <strong>{Math.max(1, data.totalPages)}</strong> ({data.totalElements} samples)
            </span>
            <div className="flex items-center gap-2">
              <button
                disabled={data.page === 0}
                onClick={() => setPage((p) => p - 1)}
                className="btn-secondary px-2.5 py-1.5 text-xs"
              >
                <ChevronLeft className="h-3.5 w-3.5" /> Prev
              </button>
              <button
                disabled={data.last}
                onClick={() => setPage((p) => p + 1)}
                className="btn-secondary px-2.5 py-1.5 text-xs"
              >
                Next <ChevronRight className="h-3.5 w-3.5" />
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Detail Modal */}
      <Modal open={!!selected} title={`Sample Details — ${selected?.sampleCode || ''}`} onClose={() => setSelected(null)} wide>
        {selected && (
          <dl className="grid grid-cols-1 gap-4 text-sm sm:grid-cols-2">
            <div><dt className="text-xs font-medium text-slate-500">Sample Name</dt><dd className="mt-0.5 font-semibold">{selected.sampleName}</dd></div>
            <div><dt className="text-xs font-medium text-slate-500">Status</dt><dd className="mt-1"><StatusBadge value={selected.status} /></dd></div>
            <div><dt className="text-xs font-medium text-slate-500">Sample Type</dt><dd className="mt-0.5">{selected.sampleType}</dd></div>
            <div><dt className="text-xs font-medium text-slate-500">Priority</dt><dd className="mt-1"><StatusBadge value={selected.priority} /></dd></div>
            <div><dt className="text-xs font-medium text-slate-500">Client Reference</dt><dd className="mt-0.5">{selected.clientReference}</dd></div>
            <div><dt className="text-xs font-medium text-slate-500">Received Date</dt><dd className="mt-0.5">{selected.receivedDate}</dd></div>
            <div><dt className="text-xs font-medium text-slate-500">Laboratory</dt><dd className="mt-0.5">{selected.laboratoryName}</dd></div>
            <div><dt className="text-xs font-medium text-slate-500">Registered By</dt><dd className="mt-0.5">{selected.registeredByName}</dd></div>
            <div className="sm:col-span-2"><dt className="text-xs font-medium text-slate-500">Description</dt><dd className="mt-0.5 text-slate-700">{selected.description || '—'}</dd></div>
          </dl>
        )}
      </Modal>

      {/* Edit Modal */}
      <Modal open={!!editing} title={`Edit Sample — ${editing?.sampleCode || ''}`} onClose={() => setEditing(null)} wide>
        <form onSubmit={handleUpdate} className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Sample Name *</label>
            <input className="input-field" required data-testid="edit-sample-name" value={editForm.sampleName} onChange={(e) => setEditForm({ ...editForm, sampleName: e.target.value })} />
          </div>
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Sample Type *</label>
            <input className="input-field" required value={editForm.sampleType} onChange={(e) => setEditForm({ ...editForm, sampleType: e.target.value })} />
          </div>
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Client Reference *</label>
            <input className="input-field" required value={editForm.clientReference} onChange={(e) => setEditForm({ ...editForm, clientReference: e.target.value })} />
          </div>
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Received Date *</label>
            <input type="date" className="input-field" required value={editForm.receivedDate} onChange={(e) => setEditForm({ ...editForm, receivedDate: e.target.value })} />
          </div>
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Priority *</label>
            <select className="input-field" value={editForm.priority} onChange={(e) => setEditForm({ ...editForm, priority: e.target.value as SamplePriority })}>
              <option value="LOW">LOW</option>
              <option value="MEDIUM">MEDIUM</option>
              <option value="HIGH">HIGH</option>
              <option value="URGENT">URGENT</option>
            </select>
          </div>
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Laboratory *</label>
            <select className="input-field" value={editForm.laboratoryId} onChange={(e) => setEditForm({ ...editForm, laboratoryId: Number(e.target.value) })}>
              {labs.map((l) => (
                <option key={l.id} value={l.id}>{l.name}</option>
              ))}
            </select>
          </div>
          <div className="sm:col-span-2">
            <label className="mb-1 block text-xs font-medium text-slate-700">Description</label>
            <textarea rows={3} className="input-field" value={editForm.description} onChange={(e) => setEditForm({ ...editForm, description: e.target.value })} />
          </div>
          <div className="flex justify-end gap-2 sm:col-span-2">
            <button type="button" className="btn-secondary" onClick={() => setEditing(null)}>Cancel</button>
            <button type="submit" className="btn-primary" data-testid="edit-sample-save">Save Changes</button>
          </div>
        </form>
      </Modal>

      {/* Archive Confirm Modal */}
      <Modal open={!!archiving} title="Archive Sample" onClose={() => setArchiving(null)}>
        <p className="text-sm text-slate-600">
          Are you sure you want to archive sample <strong>{archiving?.sampleCode}</strong> ({archiving?.sampleName})? It will be hidden from active views while preserving full audit history.
        </p>
        <div className="mt-5 flex justify-end gap-2">
          <button className="btn-secondary" onClick={() => setArchiving(null)}>Cancel</button>
          <button className="btn-danger" onClick={handleArchive} data-testid="confirm-archive-btn">Archive Sample</button>
        </div>
      </Modal>
    </div>
  );
}
