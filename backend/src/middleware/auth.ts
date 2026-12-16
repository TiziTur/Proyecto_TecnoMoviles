// auth.ts — Controla que cada pedido venga con un token válido.
import { Request, Response, NextFunction } from 'express';
import jwt from 'jsonwebtoken';

// Pedido que ya pasó el control: sabe qué usuario lo hizo.
export interface AuthRequest extends Request {
  userId?: number;
}

// Crea el token que la app guarda al iniciar sesión. Dura 30 días.
export function createToken(userId: number): string {
  return jwt.sign({ userId }, process.env.JWT_SECRET!, { expiresIn: '30d' });
}

// Lee el token del header "Authorization: Bearer <token>" y guarda el id del usuario.
export function authMiddleware(req: AuthRequest, res: Response, next: NextFunction): void {
  const token = req.headers.authorization?.replace('Bearer ', '');
  if (!token) {
    res.status(401).json({ error: 'Token requerido' });
    return;
  }

  try {
    const payload = jwt.verify(token, process.env.JWT_SECRET!) as { userId: number };
    req.userId = Number(payload.userId);
    next();
  } catch {
    res.status(401).json({ error: 'Token inválido o expirado' });
  }
}

// Igual que el anterior, pero deja pasar aunque no haya token.
// Lo usan los precios de referencia, que son públicos: así la alerta diaria funciona con la app cerrada.
export function optionalAuth(req: AuthRequest, res: Response, next: NextFunction): void {
  const token = req.headers.authorization?.replace('Bearer', '').trim();
  if (token) authMiddleware(req, res, next);
  else next();
}
