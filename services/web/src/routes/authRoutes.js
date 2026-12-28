import express from 'express';

import authController from '../controllers/authController.js';

import validate from '../middleware/validation/validation.js';
import authSchema from '../middleware/validation/schemas/auth.js';
import authenticateJwtOrLogin from '../middleware/authenticateJwt.js';

const Routes = Object.freeze({
  API_DOC_SPEC        : '/doc-spec',
  API_SERVICE_DOC_SPEC: '/service/doc-spec',

  REFRESH               : '/refresh',
  LOGIN                 : '/login',
  LOGOUT                : '/logout',
  REGISTER              : '/register',
  REGISTER_OWNER        : '/register-owner',
  SEND_USER_VERIFICATION: '/send-user-verification',
  CHANGE_USER_EMAIL     : '/change-user-email',
  CHANGE_USER_PASSWORD  : '/change-user-password',
  VERIFY_USER           : '/verify-user',
  SET_USER_ROLE         : '/set-user-role'
});

export const router = express.Router();

// TODO: Fill out docs for auth routes
const apiDoc = {
  openapi: '3.0.0',
  info: {
    title: 'Auth'
  },
  paths: {
    '/auth': {
      get: {
        tags: ['auth'], 
        summary: 'Placeholder Auth',
        responses: {
          200: {
            description: 'Success'
          }
        }
      }
    }
  }
};

router.get(Routes.API_DOC_SPEC, (_req, res) => res.send(apiDoc));

router.get(Routes.API_SERVICE_DOC_SPEC,
  authController.getApiDoc
);

router.post(Routes.REFRESH,
  authController.refresh
);

router.post(Routes.LOGIN,
  validate(authSchema.login),
  authController.login
);

router.post(Routes.LOGOUT,
  authController.logout
);

router.post(Routes.REGISTER,
  validate(authSchema.register),
  authController.register
);

router.post(Routes.REGISTER_OWNER,
  validate(authSchema.registerOwner),
  authController.registerOwner
);

router.post(Routes.SEND_USER_VERIFICATION,
  authenticateJwtOrLogin(),
  authController.sendUserVerification
);

router.post(Routes.CHANGE_USER_EMAIL,
  authenticateJwtOrLogin(),
  authController.changeUserEmail
);

router.post(Routes.CHANGE_USER_PASSWORD,
  authenticateJwtOrLogin(),
  authController.changeUserPassword
);

router.post(Routes.VERIFY_USER,
  authController.verifyUser
);

router.post(Routes.SET_USER_ROLE,
  validate(authSchema.setUserRole),
  authenticateJwtOrLogin(),
  authController.setUserRole
);

export default Routes;