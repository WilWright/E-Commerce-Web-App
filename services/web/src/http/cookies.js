import logger from 'shared_modules/logger.js';

export function createCookieConfig(name, config = {}) {
  const {
    httpOnly = true,
    secure = true,
    sameSite = 'lax',
    path = '/',
    maxAge = 0
  } = config;

  return {
    name,
    config: {
      httpOnly,
      secure,
      sameSite,
      path,
      maxAge
    }
  }
}

export function getCookieData(req, cookie) {
  return req.cookies[cookie.name];
}

export function setCookie(res, cookie, data) {
  res.cookie(cookie.name, data, cookie.config)
  
  cookie.data = data;
  logger.debug('Set Cookie', cookie);
}

export function clearCookie(res, cookie) {
  res.clearCookie(cookie.name, { path: cookie.config.path });
  logger.debug('Cleared Cookie', cookie.name);
}