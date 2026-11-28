-- =====================================================
-- V8: Inserir catálogo inicial de permissões
-- Sistema de Gestão Comercial
-- =====================================================

INSERT INTO permissions (nome, codigo, descricao)
VALUES

-- PRODUTOS
('Criar produtos', 'produto:criar',
 'Permite registar novos produtos'),

('Consultar produtos', 'produto:consultar',
 'Permite consultar produtos'),

('Actualizar produtos', 'produto:actualizar',
 'Permite actualizar informações dos produtos'),

('Eliminar produtos', 'produto:eliminar',
 'Permite eliminar produtos quando permitido pelas regras de negócio'),


-- CATEGORIAS
('Criar categorias', 'categoria:criar',
 'Permite criar categorias de produtos'),

('Consultar categorias', 'categoria:consultar',
 'Permite consultar categorias'),

('Actualizar categorias', 'categoria:actualizar',
 'Permite actualizar categorias'),

('Eliminar categorias', 'categoria:eliminar',
 'Permite eliminar categorias quando não possuem dependências'),


-- VENDAS
('Criar vendas', 'venda:criar',
 'Permite registar vendas'),

('Consultar vendas', 'venda:consultar',
 'Permite consultar vendas'),


-- COMPRAS
('Criar compras', 'compra:criar',
 'Permite registar compras'),

('Consultar compras', 'compra:consultar',
 'Permite consultar compras'),


-- STOCK
('Consultar stock', 'stock:consultar',
 'Permite consultar quantidades disponíveis em stock'),

('Registar entradas de stock', 'stock:entrada',
 'Permite registar entradas de produtos em stock'),

('Registar saídas de stock', 'stock:saida',
 'Permite registar saídas de produtos em stock'),

('Registar ajustes de stock', 'stock:ajustar',
 'Permite efectuar ajustes de stock'),


-- UTILIZADORES
('Criar utilizadores', 'usuario:criar',
 'Permite criar contas de utilizadores'),

('Consultar utilizadores', 'usuario:consultar',
 'Permite consultar contas de utilizadores'),

('Actualizar utilizadores', 'usuario:actualizar',
 'Permite actualizar dados dos utilizadores'),

('Desactivar utilizadores', 'usuario:desactivar',
 'Permite desactivar contas de utilizadores'),


-- PAPÉIS
('Criar papéis', 'role:criar',
 'Permite criar novos papéis no sistema'),

('Consultar papéis', 'role:consultar',
 'Permite consultar papéis existentes'),

('Actualizar papéis', 'role:actualizar',
 'Permite actualizar papéis existentes'),

('Desactivar papéis', 'role:desactivar',
 'Permite desactivar papéis existentes'),


-- PERMISSÕES
('Consultar permissões', 'permission:consultar',
 'Permite consultar o catálogo de permissões');
