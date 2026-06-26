const error = (value, errorType, validExample) => {
  return {
    error: new Error(`Invalid ${errorType} value: ${value}, valid values are: ${validExample}}`)
  };
};

export function validateBool(value) {
  if (value === true || value === 'true') {
    return true;
  }

  if (value === false || value === 'false') {
    return false;
  }

  return error(value, 'bool', `${true}, "true", ${false}, "false"`);
}

export function validateInt(value, min = Number.MIN_SAFE_INTEGER, max = Number.MAX_SAFE_INTEGER) {
  const n = Number(value);
  if (!Number.isInteger(n) || n < min || n > max) {
    return error(value, 'int', `${min} <= value <= ${max}`);
  }

  return n;
}

export function validateString(value, canBeEmpty = false) {
  if (canBeEmpty) {
    return value ?? error(value, 'string', 'string');
  }

  return value || error(value, 'string', 'non-empty string');
}