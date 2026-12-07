import { CATEGORIES, STATUSES, URGENCIES } from './triage';
import { LABELS, UiLanguage } from './labels';

/** The screen must say everything in French and in Spanish (specification, section 7). */
describe('labels', () => {
  const languages: UiLanguage[] = ['fr', 'es'];

  it('has the same keys in French and in Spanish', () => {
    expect(Object.keys(LABELS.es.ui).sort()).toEqual(Object.keys(LABELS.fr.ui).sort());
  });

  it('has no empty text', () => {
    for (const language of languages) {
      for (const [key, text] of Object.entries(LABELS[language].ui)) {
        expect(text.trim(), `${language}.${key}`).not.toBe('');
      }
    }
  });

  it('names every category, urgency and status in both languages', () => {
    for (const language of languages) {
      for (const value of CATEGORIES) expect(LABELS[language].category[value]).toBeTruthy();
      for (const value of URGENCIES) expect(LABELS[language].urgency[value]).toBeTruthy();
      for (const value of STATUSES) expect(LABELS[language].status[value]).toBeTruthy();
    }
  });
});
