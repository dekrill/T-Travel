-- ============================================================================
-- Разрешаем любому участнику поездки загружать и обновлять обложку (cover_url)
-- ============================================================================

CREATE OR REPLACE FUNCTION public.update_trip_cover(
  p_trip_id uuid,
  p_cover_url text
)
RETURNS SETOF public.trips
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
  v_user_id uuid := auth.uid();
BEGIN
  IF v_user_id IS NULL THEN
    RAISE EXCEPTION 'Authentication required';
  END IF;

  IF NOT (
    public.is_trip_member(p_trip_id)
    OR EXISTS (
      SELECT 1 FROM public.trips
      WHERE id = p_trip_id AND created_by = v_user_id
    )
  ) THEN
    RAISE EXCEPTION 'Только участники поездки могут менять обложку';
  END IF;

  RETURN QUERY
  UPDATE public.trips
  SET cover_url = p_cover_url
  WHERE id = p_trip_id
  RETURNING *;
END;
$$;

REVOKE ALL ON FUNCTION public.update_trip_cover(uuid, text) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION public.update_trip_cover(uuid, text) TO authenticated;
