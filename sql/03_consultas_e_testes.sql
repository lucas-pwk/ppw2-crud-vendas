-- =====================================================================
-- Sistema de Vendas - Programação WEB 2
-- 03) Consultas de conferência e testes de integridade (opcional)
--
--   psql -U postgres -d vendas -f sql/03_consultas_e_testes.sql
--
-- Nenhum dado é alterado: cada teste tenta uma operação proibida e
-- mostra "OK" quando o banco a bloqueia.
-- =====================================================================

-- 1) Árvore de categorias com caminho hierárquico e nível
WITH RECURSIVE arvore AS (
    SELECT id, nome, categoria_id, nome::TEXT AS caminho, 0 AS nivel
      FROM tb_categoria
     WHERE categoria_id IS NULL
    UNION ALL
    SELECT c.id, c.nome, c.categoria_id, a.caminho || ' > ' || c.nome, a.nivel + 1
      FROM tb_categoria c
      JOIN arvore a ON c.categoria_id = a.id
)
SELECT id, nivel, repeat('-- ', nivel) || nome AS categoria, caminho
  FROM arvore
 ORDER BY caminho;

-- 2) Produtos com marca e caminho da categoria
WITH RECURSIVE arvore AS (
    SELECT id, nome::TEXT AS caminho FROM tb_categoria WHERE categoria_id IS NULL
    UNION ALL
    SELECT c.id, a.caminho || ' > ' || c.nome
      FROM tb_categoria c JOIN arvore a ON c.categoria_id = a.id
)
SELECT p.id, p.nome, m.nome AS marca, a.caminho AS categoria,
       p.preco, p.quantidade_estoque, p.caminho_imagem
  FROM tb_produto p
  JOIN tb_marca m ON m.id = p.marca_id
  JOIN arvore   a ON a.id = p.categoria_id
 ORDER BY p.nome;

-- 3) Quantidade de produtos por marca (inclui marcas inativas)
SELECT m.nome, m.ativo, COUNT(p.id) AS produtos
  FROM tb_marca m
  LEFT JOIN tb_produto p ON p.marca_id = m.id
 GROUP BY m.id, m.nome, m.ativo
 ORDER BY m.nome;

-- 4) Testes de integridade
DO $$
BEGIN
    BEGIN
        INSERT INTO tb_marca (nome) VALUES ('SAMSUNG');
        RAISE NOTICE 'FALHOU: marca duplicada foi aceita';
    EXCEPTION WHEN unique_violation THEN
        RAISE NOTICE 'OK: nome de marca duplicado (sem diferenciar maiúsculas) foi bloqueado';
    END;

    BEGIN
        UPDATE tb_categoria SET categoria_id = 3 WHERE id = 1;
        RAISE NOTICE 'FALHOU: ciclo na árvore foi aceito';
    EXCEPTION WHEN raise_exception THEN
        RAISE NOTICE 'OK: ciclo bloqueado pela trigger (%)', SQLERRM;
    END;

    BEGIN
        DELETE FROM tb_categoria WHERE id = 2;
        RAISE NOTICE 'FALHOU: categoria com subcategorias foi excluída';
    EXCEPTION WHEN foreign_key_violation THEN
        RAISE NOTICE 'OK: categoria com subcategorias não pode ser excluída';
    END;

    BEGIN
        DELETE FROM tb_marca WHERE id = 1;
        RAISE NOTICE 'FALHOU: marca com produtos foi excluída';
    EXCEPTION WHEN foreign_key_violation THEN
        RAISE NOTICE 'OK: marca com produtos não pode ser excluída fisicamente';
    END;

    BEGIN
        INSERT INTO tb_produto (nome, preco, quantidade_estoque, marca_id, categoria_id)
        VALUES ('Teste', 0, 1, 1, 3);
        RAISE NOTICE 'FALHOU: preço zero foi aceito';
    EXCEPTION WHEN check_violation THEN
        RAISE NOTICE 'OK: preço deve ser maior que zero';
    END;

    BEGIN
        INSERT INTO tb_produto (nome, preco, quantidade_estoque, marca_id, categoria_id)
        VALUES ('Teste', 10, -1, 1, 3);
        RAISE NOTICE 'FALHOU: estoque negativo foi aceito';
    EXCEPTION WHEN check_violation THEN
        RAISE NOTICE 'OK: estoque não pode ser negativo';
    END;

    BEGIN
        INSERT INTO tb_produto (nome, preco, quantidade_estoque, marca_id, categoria_id)
        VALUES ('Teste', 10, 1, 999, 3);
        RAISE NOTICE 'FALHOU: produto com marca inexistente foi aceito';
    EXCEPTION WHEN foreign_key_violation THEN
        RAISE NOTICE 'OK: produto exige marca existente';
    END;
END;
$$;
