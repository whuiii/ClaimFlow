import { ClaimStatus } from './claim.models';

export interface DashboardSummary {
  market: string;
  totalClaims: number;
  openClaims: number;
  closedClaims: number;
  unassignedClaims: number;
  settledClaims: number;
  rejectedClaims: number;
  closedClaimRate: number;
  averageSettlementDays: number | null;
  claimsByStatus: Record<ClaimStatus, number>;
}

export interface OfficerWorkload {
  officerId: string;
  officerName: string;
  market: string;
  totalAssigned: number;
  activeClaims: number;
  underReview: number;
  awaitingInformation: number;
  awaitingSettlement: number;
  settledClaims: number;
  rejectedClaims: number;
  closedClaims: number;
  currentUser: boolean;
}

export interface Liability {
  market: string;
  currency: string;
  outstandingClaims: number;
  estimatedOutstanding: number;
  approvedOutstanding: number;
  totalOutstanding: number;
}