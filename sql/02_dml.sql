-- =====================================================================
-- Sistema de Vendas - Programação WEB 2
-- 02) DML: carga inicial para testes
--
-- Execute no banco "vendas", depois do 01_ddl.sql:
--   psql -U postgres -d vendas -f sql/02_dml.sql
--
-- As imagens citadas em caminho_imagem estão em sql/imagens/.
-- Copie-as para a pasta de uploads da aplicação (ver README).
-- =====================================================================

BEGIN;

-- ---------------------------------------------------------------------
-- Marcas (a "Gradiente" está inativa: exemplo de exclusão lógica,
-- pois ainda possui produto cadastrado)
-- ---------------------------------------------------------------------
INSERT INTO tb_marca (id, nome, descricao, ativo) VALUES
    (1, 'Samsung',    'Eletrônicos, smartphones e eletrodomésticos', TRUE),
    (2, 'Apple',      'Computadores, smartphones e acessórios',      TRUE),
    (3, 'Dell',       'Notebooks, desktops e monitores',             TRUE),
    (4, 'Logitech',   'Periféricos: teclados, mouses e headsets',    TRUE),
    (5, 'Nike',       'Calçados e artigos esportivos',               TRUE),
    (6, 'Adidas',     'Calçados, roupas e acessórios esportivos',    TRUE),
    (7, 'Tramontina', 'Utilidades domésticas e ferramentas',         TRUE),
    (8, 'Gradiente',  'Marca descontinuada no catálogo',             FALSE),
    (9, 'Multilaser', NULL,                                          TRUE);

-- ---------------------------------------------------------------------
-- Categorias em árvore (até 4 níveis)
--
-- Eletrônicos
--   Informática
--     Notebooks
--     Periféricos
--       Teclados
--       Mouses
--   Celulares e Smartphones
--   TV e Vídeo
-- Moda
--   Calçados
--     Tênis Esportivos
--   Roupas
-- Casa e Cozinha
--   Panelas
--   Utensílios
-- ---------------------------------------------------------------------
INSERT INTO tb_categoria (id, nome, categoria_id) VALUES
    (1,  'Eletrônicos',              NULL),
    (2,  'Informática',              1),
    (3,  'Notebooks',                2),
    (4,  'Periféricos',              2),
    (5,  'Teclados',                 4),
    (6,  'Mouses',                   4),
    (7,  'Celulares e Smartphones',  1),
    (8,  'TV e Vídeo',               1),
    (9,  'Moda',                     NULL),
    (10, 'Calçados',                 9),
    (11, 'Tênis Esportivos',         10),
    (12, 'Roupas',                   9),
    (13, 'Casa e Cozinha',           NULL),
    (14, 'Panelas',                  13),
    (15, 'Utensílios',               13);

-- ---------------------------------------------------------------------
-- Produtos (alguns sem imagem e alguns sem estoque, para testar a tela)
-- ---------------------------------------------------------------------
INSERT INTO tb_produto (id, nome, descricao, preco, quantidade_estoque, marca_id, categoria_id, caminho_imagem) VALUES
    (1,  'Notebook Dell Inspiron 15',
         'Notebook 15,6" Full HD, Intel Core i5, 16 GB de RAM e SSD de 512 GB.',
         3899.90, 12, 3, 3,  '3dce5384-108a-5e9f-8b80-2144329e2dac.jpg'),
    (2,  'MacBook Air 13" M3',
         'Notebook ultrafino com chip M3, 8 GB de memória unificada e SSD de 256 GB.',
         9499.00,  5, 2, 3,  '1b0ae3f4-57f6-5c2c-b091-532d764b6b01.png'),
    (3,  'Notebook Samsung Galaxy Book4',
         'Intel Core i7, 16 GB de RAM, SSD de 512 GB e tela de 15,6".',
         4299.00,  0, 1, 3,  NULL),
    (4,  'Teclado Mecânico Logitech G413',
         'Teclado mecânico com switches táteis e iluminação vermelha.',
          429.90, 30, 4, 5,  '869f0299-ec26-5daf-8119-a6c21a6beedc.webp'),
    (5,  'Mouse Logitech MX Master 3S',
         'Mouse sem fio ergonômico, sensor de 8000 DPI e cliques silenciosos.',
          649.00, 18, 4, 6,  '2aee7fee-079c-5935-9823-c9d43c3b2e4d.png'),
    (6,  'Smartphone Samsung Galaxy S24',
         'Tela de 6,2", 256 GB de armazenamento e câmera tripla de 50 MP.',
         4999.00,  9, 1, 7,  '7009938b-ef9e-5c82-91f1-5808dedee823.jpg'),
    (7,  'iPhone 15 128 GB',
         'Tela Super Retina XDR de 6,1" e câmera principal de 48 MP.',
         5799.00,  7, 2, 7,  '617646d5-12a7-5098-9dd2-82b9f18580d7.webp'),
    (8,  'Smart TV Samsung 55" Crystal UHD',
         'Resolução 4K, HDR e sistema Tizen.',
         2899.00,  4, 1, 8,  'b2119d60-e54f-5d21-88d9-75f341eb7a81.jpg'),
    (9,  'TV Gradiente 29" de tubo',
         'Item de mostruário da marca inativa.',
          299.00,  1, 8, 8,  NULL),
    (10, 'Tênis Nike Revolution 7',
         'Tênis de corrida com entressola em espuma macia.',
          349.99, 25, 5, 11, 'cdcd99eb-7f09-5e1e-8f78-9f4df0aab46e.png'),
    (11, 'Tênis Adidas Runfalcon 3.0',
         'Tênis leve para caminhada e corrida.',
          299.99,  0, 6, 11, NULL),
    (12, 'Camiseta Adidas Essentials',
         'Camiseta 100% algodão com logo bordado.',
          129.90, 40, 6, 12, 'fabe6f99-2b52-54f7-95f3-9d29d7510d5a.webp'),
    (13, 'Jogo de Panelas Tramontina Paris 5 peças',
         'Panelas em alumínio com revestimento antiaderente.',
          599.90,  8, 7, 14, '5d998a86-b703-54a3-90f7-34ed984114ab.jpg'),
    (14, 'Kit de Utensílios Tramontina em Silicone',
         'Concha, escumadeira, espátula e colher de servir.',
           89.90, 22, 7, 15, NULL);

-- Como os ids foram informados manualmente, ajusta as sequências de identidade
SELECT setval(pg_get_serial_sequence('tb_marca', 'id'),     (SELECT MAX(id) FROM tb_marca));
SELECT setval(pg_get_serial_sequence('tb_categoria', 'id'), (SELECT MAX(id) FROM tb_categoria));
SELECT setval(pg_get_serial_sequence('tb_produto', 'id'),   (SELECT MAX(id) FROM tb_produto));

COMMIT;
