#!/bin/sh
set -e

CERTS_PATH=/etc/nginx/certs/
CERT="$CERTS_PATH"cert.pem
KEY="$CERTS_PATH"key.pem

mkdir -p "$CERTS_PATH"

# Check if cert exists and is still valid
if [ -f "$CERT" ]; then
  if openssl x509 -checkend 0 -noout -in "$CERT"; then
    # Valid, continue to nginx
    exec nginx -g "daemon off;"
  else
    echo "Cert expired, regenerating..."
  fi
else
  echo "No cert found, generating..."
fi

openssl req -x509 \
  -newkey rsa:2048 \
  -nodes \
  -days 365 \
  -keyout "$KEY" \
  -out "$CERT" \
  -subj "/CN=localhost" \
  -addext "subjectAltName=DNS:localhost,IP:127.0.0.1"

echo "Cert ready"

exec nginx -g "daemon off;"