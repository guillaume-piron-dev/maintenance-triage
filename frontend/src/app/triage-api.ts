import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Decision, Ticket } from './triage';

/** The three routes of the API. The screen is served by the same application, so the paths are relative. */
@Injectable({ providedIn: 'root' })
export class TriageApi {
  private readonly http = inject(HttpClient);

  submit(text: string): Observable<Ticket> {
    return this.http.post<Ticket>('/signalements', { text });
  }

  list(): Observable<Ticket[]> {
    return this.http.get<Ticket[]>('/tickets');
  }

  decide(ticketId: number, decision: Decision): Observable<Ticket> {
    return this.http.post<Ticket>(`/tickets/${ticketId}/decision`, decision);
  }
}
