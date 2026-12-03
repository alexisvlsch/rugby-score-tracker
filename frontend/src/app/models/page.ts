/** Paginated answer of the API (PageResponse in Spring). */
export interface Page<T> {
  content: T[];
  page: number;
  limit: number;
  totalElements: number;
  totalPages: number;
}
