-- ============================================================================
-- Разрешаем прямые переводы друзьям без привязки к поездке (trip_id IS NULL)
-- ============================================================================

ALTER TABLE public.settlements
  ALTER COLUMN trip_id DROP NOT NULL;

DROP POLICY IF EXISTS settlements_member_all ON public.settlements;
CREATE POLICY settlements_member_all ON public.settlements
  FOR ALL TO authenticated
  USING (
    (trip_id IS NOT NULL AND public.is_trip_member(trip_id))
    OR (trip_id IS NULL AND (from_user_id = auth.uid() OR to_user_id = auth.uid()))
  )
  WITH CHECK (
    (trip_id IS NOT NULL AND public.is_trip_member(trip_id))
    OR (trip_id IS NULL AND from_user_id = auth.uid())
  );
