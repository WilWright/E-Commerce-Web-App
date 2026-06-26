import express from 'express';

import Routes from './routes.js';
import homeController from '../controllers/homeController.js';
//import projectRoutes from './projects.js';

const router = express.Router();

router.get(Routes.HOME, homeController.getHome);
//router.use('/projects', projectRoutes);

export default router;