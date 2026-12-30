import React from 'react';
import { Loader2, Inbox, X } from 'lucide-react';

export function StatusBadge({ value }: { value: string }) {
  const map: Record<string, string> = {
    REGISTERED: 'bg-slate-100 text-slate-700 ring-slate-200',
    ASSIGNED: 'bg-sky-50 text-sky-700 ring-sky-200',
    IN_PROGRESS: 'bg-indigo-50 text-indigo-700 ring-indigo-200',
    SUBMITTED: 'bg-amber-50 text-amber-800 ring-amber-200',
    SUBMITTED_FOR_REVIEW: 'bg-amber-50 text-amber-800 ring-amber-200',
    DRAFT: 'bg-slate-100 text-slate-600 ring-slate-200',
    APPROVED: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
    COMPLETED: 'bg-teal-50 text-teal-800 ring-teal-200',
    REJECTED: 'bg-rose-50 text-rose-700 ring-rose-200',
    CANCELLED: 'bg-slate-100 text-slate-500 ring-slate-200',
    NORMAL: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
    LOW: 'bg-sky-50 text-sky-700 ring-sky-200',
    HIGH: 'bg-orange-50 text-orange-700 ring-orange-200',
    CRITICAL: 'bg-rose-50 text-rose-700 ring-rose-200',
    INFO: 'bg-slate-100 text-slate-600 ring-slate-200',
    URGENT: 'bg-rose-50 text-rose-700 ring-rose-200',
    MEDIUM: 'bg-amber-50 text-amber-700 ring-amber-200',
    ACTIVE: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
    INACTIVE: 'bg-slate-100 text-slate-500 ring-slate-200',
  };
  const cls = map[value] || 'bg-slate-100 text-slate-700 ring-slate-200';
  return (
    <span className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ring-1 ring-inset ${cls}`}>
      {value.replace(/_/g, ' ')}
    </span>
  );
}

export function LoadingState({ message = 'Loading data...' }: { message?: string }) {
  return (
    <div className="flex flex-col items-center justify-center gap-2 py-16 text-slate-500">
      <Loader2 className="h-6 w-6 animate-spin text-lab-blue" />
      <p className="text-sm">{message}</p>
    </div>
  );
}

export function EmptyState({ title, description, action }: { title: string; description: string; action?: React.ReactNode }) {
  return (
    <div className="flex flex-col items-center justify-center rounded-xl border border-dashed border-slate-300 bg-white px-6 py-14 text-center">
      <div className="mb-3 rounded-full bg-slate-100 p-3 text-slate-400">
        <Inbox className="h-6 w-6" />
      </div>
      <h3 className="text-sm font-semibold text-slate-800">{title}</h3>
      <p className="mt-1 max-w-sm text-sm text-slate-500">{description}</p>
      {action && <div className="mt-4">{action}</div>}
    </div>
  );
}

export function Modal({
  open,
  title,
  onClose,
  children,
  wide = false,
}: {
  open: boolean;
  title: string;
  onClose: () => void;
  children: React.ReactNode;
  wide?: boolean;
}) {
  if (!open) return null;
  return (
    <div className="fixed inset-0 z-40 flex items-center justify-center bg-slate-900/50 p-4 backdrop-blur-[1px]">
      <div
        role="dialog"
        aria-modal="true"
        className={`max-h-[90vh] w-full overflow-y-auto rounded-xl bg-white shadow-2xl ${wide ? 'max-w-2xl' : 'max-w-lg'}`}
      >
        <div className="flex items-center justify-between border-b border-slate-200 px-5 py-4">
          <h2 className="text-base font-semibold text-slate-900">{title}</h2>
          <button
            onClick={onClose}
            className="rounded-lg p-1 text-slate-400 hover:bg-slate-100 hover:text-slate-700"
            aria-label="Close modal"
          >
            <X className="h-5 w-5" />
          </button>
        </div>
        <div className="p-5">{children}</div>
      </div>
    </div>
  );
}

export function PageHeader({
  title,
  subtitle,
  actions,
}: {
  title: string;
  subtitle?: string;
  actions?: React.ReactNode;
}) {
  return (
    <div className="mb-6 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
      <div>
        <h1 className="text-xl font-bold tracking-tight text-slate-900 sm:text-2xl">{title}</h1>
        {subtitle && <p className="mt-0.5 text-sm text-slate-500">{subtitle}</p>}
      </div>
      {actions && <div className="flex flex-wrap items-center gap-2">{actions}</div>}
    </div>
  );
}
