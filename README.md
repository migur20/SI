# Rodar antes para preparar base de dados
psql -U postgres -d postgres -f sql/01_ddl_schema.sql

psql -U postgres -d postgres -f sql/02_dml_instancia.sql