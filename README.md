### LTREE (path) search

1. Ad Ltree support for Postgres. If the extension does not exists when starting the app using
   JPA ddl-auto: update/create-drop ⇒ will throw exception. So start the databse first using this file:
   [compose.yaml](compose/compose.yaml) and then execute this script:
```sql
CREATE EXTENSION IF NOT EXISTS ltree;
```
2. verify if Ltree extension was added to the database:
```sql
SELECT *
FROM pg_extension
WHERE extname = 'ltree';
```
3. add GIST index on Skill table on column → path
```sql
CREATE INDEX gist_index_path ON skills2 USING GIST (path);
```

### Blaze persistence
#### CTE
1. https://github.com/Blazebit/blaze-persistence/discussions/1769
2. https://stackoverflow.com/questions/67302342/how-to-avoid-n1-problem-with-native-sql-query-in-springboot-with-hibernate/67336967#67336967
3. https://persistence.blazebit.com/documentation/1.6/entity-view/manual/en_US/#spring-data-integration
4. https://stackoverflow.com/questions/30088649/how-to-use-multiple-join-fetch-in-one-jpql-query