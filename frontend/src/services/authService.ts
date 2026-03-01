import axios from '../lib/axios';

export interface LoginRequest {
  username: string;
  password: string;
  userType?: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  firstName?: string;
  lastName?: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  username: string;
  email: string;
  userType: string;
}

export const authService = {
  async login(data: LoginRequest): Promise<AuthResponse> {
    const response = await axios.post<AuthResponse>('/v1/auth/login', data);
    return response.data;
  },

  async register(data: RegisterRequest): Promise<AuthResponse> {
    const response = await axios.post<AuthResponse>('/v1/auth/register', data);
    return response.data;
  },

  async logout(): Promise<void> {
    await axios.post('/v1/auth/logout');
  },

  async refresh(): Promise<AuthResponse> {
    const response = await axios.post<AuthResponse>('/v1/auth/refresh');
    return response.data;
  },
};
