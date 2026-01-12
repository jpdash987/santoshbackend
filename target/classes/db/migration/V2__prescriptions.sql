-- Prescriptions: one per appointment (simplest)
CREATE TABLE prescriptions (
                               id               CHAR(36) PRIMARY KEY,  -- UUID as string, generated in app
                               tenant_id        CHAR(36),
                               appointment_id   CHAR(36),
                               patient_user_id  CHAR(36),
                               doctor_id        CHAR(36),

                               diagnosis        TEXT,
                               notes            TEXT,

                               created_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               updated_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                               CONSTRAINT fk_prescriptions_tenant
                                   FOREIGN KEY (tenant_id) REFERENCES tenants(id)
                                       ON DELETE CASCADE,

                               CONSTRAINT fk_prescriptions_appointment
                                   FOREIGN KEY (appointment_id) REFERENCES appointments(id)
                                       ON DELETE CASCADE,

                               CONSTRAINT fk_prescriptions_patient
                                   FOREIGN KEY (patient_user_id) REFERENCES users(id)
                                       ON DELETE CASCADE,

                               CONSTRAINT fk_prescriptions_doctor
                                   FOREIGN KEY (doctor_id) REFERENCES users(id)
                                       ON DELETE CASCADE
);

CREATE INDEX idx_prescriptions_tenant_patient
    ON prescriptions(tenant_id, patient_user_id);

CREATE INDEX idx_prescriptions_tenant_appointment
    ON prescriptions(tenant_id, appointment_id);

-- Prescription items: meds per prescription
CREATE TABLE prescription_items (
                                    id                CHAR(36) PRIMARY KEY,  -- UUID as string
                                    tenant_id         CHAR(36),
                                    prescription_id   CHAR(36),

                                    medicine_name     VARCHAR(255) NOT NULL,
                                    dosage            VARCHAR(255),  -- e.g. "1-0-1"
                                    duration          VARCHAR(255),  -- e.g. "5 days"
                                    instructions      TEXT,          -- e.g. "After food"

                                    created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                                    CONSTRAINT fk_prescription_items_tenant
                                        FOREIGN KEY (tenant_id) REFERENCES tenants(id)
                                            ON DELETE CASCADE,

                                    CONSTRAINT fk_prescription_items_prescription
                                        FOREIGN KEY (prescription_id) REFERENCES prescriptions(id)
                                            ON DELETE CASCADE
);

CREATE INDEX idx_prescription_items_prescription
    ON prescription_items(prescription_id);