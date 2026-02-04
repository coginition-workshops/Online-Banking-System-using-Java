-- PostgreSQL initialization script for Online Banking System
-- This script runs when the PostgreSQL container is first created

-- Create the uuid-ossp extension for UUID generation
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Grant necessary permissions
GRANT ALL PRIVILEGES ON DATABASE online_banking TO banking_user;
