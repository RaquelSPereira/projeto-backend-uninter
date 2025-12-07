ALTER TABLE profissional_saude
ADD area VARCHAR(150) NOT NULL;

ALTER TABLE Consulta
ADD online Boolean DEFAULT false,
ADD link VARCHAR(150) DEFAULT NULL;
