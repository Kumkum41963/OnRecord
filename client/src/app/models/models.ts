export type SplitType = 'EQUAL' | 'PERCENTAGE' | 'CUSTOM';
export type CustomInputType = 'PERCENTAGE' | 'FIXED';
export interface Outing {
  outingId: number;
  outingName: string;
}
export interface Participant {
  participantId: number;
  participantName: string;
  outingId: number;
}
export interface ParticipantSplitInput {
  participantId: number;
  inputType: CustomInputType | null;
  inputValue: number | null;
}
export interface CreateActivityPayload {
  activityName: string;
  totalCost: number;
  paidById: number;
  splitType: SplitType;
  splitPercentage: number | null;
  splits: ParticipantSplitInput[];
}
export interface ParticipantShare {
  participantId: number;
  participantName: string;
  inputType: CustomInputType | null;
  inputValue: number | null;
  shareAmount: number;
}
export interface ActivityDetail {
  activityId: number;
  outingId: number;
  activityName: string;
  totalCost: number;
  paidById: number;
  paidByName: string;
  splitType: SplitType;
  splitPercentage: number | null;
  shares: ParticipantShare[];
}
export interface BalanceSummary {
  participantId: number;
  participantName: string;
  paid: number;
  owed: number;
  netBalance: number;
}
