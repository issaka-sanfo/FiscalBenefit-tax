CREATE TABLE simulations (
    id                          UUID PRIMARY KEY,
    taxpayer_id                 VARCHAR(64)    NOT NULL,
    annual_income               NUMERIC(15, 2) NOT NULL,
    total_assets                NUMERIC(15, 2) NOT NULL,
    is_student                  BOOLEAN        NOT NULL DEFAULT FALSE,
    works_for_innovation_company BOOLEAN       NOT NULL DEFAULT FALSE,
    tax_residence_country       VARCHAR(3)     NOT NULL,
    dependents                  INT            NOT NULL DEFAULT 0,
    current_tax                 NUMERIC(15, 2) NOT NULL,
    optimized_tax               NUMERIC(15, 2) NOT NULL,
    current_strategy_name       VARCHAR(128)   NOT NULL,
    optimized_strategy_name     VARCHAR(128)   NOT NULL,
    total_savings               NUMERIC(15, 2) NOT NULL,
    scenario_data               TEXT,
    simulated_at                TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_simulations_taxpayer_id ON simulations (taxpayer_id);
CREATE INDEX idx_simulations_simulated_at ON simulations (simulated_at DESC);
