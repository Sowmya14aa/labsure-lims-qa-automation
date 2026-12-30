import React, { useCallback, useEffect, useState } from 'react';
import { PlayCircle, UserPlus, AlertCircle } from 'lucide-react';
import { assignmentApi, referenceApi, sampleApi } from '../api/services';
import { Assignment, Sample, TestCategory, User } from '../types';
import { EmptyState, LoadingState, Modal, PageHeader, StatusBadge } from '../components/ui';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage } from '../api/client';

export default function AssignmentsPage() {
  const { hasRole } = useAuth();
  const { notify } = useToast();

  const [assignments, setAssignments] = useState<Assignment[]>([]);
  const [samples, setSamples] = useState<Sample[]>([]);
  const [technicians, setTechnicians] = useState<User[]>([]);
  const [categories, setCategories] = useState<TestCategory[]>([]);
  const [loading, setLoading] = useState(true);
  const [openModal, setOpenModal] = useState(false);
  const [formError, setFormError] = useState('');

  const today = new Date().toISOString().slice(0, 10);
  const [form, setForm] = useState({
    sampleId: 0,
    technicianId: 0,
    categoryId: 0,
    assignedDate: today,
    dueDate: '',
    notes: '',
  });

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      const [aList, sPage, tList, cList] = await Promise.all([
        assignmentApi.list(),
        sampleApi.list({ page: 0, size: 100 }),
        referenceApi.technicians(),
        referenceApi.categories(),
      ]);
      setAssignments(aList);
      const assignable = sPage.content.filter((s) => s.status !== 'APPROVED' && s.status !== 'COMPLETED');
      setSamples(assignable);
      setTechnicians(tList);
      setCategories(cList);
      setForm((prev) => ({
        ...prev,
        sampleId: prev.sampleId || assignable[0]?.id || 0,
        technicianId: prev.technicianId || tList[0]?.id || 0,
        categoryId: prev.categoryId || cList[0]?.id || 0,
      }));
    } catch (err) {
      notify('error', extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [notify]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const handleAssign = async (e: React.FormEvent) => {
    e.preventDefault();
    setFormError('');
    if (!form.sampleId || !form.technicianId || !form.categoryId) {
      setFormError('Sample, technician, and test category are all required.');
      return;
    }
    try {
      await assignmentApi.create({
        sampleId: form.sampleId,
        technicianId: form.technicianId,
        categoryId: form.categoryId,
        assignedDate: form.assignedDate || today,
        dueDate: form.dueDate || undefined,
        notes: form.notes || undefined,
      });
      notify('success', 'Sample assigned to technician successfully.');
      setOpenModal(false);
      setForm((p) => ({ ...p, notes: '', dueDate: '' }));
      loadData();
    } catch (err) {
      setFormError(extractErrorMessage(err));
    }
  };

  const handleStart = async (id: number) => {
    try {
      await assignmentApi.start(id);
      notify('success', 'Testing marked as IN PROGRESS.');
      loadData();
    } catch (err) {
      notify('error', extractErrorMessage(err));
    }
  };

  return (
    <div>
      <PageHeader
        title="Test Assignments"
        subtitle="Allocate registered samples to laboratory technicians and track execution status."
        actions={
          hasRole('ADMIN') && (
            <button onClick={() => setOpenModal(true)} className="btn-primary" data-testid="new-assignment-btn">
              <UserPlus className="h-4 w-4" /> Assign Sample
            </button>
          )
        }
      />

      {loading ? (
        <LoadingState message="Loading assignments..." />
      ) : assignments.length === 0 ? (
        <EmptyState title="No assignments yet" description="Assign a registered sample to a technician to start testing." />
      ) : (
        <div className="card overflow-hidden">
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-slate-200 text-left text-sm" data-testid="assignments-table">
              <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wide text-slate-500">
                <tr>
                  <th className="px-4 py-3">Sample</th>
                  <th className="px-4 py-3">Test Category</th>
                  <th className="px-4 py-3">Assigned Technician</th>
                  <th className="px-4 py-3">Assigned / Due</th>
                  <th className="px-4 py-3">Assignment Status</th>
                  <th className="px-4 py-3">Sample Status</th>
                  <th className="px-4 py-3 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 bg-white">
                {assignments.map((a) => (
                  <tr key={a.id} className="hover:bg-slate-50/70" data-testid={`assignment-row-${a.id}`}>
                    <td className="px-4 py-3">
                      <div className="tabular-nums font-semibold text-lab-blue">{a.sampleCode}</div>
                      <div className="text-xs text-slate-500">{a.sampleName}</div>
                    </td>
                    <td className="px-4 py-3">
                      <div className="font-medium text-slate-800">{a.categoryName}</div>
                      <div className="text-xs text-slate-400">{a.categoryCode}</div>
                    </td>
                    <td className="px-4 py-3 text-slate-700">{a.technicianName}</td>
                    <td className="tabular-nums whitespace-nowrap px-4 py-3 text-xs text-slate-600">
                      <div>{a.assignedDate}</div>
                      <div className="text-slate-400">Due: {a.dueDate || '—'}</div>
                    </td>
                    <td className="px-4 py-3"><StatusBadge value={a.status} /></td>
                    <td className="px-4 py-3"><StatusBadge value={a.sampleStatus} /></td>
                    <td className="px-4 py-3 text-right">
                      {hasRole('ADMIN', 'TECHNICIAN') && a.status === 'ASSIGNED' && (
                        <button
                          onClick={() => handleStart(a.id)}
                          data-testid={`start-assignment-${a.id}`}
                          className="btn-secondary px-3 py-1.5 text-xs"
                        >
                          <PlayCircle className="h-3.5 w-3.5" /> Start Testing
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      <Modal open={openModal} title="Assign Sample to Technician" onClose={() => setOpenModal(false)}>
        {formError && (
          <div role="alert" className="mb-4 flex items-start gap-2 rounded-lg border border-rose-200 bg-rose-50 px-3 py-2 text-sm text-rose-800">
            <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
            <span>{formError}</span>
          </div>
        )}
        <form onSubmit={handleAssign} className="space-y-4">
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Sample *</label>
            <select
              className="input-field"
              data-testid="assign-sample-select"
              value={form.sampleId}
              onChange={(e) => setForm({ ...form, sampleId: Number(e.target.value) })}
            >
              {samples.map((s) => (
                <option key={s.id} value={s.id}>
                  {s.sampleCode} — {s.sampleName} ({s.status})
                </option>
              ))}
            </select>
          </div>
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Technician *</label>
            <select
              className="input-field"
              data-testid="assign-tech-select"
              value={form.technicianId}
              onChange={(e) => setForm({ ...form, technicianId: Number(e.target.value) })}
            >
              {technicians.map((t) => (
                <option key={t.id} value={t.id}>
                  {t.fullName} ({t.department || t.username})
                </option>
              ))}
            </select>
          </div>
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Test Category *</label>
            <select
              className="input-field"
              data-testid="assign-category-select"
              value={form.categoryId}
              onChange={(e) => setForm({ ...form, categoryId: Number(e.target.value) })}
            >
              {categories.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.code} — {c.name}
                </option>
              ))}
            </select>
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="mb-1 block text-xs font-medium text-slate-700">Assigned Date</label>
              <input type="date" className="input-field" value={form.assignedDate} onChange={(e) => setForm({ ...form, assignedDate: e.target.value })} />
            </div>
            <div>
              <label className="mb-1 block text-xs font-medium text-slate-700">Due Date</label>
              <input type="date" className="input-field" data-testid="assign-due-date" value={form.dueDate} onChange={(e) => setForm({ ...form, dueDate: e.target.value })} />
            </div>
          </div>
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Assignment Notes</label>
            <textarea rows={2} className="input-field" data-testid="assign-notes" value={form.notes} onChange={(e) => setForm({ ...form, notes: e.target.value })} />
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button type="button" className="btn-secondary" onClick={() => setOpenModal(false)}>Cancel</button>
            <button type="submit" className="btn-primary" data-testid="assign-submit-btn">Confirm Assignment</button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
