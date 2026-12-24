-- Esquema público con V5 a V7. Solo crea un grupo, no modifica cuentas existentes.
BEGIN;
CREATE ROLE incidentes_api_runtime NOLOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOBYPASSRLS;
GRANT USAGE ON SCHEMA public TO incidentes_api_runtime;
GRANT SELECT,INSERT,UPDATE ON public.usuarios,public.firmantes,public.incidentes,
 public.boletines_admin TO incidentes_api_runtime;
GRANT SELECT,INSERT ON public.imagenes,public.expediente_firmantes TO incidentes_api_runtime;
GRANT INSERT ON public.incidente_asignaciones TO incidentes_api_runtime;
DO $$
DECLARE secuencia regclass; tabla text;
BEGIN
 FOREACH tabla IN ARRAY ARRAY['usuarios','firmantes','incidentes','boletines_admin','imagenes','incidente_asignaciones']
 LOOP
  secuencia := pg_get_serial_sequence('public.' || tabla,'id');
  IF secuencia IS NOT NULL THEN EXECUTE format('GRANT USAGE ON SEQUENCE %s TO incidentes_api_runtime', secuencia); END IF;
 END LOOP;
END $$;
COMMIT;
