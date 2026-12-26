# Contratos — SPEC 003 Categorias

## CategoryRepository

- `observeAll(type: CategoryType?, status: CategoryStatus?): Flow<List<Category>>`
- `observeById(id: Long): Flow<Category?>`
- `observeChildren(parentId: Long): Flow<List<Category>>`
- `create(category: Category): Long`
- `update(category: Category)`
- `archive(id: Long, archivedAt: Long)`
- `reactivate(id: Long)`

## Validações de entrada

- Nome: 1 a 40 caracteres.
- Tipo: obrigatório.
- Duplicidade: aviso, permite salvar.