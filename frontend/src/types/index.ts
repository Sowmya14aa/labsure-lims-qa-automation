export type RoleName = 'ADMIN' | 'TECHNICIAN' | 'REVIEWER' | 'VIEWER';

export type SamplePriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';

export type SampleStatus =
  | 'REGISTERED'
  | 'ASSIGNED'
  | 'IN_PROGRESS'
  | 'SUBMITTED_FOR_REVIEW'
  | 'APPROVED'
  | 'REJECTED'
  | 'COMPLETED';

export type AssignmentStatus = 'ASSIGNED' | 'IN_PROGRESS' | 'SUBMITTED' | 'COMPLETED' | 'CANCELLED';

export type ResultStatus = 'DRAFT' | 'SUBMITTED_FOR_REVIEW' | 'APPROVED' | 'REJECTED';

export type ResultFlag = 'NORMAL' | 'LOW' | 'HIGH' | 'CRITICAL' | 'INFO';

export interface User {
  id: number;
  username: string;
  email: string;
  fullName: string;
  department?: string;
  active: boolean;
  roles: RoleName[];
  createdAt: string;
}

export interface LoginResponse {
  token: string;
  tokenType: string;
  expiresIn: number;
  user: User;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface Laboratory {
  id: number;
  labCode: string;
  name: string;
  location: string;
  specialty: string;
  active: boolean;
}

export interface TestParameter {
  id: number;
  categoryId: number;
  parameterCode: string;
  name: string;
  unit: string;
  referenceMin: number | null;
  referenceMax: number | null;
  referenceText: string | null;
  dataType: string;
  mandatory: boolean;
}

export interface TestCategory {
  id: number;
  code: string;
  name: string;
  description: string | null;
  active: boolean;
  parameters: TestParameter[];
}

export interface Sample {
  id: number;
  sampleCode: string;
  sampleName: string;
  sampleType: string;
  clientReference: string;
  receivedDate: string;
  description: string | null;
  priority: SamplePriority;
  status: SampleStatus;
  laboratoryId: number;
  laboratoryName: string;
  laboratoryCode: string;
  registeredById: number;
  registeredByName: string;
  archived: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface Assignment {
  id: number;
  sampleId: number;
  sampleCode: string;
  sampleName: string;
  sampleStatus: SampleStatus;
  technicianId: number;
  technicianName: string;
  assignedById: number;
  assignedByName: string;
  categoryId: number;
  categoryCode: string;
  categoryName: string;
  assignedDate: string;
  dueDate: string | null;
  status: AssignmentStatus;
  notes: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface TestResult {
  id: number;
  sampleId: number;
  sampleCode: string;
  sampleName: string;
  assignmentId: number;
  categoryId: number;
  categoryName: string;
  parameterId: number;
  parameterCode: string;
  parameterName: string;
  unit: string;
  referenceText: string | null;
  referenceMin: number | null;
  referenceMax: number | null;
  measuredValue: string;
  numericValue: number | null;
  flag: ResultFlag;
  status: ResultStatus;
  remarks: string | null;
  enteredById: number;
  enteredByName: string;
  submittedAt: string | null;
  updatedAt: string;
}

export interface ApprovalRecord {
  id: number;
  sampleId: number;
  sampleCode: string;
  sampleName: string;
  assignmentId: number;
  reviewerId: number;
  reviewerName: string;
  decision: 'APPROVED' | 'REJECTED';
  rejectionReason: string | null;
  comments: string | null;
  decidedAt: string;
}

export interface LabReport {
  id: number;
  reportReference: string;
  sampleId: number;
  sampleCode: string;
  sampleName: string;
  assignmentId: number;
  categoryName: string;
  approvalId: number | null;
  approvedByName: string | null;
  generatedById: number;
  generatedByName: string;
  reportStatus: 'DRAFT' | 'APPROVED' | 'ARCHIVED';
  summary: string | null;
  generatedAt: string;
}

export interface AuditLog {
  id: number;
  userId: number | null;
  username: string | null;
  action: string;
  entityName: string;
  entityId: string;
  previousValue: string | null;
  updatedValue: string | null;
  ipAddress: string | null;
  createdAt: string;
}

export interface DashboardSummary {
  totalSamples: number;
  pendingSamples: number;
  assignedSamples: number;
  inProgressSamples: number;
  submittedResults: number;
  approvedResults: number;
  rejectedResults: number;
  completedSamples: number;
  generatedReports: number;
  statusDistribution: Record<string, number>;
  monthlyRegistrations: { month: string; count: number }[];
  technicianWorkload: {
    technicianId: number;
    technicianName: string;
    active: number;
    submitted: number;
    completed: number;
    total: number;
  }[];
  recentActivities: AuditLog[];
}

export interface AppSetting {
  id: number;
  key: string;
  value: string;
  description: string | null;
  updatedBy: string;
  updatedAt: string;
}

export interface ApiErrorPayload {
  status: number;
  error: string;
  message: string;
  validationErrors?: Record<string, string>;
}
