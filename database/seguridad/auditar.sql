-- Solo lectura. Conectar con la identidad de ejecución. Mantener la salida privada.
SELECT current_user, session_user, rolsuper, rolbypassrls, rolcreaterole, rolcreatedb
FROM pg_roles WHERE rolname=current_user;
SELECT c.relname, c.relkind, pg_has_role(current_user,c.relowner,'USAGE') AS derechos_propietario,
 c.relrowsecurity, row_security_active(c.oid) AS rls_efectiva,
 has_table_privilege(c.oid,'SELECT') AS lectura, has_table_privilege(c.oid,'INSERT') AS alta,
 has_table_privilege(c.oid,'UPDATE') AS cambio, has_table_privilege(c.oid,'DELETE') AS baja,
 has_table_privilege(c.oid,'TRUNCATE') AS vaciado
FROM pg_class c JOIN pg_namespace ns ON ns.oid=c.relnamespace
WHERE ns.nspname='public' AND c.relkind IN ('r','p','v','m');
SELECT table_name,column_name,privilege_type FROM information_schema.column_privileges
WHERE table_schema='public' AND grantee IN (SELECT rolname FROM pg_roles WHERE pg_has_role(oid,'USAGE'));
SELECT p.proname,p.prosecdef,has_function_privilege(p.oid,'EXECUTE') AS puede_ejecutar
FROM pg_proc p JOIN pg_namespace ns ON p.pronamespace=ns.oid WHERE ns.nspname IN ('public','nexo_control');
SELECT ssl,version,cipher FROM pg_stat_ssl WHERE pid=pg_backend_pid();
