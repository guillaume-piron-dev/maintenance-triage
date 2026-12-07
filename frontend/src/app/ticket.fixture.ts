import { Ticket } from './triage';

/** A proposed ticket as the API returns it, for the tests. */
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
