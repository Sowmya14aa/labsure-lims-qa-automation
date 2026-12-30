import React, { useCallback, useEffect, useState } from 'react';
import { CheckCircle2, XCircle, AlertCircle, ShieldAlert } from 'lucide-react';
import { approvalApi, assignmentApi, resultApi } from '../api/services';
import { ApprovalRecord, Assignment, TestResult } from '../types';
import { EmptyState, LoadingState, Modal, PageHeader, StatusBadge } from '../components/ui';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage } from '../api/client';

export default function ApprovalsPage() {
  const { user, hasRole } = useAuth();
  const { notify } = useToast();

  const [pending, setPending] = useState<Assignment[]>([]);
  const [history, setHistory] = useState<ApprovalRecord[]>([]);
  const [resultsByAssignment, setResultsByAssignment] = useState<Record<number, TestResult[]>>({});
  const [loading, setLoading] = useState(true);

  const [reviewTarget, setReviewTarget] = useState<{ assignment: Assignment; mode: 'APPROVE' | 'REJECT' } | null>(null);
  const [reason, setReason] = useState('');
  const [comments, setComments] = useState('');
  const [modalError, setModalError] = useState('');

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      const [aList, hList] = await Promise.all([assignmentApi.list(), approvalApi.list()]);
      const waiting = aList.filter((a) => a.sampleStatus === 'SUBMITTED_FOR_REVIEW');
      setPending(waiting);
      setHistory(hList);

      const resMap: Record<number, TestResult[]> = {};
      await Promise.all(
        waiting.map(async (a) => {
          resMap[a.id] = await resultApi.list({ assignmentId: a.id });
        })
      );
      setResultsByAssignment(resMap);
    } catch (err) {
      notify('error', extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [notify]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const submitDecision = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!reviewTarget) return;
    setModalError('');
    if (reviewTarget.mode === 'REJECT' && !reason.trim()) {
      setModalError('Rejection reason is mandatory.');
      return;
    }
    try {
      if (reviewTarget.mode === 'APPROVE') {
        await approvalApi.approve(reviewTarget.assignment.id, comments || undefined);
        notify('success', `Approved results for ${reviewTarget.assignment.sampleCode}.`);
      } else {
        await approvalApi.reject(reviewTarget.assignment.id, reason.trim(), comments || undefined);
        notify('success', `Rejected results for ${reviewTarget.assignment.sampleCode}.`);
      }
      setReviewTarget(null);
      setReason('');
      setComments('');
      loadData();
    } catch (err) {
      setModalError(extractErrorMessage(err));
    }
  };

  if (loading) return <LoadingState message="Loading review queue..." />;

  const canReview = hasRole('ADMIN', 'REVIEWER');

  return (
    <div className="space-y-8">
      <PageHeader
        title="Result Review & Approvals"
        subtitle="Verify submitted analytical results. Segregation of duties blocks technicians from approving their own work."
      />

      {/* Pending Queue */}
      <section>
        <h2 className="mb-3 text-sm font-semibold uppercase tracking-wide text-slate-600">
          Pending Review Queue ({pending.length})
        </h2>
        {pending.length === 0 ? (
          <EmptyState title="Queue is clear" description="There are no test results awaiting approval right now." />
        ) : (
          <div className="grid grid-cols-1 gap-4">
            {pending.map((a) => {
              const items = resultsByAssignment[a.id] || [];
              const isSelf = user && a.technicianId === user.id;
              return (
                <div key={a.id} className="card p-5" data-testid={`approval-card-${a.sampleCode}`}>
                  <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
                    <div>
                      <div className="flex flex-wrap items-center gap-2">
                        <span className="tabular-nums text-base font-bold text-lab-blue">{a.sampleCode}</span>
                        <StatusBadge value={a.sampleStatus} />
                      </div>
                      <p className="text-sm font-medium text-slate-800">{a.sampleName} — {a.categoryName}</p>
                      <p className="text-xs text-slate-500">Submitted by Technician: <strong>{a.technicianName}</strong></p>
                    </div>
                    <div className="flex flex-wrap items-center gap-2">
                      {!canReview || isSelf ? (
                        <span className="inline-flex items-center gap-1.5 rounded-lg bg-amber-50 px-3 py-1.5 text-xs font-medium text-amber-800 ring-1 ring-amber-200">
                          <ShieldAlert className="h-3.5 w-3.5" />
                          {isSelf ? 'Self-approval blocked' : 'Reviewer role required'}
                        </span>
                      ) : (
                        <>
                          <button
                            onClick={() => {
                              setReviewTarget({ assignment: a, mode: 'REJECT' });
                              setModalError('');
                            }}
                            data-testid={`reject-btn-${a.sampleCode}`}
                            className="btn-danger px-3 py-1.5 text-xs"
                          >
                            <XCircle className="h-3.5 w-3.5" /> Reject
                          </button>
                          <button
                            onClick={() => {
                              setReviewTarget({ assignment: a, mode: 'APPROVE' });
                              setModalError('');
                            }}
                            data-testid={`approve-btn-${a.sampleCode}`}
                            className="inline-flex items-center gap-1.5 rounded-lg bg-emerald-600 px-3 py-1.5 text-xs font-medium text-white shadow-sm hover:bg-emerald-700"
                          >
                            <CheckCircle2 className="h-3.5 w-3.5" /> Approve
                          </button>
                        </>
                      )}
                    </div>
                  </div>

                  {items.length > 0 && (
                    <div className="mt-4 overflow-x-auto rounded-lg border border-slate-200">
                      <table className="min-w-full divide-y divide-slate-200 text-left text-xs">
                        <thead className="bg-slate-50 font-semibold text-slate-500">
                          <tr>
                            <th className="px-3 py-2">Parameter</th>
                            <th className="px-3 py-2">Measured</th>
                            <th className="px-3 py-2">Reference</th>
                            <th className="px-3 py-2">Flag</th>
                          </tr>
                        </thead>
                        <tbody className="divide-y divide-slate-100">
                          {items.map((r) => (
                            <tr key={r.id}>
                              <td className="px-3 py-2 font-medium text-slate-800">{r.parameterName}</td>
                              <td className="tabular-nums px-3 py-2 font-semibold">{r.measuredValue} {r.unit}</td>
                              <td className="px-3 py-2 text-slate-500">{r.referenceText || 'N/A'}</td>
                              <td className="px-3 py-2"><StatusBadge value={r.flag} /></td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        )}
      </section>

      {/* Approval History */}
      <section>
        <h2 className="mb-3 text-sm font-semibold uppercase tracking-wide text-slate-600">
          Approval &amp; Rejection History
        </h2>
        <div className="card overflow-hidden">
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-slate-200 text-left text-sm">
              <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wide text-slate-500">
                <tr>
                  <th className="px-4 py-3">Sample</th>
                  <th className="px-4 py-3">Decision</th>
                  <th className="px-4 py-3">Reviewer</th>
                  <th className="px-4 py-3">Reason / Comments</th>
                  <th className="px-4 py-3">Decided At</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 bg-white">
                {history.map((h) => (
                  <tr key={h.id}>
                    <td className="px-4 py-3">
                      <div className="tabular-nums font-semibold text-lab-blue">{h.sampleCode}</div>
                      <div className="text-xs text-slate-500">{h.sampleName}</div>
                    </td>
                    <td className="px-4 py-3"><StatusBadge value={h.decision} /></td>
                    <td className="px-4 py-3 text-slate-700">{h.reviewerName}</td>
                    <td className="px-4 py-3 text-xs text-slate-600">
                      {h.rejectionReason && <div className="font-medium text-rose-700">{h.rejectionReason}</div>}
                      {h.comments && <div>{h.comments}</div>}
                    </td>
                    <td className="whitespace-nowrap px-4 py-3 text-xs text-slate-500">
                      {new Date(h.decidedAt).toLocaleString()}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </section>

      <Modal
        open={!!reviewTarget}
        title={reviewTarget?.mode === 'APPROVE' ? 'Approve Test Results' : 'Reject Test Results'}
        onClose={() => setReviewTarget(null)}
      >
        {modalError && (
          <div role="alert" data-testid="approval-modal-error" className="mb-4 flex items-start gap-2 rounded-lg border border-rose-200 bg-rose-50 px-3 py-2 text-sm text-rose-800">
            <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
            <span>{modalError}</span>
          </div>
        )}
        <form onSubmit={submitDecision} className="space-y-4">
          <p className="text-sm text-slate-600">
            Sample: <strong>{reviewTarget?.assignment.sampleCode}</strong> — {reviewTarget?.assignment.sampleName}
          </p>
          {reviewTarget?.mode === 'REJECT' && (
            <div>
              <label className="mb-1 block text-xs font-medium text-slate-700">Rejection Reason *</label>
              <textarea
                rows={3}
                data-testid="rejection-reason-input"
                className="input-field"
                placeholder="Explain why the results must be retested or revised..."
                value={reason}
                onChange={(e) => setReason(e.target.value)}
              />
            </div>
          )}
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Additional Comments</label>
            <textarea
              rows={2}
              data-testid="approval-comments-input"
              className="input-field"
              value={comments}
              onChange={(e) => setComments(e.target.value)}
            />
          </div>
          <div className="flex justify-end gap-2">
            <button type="button" className="btn-secondary" onClick={() => setReviewTarget(null)}>Cancel</button>
            <button
              type="submit"
              data-testid="confirm-decision-btn"
              className={reviewTarget?.mode === 'APPROVE' ? 'btn-primary bg-emerald-600 hover:bg-emerald-700' : 'btn-danger'}
            >
              {reviewTarget?.mode === 'APPROVE' ? 'Confirm Approval' : 'Confirm Rejection'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
