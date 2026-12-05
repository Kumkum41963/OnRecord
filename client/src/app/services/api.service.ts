import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  ActivityDetail,
  BalanceSummary,
  CreateActivityPayload,
  Outing,
  Participant
} from '../models/models';
@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private readonly baseUrl = 'http://localhost:8080/api';
  constructor(private http: HttpClient) {}
  getOutings(): Observable<Outing[]> {
    return this.http.get<Outing[]>(`${this.baseUrl}/outings`);
  }
  createOuting(outingName: string): Observable<Outing> {
    return this.http.post<Outing>(`${this.baseUrl}/outings`, { outingName });
  }
  getParticipants(outingId: number): Observable<Participant[]> {
    return this.http.get<Participant[]>(`${this.baseUrl}/outings/${outingId}/participants`);
  }
  addParticipant(outingId: number, participantName: string): Observable<Participant> {
    return this.http.post<Participant>(`${this.baseUrl}/outings/${outingId}/participants`, {
      participantName
    });
  }
  getActivities(outingId: number): Observable<ActivityDetail[]> {
    return this.http.get<ActivityDetail[]>(`${this.baseUrl}/outings/${outingId}/activities`);
  }
  createActivity(outingId: number, payload: CreateActivityPayload): Observable<ActivityDetail> {
    return this.http.post<ActivityDetail>(`${this.baseUrl}/outings/${outingId}/activities`, payload);
  }
  getBalances(outingId: number): Observable<BalanceSummary[]> {
    return this.http.get<BalanceSummary[]>(`${this.baseUrl}/outings/${outingId}/balances`);
  }
}
