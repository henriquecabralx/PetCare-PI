-- =====================================================================
-- PetCare - Projeto Integrador, Etapa 4
-- Script 2 de 2: dados iniciais para teste
--
-- As datas são calculadas a partir do dia em que o script é executado
-- (CURDATE), então a agenda de hoje e o relatório sempre têm dados.
-- Execute depois de 01_estrutura.sql.
-- =====================================================================

USE petcare;

-- Limpa os dados (mantém a estrutura) para poder reexecutar este script
DELETE FROM agendamento;
DELETE FROM pet;
DELETE FROM servico;
DELETE FROM cliente;
ALTER TABLE agendamento AUTO_INCREMENT = 1;
ALTER TABLE pet         AUTO_INCREMENT = 1;
ALTER TABLE servico     AUTO_INCREMENT = 1;
ALTER TABLE cliente     AUTO_INCREMENT = 1;

INSERT INTO cliente (nome, cpf, telefone, email) VALUES
    ('Maria Souza',  '529.982.247-25', '(81) 99999-1111', 'maria@email.com'),
    ('João Pereira', '111.444.777-35', '(81) 98888-2222', 'joao@email.com'),
    ('Ana Lima',     '390.533.447-05', '(81) 97777-3333', 'ana@email.com'),
    ('Carlos Dias',  '168.995.350-09', '(81) 96666-4444', NULL),
    ('Paula Nunes',  '746.251.830-90', '(81) 95555-5555', 'paula@email.com');

INSERT INTO pet (nome, especie, raca, data_nascimento, id_cliente)
SELECT t.nome, t.especie, t.raca, t.nascimento, c.id
  FROM (SELECT 'Thor' AS nome, 'Cachorro' AS especie, 'Golden Retriever' AS raca, DATE '2021-03-10' AS nascimento, '529.982.247-25' AS cpf
        UNION ALL SELECT 'Mimi', 'Gato',     'Siamês',   DATE '2022-07-05', '529.982.247-25'
        UNION ALL SELECT 'Bidu', 'Cachorro', 'Poodle',   DATE '2020-01-15', '111.444.777-35'
        UNION ALL SELECT 'Luna', 'Cachorro', 'Shih Tzu', DATE '2019-11-02', '390.533.447-05'
        UNION ALL SELECT 'Rex',  'Cachorro', 'Labrador', DATE '2018-05-20', '168.995.350-09') t
  JOIN cliente c ON c.cpf = t.cpf;

INSERT INTO servico (nome, descricao, preco, duracao_minutos) VALUES
    ('Banho',          'Banho completo com secagem', 50.00,  60),
    ('Tosa',           'Tosa higiênica',             40.00,  45),
    ('Banho + Tosa',   'Pacote completo',            80.00, 100),
    ('Corte de unhas', 'Aparar e lixar',             15.00,  15);

-- Histórico dos últimos dias (concluídos) + agenda de hoje + um agendamento de amanhã
INSERT INTO agendamento (id_pet, id_servico, data_hora, valor_cobrado, status)
SELECT p.id, s.id, t.data_hora, s.preco, t.status
  FROM (SELECT 'Thor' AS pet, 'Banho' AS servico, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 9 DAY), '09:00:00') AS data_hora, 'CONCLUIDO' AS status
        UNION ALL SELECT 'Luna', 'Tosa',         TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 8 DAY), '14:00:00'), 'CONCLUIDO'
        UNION ALL SELECT 'Rex',  'Banho',        TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 7 DAY), '10:00:00'), 'CONCLUIDO'
        UNION ALL SELECT 'Bidu', 'Banho + Tosa', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '11:00:00'), 'CONCLUIDO'
        UNION ALL SELECT 'Mimi', 'Tosa',         TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '15:00:00'), 'CONCLUIDO'
        UNION ALL SELECT 'Thor', 'Banho + Tosa', TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '09:00:00'), 'CONCLUIDO'
        UNION ALL SELECT 'Luna', 'Banho',        TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '16:00:00'), 'CONCLUIDO'
        UNION ALL SELECT 'Rex',  'Tosa',         TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '10:00:00'), 'CONCLUIDO'
        UNION ALL SELECT 'Bidu', 'Banho',        TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '14:00:00'), 'CONCLUIDO'
        UNION ALL SELECT 'Thor', 'Banho',        TIMESTAMP(CURDATE(), '09:00:00'), 'CONCLUIDO'
        UNION ALL SELECT 'Mimi', 'Tosa',         TIMESTAMP(CURDATE(), '10:00:00'), 'CANCELADO'
        UNION ALL SELECT 'Bidu', 'Banho',        TIMESTAMP(CURDATE(), '11:30:00'), 'AGENDADO'
        UNION ALL SELECT 'Luna', 'Tosa',         TIMESTAMP(CURDATE(), '14:00:00'), 'AGENDADO'
        UNION ALL SELECT 'Rex',  'Banho',        TIMESTAMP(CURDATE(), '15:30:00'), 'AGENDADO'
        UNION ALL SELECT 'Thor', 'Corte de unhas', TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:00:00'), 'AGENDADO') t
  JOIN pet     p ON p.nome = t.pet
  JOIN servico s ON s.nome = t.servico;

-- Conferência rápida
SELECT 'clientes' AS tabela, COUNT(*) AS registros FROM cliente
UNION ALL SELECT 'pets', COUNT(*) FROM pet
UNION ALL SELECT 'serviços', COUNT(*) FROM servico
UNION ALL SELECT 'agendamentos', COUNT(*) FROM agendamento;
