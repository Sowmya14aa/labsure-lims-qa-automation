import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { FlaskConical, ShieldCheck, AlertCircle, Lock, User as UserIcon } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { extractErrorMessage } from '../api/client';

const DEMO_ACCOUNTS = [
  { role: 'Administrator', user: 'admin', pass: 'Admin@123', desc: 'Full system & user control' },
  { role: 'Technician', user: 'technician', pass: 'Tech@123', desc: 'Sample testing & results' },
  { role: 'Reviewer', user: 'reviewer', pass: 'Review@123', desc: 'Approvals & PDF reports' },
  { role: 'Viewer', user: 'viewer', pass: 'Viewer@123', desc: 'Read-only approved reports' },
];

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    if (!username.trim()) {
      setError('Username or email is required.');
      return;
    }
    if (!password) {
      setError('Password is required.');
      return;
    }
    setSubmitting(true);
    try {
      await login(username.trim(), password);
      navigate('/', { replace: true });
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  const quickFill = (u: string, p: string) => {
    setUsername(u);
    setPassword(p);
    setError('');
  };

  return (
    <div className="flex min-h-screen flex-col bg-slate-50 lg:flex-row">
      {/* Left Enterprise Brand Panel */}
      <div className="flex flex-col justify-between bg-gradient-to-br from-lab-navy via-lab-navy to-lab-blue px-8 py-10 text-white lg:w-1/2 lg:px-14 lg:py-14">
        <div>
          <div className="flex items-center gap-3">
            <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-sky-500/20 ring-1 ring-sky-300/40">
              <FlaskConical className="h-6 w-6 text-sky-300" />
            </div>
            <div>
              <h1 className="text-2xl font-bold tracking-tight">LabSure LIMS</h1>
              <p className="text-xs uppercase tracking-widest text-sky-200">
                Laboratory Information Management
              </p>
            </div>
          </div>

          <h2 className="mt-10 text-3xl font-bold leading-tight tracking-tight sm:text-4xl">
            Traceable Sample Lifecycle &amp; Quality Assurance Control.
          </h2>
          <p className="mt-4 max-w-lg text-sm leading-relaxed text-sky-100/90 sm:text-base">
            End-to-end sample registration, technician assignment, validated analytical result entry,
            segregated reviewer approvals, PDF reporting, and immutable audit logging.
          </p>

          <div className="mt-8 grid max-w-md grid-cols-1 gap-3 text-sm sm:grid-cols-2">
            {[
              'Unique Sample ID Generation',
              'Role-Based Access Control',
              'Segregation of Duties Enforced',
              'Immutable Audit Trail & PDFs',
            ].map((item) => (
              <div key={item} className="flex items-center gap-2 rounded-lg bg-white/10 px-3 py-2">
                <ShieldCheck className="h-4 w-4 shrink-0 text-sky-300" />
                <span className="text-sky-50">{item}</span>
              </div>
            ))}
          </div>
        </div>

        <p className="mt-10 text-xs text-sky-200/75">
          Portfolio demonstration environment using synthetic laboratory data only.
        </p>
      </div>

      {/* Right Sign-In Form */}
      <div className="flex flex-1 items-center justify-center px-6 py-10 sm:px-10">
        <div className="w-full max-w-md">
          <div className="card p-7 sm:p-8">
            <h2 className="text-xl font-bold text-slate-900">Sign in to LabSure</h2>
            <p className="mt-1 text-sm text-slate-500">
              Enter your assigned credentials to access the workspace.
            </p>

            {error && (
              <div
                role="alert"
                data-testid="login-error"
                className="mt-4 flex items-start gap-2 rounded-lg border border-rose-200 bg-rose-50 px-3.5 py-2.5 text-sm text-rose-800"
              >
                <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
                <span>{error}</span>
              </div>
            )}

            <form onSubmit={handleSubmit} className="mt-5 space-y-4" noValidate>
              <div>
                <label htmlFor="username" className="mb-1.5 block text-sm font-medium text-slate-700">
                  Username or Email
                </label>
                <div className="relative">
                  <UserIcon className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-slate-400" />
                  <input
                    id="username"
                    name="username"
                    type="text"
                    autoComplete="username"
                    data-testid="login-username"
                    className="input-field pl-9"
                    placeholder="e.g. admin"
                    value={username}
                    onChange={(e) => setUsername(e.target.value)}
                  />
                </div>
              </div>

              <div>
                <label htmlFor="password" className="mb-1.5 block text-sm font-medium text-slate-700">
                  Password
                </label>
                <div className="relative">
                  <Lock className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-slate-400" />
                  <input
                    id="password"
                    name="password"
                    type="password"
                    autoComplete="current-password"
                    data-testid="login-password"
                    className="input-field pl-9"
                    placeholder="••••••••"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                  />
                </div>
              </div>

              <button
                type="submit"
                disabled={submitting}
                data-testid="login-submit"
                className="btn-primary w-full py-2.5"
              >
                {submitting ? 'Signing in...' : 'Sign In'}
              </button>
            </form>
          </div>

          {/* Demo Accounts Quick-Fill */}
          <div className="mt-5 rounded-xl border border-slate-200 bg-white p-4">
            <p className="mb-2.5 text-xs font-semibold uppercase tracking-wide text-slate-500">
              Synthetic Portfolio Demo Accounts (click to fill)
            </p>
            <div className="grid grid-cols-2 gap-2">
              {DEMO_ACCOUNTS.map((acc) => (
                <button
                  key={acc.user}
                  type="button"
                  onClick={() => quickFill(acc.user, acc.pass)}
                  data-testid={`demo-fill-${acc.user}`}
                  className="rounded-lg border border-slate-200 px-3 py-2 text-left transition hover:border-lab-blue hover:bg-lab-mist"
                >
                  <div className="text-xs font-semibold text-slate-800">{acc.role}</div>
                  <div className="text-[11px] text-slate-500">{acc.user}</div>
                </button>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
