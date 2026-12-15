import type { ApiErrorBody } from '../models/meta';

export const UNKNOWN_ERROR_CODE = 'UNKNOWN';
export const NETWORK_ERROR_CODE = 'NETWORK';

/** Error thrown by every api class. message is already translated by the backend when available. */
export class ApiError extends Error {
  readonly code: string;
  readonly details: string[];

  constructor(body: Partial<ApiErrorBody>) {
    super(body.message ?? body.code ?? UNKNOWN_ERROR_CODE);
    this.code = body.code ?? UNKNOWN_ERROR_CODE;
    this.details = body.details ?? [];
  }
}
