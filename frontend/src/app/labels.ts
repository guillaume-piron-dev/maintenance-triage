import { Category, Status, Urgency } from './triage';

export type UiLanguage = 'fr' | 'es';

const fr = {
  title: 'Signalements de maintenance',
  subtitle: 'Un agent IA propose, un responsable décide.',
  newReport: 'Nouveau signalement',
  reportLabel: 'Décrivez le problème',
  reportPlaceholder: 'Ex. : la ducha de la 12 pierde agua',
  reportHint: 'Entre 5 et 500 caractères, en français ou en espagnol.',
  send: 'Envoyer',
  sending: 'Envoi…',
  tickets: 'Tickets',
  filterAll: 'Tous',
  filterPROPOSED: 'Proposés',
  filterVALIDATED: 'Validés',
  filterREJECTED: 'Rejetés',
  category: 'Catégorie',
  urgency: 'Urgence',
  unit: 'Logement',
  noUnit: 'non indiqué',
  needsReview: 'À vérifier',
  incomplete: 'À compléter',
  original: 'Texte d’origine',
  validate: 'Valider',
  correct: 'Corriger',
  reject: 'Rejeter',
  confirmCorrection: 'Valider avec ces corrections',
  cancel: 'Annuler',
  proposedByAgent: 'Proposition de l’agent\u00a0:',
  empty: 'Aucun ticket.',
  errorReport: 'Le signalement n’a pas été accepté : il doit faire entre 5 et 500 caractères.',
  errorAlreadyDecided: 'Ce ticket a déjà été traité. La liste a été mise à jour.',
  errorServer: 'Le serveur ne répond pas. Réessayez dans un instant.',
  language: 'Langue',
};

const es: typeof fr = {
  title: 'Incidencias de mantenimiento',
  subtitle: 'Un agente de IA propone, un responsable decide.',
  newReport: 'Nueva incidencia',
  reportLabel: 'Describa el problema',
  reportPlaceholder: 'Ej.: clim en panne au mobil-home 7',
  reportHint: 'Entre 5 y 500 caracteres, en francés o en español.',
  send: 'Enviar',
  sending: 'Enviando…',
  tickets: 'Tickets',
  filterAll: 'Todos',
  filterPROPOSED: 'Propuestos',
  filterVALIDATED: 'Validados',
  filterREJECTED: 'Rechazados',
  category: 'Categoría',
  urgency: 'Urgencia',
  unit: 'Alojamiento',
  noUnit: 'sin indicar',
  needsReview: 'Por revisar',
  incomplete: 'Por completar',
  original: 'Texto original',
  validate: 'Validar',
  correct: 'Corregir',
  reject: 'Rechazar',
  confirmCorrection: 'Validar con estas correcciones',
  cancel: 'Cancelar',
  proposedByAgent: 'Propuesta del agente:',
  empty: 'Ningún ticket.',
  errorReport: 'La incidencia no se ha aceptado: debe tener entre 5 y 500 caracteres.',
  errorAlreadyDecided: 'Este ticket ya se ha tratado. La lista se ha actualizado.',
  errorServer: 'El servidor no responde. Inténtelo de nuevo en un momento.',
  language: 'Idioma',
};

export type UiKey = keyof typeof fr;

interface Labels {
  ui: Record<UiKey, string>;
  category: Record<Category, string>;
  urgency: Record<Urgency, string>;
  status: Record<Status, string>;
}

export const LABELS: Record<UiLanguage, Labels> = {
  fr: {
    ui: fr,
    category: {
      PLUMBING: 'Plomberie',
      ELECTRICITY: 'Électricité',
      HVAC: 'Climatisation et chauffage',
      LOCKS: 'Serrurerie',
      FURNITURE: 'Mobilier',
      CLEANLINESS: 'Propreté',
      OTHER: 'Autre',
    },
    urgency: { HIGH: 'Haute', NORMAL: 'Normale', LOW: 'Basse' },
    status: { PROPOSED: 'Proposé', VALIDATED: 'Validé', REJECTED: 'Rejeté' },
  },
  es: {
    ui: es,
    category: {
      PLUMBING: 'Fontanería',
      ELECTRICITY: 'Electricidad',
      HVAC: 'Climatización y calefacción',
      LOCKS: 'Cerrajería',
      FURNITURE: 'Mobiliario',
      CLEANLINESS: 'Limpieza',
      OTHER: 'Otro',
    },
    urgency: { HIGH: 'Alta', NORMAL: 'Normal', LOW: 'Baja' },
    status: { PROPOSED: 'Propuesto', VALIDATED: 'Validado', REJECTED: 'Rechazado' },
  },
};
