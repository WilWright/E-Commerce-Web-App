import StatusCode from '../http/statusCodes.js';

const getHome = (req, res) => {
  res.status(StatusCode.OK).send('Get Home Placeholder');
};

const getLogin = (req, res) => {
  res.status(StatusCode.OK).send('Get Login Placeholder');
};

export default {
  getHome,
  getLogin
};