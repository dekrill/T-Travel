-- ============================================================================
-- Публичное чтение фото чеков из Supabase Storage bucket receipts
-- ============================================================================

INSERT INTO storage.buckets (id, name, public)
VALUES ('receipts', 'receipts', true)
ON CONFLICT (id) DO UPDATE SET public = true;

DROP POLICY IF EXISTS receipts_read_public ON storage.objects;
CREATE POLICY receipts_read_public ON storage.objects
  FOR SELECT USING (bucket_id = 'receipts');

DROP POLICY IF EXISTS receipts_insert_auth ON storage.objects;
CREATE POLICY receipts_insert_auth ON storage.objects
  FOR INSERT TO authenticated
  WITH CHECK (bucket_id = 'receipts');

DROP POLICY IF EXISTS receipts_update_auth ON storage.objects;
CREATE POLICY receipts_update_auth ON storage.objects
  FOR UPDATE TO authenticated
  USING (bucket_id = 'receipts');
