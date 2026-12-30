import React, { useEffect, useState } from 'react';
import { Save } from 'lucide-react';
import { settingsApi } from '../api/services';
import { AppSetting } from '../types';
import { LoadingState, PageHeader } from '../components/ui';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage } from '../api/client';

export default function SettingsPage() {
  const { notify } = useToast();
  const [settings, setSettings] = useState<AppSetting[]>([]);
  const [drafts, setDrafts] = useState<Record<string, string>>({});
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    try {
      const list = await settingsApi.list();
      setSettings(list);
      const map: Record<string, string> = {};
      list.forEach((s) => (map[s.key] = s.value));
      setDrafts(map);
    } catch (err) {
      notify('error', extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleSave = async (key: string) => {
    try {
      await settingsApi.update(key, drafts[key]);
      notify('success', `Setting '${key}' updated.`);
      load();
    } catch (err) {
      notify('error', extractErrorMessage(err));
    }
  };

  if (loading) return <LoadingState message="Loading application settings..." />;

  return (
    <div>
      <PageHeader
        title="Application Settings"
        subtitle="Configure laboratory identifiers, report branding, and workflow governance rules."
      />
      <div className="card divide-y divide-slate-100">
        {settings.map((s) => (
          <div key={s.key} className="flex flex-col gap-3 p-5 sm:flex-row sm:items-center sm:justify-between">
            <div className="max-w-lg">
              <div className="font-mono text-xs font-semibold text-lab-blue">{s.key}</div>
              <div className="mt-0.5 text-sm text-slate-600">{s.description}</div>
              <div className="mt-0.5 text-[11px] text-slate-400">
                Last updated by {s.updatedBy} • {new Date(s.updatedAt).toLocaleString()}
              </div>
            </div>
            <div className="flex items-center gap-2 sm:w-80">
              <input
                className="input-field"
                value={drafts[s.key] ?? ''}
                onChange={(e) => setDrafts((prev) => ({ ...prev, [s.key]: e.target.value }))}
              />
              <button onClick={() => handleSave(s.key)} className="btn-primary shrink-0 px-3 py-2 text-xs">
                <Save className="h-3.5 w-3.5" /> Save
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
