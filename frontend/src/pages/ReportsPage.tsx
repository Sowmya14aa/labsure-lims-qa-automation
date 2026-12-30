import React, { useCallback, useEffect, useState } from 'react';
import { Download, FilePlus2, FileText } from 'lucide-react';
import { assignmentApi, reportApi } from '../api/services';
import { Assignment, LabReport } from '../types';
import { EmptyState, LoadingState, Modal, PageHeader, StatusBadge } from '../components/ui';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage } from '../api/client';

export default function ReportsPage() {
  const { hasRole } = useAuth();
  const { notify } = useToast();

  const [reports, setReports] = useState<LabReport[]>([]);
  const [eligibleAssignments, setEligibleAssignments] = useState<Assignment[]>([]);
  const [loading, setLoading] = useState(true);
  const [openModal, setOpenModal] = useState(false);
  const [selectedAssignmentId, setSelectedAssignmentId] = useState<number>(0);
  const [summary, setSummary] = useState('');

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      const [rList, aList] = await Promise.all([reportApi.list(), assignmentApi.list()]);
      setReports(rList);
      const approved = aList.filter((a) => a.sampleStatus === 'APPROVED' || a.sampleStatus === 'COMPLETED');
      setEligibleAssignments(approved);
      if (approved.length > 0 && !selectedAssignmentId) {
        setSelectedAssignmentId(approved[0].id);
      }
    } catch (err) {
      notify('error', extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [notify, selectedAssignmentId]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const handleGenerate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedAssignmentId) return;
    try {
      const rpt = await reportApi.generate(selectedAssignmentId, summary || undefined);
      notify('success', `PDF report generated: ${rpt.reportReference}`);
      setOpenModal(false);
      setSummary('');
      loadData();
    } catch (err) {
      notify('error', extractErrorMessage(err));
    }
  };

  const handleDownload = async (r: LabReport) => {
    try {
      await reportApi.downloadPdf(r.id, r.reportReference);
      notify('success', `Downloading ${r.reportReference}.pdf`);
    } catch (err) {
      notify('error', extractErrorMessage(err));
    }
  };

  return (
    <div>
      <PageHeader
        title="Laboratory Reports"
        subtitle="Official PDF analysis certificates generated from approved sample results."
        actions={
          hasRole('ADMIN', 'REVIEWER') && (
            <button
              onClick={() => setOpenModal(true)}
              disabled={eligibleAssignments.length === 0}
              data-testid="generate-report-btn"
              className="btn-primary"
            >
              <FilePlus2 className="h-4 w-4" /> Generate Report
            </button>
          )
        }
      />

      {loading ? (
        <LoadingState message="Loading laboratory reports..." />
      ) : reports.length === 0 ? (
        <EmptyState title="No reports generated yet" description="Approve a sample's test results first to generate an official PDF report." />
      ) : (
        <div className="card overflow-hidden">
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-slate-200 text-left text-sm" data-testid="reports-table">
              <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wide text-slate-500">
                <tr>
                  <th className="px-4 py-3">Report Ref</th>
                  <th className="px-4 py-3">Sample</th>
                  <th className="px-4 py-3">Test Category</th>
                  <th className="px-4 py-3">Approved By</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3">Generated</th>
                  <th className="px-4 py-3 text-right">PDF</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 bg-white">
                {reports.map((r) => (
                  <tr key={r.id} className="hover:bg-slate-50/70" data-testid={`report-row-${r.reportReference}`}>
                    <td className="tabular-nums whitespace-nowrap px-4 py-3 font-semibold text-lab-blue">
                      <span className="inline-flex items-center gap-1.5">
                        <FileText className="h-4 w-4" /> {r.reportReference}
                      </span>
                    </td>
                    <td className="px-4 py-3">
                      <div className="font-medium text-slate-900">{r.sampleCode}</div>
                      <div className="text-xs text-slate-500">{r.sampleName}</div>
                    </td>
                    <td className="px-4 py-3 text-slate-600">{r.categoryName}</td>
                    <td className="px-4 py-3 text-slate-700">{r.approvedByName || '—'}</td>
                    <td className="px-4 py-3"><StatusBadge value={r.reportStatus} /></td>
                    <td className="whitespace-nowrap px-4 py-3 text-xs text-slate-500">
                      {new Date(r.generatedAt).toLocaleString()}
                    </td>
                    <td className="px-4 py-3 text-right">
                      <button
                        onClick={() => handleDownload(r)}
                        data-testid={`download-report-${r.reportReference}`}
                        className="btn-secondary px-3 py-1.5 text-xs"
                      >
                        <Download className="h-3.5 w-3.5" /> PDF
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      <Modal open={openModal} title="Generate Approved PDF Report" onClose={() => setOpenModal(false)}>
        <form onSubmit={handleGenerate} className="space-y-4">
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Approved Sample Assignment *</label>
            <select
              className="input-field"
              data-testid="report-assignment-select"
              value={selectedAssignmentId}
              onChange={(e) => setSelectedAssignmentId(Number(e.target.value))}
            >
              {eligibleAssignments.map((a) => (
                <option key={a.id} value={a.id}>
                  {a.sampleCode} — {a.sampleName} [{a.categoryName}]
                </option>
              ))}
            </select>
          </div>
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Executive Summary Note</label>
            <textarea
              rows={3}
              className="input-field"
              data-testid="report-summary-input"
              placeholder="Optional summary printed on the PDF report..."
              value={summary}
              onChange={(e) => setSummary(e.target.value)}
            />
          </div>
          <div className="flex justify-end gap-2">
            <button type="button" className="btn-secondary" onClick={() => setOpenModal(false)}>Cancel</button>
            <button type="submit" className="btn-primary" data-testid="confirm-generate-report">Generate PDF</button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
