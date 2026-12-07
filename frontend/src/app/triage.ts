/** The vocabulary of the API (specification, sections 4 to 6). Mirrors the Java enums. */

export const CATEGORIES = ['PLUMBING', 'ELECTRICITY', 'HVAC', 'LOCKS', 'FURNITURE', 'CLEANLINESS', 'OTHER'] as const;
export const URGENCIES = ['HIGH', 'NORMAL', 'LOW'] as const;
export const STATUSES = ['PROPOSED', 'VALIDATED', 'REJECTED'] as const;

export type Category = (typeof CATEGORIES)[number];
export type Urgency = (typeof URGENCIES)[number];
export type Status = (typeof STATUSES)[number];
export type ReportLanguage = 'FR' | 'ES';

export interface Ticket {
  id: number;
  reportText: string;
  /** Null when the language could not be detected (R7). */
  language: ReportLanguage | null;
  category: Category;
  urgency: Urgency;
  unit: string;
  summaryFr: string;
  summaryEs: string;
  status: Status;
  needsReview: boolean;
  incomplete: boolean;
  /** What the agent proposed, before any correction by the manager (R9). */
  proposed: { category: Category; urgency: Urgency; unit: string };
  createdAt: string;
  decidedAt: string | null;
}

/** R9: corrections are optional and only sent when the manager changed something. */
export interface Decision {
  action: 'VALIDATE' | 'REJECT';
  category?: Category;
  urgency?: Urgency;
  unit?: string;
}
