-- =====================================================================
-- Sistema de Vendas - Programação WEB 2
-- 00) Criação do banco de dados
--
-- Execute conectado ao banco "postgres" (ou outro já existente):
--   psql -U postgres -f sql/00_create_database.sql
-- =====================================================================

CREATE DATABASE vendas
    WITH ENCODING = 'UTF8'
         TEMPLATE = template0;

COMMENT ON DATABASE vendas IS 'Sistema de Vendas - módulo base de catálogo (Marcas, Categorias e Produtos)';
