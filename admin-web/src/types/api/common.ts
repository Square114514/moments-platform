/** 与后端 ApiResponse&lt;T&gt; 对齐 */
export interface ApiResponse<T = unknown> {
  code: number;
  msg: string;
  data: T;
}

export const API_CODE = {
  OK: 0,
  UNAUTHORIZED: 1002,
} as const;

export function isApiSuccess<T>(
  res: ApiResponse<T>,
): res is ApiResponse<T> & { code: typeof API_CODE.OK; data: T } {
  return res.code === API_CODE.OK;
}

export interface PageParams {
  page: number;
  size: number;
}
