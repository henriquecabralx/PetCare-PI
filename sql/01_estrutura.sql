-- =====================================================================
-- PetCare - Projeto Integrador, Etapa 4
-- Script 1 de 2: estrutura do banco de dados (MySQL 8)
--
-- Como executar no MySQL Workbench:
--   File > Open SQL Script... > 01_estrutura.sql > botão do raio (Execute)
-- Depois execute também 02_dados_iniciais.sql.
-- ATENÇÃO: o script recria as tabelas; use apenas para criar ou reiniciar o banco.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS petcare
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE petcare;

DROP VIEW  IF EXISTS vw_agenda_completa;
DROP TABLE IF EXISTS agendamento;
DROP TABLE IF EXISTS pet;
DROP TABLE IF EXISTS servico;
DROP TABLE IF EXISTS cliente;

-- ---------------------------------------------------------------------
-- Cliente (tutor do animal)
-- RN02: CPF obrigatório e único.
-- ---------------------------------------------------------------------
CREATE TABLE cliente (
    id          INT           NOT NULL AUTO_INCREMENT,
    nome        VARCHAR(100)  NOT NULL,
    cpf         CHAR(14)      NOT NULL COMMENT 'Formato 000.000.000-00',
    telefone    VARCHAR(20)   NULL,
    email       VARCHAR(100)  NULL,
    criado_em   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_cliente      PRIMARY KEY (id),
    CONSTRAINT uk_cliente_cpf  UNIQUE (cpf),
    INDEX idx_cliente_nome (nome)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Pet
-- RN01: todo pet pertence a exatamente um cliente.
-- Excluir o cliente exclui seus pets (CASCADE); a regra RN07 impede
-- a exclusão quando existem atendimentos (ver tabela agendamento).
-- ---------------------------------------------------------------------
CREATE TABLE pet (
    id               INT          NOT NULL AUTO_INCREMENT,
    nome             VARCHAR(60)  NOT NULL,
    especie          VARCHAR(30)  NOT NULL,
    raca             VARCHAR(50)  NULL,
    data_nascimento  DATE         NULL,
    id_cliente       INT          NOT NULL,
    CONSTRAINT pk_pet PRIMARY KEY (id),
    CONSTRAINT fk_pet_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente (id) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_pet_cliente (id_cliente)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Serviço (catálogo)
-- ---------------------------------------------------------------------
CREATE TABLE servico (
    id               INT           NOT NULL AUTO_INCREMENT,
    nome             VARCHAR(60)   NOT NULL,
    descricao        VARCHAR(200)  NULL,
    preco            DECIMAL(8,2)  NOT NULL,
    duracao_minutos  INT           NOT NULL,
    CONSTRAINT pk_servico PRIMARY KEY (id),
    CONSTRAINT uk_servico_nome UNIQUE (nome),
    CONSTRAINT ck_servico_preco CHECK (preco > 0),
    CONSTRAINT ck_servico_duracao CHECK (duracao_minutos > 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Agendamento
-- RN05: valor_cobrado guarda o preço no momento do agendamento.
-- RN07: as chaves estrangeiras são RESTRICT, então pet, cliente e serviço
--       com atendimentos não podem ser excluídos.
-- RN03: horario_ativo só tem valor enquanto o status é AGENDADO; o índice
--       único sobre ele impede, no próprio banco, dois atendimentos ativos
--       no mesmo horário (agendamentos concluídos/cancelados não contam).
-- ---------------------------------------------------------------------
CREATE TABLE agendamento (
    id             INT           NOT NULL AUTO_INCREMENT,
    id_pet         INT           NOT NULL,
    id_servico     INT           NOT NULL,
    data_hora      DATETIME      NOT NULL,
    valor_cobrado  DECIMAL(8,2)  NOT NULL,
    status         ENUM('AGENDADO','CONCLUIDO','CANCELADO') NOT NULL DEFAULT 'AGENDADO',
    horario_ativo  DATETIME GENERATED ALWAYS AS (CASE WHEN status = 'AGENDADO' THEN data_hora ELSE NULL END) STORED,
    CONSTRAINT pk_agendamento PRIMARY KEY (id),
    CONSTRAINT fk_agendamento_pet FOREIGN KEY (id_pet)
        REFERENCES pet (id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_agendamento_servico FOREIGN KEY (id_servico)
        REFERENCES servico (id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT uk_agendamento_horario_ativo UNIQUE (horario_ativo),
    CONSTRAINT ck_agendamento_valor CHECK (valor_cobrado >= 0),
    INDEX idx_agendamento_data (data_hora),
    INDEX idx_agendamento_pet (id_pet),
    INDEX idx_agendamento_servico (id_servico)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Visão para consultas manuais no Workbench (o programa não depende dela)
-- ---------------------------------------------------------------------
CREATE VIEW vw_agenda_completa AS
SELECT a.id            AS id_agendamento,
       a.data_hora,
       a.status,
       a.valor_cobrado,
       p.nome          AS pet,
       c.nome          AS tutor,
       c.telefone      AS telefone_tutor,
       s.nome          AS servico
  FROM agendamento a
  JOIN pet     p ON p.id = a.id_pet
  JOIN cliente c ON c.id = p.id_cliente
  JOIN servico s ON s.id = a.id_servico;
