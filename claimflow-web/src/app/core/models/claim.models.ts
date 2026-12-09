export type Role =
  | 'CLAIMANT'
  | 'OFFICER'
  | 'MANAGER';

export type ClaimType =
  | 'MOTOR'
  | 'PROPERTY';

export type ClaimStatus =
  | 'SUBMITTED'
  | 'UNDER_REVIEW'
  | 'INFO_REQUIRED'
  | 'APPROVED'
  | 'REJECTED'
  | 'SETTLED';

export interface AuthUser {
  id: string;
  name: string;
  email: string;
  role: Role;
  market: string;
}

export interface Policy {
  id: string;
  policyNumber: string;
  policyType: ClaimType;
  coverageLimit: number;
  currency: string;
  market: string;
  startDate: string;
  endDate: string;
  active: boolean;
}

export interface Claim {
  id: string;
  claimNumber: string;
  policyId: string;
  policyNumber: string;
  claimType: ClaimType;
  status: ClaimStatus;
  market: string;
  currency: string;
  incidentDate: string;
  description: string;
  claimedAmount: number;
  estimatedLiability: number;
  approvedAmount: number | null;
  assignedOfficerId: string | null;
  assignedOfficerName: string | null;
  rejectionReason: string | null;
  createdAt: string;
  updatedAt: string;
  settledAt: string | null;
}

export interface CreateClaimRequest {
  policyId: string;
  incidentDate: string;
  description: string;
  claimedAmount: number;
}

export interface ClaimHistory {
  id: string;
  previousStatus: ClaimStatus | null;
  newStatus: ClaimStatus;
  actorName: string;
  remarks: string;
  createdAt: string;
}

export interface ClaimMessage {
  id: string;
  senderName: string;
  senderRole: Role;
  message: string;
  createdAt: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface AssessmentRequest {
  estimatedLiability: number;
  remarks: string;
}

export interface ApproveClaimRequest {
  approvedAmount: number;
  remarks: string;
}

export interface RejectClaimRequest {
  reason: string;
}

export interface ClaimMessageRequest {
  message: string;
}