import React, { useCallback, useEffect, useState } from 'react';
import { UserPlus, Edit3, AlertCircle } from 'lucide-react';
import { userApi } from '../api/services';
import { RoleName, User } from '../types';
import { LoadingState, Modal, PageHeader, StatusBadge } from '../components/ui';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage } from '../api/client';

const ALL_ROLES: RoleName[] = ['ADMIN', 'TECHNICIAN', 'REVIEWER', 'VIEWER'];

export default function UserManagementPage() {
  const { notify } = useToast();
  const [users, setUsers] = useState<User[]>([]);
  const [loading, setLoading] = useState(true);
  const [openCreate, setOpenCreate] = useState(false);
  const [editing, setEditing] = useState<User | null>(null);
  const [error, setError] = useState('');

  const [createForm, setCreateForm] = useState({
    username: '',
    email: '',
    fullName: '',
    password: '',
    department: '',
    role: 'TECHNICIAN' as RoleName,
  });

  const [editForm, setEditForm] = useState({
    fullName: '',
    email: '',
    department: '',
    active: true,
    role: 'TECHNICIAN' as RoleName,
  });

  const loadUsers = useCallback(async () => {
    setLoading(true);
    try {
      setUsers(await userApi.list());
    } catch (err) {
      notify('error', extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [notify]);

  useEffect(() => {
    loadUsers();
  }, [loadUsers]);

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      await userApi.create({
        username: createForm.username,
        email: createForm.email,
        fullName: createForm.fullName,
        password: createForm.password,
        department: createForm.department || undefined,
        roles: [createForm.role],
      });
      notify('success', `User '${createForm.username}' created.`);
      setOpenCreate(false);
      setCreateForm({ username: '', email: '', fullName: '', password: '', department: '', role: 'TECHNICIAN' });
      loadUsers();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  const openEditModal = (u: User) => {
    setEditing(u);
    setError('');
    setEditForm({
      fullName: u.fullName,
      email: u.email,
      department: u.department || '',
      active: u.active,
      role: u.roles[0] || 'VIEWER',
    });
  };

  const handleUpdate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!editing) return;
    setError('');
    try {
      await userApi.update(editing.id, {
        fullName: editForm.fullName,
        email: editForm.email,
        department: editForm.department || undefined,
        active: editForm.active,
        roles: [editForm.role],
      });
      notify('success', `User '${editing.username}' updated.`);
      setEditing(null);
      loadUsers();
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  };

  if (loading) return <LoadingState message="Loading users..." />;

  return (
    <div>
      <PageHeader
        title="User Management"
        subtitle="Manage laboratory accounts, roles, and access permissions."
        actions={
          <button onClick={() => { setError(''); setOpenCreate(true); }} className="btn-primary" data-testid="create-user-btn">
            <UserPlus className="h-4 w-4" /> Add User
          </button>
        }
      />

      <div className="card overflow-hidden">
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-slate-200 text-left text-sm" data-testid="users-table">
            <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wide text-slate-500">
              <tr>
                <th className="px-4 py-3">User</th>
                <th className="px-4 py-3">Username</th>
                <th className="px-4 py-3">Department</th>
                <th className="px-4 py-3">Role</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3 text-right">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 bg-white">
              {users.map((u) => (
                <tr key={u.id}>
                  <td className="px-4 py-3">
                    <div className="font-semibold text-slate-900">{u.fullName}</div>
                    <div className="text-xs text-slate-500">{u.email}</div>
                  </td>
                  <td className="px-4 py-3 font-mono text-xs text-slate-700">{u.username}</td>
                  <td className="px-4 py-3 text-slate-600">{u.department || '—'}</td>
                  <td className="px-4 py-3">
                    <span className="rounded-full bg-lab-mist px-2.5 py-0.5 text-xs font-semibold text-lab-blue ring-1 ring-sky-200">
                      {u.roles.join(', ')}
                    </span>
                  </td>
                  <td className="px-4 py-3"><StatusBadge value={u.active ? 'ACTIVE' : 'INACTIVE'} /></td>
                  <td className="px-4 py-3 text-right">
                    <button onClick={() => openEditModal(u)} className="rounded p-1.5 text-slate-500 hover:bg-slate-100 hover:text-lab-blue" title="Edit user">
                      <Edit3 className="h-4 w-4" />
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Create User Modal */}
      <Modal open={openCreate} title="Create User Account" onClose={() => setOpenCreate(false)}>
        {error && (
          <div className="mb-3 flex items-start gap-2 rounded-lg border border-rose-200 bg-rose-50 px-3 py-2 text-sm text-rose-800">
            <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" /> <span>{error}</span>
          </div>
        )}
        <form onSubmit={handleCreate} className="space-y-3.5">
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Full Name *</label>
            <input className="input-field" required value={createForm.fullName} onChange={(e) => setCreateForm({ ...createForm, fullName: e.target.value })} />
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="mb-1 block text-xs font-medium text-slate-700">Username *</label>
              <input className="input-field" required value={createForm.username} onChange={(e) => setCreateForm({ ...createForm, username: e.target.value })} />
            </div>
            <div>
              <label className="mb-1 block text-xs font-medium text-slate-700">Role *</label>
              <select className="input-field" value={createForm.role} onChange={(e) => setCreateForm({ ...createForm, role: e.target.value as RoleName })}>
                {ALL_ROLES.map((r) => <option key={r} value={r}>{r}</option>)}
              </select>
            </div>
          </div>
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Email *</label>
            <input type="email" className="input-field" required value={createForm.email} onChange={(e) => setCreateForm({ ...createForm, email: e.target.value })} />
          </div>
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Department</label>
            <input className="input-field" value={createForm.department} onChange={(e) => setCreateForm({ ...createForm, department: e.target.value })} />
          </div>
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Temporary Password (min 8 chars) *</label>
            <input type="password" minLength={8} className="input-field" required value={createForm.password} onChange={(e) => setCreateForm({ ...createForm, password: e.target.value })} />
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button type="button" className="btn-secondary" onClick={() => setOpenCreate(false)}>Cancel</button>
            <button type="submit" className="btn-primary">Create User</button>
          </div>
        </form>
      </Modal>

      {/* Edit User Modal */}
      <Modal open={!!editing} title={`Edit User — ${editing?.username || ''}`} onClose={() => setEditing(null)}>
        {error && (
          <div className="mb-3 flex items-start gap-2 rounded-lg border border-rose-200 bg-rose-50 px-3 py-2 text-sm text-rose-800">
            <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" /> <span>{error}</span>
          </div>
        )}
        <form onSubmit={handleUpdate} className="space-y-3.5">
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Full Name *</label>
            <input className="input-field" required value={editForm.fullName} onChange={(e) => setEditForm({ ...editForm, fullName: e.target.value })} />
          </div>
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Email *</label>
            <input type="email" className="input-field" required value={editForm.email} onChange={(e) => setEditForm({ ...editForm, email: e.target.value })} />
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="mb-1 block text-xs font-medium text-slate-700">Role *</label>
              <select className="input-field" value={editForm.role} onChange={(e) => setEditForm({ ...editForm, role: e.target.value as RoleName })}>
                {ALL_ROLES.map((r) => <option key={r} value={r}>{r}</option>)}
              </select>
            </div>
            <div>
              <label className="mb-1 block text-xs font-medium text-slate-700">Status</label>
              <select className="input-field" value={editForm.active ? 'true' : 'false'} onChange={(e) => setEditForm({ ...editForm, active: e.target.value === 'true' })}>
                <option value="true">Active</option>
                <option value="false">Inactive</option>
              </select>
            </div>
          </div>
          <div>
            <label className="mb-1 block text-xs font-medium text-slate-700">Department</label>
            <input className="input-field" value={editForm.department} onChange={(e) => setEditForm({ ...editForm, department: e.target.value })} />
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button type="button" className="btn-secondary" onClick={() => setEditing(null)}>Cancel</button>
            <button type="submit" className="btn-primary">Save Changes</button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
