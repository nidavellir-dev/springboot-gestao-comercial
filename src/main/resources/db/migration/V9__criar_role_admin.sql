-- =====================================================
-- V9: Criar role ADMIN e associar permissões iniciais
-- Sistema de Gestão Comercial
-- =====================================================

-- 1. Criar a role ADMIN
INSERT INTO roles (nome, descricao, activo)
VALUES ('ADMIN',
        'Administrador principal do sistema, com acesso a todas as permissões iniciais',
        TRUE);

-- 2. Associar à role ADMIN todas as permissões iniciais
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id,
       p.id
FROM roles r
         CROSS JOIN permissions p
WHERE r.nome = 'ADMIN'
  AND p.codigo IN (
                   'produto:criar',
                   'produto:consultar',
                   'produto:actualizar',
                   'produto:eliminar',
                   'categoria:criar',
                   'categoria:consultar',
                   'categoria:actualizar',
                   'categoria:eliminar',
                   'venda:criar',
                   'venda:consultar',
                   'compra:criar',
                   'compra:consultar',
                   'stock:consultar',
                   'stock:entrada',
                   'stock:saida',
                   'stock:ajustar',
                   'usuario:criar',
                   'usuario:consultar',
                   'usuario:actualizar',
                   'usuario:desactivar',
                   'role:criar',
                   'role:consultar',
                   'role:actualizar',
                   'role:desactivar',
                   'permission:consultar'
    );
