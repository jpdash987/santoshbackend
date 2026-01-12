CREATE TABLE clinic_prescription_templates (
                                               id           CHAR(36) PRIMARY KEY,  -- UUID as string, generated in app
                                               tenant_id    CHAR(36) NOT NULL,
                                               clinic_id    CHAR(36) NOT NULL,

                                               name         VARCHAR(150),
                                               header_html  TEXT,
                                               footer_html  TEXT,
                                               extra_config TEXT,  -- optional JSON/text

                                               created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                               updated_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                                               CONSTRAINT fk_cpt_tenant
                                                   FOREIGN KEY (tenant_id) REFERENCES tenants(id)
                                                       ON DELETE CASCADE,

                                               CONSTRAINT fk_cpt_clinic
                                                   FOREIGN KEY (clinic_id) REFERENCES clinics(id)
                                                       ON DELETE CASCADE,

                                               CONSTRAINT uq_cpt_tenant_clinic
                                                   UNIQUE (tenant_id, clinic_id)
);