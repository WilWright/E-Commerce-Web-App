import axios from 'axios';

const u = process.env.AUTH_SERVICE_URL;

const apiVersion = '/v1';
const api = u + apiVersion;

const user  = api + '/user';
const owner = api + '/owner';

const Routes = Object.freeze({
  API_DOC: u + '/v3/api-docs',

  REFRESH       : api + '/refresh',
  LOGIN         : api + '/login',
  REGISTER      : api + '/register',
  REGISTER_OWNER: api + '/register-owner',
  VERIFY_USER   : api + '/verify-user',
  
  User: Object.freeze({
    LOGOUT           : user + '/logout',
    SEND_VERIFICATION: user + '/send-verification',
    CHANGE_EMAIL     : user + '/change-email',
    CHANGE_PASSWORD  : user + '/change-password'
  }),

  Owner: Object.freeze({
    SET_USER_ROLE: owner + '/set-user-role'
  })
});

const UserRoleId = Object.freeze({
  USER : 'USER',
  ADMIN: 'ADMIN',
  OWNER: 'OWNER'
});

export const UserRole = Object.freeze({
  USER : Object.freeze({ id: UserRoleId.USER , order: 0 }),
  ADMIN: Object.freeze({ id: UserRoleId.ADMIN, order: 1 }),
  OWNER: Object.freeze({ id: UserRoleId.OWNER, order: 2 }),
}); 

async function getApiDoc() {
  try {
    const res = await axios.get(Routes.API_DOC);
    return res.data;
  } catch (err) {
    throw new Error(err.response.data);
  }
}

async function refresh(refreshToken) {
  try {
    const res = await axios.post(Routes.REFRESH, {
      refreshToken: refreshToken
    });

    return res.data;
  } catch (err) {
    throw new Error(err.response.data);
  }
}

async function login(email, password, revokePreviousSessionId = null) {
  try {
    const res = await axios.post(Routes.LOGIN, {
      email   : email,
      password: password,
      revokePreviousSessionId: revokePreviousSessionId
    });

    return res.data;
  } catch (err) {
    throw new Error(err.response.data);
  }
};

async function register(email, password) {
  try {
    const res = await axios.post(Routes.REGISTER, {
      email   : email,
      password: password
    });

    return res.data;
  } catch (err) {
    throw new Error(err.response.data);
  }
}

async function registerOwner(email, password, secretKey) {
  try {
    const res = await axios.post(Routes.REGISTER_OWNER, {
      email    : email,
      password : password,
      secretKey: secretKey
    });

    return res.data;
  } catch (err) {
    throw new Error(err.response.data);
  }
}

async function verifyUser(code, token) {
  try {
    const res = await axios.post(Routes.VERIFY_USER, {
      code : code,
      token: token
    });

    return res.data;
  } catch (err) {
    throw new Error(err.response.data);
  }
}

async function logout(authHeaderConfig) {
  try {
    const res = await axios.post(
      Routes.User.LOGOUT,
      null,
      authHeaderConfig
    );
    
    return res.data;
  } catch (err) {
    throw new Error(err.response.data);
  }
}

async function sendUserVerification(authHeaderConfig) {
  try {
    const res = await axios.post(
      Routes.User.SEND_VERIFICATION,
      null,
      authHeaderConfig
    );
    
    return res.data;
  } catch (err) {
    throw new Error(err.response.data);
  }
}

async function changeUserEmail(newEmail, authHeaderConfig) {
  try {
    const res = await axios.post(
      Routes.User.CHANGE_EMAIL, {
        newEmail: newEmail
      },
      authHeaderConfig
    );
    
    return res.data;
  } catch (err) {
    throw new Error(err.response.data);
  }
}

async function changeUserPassword(oldPassword, newPassword, authHeaderConfig) {
  try {
    const res = await axios.post(
      Routes.User.CHANGE_PASSWORD, {
        oldPassword: oldPassword,
        newPassword: newPassword
      },
      authHeaderConfig
    );
    
    return res.data;
  } catch (err) {
    throw new Error(err.response.data);
  }
}

async function setUserRole(userId, role, headers) {
  const validRole = Object.values(UserRole).find(ur => ur.id === role);
  if (!validRole) {
    throw new Error(`Invalid user role ${role}, must match [${Object.values(UserRoleId)}]`);
  }

  try {
    const res = await axios.post(Routes.Owner.SET_USER_ROLE, {
      userId: userId,
      role  : role
    }, headers);
    
    return res.data;
  } catch (err) {
    throw new Error(err.response.data);
  }
}

export default {
  getApiDoc,
  refresh,
  login,
  register,
  registerOwner,
  verifyUser,
  logout,
  sendUserVerification,
  changeUserEmail,
  changeUserPassword,
  setUserRole
};