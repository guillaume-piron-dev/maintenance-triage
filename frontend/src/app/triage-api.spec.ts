import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { firstValueFrom } from 'rxjs';
import { TriageApi } from './triage-api';
import { Ticket } from './triage';

export function ticket(overrides: Partial<Ticket> = {}): Ticket {
  return {
    id: 1,
    reportText: 'la ducha de la 12 pierde agua',
    language: 'ES',
    category: 'PLUMBING',
    urgency: 'HIGH',
    unit: '12',
    summaryFr: 'Fuite à la douche du logement 12',
    summaryEs: 'Fuga en la ducha del alojamiento 12',
    status: 'PROPOSED',
    needsReview: false,
    incomplete: false,
    proposed: { category: 'PLUMBING', urgency: 'HIGH', unit: '12' },
    createdAt: '2026-12-07T10:00:00Z',
    decidedAt: null,
    ...overrides,
  };
}

/** The three routes of the specification (section 6), called exactly as the API expects them. */
describe('TriageApi', () => {
  let api: TriageApi;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    api = TestBed.inject(TriageApi);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('submits a report', async () => {
    const answer = firstValueFrom(api.submit('la ducha de la 12 pierde agua'));

    const request = http.expectOne('/signalements');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ text: 'la ducha de la 12 pierde agua' });
    request.flush(ticket());

    expect((await answer).id).toBe(1);
  });

  it('lists the tickets', async () => {
    const answer = firstValueFrom(api.list());

    const request = http.expectOne('/tickets');
    expect(request.request.method).toBe('GET');
    request.flush([ticket(), ticket({ id: 2 })]);

    expect((await answer).length).toBe(2);
  });

  it('sends a decision', async () => {
    const answer = firstValueFrom(api.decide(7, { action: 'VALIDATE', urgency: 'NORMAL' }));

    const request = http.expectOne('/tickets/7/decision');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ action: 'VALIDATE', urgency: 'NORMAL' });
    request.flush(ticket({ id: 7, status: 'VALIDATED', urgency: 'NORMAL' }));

    expect((await answer).status).toBe('VALIDATED');
  });
});
