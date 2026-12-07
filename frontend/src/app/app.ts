import { Component, computed, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { CATEGORIES, Category, Decision, STATUSES, Status, Ticket, URGENCIES, Urgency } from './triage';
import { TriageApi } from './triage-api';
import { LABELS, UiKey, UiLanguage } from './labels';

const MIN_LENGTH = 5;
const MAX_LENGTH = 500;

type Filter = 'ALL' | Status;

/**
 * The single screen of the specification (section 7).
 * Left: a staff member submits a report. Right: the manager validates, corrects or rejects each proposal.
 */
@Component({
  selector: 'app-root',
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  private readonly api = inject(TriageApi);

  protected readonly categories = CATEGORIES;
  protected readonly urgencies = URGENCIES;
  protected readonly filters: Filter[] = ['ALL', ...STATUSES];
  protected readonly maxLength = MAX_LENGTH;

  protected readonly language = signal<UiLanguage>('fr');
  protected readonly tickets = signal<Ticket[]>([]);
  protected readonly filter = signal<Filter>('ALL');
  protected readonly report = signal('');
  protected readonly sending = signal(false);
  protected readonly busyTicketId = signal<number | null>(null);
  protected readonly error = signal<UiKey | null>(null);

  /** The correction form, open on one ticket at a time (R9). */
  protected readonly editingId = signal<number | null>(null);
  protected readonly draftCategory = signal<Category>('OTHER');
  protected readonly draftUrgency = signal<Urgency>('NORMAL');
  protected readonly draftUnit = signal('');

  protected readonly labels = computed(() => LABELS[this.language()]);
  protected readonly visibleTickets = computed(() => {
    const filter = this.filter();
    return filter === 'ALL' ? this.tickets() : this.tickets().filter((ticket) => ticket.status === filter);
  });
  /** R1, mirrored on the screen; the API checks it again. */
  protected readonly canSend = computed(() => {
    const length = this.report().trim().length;
    return !this.sending() && length >= MIN_LENGTH && length <= MAX_LENGTH;
  });

  constructor() {
    this.load();
  }

  protected t(key: UiKey): string {
    return this.labels().ui[key];
  }

  protected filterLabel(filter: Filter): string {
    return this.t(filter === 'ALL' ? 'filterAll' : `filter${filter}`);
  }

  protected summary(ticket: Ticket): string {
    return this.language() === 'fr' ? ticket.summaryFr : ticket.summaryEs;
  }

  /** R7: "to check" is a question for the manager, so it disappears once the manager has decided. */
  protected showReviewFlag(ticket: Ticket): boolean {
    return ticket.needsReview && ticket.status === 'PROPOSED';
  }

  /** R5: a validated ticket without a unit still needs one; a rejected ticket needs nothing. */
  protected showIncompleteFlag(ticket: Ticket): boolean {
    return ticket.incomplete && ticket.status !== 'REJECTED';
  }

  /** True when the manager changed what the agent had proposed. */
  protected wasCorrected(ticket: Ticket): boolean {
    return (
      ticket.category !== ticket.proposed.category ||
      ticket.urgency !== ticket.proposed.urgency ||
      ticket.unit !== ticket.proposed.unit
    );
  }

  protected onReportInput(event: Event): void {
    this.report.set((event.target as HTMLTextAreaElement).value);
  }

  protected send(): void {
    if (!this.canSend()) return;
    this.sending.set(true);
    this.error.set(null);
    this.api.submit(this.report().trim()).subscribe({
      next: (ticket) => {
        this.tickets.update((tickets) => [ticket, ...tickets]);
        this.report.set('');
        this.sending.set(false);
      },
      error: (failure: HttpErrorResponse) => {
        this.error.set(failure.status === 400 ? 'errorReport' : 'errorServer');
        this.sending.set(false);
      },
    });
  }

  protected validate(ticket: Ticket): void {
    this.decide(ticket, { action: 'VALIDATE' });
  }

  protected reject(ticket: Ticket): void {
    this.decide(ticket, { action: 'REJECT' });
  }

  protected openCorrection(ticket: Ticket): void {
    this.draftCategory.set(ticket.category);
    this.draftUrgency.set(ticket.urgency);
    this.draftUnit.set(ticket.unit);
    this.editingId.set(ticket.id);
  }

  protected closeCorrection(): void {
    this.editingId.set(null);
  }

  protected onDraftCategory(event: Event): void {
    this.draftCategory.set((event.target as HTMLSelectElement).value as Category);
  }

  protected onDraftUrgency(event: Event): void {
    this.draftUrgency.set((event.target as HTMLSelectElement).value as Urgency);
  }

  protected onDraftUnit(event: Event): void {
    this.draftUnit.set((event.target as HTMLInputElement).value);
  }

  /** R9: only the fields the manager actually changed are sent. */
  protected confirmCorrection(ticket: Ticket): void {
    const decision: Decision = { action: 'VALIDATE' };
    if (this.draftCategory() !== ticket.category) decision.category = this.draftCategory();
    if (this.draftUrgency() !== ticket.urgency) decision.urgency = this.draftUrgency();
    const unit = this.draftUnit().trim();
    if (unit !== ticket.unit) decision.unit = unit;
    this.decide(ticket, decision);
  }

  private decide(ticket: Ticket, decision: Decision): void {
    this.busyTicketId.set(ticket.id);
    this.error.set(null);
    this.api.decide(ticket.id, decision).subscribe({
      next: (decided) => {
        this.tickets.update((tickets) => tickets.map((each) => (each.id === decided.id ? decided : each)));
        this.editingId.set(null);
        this.busyTicketId.set(null);
      },
      error: (failure: HttpErrorResponse) => {
        this.busyTicketId.set(null);
        if (failure.status === 409) {
          // R8: someone else decided first. Say so and show the real state.
          this.error.set('errorAlreadyDecided');
          this.editingId.set(null);
          this.load();
        } else {
          this.error.set('errorServer');
        }
      },
    });
  }

  private load(): void {
    this.api.list().subscribe({
      next: (tickets) => this.tickets.set(tickets),
      error: () => this.error.set('errorServer'),
    });
  }
}
