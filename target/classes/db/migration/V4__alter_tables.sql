ALTER TABLE Consulta
DROP COLUMN online;

CREATE TABLE exame (
  id BIGSERIAL PRIMARY KEY,
  paciente_id BIGINT,
  profissional_id BIGINT,
  data_emissao DATE NOT NULL,
  exame TEXT,
  CONSTRAINT fk_consulta_paciente FOREIGN KEY (paciente_id) REFERENCES paciente(id),
  CONSTRAINT fk_consulta_profissional FOREIGN KEY (profissional_id) REFERENCES profissional_saude(id)
);
