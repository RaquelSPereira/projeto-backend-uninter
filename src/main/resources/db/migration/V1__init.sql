-- V1: schema
CREATE TABLE IF NOT EXISTS usuario(
  id BIGSERIAL PRIMARY KEY,
  username VARCHAR(100) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS paciente(
  id BIGSERIAL PRIMARY KEY,
  nome VARCHAR(150) NOT NULL,
  cpf VARCHAR(20) UNIQUE,
  data_nascimento DATE,
  telefone VARCHAR(50),
  endereco TEXT,
  usuario_id BIGINT,
  CONSTRAINT fk_paciente_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);

CREATE TABLE IF NOT EXISTS profissional_saude(
  id BIGSERIAL PRIMARY KEY,
  nome VARCHAR(150) NOT NULL,
  documento VARCHAR(50),
  especialidade VARCHAR(100),
  usuario_id BIGINT,
  CONSTRAINT fk_profissional_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);

CREATE TABLE IF NOT EXISTS consulta(
  id BIGSERIAL PRIMARY KEY,
  data DATE NOT NULL,
  hora TIME,
  tipo VARCHAR(30),
  status VARCHAR(30),
  paciente_id BIGINT,
  profissional_id BIGINT,
  CONSTRAINT fk_consulta_paciente FOREIGN KEY (paciente_id) REFERENCES paciente(id),
  CONSTRAINT fk_consulta_profissional FOREIGN KEY (profissional_id) REFERENCES profissional_saude(id)
);

CREATE TABLE IF NOT EXISTS prontuario(
  id BIGSERIAL PRIMARY KEY,
  consulta_id BIGINT UNIQUE,
  descricao TEXT,
  data_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_prontuario_consulta FOREIGN KEY (consulta_id) REFERENCES consulta(id)
);

CREATE TABLE IF NOT EXISTS receita(
  id BIGSERIAL PRIMARY KEY,
  paciente_id BIGINT,
  profissional_id BIGINT,
  data_emissao DATE,
  validade DATE,
  medicamentos TEXT,
  CONSTRAINT fk_receita_paciente FOREIGN KEY (paciente_id) REFERENCES paciente(id),
  CONSTRAINT fk_receita_profissional FOREIGN KEY (profissional_id) REFERENCES profissional_saude(id)
);
