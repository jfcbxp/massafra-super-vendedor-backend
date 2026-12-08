# Massafra Super Vendedor Backend

## Configuration

Provide the following environment variables before starting the application:

- `REDIS_HOST` and `REDIS_PASSWORD`
- `MSSQLDB_HOST`, `MSSQLDB_DBNAME`, `MSSQLDB_USERNAME`, and `MSSQLDB_PASSWORD`
- `PASSWORD_HASH_SECRET` and `JWT_SIGNING_SECRET`
- `BASE_PROTHEUS_URL`, `BASE_PROTHEUS_USER`, and `BASE_PROTHEUS_PASS`

`JWT_SIGNING_SECRET` must contain at least 64 bytes for HS512 signing. Do not commit credentials or production secrets.

## Tests and package

Run the unit tests and build the application with:

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

## Quote creation

The authenticated app uses these endpoints under `/super-vendedor`:

- `GET /cliente/documento/{cpfOuCnpj}?page=0&size=10` searches customers by CPF/CNPJ.
- `GET /cliente/pesquisa/{pesquisa}?page=0&size=10` searches customers by name/code.
- `GET /produto/{pesquisa}?page=0&size=10` searches products available in price table 1.
- `POST /orcamento` creates a quote in Protheus through `POST /APIORC/v1/orcamento`.

The search endpoints return `content`, `page`, `size`, `totalElements`,
`totalPages`, `hasNext`, and `hasPrevious`. Pages are zero-based; the API
defaults to 10 results and limits requests to 50 results per page.
Product results include barcode, reference, brand, sale factor, price table 1,
other catalog prices, summary stock, and physical/reserved/available stock by
branch and warehouse.

The backend refreshes a Redis snapshot of products and customers daily at 06:00
in the `America/Sao_Paulo` time zone. A completed snapshot replaces the previous
one atomically; a failed refresh leaves the last successful snapshot available.
If SQL Server becomes unavailable while the backend is running, product and
customer searches and the local quote validations can use that snapshot.
Creating a quote still requires Protheus to accept it; the snapshot does not
confirm or queue an official quote.

Before enabling customer and product search, apply `src/main/resources/sql/cliente.sql`,
`src/main/resources/sql/produto.sql`, and `src/main/resources/sql/estoque_produto.sql`
to the SQL Server database used by the backend. These scripts create or update the
`dbo.SUPER_VENDEDOR_CLIENTES`, `dbo.SUPER_VENDEDOR_PRODUTOS`, and
`dbo.SUPER_VENDEDOR_ESTOQUE_PRODUTOS` views.

For seller-specific sales metrics, meta, and the customer wallet, apply
`src/main/resources/sql/vendas.sql` first, then `meta.sql`, `carteira.sql`, and
`totalizador_carteira.sql`. The app-owned `dbo.SUPER_VENDEDOR_VENDAS` view reads
Protheus sales records directly; `dbo.SUPER_VENDEDOR_META` calculates each seller's
period totals from ZA9 targets, those sales, and returns. The wallet views are
`dbo.SUPER_VENDEDOR_CARTEIRA_CLIENTES` and
`dbo.SUPER_VENDEDOR_TOTALIZADOR_CARTEIRA`.

The other application views also use the `dbo.SUPER_VENDEDOR_` prefix:
`faturamento.sql` creates `dbo.SUPER_VENDEDOR_FATURAMENTO`, `usuarios.sql`
creates `dbo.SUPER_VENDEDOR_USUARIOS`.

To remove appointment views installed by older versions, run
`src/main/resources/sql/remover_agendamentos.sql`. Reapply `carteira.sql` to
remove the retired appointment column from the wallet view.

The request contains optional customer codes and product quantities only; prices
are always revalidated by the backend and Protheus. If no customer is selected,
the ADVPL endpoint resolves the default customer and store from `MV_CLIPAD` and
`MV_LOJAPAD` (fallbacks `000001` and `01`). The seller comes from the authenticated
JWT, and the branch is derived from the seller's current meta. Quotes use price
table 1, do not accept manual discounts, and are registered with payment form `CS`.

Example request:

```json
{
  "codigoCliente": "C001",
  "lojaCliente": "01",
  "itens": [
    {
      "codigoProduto": "P001",
      "quantidade": 2
    }
  ]
}
```
