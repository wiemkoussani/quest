export interface CustomerResponse<T> {
  data: T;
  message: string;
  status: number;
  timestamp: number[];
}
