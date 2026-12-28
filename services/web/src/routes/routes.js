import packageJson from '../../../../package.json' with { type: "json" };

import express from 'express';
import swaggerUI from 'swagger-ui-express';

import homeController from '../controllers/homeController.js';
import authController from '../controllers/authController.js';

import AuthRoutes from './authRoutes.js';
import authenticateJwtOrLogin from '../middleware/authenticateJwt.js';

const authEmail = '/auth-email'

const api = '/api';

const Routes = Object.freeze({
  GET_HOME: '/',

  GET_LOGIN: '/login',

  AuthEmail: Object.freeze({
    VERIFY_USER: authEmail + '/verify-user'
  }),

  API: api,
  Api: Object.freeze({
    API_DOC     : api + '/doc',
    API_DOC_SPEC: api + '/doc-spec',

    AUTH: api + '/auth'
  })
});

export const router = express.Router();

// TODO: Fill out docs for home routes
const apiDoc = {
  openapi: '3.0.0',
  info: {
    title: packageJson.name,
    version: packageJson.version
  },
  paths: {
    '/': {
      get: {
        tags: ['home'], 
        summary: 'Placeholder Home',
        responses: {
          200: {
            description: 'Success'
          }
        }
      }
    }
  }
};

router.use(Routes.Api.API_DOC, swaggerUI.serve,
  swaggerUI.setup(null, {
    explorer: true,
    swaggerOptions: {
      urls: [
        {
          name: 'Home',
          url : Routes.Api.API_DOC_SPEC
        },
        {
          name: 'Auth',
          url : Routes.Api.AUTH + AuthRoutes.API_DOC_SPEC
        },
        {
          name: 'Auth Service',
          url : Routes.Api.AUTH + AuthRoutes.API_SERVICE_DOC_SPEC
        }
      ],
      supportedSubmitMethods: []
    }
  })
);

router.get(Routes.Api.API_DOC_SPEC, (_req, res) => res.send(apiDoc));

router.get(Routes.GET_HOME,
  homeController.getHome
);

// TODO: Replace with frontend login, then replace JWT redirect with 401 error
router.get(Routes.GET_LOGIN,
  homeController.getLogin
);

router.post(Routes.AuthEmail.VERIFY_USER, authController.verifyUser);

router.get('/api/testjwt', authenticateJwtOrLogin(), (_req, res) => res.send('JWT'))

export default Routes;