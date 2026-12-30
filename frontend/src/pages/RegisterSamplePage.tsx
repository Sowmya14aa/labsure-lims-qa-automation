import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { AlertCircle, CheckCircle2, ArrowLeft } from 'lucide-react';
import { referenceApi, sampleApi } from '../api/services';
import { Laboratory, Sample, SamplePriority } from '../types';
import { PageHeader } from '../components/ui';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage } from '../api/client';

export default function RegisterSamplePage() {
  const navigate = useNavigate();
  const { notify } = useToast();
  const [labs, setLabs] = useState<Laboratory[]>([]);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [createdSample, setCreatedSample] = useState<Sample | null>(null);

  const today = new Date().toISOString().slice(0, 10);
  const [form, setForm] = useState({
    sampleName: '',
    sampleType: 'Water',
    clientReference: '',
    receivedDate: today,
    description: '',
    priority: 'MEDIUM' as SamplePriority,
    laboratoryId: 0,
  });

  useEffect(() => {
    referenceApi
      .laboratories()
      .then((list) => {
        setLabs(list);
        if (list.length > 0) {
          setForm((prev) => ({ ...prev, laboratoryId: list[0].id }));
        }
      })
      .catch((err) => setError(extractErrorMessage(err)));
  }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setCreatedSample(null);

    if (!form.sampleName.trim() || !form.sampleType.trim() || !form.clientReference.trim()) {
      setError('Please complete all mandatory fields marked with *.');
      return;
    }
    if (!form.receivedDate || form.receivedDate > today) {
      setError('Received date is required and cannot be in the future.');
      return;
    }
    if (!form.laboratoryId) {
      setError('Please select an assigned laboratory.');
      return;
    }

    setSubmitting(true);
    try {
      const sample = await sampleApi.create(form);
      setCreatedSample(sample);
      notify('success', `Sample registered with ID ${sample.sampleCode}`);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div>
      <PageHeader
        title="Register Laboratory Sample"
        subtitle="A unique sample ID (LS-YYYY-NNNN) is automatically generated upon registration."
        actions={
          <button onClick={() => navigate('/samples')} className="btn-secondary">
            <ArrowLeft className="h-4 w-4" /> Back to Samples
          </button>
        }
      />

      <div className="card max-w-3xl p-6">
        {error && (
          <div role="alert" data-testid="register-error" className="mb-5 flex items-start gap-2 rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-800">
            <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
            <span>{error}</span>
          </div>
        )}

        {createdSample && (
          <div data-testid="register-success" className="mb-5 rounded-lg border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-900">
            <div className="flex items-center gap-2 font-semibold">
              <CheckCircle2 className="h-4 w-4" />
              Sample Registered Successfully
            </div>
            <p className="mt-1">
              Generated Sample ID:{' '}
              <strong className="tabular-nums" data-testid="generated-sample-code">
                {createdSample.sampleCode}
              </strong>{' '}
              — Status: <strong>{createdSample.status}</strong>
            </p>
            <div className="mt-3 flex gap-2">
              <button onClick={() => navigate('/samples')} className="btn-secondary text-xs">
                View Samples
              </button>
              <button onClick={() => navigate('/assignments')} className="btn-primary text-xs">
                Proceed to Assignment
              </button>
            </div>
          </div>
        )}

        <form onSubmit={handleSubmit} className="grid grid-cols-1 gap-5 sm:grid-cols-2" noValidate>
          <div className="sm:col-span-2">
            <label htmlFor="sampleName" className="mb-1.5 block text-sm font-medium text-slate-700">
              Sample Name *
            </label>
            <input
              id="sampleName"
              type="text"
              data-testid="reg-sample-name"
              className="input-field"
              placeholder="e.g. Municipal Drinking Water Intake #14"
              value={form.sampleName}
              onChange={(e) => setForm({ ...form, sampleName: e.target.value })}
            />
          </div>

          <div>
            <label htmlFor="sampleType" className="mb-1.5 block text-sm font-medium text-slate-700">
              Sample Type *
            </label>
            <select
              id="sampleType"
              data-testid="reg-sample-type"
              className="input-field"
              value={form.sampleType}
              onChange={(e) => setForm({ ...form, sampleType: e.target.value })}
            >
              <option value="Water">Water</option>
              <option value="Food">Food</option>
              <option value="Material">Material</option>
              <option value="Soil">Soil</option>
              <option value="Chemical">Chemical</option>
              <option value="Environmental">Environmental</option>
            </select>
          </div>

          <div>
            <label htmlFor="clientReference" className="mb-1.5 block text-sm font-medium text-slate-700">
              Client / Reference Name *
            </label>
            <input
              id="clientReference"
              type="text"
              data-testid="reg-client-ref"
              className="input-field"
              placeholder="e.g. AquaGrid Utilities"
              value={form.clientReference}
              onChange={(e) => setForm({ ...form, clientReference: e.target.value })}
            />
          </div>

          <div>
            <label htmlFor="receivedDate" className="mb-1.5 block text-sm font-medium text-slate-700">
              Received Date *
            </label>
            <input
              id="receivedDate"
              type="date"
              max={today}
              data-testid="reg-received-date"
              className="input-field"
              value={form.receivedDate}
              onChange={(e) => setForm({ ...form, receivedDate: e.target.value })}
            />
          </div>

          <div>
            <label htmlFor="priority" className="mb-1.5 block text-sm font-medium text-slate-700">
              Priority *
            </label>
            <select
              id="priority"
              data-testid="reg-priority"
              className="input-field"
              value={form.priority}
              onChange={(e) => setForm({ ...form, priority: e.target.value as SamplePriority })}
            >
              <option value="LOW">LOW</option>
              <option value="MEDIUM">MEDIUM</option>
              <option value="HIGH">HIGH</option>
              <option value="URGENT">URGENT</option>
            </select>
          </div>

          <div className="sm:col-span-2">
            <label htmlFor="laboratoryId" className="mb-1.5 block text-sm font-medium text-slate-700">
              Assigned Laboratory *
            </label>
            <select
              id="laboratoryId"
              data-testid="reg-laboratory"
              className="input-field"
              value={form.laboratoryId}
              onChange={(e) => setForm({ ...form, laboratoryId: Number(e.target.value) })}
            >
              {labs.map((l) => (
                <option key={l.id} value={l.id}>
                  {l.labCode} — {l.name} ({l.location})
                </option>
              ))}
            </select>
          </div>

          <div className="sm:col-span-2">
            <label htmlFor="description" className="mb-1.5 block text-sm font-medium text-slate-700">
              Sample Description &amp; Notes
            </label>
            <textarea
              id="description"
              rows={3}
              data-testid="reg-description"
              className="input-field"
              placeholder="Optional chain-of-custody notes or handling instructions..."
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
            />
          </div>

          <div className="flex items-center justify-between border-t border-slate-100 pt-4 sm:col-span-2">
            <span className="text-xs text-slate-500">Initial status will be set to <strong>REGISTERED</strong>.</span>
            <div className="flex gap-2">
              <button type="button" className="btn-secondary" onClick={() => navigate('/samples')}>
                Cancel
              </button>
              <button type="submit" disabled={submitting} data-testid="reg-submit-btn" className="btn-primary">
                {submitting ? 'Registering...' : 'Register Sample'}
              </button>
            </div>
          </div>
        </form>
      </div>
    </div>
  );
}
