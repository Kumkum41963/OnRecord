import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from './services/api.service';
import {
  ActivityDetail,
  BalanceSummary,
  CreateActivityPayload,
  CustomInputType,
  Outing,
  Participant,
  ParticipantSplitInput,
  SplitType
} from './models/models';
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {
  outings: Outing[] = [];
  selectedOutingId: number | null = null;
  participants: Participant[] = [];
  activities: ActivityDetail[] = [];
  balances: BalanceSummary[] = [];
  newOutingName = '';
  newParticipantName = '';
  activityName = '';
  totalCost: number | null = null;
  paidById: number | null = null;
  splitType: SplitType = 'EQUAL';
  splitPercentage: number | null = 50;
  selectedParticipantIds: Record<number, boolean> = {};
  customInputs: Record<number, { inputType: CustomInputType; inputValue: number | null }> = {};
  errorMessage = '';
  statusMessage = '';
  loading = false;
  constructor(private api: ApiService) {}
  ngOnInit(): void {
    this.loadOutings();
  }
  private clearMessages(): void {
    this.errorMessage = '';
    this.statusMessage = '';
  }
  loadOutings(selectId?: number): void {
    this.loading = true;
    this.api.getOutings().subscribe({
      next: (list) => {
        this.outings = list;
        if (selectId) {
          this.selectedOutingId = selectId;
        } else if (list.length > 0 && this.selectedOutingId === null) {
          this.selectedOutingId = list[0].outingId;
        }
        if (this.selectedOutingId !== null) {
          this.loadOutingWorkspace(this.selectedOutingId);
        }
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage = err?.error?.error || 'Backend se outings load nahi ho paayi.';
        this.loading = false;
      }
    });
  }
  onOutingChange(): void {
    this.clearMessages();
    if (this.selectedOutingId !== null) {
      this.loadOutingWorkspace(this.selectedOutingId);
    }
  }
  createOuting(): void {
    this.clearMessages();
    const name = this.newOutingName.trim();
    if (!name) {
      this.errorMessage = 'Outing ka naam daal.';
      return;
    }
    this.api.createOuting(name).subscribe({
      next: (created) => {
        this.newOutingName = '';
        this.statusMessage = `Outing "${created.outingName}" ban gayi.`;
        this.loadOutings(created.outingId);
      },
      error: (err) => {
        this.errorMessage = err?.error?.error || 'Outing create nahi ho paayi.';
      }
    });
  }
  loadOutingWorkspace(outingId: number): void {
    this.api.getParticipants(outingId).subscribe({
      next: (plist) => {
        this.participants = plist;
        if (plist.length > 0 && (this.paidById === null || !plist.some(p => p.participantId === this.paidById))) {
          this.paidById = plist[0].participantId;
        }
        for (const p of plist) {
          if (this.selectedParticipantIds[p.participantId] === undefined) {
            this.selectedParticipantIds[p.participantId] = true;
          }
          if (!this.customInputs[p.participantId]) {
            this.customInputs[p.participantId] = { inputType: 'FIXED', inputValue: null };
          }
        }
      },
      error: (err) => {
        this.errorMessage = err?.error?.error || 'Participants load nahi ho paaye.';
      }
    });
    this.api.getActivities(outingId).subscribe({
      next: (alist) => {
        this.activities = alist;
      },
      error: (err) => {
        this.errorMessage = err?.error?.error || 'Activities load nahi ho paayi.';
      }
    });
    this.api.getBalances(outingId).subscribe({
      next: (blist) => {
        this.balances = blist;
      },
      error: (err) => {
        this.errorMessage = err?.error?.error || 'Balances load nahi ho paaye.';
      }
    });
  }
  addParticipant(): void {
    this.clearMessages();
    if (this.selectedOutingId === null) {
      this.errorMessage = 'Pehle ek outing select ya create kar.';
      return;
    }
    const name = this.newParticipantName.trim();
    if (!name) {
      this.errorMessage = 'Participant ka naam daal.';
      return;
    }
    this.api.addParticipant(this.selectedOutingId, name).subscribe({
      next: (created) => {
        this.newParticipantName = '';
        this.selectedParticipantIds[created.participantId] = true;
        this.customInputs[created.participantId] = { inputType: 'FIXED', inputValue: null };
        this.statusMessage = `"${created.participantName}" add ho gaya.`;
        this.loadOutingWorkspace(this.selectedOutingId!);
      },
      error: (err) => {
        this.errorMessage = err?.error?.error || 'Participant add nahi ho paaya.';
      }
    });
  }
  createActivity(): void {
    this.clearMessages();
    if (this.selectedOutingId === null) {
      this.errorMessage = 'Pehle outing select kar.';
      return;
    }
    if (!this.activityName.trim() || this.totalCost === null || this.totalCost <= 0 || this.paidById === null) {
      this.errorMessage = 'Activity name, valid total cost, aur paid-by select kar.';
      return;
    }
    const splits: ParticipantSplitInput[] = [];
    if (this.splitType === 'EQUAL') {
      for (const p of this.participants) {
        if (this.selectedParticipantIds[p.participantId]) {
          splits.push({
            participantId: p.participantId,
            inputType: null,
            inputValue: null
          });
        }
      }
      if (splits.length === 0) {
        this.errorMessage = 'Kam se kam ek participant select kar.';
        return;
      }
    } else if (this.splitType === 'PERCENTAGE') {
      for (const p of this.participants) {
        if (this.selectedParticipantIds[p.participantId]) {
          splits.push({
            participantId: p.participantId,
            inputType: null,
            inputValue: null
          });
        }
      }
    } else if (this.splitType === 'CUSTOM') {
      for (const p of this.participants) {
        const entry = this.customInputs[p.participantId];
        if (entry && entry.inputValue !== null && entry.inputValue > 0) {
          splits.push({
            participantId: p.participantId,
            inputType: entry.inputType,
            inputValue: entry.inputValue
          });
        }
      }
      if (splits.length === 0) {
        this.errorMessage = 'Custom split ke liye kam se kam ek value daal.';
        return;
      }
    }
    const payload: CreateActivityPayload = {
      activityName: this.activityName.trim(),
      totalCost: Number(this.totalCost),
      paidById: Number(this.paidById),
      splitType: this.splitType,
      splitPercentage: this.splitType === 'PERCENTAGE' ? Number(this.splitPercentage) : null,
      splits
    };
    this.api.createActivity(this.selectedOutingId, payload).subscribe({
      next: () => {
        this.activityName = '';
        this.totalCost = null;
        this.statusMessage = 'Expense add ho gaya aur balances update ho gaye.';
        this.loadOutingWorkspace(this.selectedOutingId!);
      },
      error: (err) => {
        this.errorMessage = err?.error?.error || 'Expense add nahi ho paaya.';
      }
    });
  }
}
