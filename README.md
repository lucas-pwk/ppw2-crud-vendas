# Sistema de Vendas: Módulo Base do Catálogo (CRUD)

Atividade prática da disciplina **Programação WEB 2**. Professor: **Danilo Souza Almeida**.

Aplicação web em Java (Jakarta Faces + PrimeFaces + Hibernate/JPA + PostgreSQL) com o cadastro completo de
**Marcas**, **Categorias em árvore** (subcategorias em vários níveis) e **Produtos com imagem**.

---

## 👥 Integrantes

| Nome        | Matrícula |
|-------------|-----------|
| Lucas Silva | —         |

---

## 📋 Sumário

1. [Descrição da solução](#-descrição-da-solução)
2. [Tecnologias](#-tecnologias)
3. [Modelo de dados](#-modelo-de-dados)
4. [Arquitetura e pacotes](#-arquitetura-e-pacotes)
5. [Como executar](#-como-executar)
6. [Capturas de tela](#-capturas-de-tela)
7. [Regras de negócio implementadas](#-regras-de-negócio-implementadas)
8. [Segurança do upload de imagens](#-segurança-do-upload-de-imagens)
9. [Scripts SQL](#-scripts-sql)
10. [Histórico de commits](#-histórico-de-commits)
11. [Problemas comuns](#-problemas-comuns)

---

## 🧩 Descrição da solução

O projeto parte do **projeto base fornecido na disciplina**: Maven, Tomcat, Weld (CDI), Mojarra (JSF) e PrimeFaces.
O `GenericCrud`, o `JSFUtil`, a `ErroSistemaException`, a barra `toolbarCrud` e o `template.xhtml` foram mantidos e
evoluídos. O código novo está organizado nos pacotes `br.edu.vendas.*` pedidos na especificação.

| Funcionalidade | Onde | O que foi feito |
|---|---|---|
| **CRUD de Marca** | `marca.xhtml` | Listagem com `p:dataTable` (paginação, ordenação, filtro por coluna, pesquisa global e filtro de situação), cadastro, edição, **nome único** (sem diferenciar maiúsculas), **exclusão física** quando não há produtos e **exclusão lógica** (inativação) quando há. |
| **CRUD de Categoria** | `categoria.xhtml` | Subcategorias em **vários níveis**. A tabela mostra a árvore em ordem, com nome recuado, **caminho hierárquico** (`Eletrônicos > Informática > Notebooks`), pai, nível e nº de subcategorias. O pai é escolhido num **`p:selectOneMenu` com indentação** (`-- Subcategoria`) e pesquisa. Há botão para criar subcategoria a partir da linha, diálogo **"Ver árvore"** (`p:tree`), **bloqueio de ciclos** e **exclusão bloqueada** com aviso no growl quando a categoria tem subcategorias ou produtos. |
| **CRUD de Produto** | `produto.xhtml` | Cadastro e edição ligando **Marca** e **Categoria** (select hierárquico). **Upload** com `p:fileUpload` (JPG, PNG ou WEBP, até 2 MB), **pré-visualização** no formulário e **miniatura** com `p:graphicImage` na tabela. Preço em reais, estoque destacado e filtro por caminho da categoria. |
| **Usabilidade** | `template.xhtml` | `p:growl` para sucesso e erro, `p:confirmDialog` global antes de toda exclusão, menu de cadastros, layout responsivo e painel inicial com totais. |

---

## 🛠 Tecnologias

| Camada | Tecnologia | Versão |
|---|---|---|
| Linguagem | Java | 17+ |
| Framework web | Jakarta Faces (Mojarra) | 4.1 |
| Componentes | PrimeFaces (jakarta) | 15.0 |
| CDI | Weld Servlet | 6.0 |
| ORM | Hibernate ORM (JPA 3.2) | 7.1 |
| Validação | Hibernate Validator (Bean Validation 3.1) | 9.0 |
| Banco de dados | PostgreSQL | 14+ (scripts testados no 16) |
| Servidor | Apache Tomcat | 11 |
| Build | Apache Maven | 3.9+ |
| Utilitário | Lombok | 1.18 |

> **Ambiente em que o projeto foi testado (Windows 10/11):** JDK Temurin 21.0.13, Maven 3.10.2,
> Apache Tomcat 11.0.29 e PostgreSQL 16.16. As capturas de tela abaixo foram feitas nesse ambiente.

---

## 🗃 Modelo de dados

```mermaid
erDiagram
    tb_marca ||--o{ tb_produto : "marca_id"
    tb_categoria ||--o{ tb_produto : "categoria_id"
    tb_categoria ||--o{ tb_categoria : "categoria_id (pai)"

    tb_marca {
        bigint id PK
        varchar nome "obrigatório, único"
        varchar descricao "opcional"
        boolean ativo "default true"
    }
    tb_categoria {
        bigint id PK
        varchar nome "obrigatório"
        bigint categoria_id FK "nulo = raiz"
    }
    tb_produto {
        bigint id PK
        varchar nome "obrigatório"
        text descricao
        numeric preco "maior que 0"
        integer quantidade_estoque "maior ou igual a 0"
        bigint marca_id FK "obrigatório"
        bigint categoria_id FK "obrigatório"
        varchar caminho_imagem "JPG, PNG ou WEBP"
    }
```

Mapeamento do auto-relacionamento (`Categoria.java`):

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "categoria_id")
private Categoria categoriaPai; // Nulo para categorias raiz

@OneToMany(mappedBy = "categoriaPai", cascade = CascadeType.ALL)
private List<Categoria> subcategorias = new ArrayList<>();
```

---

## 🏛 Arquitetura e pacotes

```
Página XHTML (PrimeFaces)
      │  EL  #{marcaBean...}
      ▼
controller  ── @Named @SessionScoped (GenericCrud) ── converter (@FacesConverter)
      │  @Inject
      ▼
service     ── regras de negócio + @Transacional (commit/rollback)
      │  @Inject
      ▼
dao         ── consultas JPQL com EntityManager (um por requisição)
      │
      ▼
model       ── entidades JPA + Bean Validation  ──►  PostgreSQL
```

| Pacote | Conteúdo |
|---|---|
| `br.edu.vendas.model` | `Marca`, `Categoria`, `Produto` (entidades com Bean Validation), `EntidadeBase`, `CategoriaOpcao` (item do select hierárquico) |
| `br.edu.vendas.dao` | `GenericDAO` e os DAOs de cada entidade, com `EntityManager` injetado |
| `br.edu.vendas.service` | `GenericService`, `MarcaService`, `CategoriaService`, `ProdutoService`: regras de negócio e transações |
| `br.edu.vendas.controller` | `GenericCrud`, `MarcaBean`, `CategoriaBean`, `ProdutoBean`, `DashboardBean` (`@Named`, `@SessionScoped`) e `ImagemServlet` |
| `br.edu.vendas.converter` | `MarcaConverter` e `CategoriaConverter` (`@FacesConverter(managed = true)`) |
| `br.edu.vendas.util` | `EntityManagerProducer`, `@Transacional` + `TransacionalInterceptor`, `ArmazenamentoImagem`, `JSFUtil`, `ErroSistemaException` |

**Como a persistência funciona no Tomcat.** O Tomcat não tem JTA. Por isso a unidade `vendasPU` é `RESOURCE_LOCAL`.
O `EntityManagerProducer` cria **uma** `EntityManagerFactory` para a aplicação e **um** `EntityManager` por
requisição (`@RequestScoped`), fechado no fim dela. Os métodos de service anotados com `@Transacional` passam pelo
`TransacionalInterceptor`, que faz `begin`, depois `commit` ou `rollback`.

**Por que `@SessionScoped` não deixa a tela "presa".** Os beans são de sessão, como pede a especificação. Cada
página chama `iniciar()` num `<f:viewAction>`, então abrir a página pelo menu sempre mostra a listagem atualizada.

```
ppw2-java-web-maven/
├── pom.xml
├── README.md
├── sql/
│   ├── 00_create_database.sql
│   ├── 01_ddl.sql
│   ├── 02_dml.sql
│   ├── 03_consultas_e_testes.sql
│   └── imagens/                 ← imagens de exemplo da carga inicial
├── docs/screenshots/            ← capturas de tela usadas neste README
└── src/main/
    ├── java/br/edu/vendas/      ← model, dao, service, controller, converter, util
    ├── resources/META-INF/persistence.xml
    └── webapp/
        ├── template.xhtml, index.xhtml, marca.xhtml, categoria.xhtml, produto.xhtml
        ├── resources/sicomp/toolbarCrud.xhtml
        └── WEB-INF/web.xml, beans.xml
```

---

## ▶ Como executar

### Pré-requisitos

- JDK 17 ou superior
- Maven 3.9+ (ou o Maven embutido do NetBeans/IntelliJ)
- PostgreSQL 14+ rodando em `localhost:5432`
- Apache Tomcat 11

### 1. Criar o banco e carregar os dados

```bash
psql -U postgres -f sql/00_create_database.sql
psql -U postgres -d vendas -f sql/01_ddl.sql
psql -U postgres -d vendas -f sql/02_dml.sql

# opcional: confere a árvore e testa as restrições de integridade
psql -U postgres -d vendas -f sql/03_consultas_e_testes.sql
```

> Pelo pgAdmin: crie o banco `vendas` e execute `01_ddl.sql` e `02_dml.sql` no Query Tool, nessa ordem.

### 2. Copiar as imagens de exemplo

As imagens enviadas ficam **fora do WAR**, na pasta `~/vendas-uploads/produtos`, para não se perderem a cada novo
deploy. Copie as imagens da carga inicial para lá:

```bash
# Linux / macOS
mkdir -p ~/vendas-uploads/produtos
cp sql/imagens/* ~/vendas-uploads/produtos/
```

```powershell
# Windows (PowerShell)
New-Item -ItemType Directory -Force "$HOME\vendas-uploads\produtos"
Copy-Item sql\imagens\* "$HOME\vendas-uploads\produtos\"
```

Para usar outra pasta, inicie o Tomcat com `-Dvendas.upload.dir=/outra/pasta` ou defina a variável de ambiente
`VENDAS_UPLOAD_DIR`.

### 3. Conferir a conexão com o banco

Valores padrão em `src/main/resources/META-INF/persistence.xml`:

| Propriedade | Valor padrão | Para trocar sem editar o arquivo |
|---|---|---|
| URL | `jdbc:postgresql://localhost:5432/vendas` | `VENDAS_DB_URL` ou `-Dvendas.db.url=...` |
| Usuário | `postgres` | `VENDAS_DB_USER` ou `-Dvendas.db.user=...` |
| Senha | `123456` | `VENDAS_DB_PASSWORD` ou `-Dvendas.db.password=...` |

### 4. Compilar e publicar

**Pelo NetBeans (como no projeto base):** abra a pasta do projeto, confira se o Tomcat 11 está em
*Tools → Servers* e use **Run**.

**Pelo terminal:**

```bash
mvn clean package
cp target/ppw2-java-web-maven.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/startup.sh      # Windows: startup.bat
```

### 5. Acessar

<http://localhost:8080/ppw2-java-web-maven/>

---

## 📸 Capturas de tela

Telas reais da aplicação rodando com os dados de `sql/02_dml.sql`.

| Tela | Captura |
|---|---|
| Painel inicial | ![Dashboard](docs/screenshots/01-dashboard.jpg) |
| Marcas: listagem com filtros e situação | ![Listagem de marcas](docs/screenshots/02-marcas-lista.jpg) |
| Marcas: validação de nome duplicado | ![Nome duplicado](docs/screenshots/03-marcas-duplicada.jpg) |
| Categorias: árvore com caminho hierárquico | ![Listagem de categorias](docs/screenshots/04-categorias-lista.jpg) |
| Categorias: select hierárquico no cadastro | ![Select hierárquico](docs/screenshots/05-categorias-select.jpg) |
| Categorias: exclusão bloqueada (growl) | ![Exclusão bloqueada](docs/screenshots/06-categorias-exclusao-bloqueada.jpg) |
| Categorias: diálogo "Ver árvore" | ![Árvore](docs/screenshots/07-categorias-arvore.jpg) |
| Produtos: listagem com miniaturas | ![Listagem de produtos](docs/screenshots/08-produtos-lista.jpg) |
| Produtos: cadastro com upload e pré-visualização | ![Cadastro de produto](docs/screenshots/09-produtos-cadastro.jpg) |
| Confirmação antes de excluir | ![Confirmação](docs/screenshots/10-confirmacao-exclusao.jpg) |

---

## ✅ Regras de negócio implementadas

**Marca**
- Nome obrigatório (até 100 caracteres) e **único sem diferenciar maiúsculas**: "Samsung" e "SAMSUNG" são o mesmo
  nome. A regra é checada no `MarcaService` e garantida no banco por um índice único em `lower(nome)`.
- Excluir uma marca **sem produtos** apaga o registro (exclusão física).
- Excluir uma marca **com produtos** a inativa (`ativo = false`, exclusão lógica) e avisa quantos produtos ela tem.
- Marcas inativas não aparecem para novos produtos. Um produto antigo pode continuar com a marca.

**Categoria**
- Subcategorias em quantos níveis forem necessários. O campo `categoria_id` é nulo nas raízes.
- **Sem ciclos.** Ao editar, o select de pai esconde a própria categoria e todas as descendentes. O `CategoriaService`
  confere isso de novo subindo pela árvore, e uma **trigger** no PostgreSQL impede ciclos mesmo fora da aplicação.
- Não pode haver duas categorias com o mesmo nome **debaixo do mesmo pai**.
- Categoria com **subcategorias** ou **produtos** não pode ser excluída. O growl explica o motivo e quantos itens
  dependem dela.

**Produto**
- Nome obrigatório, **preço > 0**, **estoque ≥ 0**, marca e categoria obrigatórias (`@ManyToOne` com FK `NOT NULL`).
- As regras ficam em três camadas: Bean Validation na tela, o service e as `CHECK constraints` do banco.

---

## 🔒 Segurança do upload de imagens

Implementado em `br.edu.vendas.util.ArmazenamentoImagem` e `controller.ImagemServlet`:

1. **Tipos permitidos:** JPG, PNG e WEBP. O navegador filtra com `accept` e `allowTypes` e o servidor confere de novo.
2. **Tamanho máximo:** 2 MB, checado no `p:fileUpload` (`sizeLimit`) e no servidor.
3. **Conteúdo real:** os primeiros bytes do arquivo precisam ter a assinatura de JPG, PNG ou WEBP, então um arquivo
   renomeado para `.png` é recusado.
4. **Nome aleatório:** o arquivo é gravado como `UUID.extensão`. O nome enviado pelo usuário é ignorado, o que impede
   sobrescrever arquivos e usar caminhos como `../../`.
5. **Fora do WAR:** as imagens ficam em `~/vendas-uploads/produtos` e são servidas pelo `ImagemServlet` em
   `/imagens/<uuid>.<ext>`. O servlet só aceita nomes nesse formato.
6. **Sem arquivos órfãos:** a imagem enviada só vale ao clicar em **Salvar**. Voltar sem salvar apaga o upload, trocar
   a imagem apaga a antiga e excluir o produto apaga a imagem dele.

---

## 🗄 Scripts SQL

| Arquivo | Conteúdo |
|---|---|
| `sql/00_create_database.sql` | Cria o banco `vendas` (UTF-8) |
| `sql/01_ddl.sql` | Tabelas, PKs, FKs `ON DELETE RESTRICT`, `CHECK` de preço e estoque, índices únicos e a trigger anti-ciclo |
| `sql/02_dml.sql` | Carga de testes: 9 marcas (1 inativa), 15 categorias em até 4 níveis e 14 produtos (10 com imagem) |
| `sql/03_consultas_e_testes.sql` | Árvore com caminho (CTE recursiva), produtos por categoria e testes que confirmam as restrições sem alterar dados |
| `sql/imagens/` | Imagens de exemplo em JPG, PNG e WEBP usadas pela carga inicial |

Árvore da carga inicial:

```
Casa e Cozinha
-- Panelas
-- Utensílios
Eletrônicos
-- Celulares e Smartphones
-- Informática
-- -- Notebooks
-- -- Periféricos
-- -- -- Mouses
-- -- -- Teclados
-- TV e Vídeo
Moda
-- Calçados
-- -- Tênis Esportivos
-- Roupas
```

---

## 🌳 Histórico de commits

O desenvolvimento foi feito em commits pequenos e progressivos, no padrão *Conventional Commits*
(`feat`, `fix`, `refactor`, `build`, `chore`, `docs`):

1. Importação do projeto base e `.gitignore`
2. Dependências (Hibernate e Hibernate Validator) e reorganização dos pacotes
3. Infraestrutura JPA (persistence.xml, produtor de `EntityManager`, `@Transacional`)
4. Entidades, scripts SQL e DAOs
5. Template, CRUD de Marca, CRUD de Categoria, upload seguro e CRUD de Produto
6. Painel inicial, correções e documentação

Use `git log --oneline` para ver a lista completa.

---

## 🩺 Problemas comuns

| Sintoma | Causa provável e solução |
|---|---|
| Growl "Não foi possível carregar os dados" | PostgreSQL parado, banco `vendas` não criado ou senha diferente de `123456`. Confira o passo 3. |
| `relation "tb_marca" does not exist` no console | Os scripts `01_ddl.sql` e `02_dml.sql` não foram executados no banco `vendas`. |
| Miniaturas aparecem vazias | As imagens de exemplo não foram copiadas para `~/vendas-uploads/produtos` (passo 2). |
| Erro ao subir no Tomcat 10 | O projeto base usa Jakarta Faces 4.1 (Jakarta EE 11): use o **Tomcat 11**. |
| Upload recusado | Só são aceitas imagens JPG, PNG ou WEBP de até 2 MB. |
