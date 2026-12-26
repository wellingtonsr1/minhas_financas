# Data Model — SPEC 003 Categorias

## Entidade: Category

| Campo | Tipo | Descrição |
|---|---|---|
| id | Long (PK, auto) | Identificador único |
| name | String | Nome da categoria (1 a 40 caracteres) |
| type | CategoryType | income ou expense |
| parentId | Long? | FK para categoria pai (null se raiz) |
| colorArgb | Int | Cor em ARGB |
| iconKey | String | Chave do ícone no Design System |
| status | CategoryStatus | active ou archived |
| sortOrder | Int | Ordem de exibição |
| createdAt | Long (epoch ms) | Data de criação |
| archivedAt | Long? (epoch ms) | Data de arquivamento |

## Enum: CategoryType

- income
- expense

## Enum: CategoryStatus

- active
- archived

## Tabela Room: categories

```sql
CREATE TABLE categories (
  id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
  name TEXT NOT NULL,
  type TEXT NOT NULL,
  parentId INTEGER,
  colorArgb INTEGER NOT NULL,
  iconKey TEXT NOT NULL,
  status TEXT NOT NULL,
  sortOrder INTEGER NOT NULL,
  createdAt INTEGER NOT NULL,
  archivedAt INTEGER,
  FOREIGN KEY (parentId) REFERENCES categories(id)
);

CREATE INDEX index_categories_type_status ON categories(type, status);
CREATE INDEX index_categories_parentId ON categories(parentId);
```

## Migração Room 2 → 3

Adiciona a tabela `categories` sem alterar as tabelas existentes. Sem perda de dados.

## Validações

- name não vazio e com no máximo 40 caracteres.
- type obrigatório.
- colorArgb e iconKey com valores padrão se não informados.
- parentId deve referenciar categoria existente do mesmo type (decisão pendente).