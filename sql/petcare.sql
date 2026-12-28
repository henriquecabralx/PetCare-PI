-- Script do banco de dados PetCare (MySQL) - será usado nas próximas etapas
CREATE DATABASE IF NOT EXISTS petcare CHARACTER SET utf8mb4;
USE petcare;

CREATE TABLE cliente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14) NOT NULL UNIQUE,
    telefone VARCHAR(20),
    email VARCHAR(100)
);

CREATE TABLE pet (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(60) NOT NULL,
    especie VARCHAR(30) NOT NULL,
    raca VARCHAR(50),
    data_nascimento DATE,
    id_cliente INT NOT NULL,
    FOREIGN KEY (id_cliente) REFERENCES cliente(id)
);

CREATE TABLE servico (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(60) NOT NULL,
    descricao VARCHAR(200),
    preco DECIMAL(8,2) NOT NULL,
    duracao_minutos INT NOT NULL
);

CREATE TABLE agendamento (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_pet INT NOT NULL,
    id_servico INT NOT NULL,
    data_hora DATETIME NOT NULL,
    valor_cobrado DECIMAL(8,2) NOT NULL,
    status ENUM('AGENDADO','CONCLUIDO','CANCELADO') NOT NULL DEFAULT 'AGENDADO',
    FOREIGN KEY (id_pet) REFERENCES pet(id),
    FOREIGN KEY (id_servico) REFERENCES servico(id)
);
