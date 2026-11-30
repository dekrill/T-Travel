-- ============================================================================
-- Фикс прав редактирования поездки и бэкфилл организаторов в trip_members
-- ============================================================================

-- 1. Восстанавливаем отсутствующие записи организатора для уже созданных поездок
INSERT INTO public.trip_members (trip_id, user_id, system_role, travel_role)
SELECT id, created_by, 'organizer', 'Организатор'
FROM public.trips
ON CONFLICT (trip_id, user_id) DO NOTHING;

-- 2. Разрешаем обновлять и удалять поездку как по роли organizer, так и создателю (created_by = auth.uid())
DROP POLICY IF EXISTS trips_update_organizer ON public.trips;
CREATE POLICY trips_update_organizer ON public.trips
  FOR UPDATE TO authenticated
  USING (public.is_trip_organizer(id) OR created_by = auth.uid())
  WITH CHECK (public.is_trip_organizer(id) OR created_by = auth.uid());

DROP POLICY IF EXISTS trips_delete_organizer ON public.trips;
CREATE POLICY trips_delete_organizer ON public.trips
  FOR DELETE TO authenticated
  USING (public.is_trip_organizer(id) OR created_by = auth.uid());
