import axios, { AxiosError, type AxiosInstance } from 'axios';
import i18n from '../i18n';
import { ENV } from '../config/env';
import { APP_CONSTANTS } from '../constants/appConstants';
import { HTTP_HEADERS } from '../constants/apiEndpoints';
import type { ApiErrorBody } from '../models/meta';
import { ApiError, NETWORK_ERROR_CODE } from './ApiError';

/** Shared HTTP client: base URL, language header, error mapping. Every api class extends it. */
export abstract class BaseApi {
  protected readonly http: AxiosInstance;

  protected constructor() {
    this.http = axios.create({ baseURL: ENV.API_BASE_URL, timeout: APP_CONSTANTS.REQUEST_TIMEOUT_MS });
    this.http.interceptors.request.use((config) => {
      config.headers.set(HTTP_HEADERS.ACCEPT_LANGUAGE, i18n.language);
      return config;
    });
    this.http.interceptors.response.use((response) => response, (error) => Promise.reject(toApiError(error)));
  }

  protected async get<T>(url: string): Promise<T> {
    return (await this.http.get<T>(url)).data;
  }

  protected async post<T>(url: string, body?: unknown): Promise<T> {
    return (await this.http.post<T>(url, body)).data;
  }

  protected async remove(url: string): Promise<void> {
    await this.http.delete(url);
  }
}

function toApiError(error: AxiosError<ApiErrorBody>): ApiError {
  if (error.response?.data?.code) {
    return new ApiError(error.response.data);
  }
  return new ApiError({ code: NETWORK_ERROR_CODE });
}
