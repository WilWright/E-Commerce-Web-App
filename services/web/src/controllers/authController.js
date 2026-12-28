import { getEpochSeconds } from 'shared_modules/utils/time.js';

import { setErrorResponse } from '../server.js';

import StatusCode from '../http/statusCodes.js';
import { createCookieConfig, getCookieData, setCookie, clearCookie } from '../http/cookies.js';

import authService from '../services/authService.js';

const apiRoute = '/api';
export const Cookies = Object.freeze({
  ACCESS_TOKEN : createCookieConfig('access_token' , { path: apiRoute }),
  REFRESH_TOKEN: createCookieConfig('refresh_token', { path: apiRoute }),
  SESSION_ID   : createCookieConfig('session_id'   , { path: apiRoute })
});

let cachedApiDoc;
const getApiDoc = async (_req, res) => {
  try {
    if (!cachedApiDoc) {
      cachedApiDoc = await authService.getApiDoc();
      cachedApiDoc.info.title = 'Auth Service';
      delete cachedApiDoc.servers;
    }

    res.status(StatusCode.OK).send(cachedApiDoc);
  } catch (err) {
    setErrorResponse(res, StatusCode.BAD_REQUEST, err);
  }
}

const refresh = async (req, res) => {
  const refreshToken = getCookieData(req, Cookies.REFRESH_TOKEN);
  clearAccessAndRefreshTokenCookies(res);
  
  try {
    const refreshRes = await authService.refresh(
      refreshToken
    );

    setAccessTokenCookie (res, refreshRes.accessToken , refreshRes.accessExpiresAtEpochSeconds);
    setRefreshTokenCookie(res, refreshRes.refreshToken, refreshRes.refreshExpiresAtEpochSeconds);

    res.status(StatusCode.OK).send(refreshRes);
  } catch (err) {
    setErrorResponse(res, StatusCode.BAD_REQUEST, err);
  }
}

const login = async (req, res) => {
  const { email, password } = req.body;
  try {
    const loginRes = await authService.login(
      email,
      password
    );

    setAccessTokenCookie (res, loginRes.accessToken , loginRes.accessExpiresAtEpochSeconds);
    setRefreshTokenCookie(res, loginRes.refreshToken, loginRes.refreshExpiresAtEpochSeconds);

    res.status(StatusCode.OK).send(loginRes);
  } catch (err) {
    setErrorResponse(res, StatusCode.BAD_REQUEST, err);
  }
};

const register = async (req, res) => {
  const { email, password } = req.body;
  try {
    const registerRes = await authService.register(
      email,
      password
    );

    res.status(StatusCode.OK).send(registerRes);
  } catch (err) {
    setErrorResponse(res, StatusCode.BAD_REQUEST, err);
  }
};

const registerOwner = async (req, res) => {
  const { email, password, secretKey } = req.body;
  try {
    const registerOwnerRes = await authService.register(
      email,
      password,
      secretKey
    );

    res.status(StatusCode.OK).send(registerOwnerRes);
  } catch (err) {
    setErrorResponse(res, StatusCode.BAD_REQUEST, err);
  }
};

const verifyUser = async (req, res) => {
  const { code, token } = req.query;
  try {
    const verifyUserRes = await authService.verifyUser(
      code  ?? null,
      token ?? null
    );

    res.status(StatusCode.OK).send(verifyUserRes);
  } catch (err) {
    setErrorResponse(res, StatusCode.BAD_REQUEST, err);
  }
};

const logout = async (req, res) => {
  try {
    const logoutRes = await authService.logout(
      getAuthorizationHeaderConfig(req)
    );
    
    clearAccessAndRefreshTokenCookies(res);
    res.status(StatusCode.OK).send(logoutRes);
  } catch (err) {
    clearAccessAndRefreshTokenCookies(res);
    setErrorResponse(res, StatusCode.BAD_REQUEST, err);
  }
};

const sendUserVerification = async (req, res) => {
  try {
    const sendUserVerificationRes = await authService.sendUserVerification(
      getAuthorizationHeaderConfig(req)
    );
    
    res.status(StatusCode.OK).send(sendUserVerificationRes);
  } catch (err) {
    setErrorResponse(res, StatusCode.BAD_REQUEST, err);
  }
};

const changeUserEmail = async (req, res) => {
  const { newEmail } = req.body;
  try {
    const changeUserEmailRes = await authService.changeUserEmail(
      newEmail,
      getAuthorizationHeaderConfig(req)
    );
    
    res.status(StatusCode.OK).send(changeUserEmailRes);
  } catch (err) {
    setErrorResponse(res, StatusCode.BAD_REQUEST, err);
  }
};

const changeUserPassword = async (req, res) => {
  const { oldPassword, newPassword } = req.body;
  try {
    const changeUserPasswordRes = await authService.changeUserPassword(
      oldPassword,
      newPassword,
      getAuthorizationHeaderConfig(req)
    );
    
    res.status(StatusCode.OK).send(changeUserPasswordRes);
  } catch (err) {
    setErrorResponse(res, StatusCode.BAD_REQUEST, err);
  }
};

const setUserRole = async (req, res) => {
  const { userId, role } = req.query;
  try {
    const setUserRoleRes = await authService.setUserRole(
      userId,
      role,
      getAuthorizationHeaderConfig(req)
    );
    
    res.status(StatusCode.OK).send(setUserRoleRes);
  } catch (err) {
    setErrorResponse(res, StatusCode.BAD_REQUEST, err);
  }
};

function getAuthorizationHeaderConfig(req) {
  const accessToken = getCookieData(req, Cookies.ACCESS_TOKEN);
  if (!accessToken) {
    return null;
  }

  return {
    headers: {
      Authorization: 'Bearer ' + accessToken
    }
  }
}

export function setAccessTokenCookie(res, token, expiresAtEpochSeconds) {
  let c = Cookies.ACCESS_TOKEN;

  let maxAge = (expiresAtEpochSeconds - getEpochSeconds(Date.now())) * 1000;
  maxAge = Math.max(maxAge, 0);
  c.config.maxAge = maxAge;

  setCookie(res, c, token);
}

export function setRefreshTokenCookie(res, token, expiresAtEpochSeconds) {
  let c = Cookies.REFRESH_TOKEN;

  let maxAge = (expiresAtEpochSeconds - getEpochSeconds(Date.now())) * 1000;
  maxAge = Math.max(maxAge, 0);
  c.config.maxAge = maxAge;

  setCookie(res, c, token);
}

export function clearAccessAndRefreshTokenCookies(res) {
    clearCookie(res, Cookies.ACCESS_TOKEN);
    clearCookie(res, Cookies.REFRESH_TOKEN);
}

export default {
  getApiDoc,
  refresh,
  login,
  logout,
  register,
  registerOwner,
  sendUserVerification,
  changeUserEmail,
  changeUserPassword,
  verifyUser,
  setUserRole
};