-- =====================================================
-- V10: Adicionar permissoes para gestao de roles
-- Sistema de Gestao Comercial
-- =====================================================

-- 1. Adicionar novas permissoes ao catalogo

INSERT INTO permissions (nome, codigo, descricao)
VALUES ('Gerir permissoes de roles',
        'role:gerir_permissoes',
        'Permite adicionar e remover permissoes das roles'),
       ('Gerir roles de utilizadores',
        'usuario:gerir_roles',
        'Permite atribuir e remover roles dos utilizadores');


-- 2. Associar as novas permissoes a role ADMIN

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
         CROSS JOIN permissions p
WHERE r.nome = 'ADMIN'
  AND p.codigo IN (
                   'role:gerir_permissoes',
                   'usuario:gerir_roles'
    );