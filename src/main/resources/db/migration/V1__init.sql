CREATE TABLE IF NOT EXISTS applicant (
  id             UUID PRIMARY KEY,
  rut            VARCHAR(12) NOT NULL UNIQUE,
  first_name     VARCHAR(100) NOT NULL,
  last_name      VARCHAR(100) NOT NULL,
  monthly_income NUMERIC(12,2) NOT NULL,
  created_at     TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS consent (
  id           UUID PRIMARY KEY,
  applicant_id UUID NOT NULL REFERENCES applicant(id),
  granted_at   TIMESTAMP NOT NULL,
  expires_at   TIMESTAMP NOT NULL,
  scope        VARCHAR(100) NOT NULL,
  created_at   TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS credit_check (
  id              UUID PRIMARY KEY,
  applicant_id    UUID NOT NULL REFERENCES applicant(id),
  consent_id      UUID NOT NULL REFERENCES consent(id),
  score           INTEGER NOT NULL,
  band            VARCHAR(20) NOT NULL,
  decision        VARCHAR(20) NOT NULL,
  reason_codes    TEXT,
  provider_ref    VARCHAR(100),
  created_at      TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS audit_log (
  id          BIGSERIAL PRIMARY KEY,
  event_time  TIMESTAMP NOT NULL DEFAULT now(),
  actor       VARCHAR(50) NOT NULL,
  action      VARCHAR(50) NOT NULL,
  entity      VARCHAR(50) NOT NULL,
  entity_id   VARCHAR(60),
  details     JSONB
);


