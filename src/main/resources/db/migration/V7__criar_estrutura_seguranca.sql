
-- =====================================================
-- V7: Criar estrutura de segurança RBAC
-- Sistema de Gestão Comercial
-- =====================================================

-- 1. Tabela de permissões
CREATE TABLE permissions (
                             id BIGINT NOT NULL AUTO_INCREMENT,
                             nome VARCHAR(100) NOT NULL,
                             codigo VARCHAR(100) NOT NULL,
                             descricao VARCHAR(255),

                             CONSTRAINT pk_permissions PRIMARY KEY (id),
                             CONSTRAINT uk_permission_codigo UNIQUE (codigo)
) ENGINE=InnoDB;


-- 2. Tabela de papéis
CREATE TABLE roles (
                       id BIGINT NOT NULL AUTO_INCREMENT,
                       nome VARCHAR(100) NOT NULL,
                       descricao VARCHAR(255),
                       activo BOOLEAN NOT NULL DEFAULT TRUE,

                       CONSTRAINT pk_roles PRIMARY KEY (id),
                       CONSTRAINT uk_role_nome UNIQUE (nome)
) ENGINE=InnoDB;


-- 3. Tabela de utilizadores
CREATE TABLE usuarios (
                          id BIGINT NOT NULL AUTO_INCREMENT,
                          nome VARCHAR(150) NOT NULL,
                          email VARCHAR(150) NOT NULL,
                          password VARCHAR(255) NOT NULL,
                          activo BOOLEAN NOT NULL DEFAULT TRUE,
                          data_criacao DATETIME(6) NOT NULL,

                          CONSTRAINT pk_usuarios PRIMARY KEY (id),
                          CONSTRAINT uk_usuario_email UNIQUE (email)
) ENGINE=InnoDB;


-- 4. Associação entre utilizadores e papéis
CREATE TABLE usuario_roles (
                               usuario_id BIGINT NOT NULL,
                               role_id BIGINT NOT NULL,

                               CONSTRAINT pk_usuario_roles
                                   PRIMARY KEY (usuario_id, role_id),

                               CONSTRAINT fk_usuario_roles_usuario
                                   FOREIGN KEY (usuario_id)
                                       REFERENCES usuarios (id)
                                       ON DELETE CASCADE,

                               CONSTRAINT fk_usuario_roles_role
                                   FOREIGN KEY (role_id)
                                       REFERENCES roles (id)
                                       ON DELETE CASCADE
) ENGINE=InnoDB;


-- 5. Associação entre papéis e permissões
CREATE TABLE role_permissions (
                                  role_id BIGINT NOT NULL,
                                  permission_id BIGINT NOT NULL,

                                  CONSTRAINT pk_role_permissions
                                      PRIMARY KEY (role_id, permission_id),

                                  CONSTRAINT fk_role_permissions_role
                                      FOREIGN KEY (role_id)
                                          REFERENCES roles (id)
                                          ON DELETE CASCADE,

                                  CONSTRAINT fk_role_permissions_permission
                                      FOREIGN KEY (permission_id)
                                          REFERENCES permissions (id)
                                          ON DELETE CASCADE
) ENGINE=InnoDB;
