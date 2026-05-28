export interface AdminLoginRequest {
  loginIdentifier: string;
  password: string;
}

export interface AdminInfo {
  userId: number | null;
  username: string;
}

export interface AdminLoginResponse {
  token: string;
  adminInfo: AdminInfo;
}

export interface LoginForm {
  account: string;
  password: string;
}

export interface LoginResult {
  success: boolean;
  msg?: string;
}
