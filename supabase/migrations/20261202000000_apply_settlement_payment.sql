-- ============================================================================
-- Частичное погашение долга.
--
-- Раньше клиент превращал запрос (kind = 'request', status = 'pending')
-- в выполненный перевод, записывая в него фактическую сумму. Из-за этого
-- при частичной оплате остаток долга терялся, и кнопка «Гасить долг»
-- исчезала вместе с pending-запросом.
--
-- Теперь перевод создаётся отдельной строкой kind = 'transfer', а запросы
-- уменьшаются на фактически оплаченную сумму. Если запрос погашен частично,
-- он остаётся pending с остатком. Всё выполняется атомарно в одной функции.
-- ============================================================================

CREATE OR REPLACE FUNCTION public.apply_settlement_payment(
  p_request_ids uuid[],
  p_amount_kopecks bigint,
  p_from_card_id uuid DEFAULT NULL,
  p_trip_id uuid DEFAULT NULL,
  p_to_user_id uuid DEFAULT NULL,
  p_idempotency_key uuid DEFAULT gen_random_uuid()
)
RETURNS void
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
  v_user_id uuid := auth.uid();
  v_remaining bigint := p_amount_kopecks;
  v_request public.settlements%ROWTYPE;
  v_covered bigint;
  v_remainder bigint;
  v_trip_id uuid := p_trip_id;
  v_to_user_id uuid := p_to_user_id;
BEGIN
  IF v_user_id IS NULL THEN
    RAISE EXCEPTION 'Authentication required';
  END IF;

  IF p_amount_kopecks IS NULL OR p_amount_kopecks <= 0 THEN
    RAISE EXCEPTION 'Amount must be positive';
  END IF;

  -- Идемпотентность: повторный вызов не должен ещё раз уменьшать запросы.
  IF EXISTS (
    SELECT 1 FROM public.settlements WHERE idempotency_key = p_idempotency_key
  ) THEN
    RETURN;
  END IF;

  FOR v_request IN
    SELECT *
    FROM public.settlements
    WHERE id = ANY(COALESCE(p_request_ids, ARRAY[]::uuid[]))
      AND kind = 'request'
      AND status = 'pending'
      AND from_user_id = v_user_id
      AND (p_to_user_id IS NULL OR to_user_id = p_to_user_id)
    ORDER BY created_at, id
    FOR UPDATE
  LOOP
    EXIT WHEN v_remaining <= 0;

    v_trip_id := COALESCE(v_trip_id, v_request.trip_id);
    v_to_user_id := COALESCE(v_to_user_id, v_request.to_user_id);

    v_covered := LEAST(v_remaining, v_request.amount_kopecks);
    v_remainder := v_request.amount_kopecks - v_covered;

    IF v_remainder > 0 THEN
      -- Частичное погашение: запрос остаётся pending с остатком.
      UPDATE public.settlements
      SET amount_kopecks = v_remainder
      WHERE id = v_request.id;
    ELSE
      -- Запрос закрыт полностью.
      DELETE FROM public.settlements WHERE id = v_request.id;
    END IF;

    v_remaining := v_remaining - v_covered;
  END LOOP;

  IF v_to_user_id IS NULL OR v_to_user_id = v_user_id THEN
    RAISE EXCEPTION 'Cannot determine transfer recipient';
  END IF;

  -- Сохраняем ту же защиту, что и в RLS: перевод в рамках поездки
  -- разрешён только её участникам.
  IF v_trip_id IS NOT NULL AND NOT public.is_trip_member(v_trip_id) THEN
    RAISE EXCEPTION 'Not a trip member';
  END IF;

  -- Фактический перевод всегда фиксируется отдельной строкой.
  INSERT INTO public.settlements (
    trip_id,
    from_user_id,
    to_user_id,
    from_card_id,
    amount_kopecks,
    kind,
    status,
    idempotency_key
  ) VALUES (
    v_trip_id,
    v_user_id,
    v_to_user_id,
    p_from_card_id,
    p_amount_kopecks,
    'transfer',
    'completed',
    p_idempotency_key
  );
END;
$$;

REVOKE ALL ON FUNCTION public.apply_settlement_payment(uuid[], bigint, uuid, uuid, uuid, uuid) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION public.apply_settlement_payment(uuid[], bigint, uuid, uuid, uuid, uuid) TO authenticated;
