-- ============================================================================
-- Обложки поездок (trips.cover_url + публичный Supabase Storage bucket trip-covers)
-- ============================================================================

ALTER TABLE public.trips
  ADD COLUMN IF NOT EXISTS cover_url text;

INSERT INTO storage.buckets (id, name, public)
VALUES ('trip-covers', 'trip-covers', true)
ON CONFLICT (id) DO UPDATE SET public = true;

DROP POLICY IF EXISTS trip_covers_read_public ON storage.objects;
CREATE POLICY trip_covers_read_public ON storage.objects
  FOR SELECT USING (bucket_id = 'trip-covers');

DROP POLICY IF EXISTS trip_covers_insert_auth ON storage.objects;
CREATE POLICY trip_covers_insert_auth ON storage.objects
  FOR INSERT TO authenticated
  WITH CHECK (bucket_id = 'trip-covers');

DROP POLICY IF EXISTS trip_covers_update_auth ON storage.objects;
CREATE POLICY trip_covers_update_auth ON storage.objects
  FOR UPDATE TO authenticated
  USING (bucket_id = 'trip-covers');
