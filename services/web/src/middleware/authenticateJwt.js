import logger from 'shared_modules/logger.js';
import { getEpochSeconds } from 'shared_modules/utils/time.js';

import jwt from 'jsonwebtoken';

import config from '../config.js';

import Routes from '../routes/routes.js';
import StatusCode from '../http/statusCodes.js';

import { clearAccessAndRefreshTokenCookies, Cookies, setAccessTokenCookie, setRefreshTokenCookie } from '../controllers/authController.js';
import { getCookieData } from '../http/cookies.js';

import authService, { UserRole } from '../services/authService.js';

function authenticateJwtOrLogin(requireRole = UserRole.USER) {
  return async (req, res, next) => {
    const validRole = Object.values(UserRole).find(ur => ur.id === requireRole.id);
    if (!validRole) {
      logger.error(`Invalid User Role ${requireRole}, must match [${Object.values(UserRole)}]`);
    }

    const accessToken = getCookieData(req, Cookies.ACCESS_TOKEN);
    let user = getUserAccess(accessToken, requireRole);

    if (!user) {
      try {
        const refreshToken = getCookieData(req, Cookies.REFRESH_TOKEN);
        if (refreshToken) {
          clearAccessAndRefreshTokenCookies(res);
          
          const refreshRes = await authService.refresh(
            refreshToken
          );
  
          setAccessTokenCookie (res, refreshRes.accessToken , refreshRes.accessExpiresAtEpochSeconds);
          setRefreshTokenCookie(res, refreshRes.refreshToken, refreshRes.refreshExpiresAtEpochSeconds);
  
          user = getUserAccess(refreshRes.accessToken, requireRole);    
        }
      } catch (err) {
        logger.debug(err);
      }
    }

    if (!user) {
      res.redirect(Routes.GET_LOGIN);
      return;
    }

    if (user.error) {
      res.status(user.error.status).send(user.error.message);
      return;
    }
    
    req.user = user;

    next();
  };
}

function getUserAccess(accessToken, requireRole = UserRole.USER) {
  try {
    if (!accessToken) {
      return null;
    }
  
    const key = Buffer.from(config.jwtSecretKey, 'base64');
    const payload = jwt.verify(accessToken, key, {
      algorithms: ['HS256']
    });

    if (payload.exp < getEpochSeconds(Date.now())) {
      return null;
    }
  
    const payloadRole = Object.values(UserRole).find(ur => ur.id === payload.role);
    if (payloadRole.order < requireRole) {
      return {
        error: {
          status: StatusCode.FORBIDDEN,
          message: 'Insufficient role'
        }
      };
    }
  
    return {
      id  : payload.sub,
      role: payload.role
    };
  } catch (err) {
    logger.debug(err);
  }
}

export default authenticateJwtOrLogin;