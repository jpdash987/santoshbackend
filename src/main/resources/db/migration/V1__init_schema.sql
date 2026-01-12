-- Tenants: one per doctor (or group)
CREATE TABLE tenants (
                         id          CHAR(36) PRIMARY KEY,  -- UUID as string, generated in the app
                         name        VARCHAR(150) NOT NULL,
                         slug        VARCHAR(100) UNIQUE,
                         domain      VARCHAR(255) UNIQUE,
                         status      VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE', -- ACTIVE / INACTIVE
                         created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Users: doctors, patients, staff, admin
CREATE TABLE users (
                       id             CHAR(36) PRIMARY KEY,  -- UUID as string
                       tenant_id      CHAR(36),
                       role           VARCHAR(30)  NOT NULL, -- DOCTOR | PATIENT | STAFF | ADMIN

                       username       VARCHAR(120),
                       name           VARCHAR(150),
                       email          VARCHAR(150),
                       mobile         VARCHAR(30),

                       password_hash  TEXT,
                       is_verified    BOOLEAN,

    -- Patient / doctor demographic fields
                       gender         VARCHAR(10),
                       date_of_birth  DATE,
                       district       VARCHAR(100),
                       city           VARCHAR(100),
                       state          VARCHAR(100),

                       created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                       CONSTRAINT fk_users_tenant
                           FOREIGN KEY (tenant_id) REFERENCES tenants(id)
                               ON DELETE CASCADE
);

CREATE INDEX idx_users_tenant_role ON users(tenant_id, role);
CREATE INDEX idx_users_tenant_mobile ON users(tenant_id, mobile);

-- Locations (city / area, etc.)
CREATE TABLE locations (
                           id          CHAR(36) PRIMARY KEY,
                           tenant_id   CHAR(36),
                           name        VARCHAR(150) NOT NULL,
                           address     VARCHAR(255),
                           city        VARCHAR(100),
                           state       VARCHAR(100),
                           created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                           CONSTRAINT fk_locations_tenant
                               FOREIGN KEY (tenant_id) REFERENCES tenants(id)
                                   ON DELETE CASCADE
);

CREATE INDEX idx_locations_tenant ON locations(tenant_id);

-- Clinics (per location; you can also use just clinics without locations if you prefer)
CREATE TABLE clinics (
                         id           CHAR(36) PRIMARY KEY,
                         tenant_id    CHAR(36),
                         location_id  CHAR(36),
                         name         VARCHAR(150) NOT NULL,
                         address      VARCHAR(255),
                         created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                         CONSTRAINT fk_clinics_tenant
                             FOREIGN KEY (tenant_id) REFERENCES tenants(id)
                                 ON DELETE CASCADE,
                         CONSTRAINT fk_clinics_location
                             FOREIGN KEY (location_id) REFERENCES locations(id)
                                 ON DELETE SET NULL
);

CREATE INDEX idx_clinics_tenant ON clinics(tenant_id);

-- Doctor-clinic mapping (which doctor practices in which clinic)
CREATE TABLE doctor_clinics (
                                id          CHAR(36) PRIMARY KEY,
                                tenant_id   CHAR(36),
                                doctor_id   CHAR(36),
                                clinic_id   CHAR(36),
                                created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                updated_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                                CONSTRAINT fk_dc_tenant
                                    FOREIGN KEY (tenant_id) REFERENCES tenants(id)
                                        ON DELETE CASCADE,
                                CONSTRAINT fk_dc_doctor
                                    FOREIGN KEY (doctor_id) REFERENCES users(id)
                                        ON DELETE CASCADE,
                                CONSTRAINT fk_dc_clinic
                                    FOREIGN KEY (clinic_id) REFERENCES clinics(id)
                                        ON DELETE CASCADE,

                                CONSTRAINT uq_dc_tenant_doctor_clinic
                                    UNIQUE (tenant_id, doctor_id, clinic_id)
);

CREATE INDEX idx_doctor_clinics_tenant_doctor ON doctor_clinics(tenant_id, doctor_id);
CREATE INDEX idx_doctor_clinics_tenant_clinic ON doctor_clinics(tenant_id, clinic_id);

-- Appointments: date-only (no time slots)
CREATE TABLE appointments (
                              id               CHAR(36) PRIMARY KEY,
                              tenant_id        CHAR(36),
                              doctor_id        CHAR(36),
                              clinic_id        CHAR(36),
                              patient_user_id  CHAR(36),

                              appointment_date DATE        NOT NULL,
                              visit_type       VARCHAR(20) NOT NULL, -- NEW | FOLLOWUP
                              status           VARCHAR(20) NOT NULL DEFAULT 'BOOKED', -- BOOKED | COMPLETED | CANCELLED | etc.
                              source           VARCHAR(30),           -- WEBSITE / APP / ADMIN etc.

                              created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                              CONSTRAINT fk_appt_tenant
                                  FOREIGN KEY (tenant_id) REFERENCES tenants(id)
                                      ON DELETE CASCADE,
                              CONSTRAINT fk_appt_doctor
                                  FOREIGN KEY (doctor_id) REFERENCES users(id)
                                      ON DELETE CASCADE,
                              CONSTRAINT fk_appt_clinic
                                  FOREIGN KEY (clinic_id) REFERENCES clinics(id)
                                      ON DELETE CASCADE,
                              CONSTRAINT fk_appt_patient
                                  FOREIGN KEY (patient_user_id) REFERENCES users(id)
                                      ON DELETE CASCADE
);

CREATE INDEX idx_appointments_tenant_doctor_date
    ON appointments(tenant_id, doctor_id, appointment_date);

CREATE INDEX idx_appointments_tenant_clinic_date
    ON appointments(tenant_id, clinic_id, appointment_date);