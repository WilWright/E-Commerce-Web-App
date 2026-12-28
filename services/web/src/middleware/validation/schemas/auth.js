import z from 'zod';
import { UserRole } from '../../../services/authService.js';

const login = z.object({
  email: z.email(),
  password: z.string().min(1)
});

const register = z.object({
  email: z.email(),
  password: z.string().min(12).max(20)
});

const registerOwner = z.object({
  email: z.email(),
  password: z.string().min(12).max(20),
  secretKey: z.string().min(1)
});

const setUserRole = z.object({
  userId: z.uuid(),
  role: z.enum(Object.values(UserRole))
});

export default {
  login,
  register,
  registerOwner,
  setUserRole
};