import StatusCode from '../../http/statusCodes.js';

function validate(schema) {
  return (req, res, next) => {
    const result = schema.safeParse(req.body);

    if (!result.success) {
      return res.status(StatusCode.BAD_REQUEST).json({
        errors: result.error.issues
      });
    }

    req.body = result.data;
    next();
  };
}

export default validate;