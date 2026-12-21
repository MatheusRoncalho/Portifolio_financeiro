export interface UsuarioResponse {
  id: number;
  nome: string;
  email: string;
}

export interface AuthResponse {
  token: string;
  tipo: 'Bearer';
  expiraEm: string;
  usuario: UsuarioResponse;
}

export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors: { field: string; message: string }[];
}
