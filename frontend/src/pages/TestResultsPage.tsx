import React, { useCallback, useEffect, useState } from 'react';
import { Save, Send, AlertCircle } from 'lucide-react';
import { assignmentApi, referenceApi, resultApi } from '../api/services';
import { Assignment, TestCategory, TestResult } from '../types';
import { EmptyState, LoadingState, PageHeader, StatusBadge } from '../components/ui';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage } from '../api/client';

export default function TestResultsPage() {
  const { hasRole } = useAuth();
  const { notify } = useToast();

  const [assignments, setAssignments] = useState<Assignment[]>([]);
  const [categories, setCategories] = useState<TestCategory[]>([]);
  const [selectedAssignmentId, setSelectedAssignmentId] = useState<number>(0);
  const [results, setResults] = useState<TestResult[]>([]);
  const [draftValues, setDraftValues] = useState<Record<number, { measuredValue: string; remarks: string }>>({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const loadBase = useCallback(async () => {
    setLoading(true);
    try {
      const [aList, cList] = await Promise.all([assignmentApi.list(), referenceApi.categories()]);
      setAssignments(aList);
      setCategories(cList);
      if (aList.length > 0 && !selectedAssignmentId) {
        setSelectedAssignmentId(aList[0].id);
      }
    } catch (err) {
      notify('error', extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [notify, selectedAssignmentId]);

  useEffect(() => {
    loadBase();
  }, [loadBase]);

  const loadResultsForAssignment = useCallback(async (assignmentId: number) => {
    if (!assignmentId) return;
    setError('');
    try {
      const list = await resultApi.list({ assignmentId });
      setResults(list);
      const map: Record<number, { measuredValue: string; remarks: string }> = {};
      list.forEach((r) => {
        map[r.parameterId] = { measuredValue: r.measuredValue, remarks: r.remarks || '' };
      });
      setDraftValues(map);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  }, []);

  useEffect(() => {
    if (selectedAssignmentId) {
      loadResultsForAssignment(selectedAssignmentId);
    }
  }, [selectedAssignmentId, loadResultsForAssignment]);

  const activeAssignment = assignments.find((a) => a.id === selectedAssignmentId);
  const activeCategory = categories.find((c) => c.id === activeAssignment?.categoryId);
  const canEdit =
    hasRole('ADMIN', 'TECHNICIAN') &&
    activeAssignment &&
    activeAssignment.sampleStatus !== 'APPROVED' &&
    activeAssignment.sampleStatus !== 'COMPLETED';

  const handleSaveParam = async (parameterId: number) => {
    if (!activeAssignment) return;
    const entry = draftValues[parameterId];
    if (!entry || !entry.measuredValue.trim()) {
      setError('Please enter a measured value before saving.');
      return;
    }
    setError('');
    setBusy(true);
    try {
      await resultApi.save({
        assignmentId: activeAssignment.id,
        parameterId,
        measuredValue: entry.measuredValue.trim(),
        remarks: entry.remarks?.trim() || undefined,
      });
      notify('success', 'Parameter result saved.');
      await loadResultsForAssignment(activeAssignment.id);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  const handleSubmitAll = async () => {
    if (!activeAssignment) return;
    setError('');
    setBusy(true);
    try {
      await resultApi.submitAssignment(activeAssignment.id);
      notify('success', `Results submitted for review (${activeAssignment.sampleCode}).`);
      await loadBase();
      await loadResultsForAssignment(activeAssignment.id);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setBusy(false);
    }
  };

  if (loading) return <LoadingState message="Loading test assignments and parameters..." />;

  return (
    <div>
      <PageHeader
        title="Test Results Entry"
        subtitle="Record synthetic analytical parameter values and submit completed panels for reviewer approval."
      />

      {assignments.length === 0 ? (
        <EmptyState title="No active assignments" description="Once a sample is assigned to a technician, parameter entry will appear here." />
      ) : (
        <div className="space-y-5">
          {/* Assignment selector */}
          <div className="card p-4">
            <div className="flex flex-col gap-3 md:flex-row md:items-center md:justify-between">
              <div className="flex-1 max-w-xl">
                <label className="mb-1 block text-xs font-medium text-slate-600">Select Assignment</label>
                <select
                  className="input-field"
                  data-testid="results-assignment-select"
                  value={selectedAssignmentId}
                  onChange={(e) => setSelectedAssignmentId(Number(e.target.value))}
                >
                  {assignments.map((a) => (
                    <option key={a.id} value={a.id}>
                      {a.sampleCode} — {a.sampleName} [{a.categoryName}] ({a.sampleStatus})
                    </option>
                  ))}
                </select>
              </div>
              {activeAssignment && (
                <div className="flex flex-wrap items-center gap-2">
                  <StatusBadge value={activeAssignment.sampleStatus} />
                  {canEdit && (
                    <button
                      disabled={busy}
                      onClick={handleSubmitAll}
                      data-testid="submit-all-results-btn"
                      className="btn-primary"
                    >
                      <Send className="h-4 w-4" /> Submit for Review
                    </button>
                  )}
                </div>
              )}
            </div>
          </div>

          {error && (
            <div role="alert" data-testid="results-error" className="flex items-start gap-2 rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-800">
              <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
              <span>{error}</span>
            </div>
          )}

          {/* Parameters Grid */}
          {activeCategory && (
            <div className="card overflow-hidden">
              <div className="border-b border-slate-200 bg-slate-50 px-5 py-3">
                <h2 className="text-sm font-semibold text-slate-800">
                  {activeCategory.name} — Synthetic Reference Panel
                </h2>
                <p className="text-xs text-slate-500">
                  Note: Simulated values for portfolio software demonstration only.
                </p>
              </div>
              <div className="overflow-x-auto">
                <table className="min-w-full divide-y divide-slate-200 text-left text-sm">
                  <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wide text-slate-500">
                    <tr>
                      <th className="px-4 py-3">Parameter</th>
                      <th className="px-4 py-3">Reference Range</th>
                      <th className="px-4 py-3">Measured Value</th>
                      <th className="px-4 py-3">Remarks</th>
                      <th className="px-4 py-3">Flag</th>
                      <th className="px-4 py-3">Status</th>
                      <th className="px-4 py-3 text-right">Action</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100 bg-white">
                    {activeCategory.parameters.map((p) => {
                      const saved = results.find((r) => r.parameterId === p.id);
                      const draft = draftValues[p.id] || { measuredValue: '', remarks: '' };
                      const locked = !canEdit || saved?.status === 'APPROVED';
                      return (
                        <tr key={p.id} data-testid={`param-row-${p.parameterCode}`}>
                          <td className="px-4 py-3">
                            <div className="font-medium text-slate-900">
                              {p.name} {p.mandatory && <span className="text-rose-500">*</span>}
                            </div>
                            <div className="text-xs text-slate-400">
                              {p.parameterCode} ({p.unit})
                            </div>
                          </td>
                          <td className="tabular-nums whitespace-nowrap px-4 py-3 text-xs text-slate-600">
                            {p.referenceText || 'N/A'}
                          </td>
                          <td className="px-4 py-3">
                            <input
                              type="text"
                              disabled={locked}
                              data-testid={`param-input-${p.parameterCode}`}
                              className="input-field w-28"
                              placeholder={p.unit}
                              value={draft.measuredValue}
                              onChange={(e) =>
                                setDraftValues((prev) => ({
                                  ...prev,
                                  [p.id]: { ...draft, measuredValue: e.target.value },
                                }))
                              }
                            />
                          </td>
                          <td className="px-4 py-3">
                            <input
                              type="text"
                              disabled={locked}
                              className="input-field w-44"
                              placeholder="Optional note"
                              value={draft.remarks}
                              onChange={(e) =>
                                setDraftValues((prev) => ({
                                  ...prev,
                                  [p.id]: { ...draft, remarks: e.target.value },
                                }))
                              }
                            />
                          </td>
                          <td className="px-4 py-3">
                            {saved ? <StatusBadge value={saved.flag} /> : <span className="text-xs text-slate-400">—</span>}
                          </td>
                          <td className="px-4 py-3">
                            {saved ? <StatusBadge value={saved.status} /> : <span className="text-xs text-slate-400">Pending</span>}
                          </td>
                          <td className="px-4 py-3 text-right">
                            {!locked && (
                              <button
                                disabled={busy}
                                onClick={() => handleSaveParam(p.id)}
                                data-testid={`param-save-${p.parameterCode}`}
                                className="btn-secondary px-3 py-1.5 text-xs"
                              >
                                <Save className="h-3.5 w-3.5" /> Save
                              </button>
                            )}
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
