-- Esquema público con V5 a V7. Revierte únicamente los permisos de este grupo.
BEGIN;
-- Retirar previamente las membresías del grupo.
REVOKE USAGE ON SCHEMA public FROM incidentes_api_runtime;
REVOKE SELECT,INSERT,UPDATE ON public.usuarios,public.firmantes,public.incidentes,
 public.boletines_admin FROM incidentes_api_runtime;
REVOKE SELECT,INSERT ON public.imagenes,public.expediente_firmantes FROM incidentes_api_runtime;
REVOKE INSERT ON public.incidente_asignaciones FROM incidentes_api_runtime;
DO $$
DECLARE secuencia regclass; tabla text;
BEGIN
 FOREACH tabla IN ARRAY ARRAY['usuarios','firmantes','incidentes','boletines_admin','imagenes','incidente_asignaciones']
 LOOP
  secuencia := pg_get_serial_sequence('public.' || tabla,'id');
  IF secuencia IS NOT NULL THEN EXECUTE format('REVOKE USAGE ON SEQUENCE %s FROM incidentes_api_runtime', secuencia); END IF;
 END LOOP;
END $$;
DROP ROLE incidentes_api_runtime;
COMMIT;
