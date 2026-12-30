import { api } from './client';
import {
  ApprovalRecord,
  AppSetting,
  Assignment,
  AuditLog,
  DashboardSummary,
  Laboratory,
  LabReport,
  LoginResponse,
  PageResponse,
  RoleName,
  Sample,
  SamplePriority,
  SampleStatus,
  TestCategory,
  TestResult,
  User,
} from '../types';

export const authApi = {
  login: (username: string, password: string) =>
    api.post<LoginResponse>('/auth/login', { username, password }).then((r) => r.data),
  logout: () => api.post('/auth/logout'),
  me: () => api.get<User>('/auth/me').then((r) => r.data),
};

export const dashboardApi = {
  summary: () => api.get<DashboardSummary>('/dashboard/summary').then((r) => r.data),
};

export const referenceApi = {
  laboratories: () => api.get<Laboratory[]>('/reference/laboratories').then((r) => r.data),
  categories: () => api.get<TestCategory[]>('/reference/categories').then((r) => r.data),
  technicians: () => api.get<User[]>('/reference/technicians').then((r) => r.data),
};

export interface SamplePayload {
  sampleName: string;
  sampleType: string;
  clientReference: string;
  receivedDate: string;
  description?: string;
  priority: SamplePriority;
  laboratoryId: number;
}

export const sampleApi = {
  list: (params: {
    search?: string;
    sampleType?: string;
    status?: SampleStatus | '';
    fromDate?: string;
    toDate?: string;
    page?: number;
    size?: number;
  }) => {
    const clean: Record<string, string | number> = {};
    if (params.search) clean.search = params.search;
    if (params.sampleType) clean.sampleType = params.sampleType;
    if (params.status) clean.status = params.status;
    if (params.fromDate) clean.fromDate = params.fromDate;
    if (params.toDate) clean.toDate = params.toDate;
    clean.page = params.page ?? 0;
    clean.size = params.size ?? 10;
    return api.get<PageResponse<Sample>>('/samples', { params: clean }).then((r) => r.data);
  },
  types: () => api.get<string[]>('/samples/types').then((r) => r.data),
  getById: (id: number) => api.get<Sample>(`/samples/${id}`).then((r) => r.data),
  create: (payload: SamplePayload) => api.post<Sample>('/samples', payload).then((r) => r.data),
  update: (id: number, payload: SamplePayload) => api.put<Sample>(`/samples/${id}`, payload).then((r) => r.data),
  archive: (id: number) => api.delete(`/samples/${id}`),
};

export const assignmentApi = {
  list: (sampleId?: number) =>
    api.get<Assignment[]>('/assignments', { params: sampleId ? { sampleId } : {} }).then((r) => r.data),
  create: (payload: {
    sampleId: number;
    technicianId: number;
    categoryId: number;
    assignedDate?: string;
    dueDate?: string;
    notes?: string;
  }) => api.post<Assignment>('/assignments', payload).then((r) => r.data),
  start: (id: number) => api.patch<Assignment>(`/assignments/${id}/start`).then((r) => r.data),
};

export const resultApi = {
  list: (params: { assignmentId?: number; sampleId?: number; status?: string } = {}) =>
    api.get<TestResult[]>('/results', { params }).then((r) => r.data),
  save: (payload: { assignmentId: number; parameterId: number; measuredValue: string; remarks?: string }) =>
    api.post<TestResult>('/results', payload).then((r) => r.data),
  submitAssignment: (assignmentId: number) =>
    api.post<TestResult[]>(`/results/assignment/${assignmentId}/submit`).then((r) => r.data),
};

export const approvalApi = {
  list: () => api.get<ApprovalRecord[]>('/approvals').then((r) => r.data),
  approve: (assignmentId: number, comments?: string) =>
    api.post<ApprovalRecord>(`/approvals/${assignmentId}/approve`, { comments }).then((r) => r.data),
  reject: (assignmentId: number, rejectionReason: string, comments?: string) =>
    api.post<ApprovalRecord>(`/approvals/${assignmentId}/reject`, { rejectionReason, comments }).then((r) => r.data),
};

export const reportApi = {
  list: () => api.get<LabReport[]>('/reports').then((r) => r.data),
  generate: (assignmentId: number, summary?: string) =>
    api.post<LabReport>('/reports', { assignmentId, summary }).then((r) => r.data),
  downloadPdf: async (id: number, reference: string) => {
    const res = await api.get(`/reports/${id}/download`, { responseType: 'blob' });
    const url = window.URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }));
    const link = document.createElement('a');
    link.href = url;
    link.download = `${reference}.pdf`;
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  },
};

export const auditApi = {
  list: (params: { entityName?: string; action?: string; username?: string; page?: number; size?: number }) => {
    const clean: Record<string, string | number> = {
      page: params.page ?? 0,
      size: params.size ?? 15,
    };
    if (params.entityName) clean.entityName = params.entityName;
    if (params.action) clean.action = params.action;
    if (params.username) clean.username = params.username;
    return api.get<PageResponse<AuditLog>>('/audit-logs', { params: clean }).then((r) => r.data);
  },
};

export const userApi = {
  list: () => api.get<User[]>('/users').then((r) => r.data),
  create: (payload: {
    username: string;
    email: string;
    fullName: string;
    password: string;
    department?: string;
    roles: RoleName[];
  }) => api.post<User>('/users', payload).then((r) => r.data),
  update: (
    id: number,
    payload: {
      fullName: string;
      email: string;
      department?: string;
      active: boolean;
      roles: RoleName[];
      newPassword?: string;
    }
  ) => api.put<User>(`/users/${id}`, payload).then((r) => r.data),
};

export const settingsApi = {
  list: () => api.get<AppSetting[]>('/settings').then((r) => r.data),
  update: (key: string, value: string) => api.put<AppSetting>(`/settings/${key}`, { value }).then((r) => r.data),
};
