import { ApiError } from '../../shared/models/api.models';

export function apiErrorFrom(error: unknown): ApiError | null {
  if (typeof error !== 'object' || error === null) return null;
  const corpo = error as { error?: unknown };
  if (!('error' in corpo)) return null;
  return corpo.error as ApiError;
}
