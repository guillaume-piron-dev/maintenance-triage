import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { App } from './app';
import { ticket } from './ticket.fixture';

/**
 * The screen of the specification (section 7) and the human side of the rules:
 * the staff member submits, the manager validates, corrects or rejects (R8, R9).
 */
describe('App', () => {
  let fixture: ComponentFixture<App>;
  let http: HttpTestingController;
  let page: HTMLElement;

  const all = (testId: string) => Array.from(page.querySelectorAll<HTMLElement>(`[data-testid="${testId}"]`));
  const one = (testId: string) => {
    const found = page.querySelector<HTMLElement>(`[data-testid="${testId}"]`);
    if (!found) throw new Error(`No element [data-testid="${testId}"]`);
    return found;
  };
  const settle = async () => {
    await fixture.whenStable();
    fixture.detectChanges();
  };
  const type = async (testId: string, value: string) => {
    const field = one(testId) as HTMLInputElement | HTMLTextAreaElement;
    field.value = value;
    field.dispatchEvent(new Event('input'));
    await settle();
  };
  const choose = async (testId: string, value: string) => {
    const select = one(testId) as HTMLSelectElement;
    select.value = value;
    select.dispatchEvent(new Event('change'));
    await settle();
  };
  const click = async (testId: string, within: HTMLElement = page) => {
    const button = within.querySelector<HTMLButtonElement>(`[data-testid="${testId}"]`);
    if (!button) throw new Error(`No button [data-testid="${testId}"]`);
    button.click();
    await settle();
  };

  async function start(tickets = [ticket()]) {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(App);
    page = fixture.nativeElement as HTMLElement;
    await settle();
    http.expectOne('/tickets').flush(tickets);
    await settle();
  }

  afterEach(() => http.verify());

  it('shows the tickets it loads at start', async () => {
    await start([ticket({ id: 1 }), ticket({ id: 2 })]);

    expect(all('ticket').length).toBe(2);
  });

  it('r1_keeps the send button disabled until the report has 5 to 500 characters', async () => {
    await start();
    const send = one('send') as HTMLButtonElement;

    await type('report', 'eau');
    expect(send.disabled).toBe(true);

    await type('report', 'fuite');
    expect(send.disabled).toBe(false);

    await type('report', 'a'.repeat(501));
    expect(send.disabled).toBe(true);
  });

  it('submits a report, puts the proposed ticket first and clears the field', async () => {
    await start([ticket({ id: 1 })]);

    await type('report', 'no hay luz en la parcela 42');
    await click('send');
    const request = http.expectOne('/signalements');
    expect(request.request.body).toEqual({ text: 'no hay luz en la parcela 42' });
    request.flush(ticket({ id: 2, reportText: 'no hay luz en la parcela 42', summaryFr: 'Coupure à l’emplacement 42' }));
    await settle();

    expect(all('ticket').length).toBe(2);
    expect(all('ticket')[0].textContent).toContain('Coupure à l’emplacement 42');
    expect((one('report') as HTMLTextAreaElement).value).toBe('');
  });

  it('says so when the server refuses the report', async () => {
    await start();

    await type('report', 'fuite');
    await click('send');
    http.expectOne('/signalements').flush({ error: 'too short' }, { status: 400, statusText: 'Bad Request' });
    await settle();

    expect(one('error').textContent?.trim()).not.toBe('');
    expect(all('ticket').length).toBe(1);
  });

  it('r8_validates a proposed ticket', async () => {
    await start();

    await click('validate', all('ticket')[0]);
    const request = http.expectOne('/tickets/1/decision');
    expect(request.request.body).toEqual({ action: 'VALIDATE' });
    request.flush(ticket({ status: 'VALIDATED', decidedAt: '2026-12-07T10:05:00Z' }));
    await settle();

    expect(all('ticket')[0].getAttribute('data-status')).toBe('VALIDATED');
  });

  it('r8_rejects a proposed ticket', async () => {
    await start();

    await click('reject', all('ticket')[0]);
    const request = http.expectOne('/tickets/1/decision');
    expect(request.request.body).toEqual({ action: 'REJECT' });
    request.flush(ticket({ status: 'REJECTED', decidedAt: '2026-12-07T10:05:00Z' }));
    await settle();

    expect(all('ticket')[0].getAttribute('data-status')).toBe('REJECTED');
  });

  it('r9_sends only the fields the manager changed', async () => {
    await start();

    await click('correct', all('ticket')[0]);
    await choose('correct-urgency', 'NORMAL');
    await type('correct-unit', '14');
    await click('confirm-correction', all('ticket')[0]);
    const request = http.expectOne('/tickets/1/decision');
    expect(request.request.body).toEqual({ action: 'VALIDATE', urgency: 'NORMAL', unit: '14' });
    request.flush(ticket({ status: 'VALIDATED', urgency: 'NORMAL', unit: '14' }));
    await settle();

    expect(all('ticket')[0].textContent).toContain('14');
  });

  it('r9_shows what the agent had proposed when the manager changed it', async () => {
    await start([ticket({ status: 'VALIDATED', urgency: 'NORMAL', proposed: { category: 'PLUMBING', urgency: 'HIGH', unit: '12' } })]);

    expect(one('proposed').textContent).toContain('Haute');
  });

  it('r8_offers no action on a ticket that is already decided', async () => {
    await start([ticket({ status: 'VALIDATED' })]);

    expect(all('validate').length).toBe(0);
    expect(all('reject').length).toBe(0);
    expect(all('correct').length).toBe(0);
  });

  it('says so when a ticket was already decided elsewhere, and reloads the list', async () => {
    await start();

    await click('validate', all('ticket')[0]);
    http.expectOne('/tickets/1/decision').flush({ error: 'already decided' }, { status: 409, statusText: 'Conflict' });
    await settle();
    http.expectOne('/tickets').flush([ticket({ status: 'REJECTED' })]);
    await settle();

    expect(one('error').textContent?.trim()).not.toBe('');
    expect(all('ticket')[0].getAttribute('data-status')).toBe('REJECTED');
  });

  it('r5_r7_marks the tickets to check and to complete', async () => {
    await start([ticket({ needsReview: true, incomplete: true, unit: '' })]);

    expect(all('needs-review').length).toBe(1);
    expect(all('incomplete').length).toBe(1);
  });

  it('r7_stops asking to check a ticket once the manager has decided', async () => {
    await start([
      ticket({ id: 1, status: 'VALIDATED', needsReview: true }),
      ticket({ id: 2, status: 'REJECTED', incomplete: true, unit: '' }),
      ticket({ id: 3, status: 'VALIDATED', incomplete: true, unit: '' }),
    ]);

    expect(all('needs-review').length).toBe(0);
    expect(all('incomplete').length).toBe(1);
  });

  it('writes the agent label with the punctuation of each language', async () => {
    await start([ticket({ status: 'VALIDATED', urgency: 'NORMAL' })]);
    expect(one('proposed').textContent).toMatch(/agent\u00a0:/);

    await click('language-es');
    expect(one('proposed').textContent).toMatch(/agente: /);
  });

  it('switches the whole screen between French and Spanish', async () => {
    await start();
    expect(one('send').textContent).toContain('Envoyer');
    expect(all('ticket')[0].textContent).toContain('Fuite à la douche du logement 12');

    await click('language-es');

    expect(one('send').textContent).toContain('Enviar');
    expect(all('ticket')[0].textContent).toContain('Fuga en la ducha del alojamiento 12');
    expect(all('ticket')[0].textContent).toContain('Fontanería');
  });

  it('filters the list by status', async () => {
    await start([ticket({ id: 1 }), ticket({ id: 2, status: 'VALIDATED' }), ticket({ id: 3, status: 'REJECTED' })]);

    await click('filter-PROPOSED');
    expect(all('ticket').map((card) => card.getAttribute('data-status'))).toEqual(['PROPOSED']);

    await click('filter-ALL');
    expect(all('ticket').length).toBe(3);
  });
});
