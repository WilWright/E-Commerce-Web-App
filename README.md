WIP e-commerce web app, using a Node.js with Express backend + PostgreSQL database, with deployment through Docker.
Not ready for use yet, but you can view all in progress code. Core e-eommerce functionality pending.

Features:
 - Lightweight authentication microservice using Java Spring Boot/Security
   - Uses JWT and a shared private key for session authentication and refresh
   - Login with email and password, email verification and Gmail OAuth2 pending
 - Nginx reverse-proxy for handling service routing and https
 - Basic Node app for main web service, where core functionality will live
 - Custom color-coded logger with formatted meta data and stack trace options
 - Useful dev tools and professional structure
   - Clear environment separation and security
   - Query generator based on existing sql files for easy reference in code
   - Docker configurations for different environments compacted into simple commands for quick deployment
