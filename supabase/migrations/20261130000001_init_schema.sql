-- ============================================================================
-- Т-Путешествия (Кейс 4) — Инициализация схемы Supabase PostgreSQL + Storage
-- ============================================================================
-- Все денежные значения хранятся строго в копейках (BIGINT), без float/double.
-- Идемпотентность на уровне БД: UNIQUE(idempotency_key) в expenses и settlements.
-- ============================================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ----------------------------------------------------------------------------
-- 1. Вспомогательные функции
-- ----------------------------------------------------------------------------

CREATE OR REPLACE FUNCTION public.generate_short_code(p_length int DEFAULT 6)
RETURNS text
LANGUAGE sql
VOLATILE
AS $$
  SELECT upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, p_length));
$$;

CREATE OR REPLACE FUNCTION public.set_updated_at()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
  NEW.updated_at = now();
  RETURN NEW;
END;
$$;

-- ----------------------------------------------------------------------------
-- 2. Таблицы
-- ----------------------------------------------------------------------------

-- Профили пользователей
CREATE TABLE IF NOT EXISTS public.users (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  name text NOT NULL,
  avatar_preset text NOT NULL DEFAULT 'male'
    CHECK (avatar_preset IN ('male', 'female')),
  active_hat_code text,
  invite_code text NOT NULL UNIQUE DEFAULT public.generate_short_code(6),
  created_at timestamptz NOT NULL DEFAULT now()
);

-- Друзья пользователя (добавление по ссылке или QR-коду, без контактов телефона)
CREATE TABLE IF NOT EXISTS public.friendships (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  friend_id uuid NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  created_at timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT friendships_no_self CHECK (user_id <> friend_id),
  CONSTRAINT friendships_unique_pair UNIQUE (user_id, friend_id)
);

-- Токены устройств для push-уведомлений (FCM)
CREATE TABLE IF NOT EXISTS public.device_tokens (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  fcm_token text NOT NULL UNIQUE,
  platform text NOT NULL CHECK (platform IN ('android', 'ios')),
  updated_at timestamptz NOT NULL DEFAULT now()
);

-- Виртуальные карты пользователя (имитация карт Т-Банка, без реального эквайринга)
CREATE TABLE IF NOT EXISTS public.cards (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  title text NOT NULL,
  last4 text NOT NULL CHECK (char_length(last4) = 4),
  card_style text NOT NULL DEFAULT 'black'
    CHECK (card_style IN ('black', 't_travel', 'debit', 'money')),
  balance_kopecks bigint NOT NULL DEFAULT 0 CHECK (balance_kopecks >= 0),
  created_at timestamptz NOT NULL DEFAULT now()
);

-- Справочник стран (валюты, курсы, обложки, приветствия и украшения аватара)
CREATE TABLE IF NOT EXISTS public.countries (
  code text PRIMARY KEY,
  name text NOT NULL,
  currency_code text NOT NULL,
  exchange_rate_to_rub numeric(12, 4) NOT NULL DEFAULT 1.0,
  cover_url text,
  greeting_phrase text NOT NULL DEFAULT 'Добрый день',
  hat_code text
);

-- Поездки
CREATE TABLE IF NOT EXISTS public.trips (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  title text NOT NULL,
  country_code text NOT NULL REFERENCES public.countries(code),
  start_date date NOT NULL,
  end_date date NOT NULL,
  budget_kopecks bigint CHECK (budget_kopecks IS NULL OR budget_kopecks >= 0),
  status text NOT NULL DEFAULT 'planned'
    CHECK (status IN ('planned', 'active', 'completed')),
  cover_url text,
  payment_card_id uuid REFERENCES public.cards(id) ON DELETE SET NULL,
  invite_code text NOT NULL UNIQUE DEFAULT public.generate_short_code(6),
  created_by uuid NOT NULL REFERENCES public.users(id),
  created_at timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT trips_valid_dates CHECK (end_date >= start_date)
);

-- Участники поездки и роли
CREATE TABLE IF NOT EXISTS public.trip_members (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  trip_id uuid NOT NULL REFERENCES public.trips(id) ON DELETE CASCADE,
  user_id uuid NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  system_role text NOT NULL DEFAULT 'participant'
    CHECK (system_role IN ('organizer', 'participant')),
  travel_role text NOT NULL DEFAULT 'Участник',
  joined_at timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT trip_members_unique UNIQUE (trip_id, user_id)
);

-- Расходы и чеки
CREATE TABLE IF NOT EXISTS public.expenses (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  trip_id uuid NOT NULL REFERENCES public.trips(id) ON DELETE CASCADE,
  paid_by_user_id uuid NOT NULL REFERENCES public.users(id),
  card_id uuid REFERENCES public.cards(id) ON DELETE SET NULL,
  payment_type text NOT NULL DEFAULT 'card'
    CHECK (payment_type IN ('card', 'cash')),
  merchant_name text NOT NULL,
  category text NOT NULL DEFAULT 'Другое',
  merchant_logo_key text,
  address text,
  total_amount_kopecks bigint NOT NULL CHECK (total_amount_kopecks > 0),
  split_amount_kopecks bigint NOT NULL
    CHECK (split_amount_kopecks >= 0 AND split_amount_kopecks <= total_amount_kopecks),
  cashback_kopecks bigint NOT NULL DEFAULT 0 CHECK (cashback_kopecks >= 0),
  split_mode text NOT NULL DEFAULT 'equal'
    CHECK (split_mode IN ('equal', 'custom')),
  is_shared boolean NOT NULL DEFAULT false,
  receipt_url text,
  status text NOT NULL DEFAULT 'active'
    CHECK (status IN ('active', 'disputed', 'settled')),
  dispute_reason text,
  disputed_by uuid REFERENCES public.users(id) ON DELETE SET NULL,
  disputed_at timestamptz,
  occurred_at timestamptz NOT NULL DEFAULT now(),
  idempotency_key uuid NOT NULL UNIQUE,
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now()
);

-- Доли участников в конкретном расходе
CREATE TABLE IF NOT EXISTS public.expense_splits (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  expense_id uuid NOT NULL REFERENCES public.expenses(id) ON DELETE CASCADE,
  user_id uuid NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  share_amount_kopecks bigint NOT NULL CHECK (share_amount_kopecks >= 0),
  CONSTRAINT expense_splits_unique UNIQUE (expense_id, user_id)
);

-- Имитация переводов долгов и запросы оплаты
CREATE TABLE IF NOT EXISTS public.settlements (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  trip_id uuid NOT NULL REFERENCES public.trips(id) ON DELETE CASCADE,
  from_user_id uuid NOT NULL REFERENCES public.users(id),
  to_user_id uuid NOT NULL REFERENCES public.users(id),
  from_card_id uuid REFERENCES public.cards(id) ON DELETE SET NULL,
  amount_kopecks bigint NOT NULL CHECK (amount_kopecks > 0),
  kind text NOT NULL DEFAULT 'transfer'
    CHECK (kind IN ('transfer', 'request')),
  status text NOT NULL DEFAULT 'completed'
    CHECK (status IN ('pending', 'completed')),
  idempotency_key uuid NOT NULL UNIQUE,
  created_at timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT settlements_no_self CHECK (from_user_id <> to_user_id)
);

-- Пункты плана поездки (вкладка «План», согласование маршрута)
CREATE TABLE IF NOT EXISTS public.trip_plan_items (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  trip_id uuid NOT NULL REFERENCES public.trips(id) ON DELETE CASCADE,
  title text NOT NULL,
  estimated_kopecks bigint CHECK (estimated_kopecks IS NULL OR estimated_kopecks >= 0),
  status text NOT NULL DEFAULT 'proposed'
    CHECK (status IN ('proposed', 'approved')),
  created_by uuid NOT NULL REFERENCES public.users(id),
  created_at timestamptz NOT NULL DEFAULT now()
);

-- Уведомления (источник для in-app ленты и триггеров FCM Edge Function)
CREATE TABLE IF NOT EXISTS public.notifications (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  trip_id uuid REFERENCES public.trips(id) ON DELETE CASCADE,
  type text NOT NULL CHECK (
    type IN (
      'expense_shared',
      'expense_updated',
      'expense_disputed',
      'expense_resolved',
      'debt_requested',
      'transfer_completed',
      'member_joined'
    )
  ),
  title text NOT NULL,
  body text NOT NULL,
  payload jsonb NOT NULL DEFAULT '{}'::jsonb,
  is_read boolean NOT NULL DEFAULT false,
  created_at timestamptz NOT NULL DEFAULT now()
);

-- ----------------------------------------------------------------------------
-- 3. Индексы
-- ----------------------------------------------------------------------------

CREATE INDEX IF NOT EXISTS idx_friendships_user ON public.friendships(user_id);
CREATE INDEX IF NOT EXISTS idx_cards_user ON public.cards(user_id);
CREATE INDEX IF NOT EXISTS idx_trips_created_by ON public.trips(created_by);
CREATE INDEX IF NOT EXISTS idx_trip_members_user ON public.trip_members(user_id);
CREATE INDEX IF NOT EXISTS idx_trip_members_trip ON public.trip_members(trip_id);
CREATE INDEX IF NOT EXISTS idx_expenses_trip_occurred ON public.expenses(trip_id, occurred_at DESC);
CREATE INDEX IF NOT EXISTS idx_expenses_paid_by ON public.expenses(paid_by_user_id);
CREATE INDEX IF NOT EXISTS idx_expense_splits_expense ON public.expense_splits(expense_id);
CREATE INDEX IF NOT EXISTS idx_expense_splits_user ON public.expense_splits(user_id);
CREATE INDEX IF NOT EXISTS idx_settlements_trip ON public.settlements(trip_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_trip_plan_items_trip ON public.trip_plan_items(trip_id);
CREATE INDEX IF NOT EXISTS idx_notifications_user_unread ON public.notifications(user_id, is_read, created_at DESC);

-- ----------------------------------------------------------------------------
-- 4. Триггеры
-- ----------------------------------------------------------------------------

DROP TRIGGER IF EXISTS trg_expenses_updated_at ON public.expenses;
CREATE TRIGGER trg_expenses_updated_at
  BEFORE UPDATE ON public.expenses
  FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

DROP TRIGGER IF EXISTS trg_device_tokens_updated_at ON public.device_tokens;
CREATE TRIGGER trg_device_tokens_updated_at
  BEFORE UPDATE ON public.device_tokens
  FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

-- Автоматически добавляем создателя поездки как Организатора
CREATE OR REPLACE FUNCTION public.handle_trip_created()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
BEGIN
  INSERT INTO public.trip_members (trip_id, user_id, system_role, travel_role)
  VALUES (NEW.id, NEW.created_by, 'organizer', 'Организатор')
  ON CONFLICT (trip_id, user_id) DO NOTHING;
  RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_trip_created ON public.trips;
CREATE TRIGGER trg_trip_created
  AFTER INSERT ON public.trips
  FOR EACH ROW EXECUTE FUNCTION public.handle_trip_created();

-- Автоуведомление при оспаривании или снятии спора расхода
CREATE OR REPLACE FUNCTION public.handle_expense_status_change()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
BEGIN
  IF NEW.status = 'disputed' AND OLD.status IS DISTINCT FROM 'disputed' THEN
    INSERT INTO public.notifications (user_id, trip_id, type, title, body, payload)
    SELECT
      tm.user_id,
      NEW.trip_id,
      'expense_disputed',
      'Расход оспорен',
      format('Покупка «%s» отмечена как спорная: %s', NEW.merchant_name, COALESCE(NEW.dispute_reason, 'причина не указана')),
      jsonb_build_object('expense_id', NEW.id, 'disputed_by', NEW.disputed_by)
    FROM public.trip_members tm
    WHERE tm.trip_id = NEW.trip_id
      AND tm.user_id IS DISTINCT FROM NEW.disputed_by;
  ELSIF OLD.status = 'disputed' AND NEW.status = 'active' THEN
    INSERT INTO public.notifications (user_id, trip_id, type, title, body, payload)
    SELECT
      tm.user_id,
      NEW.trip_id,
      'expense_resolved',
      'Спор по расходу решён',
      format('Покупка «%s» снова учитывается в общем расчёте', NEW.merchant_name),
      jsonb_build_object('expense_id', NEW.id)
    FROM public.trip_members tm
    WHERE tm.trip_id = NEW.trip_id;
  END IF;
  RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_expense_status_change ON public.expenses;
CREATE TRIGGER trg_expense_status_change
  AFTER UPDATE OF status ON public.expenses
  FOR EACH ROW EXECUTE FUNCTION public.handle_expense_status_change();

-- Автоуведомление при переводе долга или запросе перевода
CREATE OR REPLACE FUNCTION public.handle_settlement_created()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
  v_from_name text;
  v_to_name text;
BEGIN
  SELECT name INTO v_from_name FROM public.users WHERE id = NEW.from_user_id;
  SELECT name INTO v_to_name FROM public.users WHERE id = NEW.to_user_id;

  IF NEW.kind = 'transfer' AND NEW.status = 'completed' THEN
    INSERT INTO public.notifications (user_id, trip_id, type, title, body, payload)
    VALUES (
      NEW.to_user_id,
      NEW.trip_id,
      'transfer_completed',
      'Поступил перевод долга',
      format('%s перевёл(а) %s ₽', COALESCE(v_from_name, 'Участник'), round(NEW.amount_kopecks / 100.0, 2)),
      jsonb_build_object('settlement_id', NEW.id, 'amount_kopecks', NEW.amount_kopecks)
    );
  ELSIF NEW.kind = 'request' THEN
    INSERT INTO public.notifications (user_id, trip_id, type, title, body, payload)
    VALUES (
      NEW.from_user_id,
      NEW.trip_id,
      'debt_requested',
      'Напоминание о долге',
      format('%s запрашивает перевод %s ₽', COALESCE(v_to_name, 'Организатор'), round(NEW.amount_kopecks / 100.0, 2)),
      jsonb_build_object('settlement_id', NEW.id, 'amount_kopecks', NEW.amount_kopecks)
    );
  END IF;
  RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_settlement_created ON public.settlements;
CREATE TRIGGER trg_settlement_created
  AFTER INSERT ON public.settlements
  FOR EACH ROW EXECUTE FUNCTION public.handle_settlement_created();

-- ----------------------------------------------------------------------------
-- 5. SECURITY DEFINER функции для RLS и клиентских RPC
-- ----------------------------------------------------------------------------

CREATE OR REPLACE FUNCTION public.is_trip_member(p_trip_id uuid)
RETURNS boolean
LANGUAGE sql
SECURITY DEFINER
STABLE
SET search_path = public
AS $$
  SELECT EXISTS (
    SELECT 1 FROM public.trip_members
    WHERE trip_id = p_trip_id AND user_id = auth.uid()
  );
$$;

CREATE OR REPLACE FUNCTION public.is_trip_organizer(p_trip_id uuid)
RETURNS boolean
LANGUAGE sql
SECURITY DEFINER
STABLE
SET search_path = public
AS $$
  SELECT EXISTS (
    SELECT 1 FROM public.trip_members
    WHERE trip_id = p_trip_id
      AND user_id = auth.uid()
      AND system_role = 'organizer'
  );
$$;

-- Вход в поездку по 6-значному коду или QR
CREATE OR REPLACE FUNCTION public.join_trip_by_code(p_invite_code text)
RETURNS uuid
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
  v_trip_id uuid;
  v_user_id uuid := auth.uid();
  v_user_name text;
BEGIN
  IF v_user_id IS NULL THEN
    RAISE EXCEPTION 'Authentication required';
  END IF;

  SELECT id INTO v_trip_id
  FROM public.trips
  WHERE upper(invite_code) = upper(trim(p_invite_code))
  LIMIT 1;

  IF v_trip_id IS NULL THEN
    RAISE EXCEPTION 'Поездка с таким кодом не найдена';
  END IF;

  INSERT INTO public.trip_members (trip_id, user_id, system_role, travel_role)
  VALUES (v_trip_id, v_user_id, 'participant', 'Участник')
  ON CONFLICT (trip_id, user_id) DO NOTHING;

  SELECT name INTO v_user_name FROM public.users WHERE id = v_user_id;

  INSERT INTO public.notifications (user_id, trip_id, type, title, body, payload)
  SELECT
    tm.user_id,
    v_trip_id,
    'member_joined',
    'Новый участник в поездке',
    format('%s присоединился(лась) к поездке', COALESCE(v_user_name, 'Путешественник')),
    jsonb_build_object('joined_user_id', v_user_id)
  FROM public.trip_members tm
  WHERE tm.trip_id = v_trip_id
    AND tm.user_id <> v_user_id;

  RETURN v_trip_id;
END;
$$;

-- Добавление друга по коду/QR (двусторонняя дружба)
CREATE OR REPLACE FUNCTION public.add_friend_by_code(p_invite_code text)
RETURNS uuid
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
  v_friend_id uuid;
  v_user_id uuid := auth.uid();
BEGIN
  IF v_user_id IS NULL THEN
    RAISE EXCEPTION 'Authentication required';
  END IF;

  SELECT id INTO v_friend_id
  FROM public.users
  WHERE upper(invite_code) = upper(trim(p_invite_code))
  LIMIT 1;

  IF v_friend_id IS NULL THEN
    RAISE EXCEPTION 'Пользователь с таким кодом не найден';
  END IF;

  IF v_friend_id = v_user_id THEN
    RETURN v_friend_id;
  END IF;

  INSERT INTO public.friendships (user_id, friend_id)
  VALUES (v_user_id, v_friend_id), (v_friend_id, v_user_id)
  ON CONFLICT (user_id, friend_id) DO NOTHING;

  RETURN v_friend_id;
END;
$$;

-- Атомарное идемпотентное создание траты вместе с долями (для offline-очереди)
-- p_splits: JSON-массив вида [{"user_id": "...", "share_amount_kopecks": 612300}, ...]
CREATE OR REPLACE FUNCTION public.create_expense_with_splits(
  p_trip_id uuid,
  p_paid_by_user_id uuid,
  p_card_id uuid,
  p_payment_type text,
  p_merchant_name text,
  p_category text,
  p_merchant_logo_key text,
  p_address text,
  p_total_amount_kopecks bigint,
  p_split_amount_kopecks bigint,
  p_cashback_kopecks bigint,
  p_split_mode text,
  p_is_shared boolean,
  p_receipt_url text,
  p_occurred_at timestamptz,
  p_idempotency_key uuid,
  p_splits jsonb DEFAULT '[]'::jsonb
)
RETURNS uuid
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
  v_expense_id uuid;
  v_split jsonb;
BEGIN
  IF auth.uid() IS NULL OR NOT public.is_trip_member(p_trip_id) THEN
    RAISE EXCEPTION 'Access denied to trip %', p_trip_id;
  END IF;

  INSERT INTO public.expenses (
    trip_id, paid_by_user_id, card_id, payment_type, merchant_name, category,
    merchant_logo_key, address, total_amount_kopecks, split_amount_kopecks,
    cashback_kopecks, split_mode, is_shared, receipt_url, occurred_at, idempotency_key
  )
  VALUES (
    p_trip_id, p_paid_by_user_id, p_card_id, p_payment_type, p_merchant_name, p_category,
    p_merchant_logo_key, p_address, p_total_amount_kopecks, p_split_amount_kopecks,
    COALESCE(p_cashback_kopecks, 0), p_split_mode, p_is_shared, p_receipt_url,
    COALESCE(p_occurred_at, now()), p_idempotency_key
  )
  ON CONFLICT (idempotency_key) DO NOTHING
  RETURNING id INTO v_expense_id;

  IF v_expense_id IS NULL THEN
    -- Повторный запрос с тем же idempotency_key — возвращаем уже созданную запись без дубля
    SELECT id INTO v_expense_id
    FROM public.expenses
    WHERE idempotency_key = p_idempotency_key;
    RETURN v_expense_id;
  END IF;

  FOR v_split IN SELECT * FROM jsonb_array_elements(COALESCE(p_splits, '[]'::jsonb))
  LOOP
    INSERT INTO public.expense_splits (expense_id, user_id, share_amount_kopecks)
    VALUES (
      v_expense_id,
      (v_split->>'user_id')::uuid,
      (v_split->>'share_amount_kopecks')::bigint
    )
    ON CONFLICT (expense_id, user_id) DO NOTHING;
  END LOOP;

  IF p_is_shared THEN
    INSERT INTO public.notifications (user_id, trip_id, type, title, body, payload)
    SELECT
      (v_split->>'user_id')::uuid,
      p_trip_id,
      'expense_shared',
      'С вами поделили покупку',
      format('%s — ваша доля %s ₽', p_merchant_name, round(((v_split->>'share_amount_kopecks')::bigint) / 100.0, 2)),
      jsonb_build_object('expense_id', v_expense_id)
    FROM jsonb_array_elements(COALESCE(p_splits, '[]'::jsonb)) AS v_split
    WHERE (v_split->>'user_id')::uuid <> p_paid_by_user_id;
  END IF;

  RETURN v_expense_id;
END;
$$;

-- ----------------------------------------------------------------------------
-- 6. Row Level Security (RLS)
-- ----------------------------------------------------------------------------

ALTER TABLE public.users ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.friendships ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.device_tokens ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.cards ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.countries ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.trips ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.trip_members ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.expenses ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.expense_splits ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.settlements ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.trip_plan_items ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.notifications ENABLE ROW LEVEL SECURITY;

-- countries: справочник доступен всем аутентифицированным (и анонимному чтению)
DROP POLICY IF EXISTS countries_read_all ON public.countries;
CREATE POLICY countries_read_all ON public.countries
  FOR SELECT USING (true);

-- users: читать могут авторизованные (чтобы видеть участников/друзей), править только себя
DROP POLICY IF EXISTS users_select_auth ON public.users;
CREATE POLICY users_select_auth ON public.users
  FOR SELECT TO authenticated USING (true);

DROP POLICY IF EXISTS users_insert_self ON public.users;
CREATE POLICY users_insert_self ON public.users
  FOR INSERT TO authenticated WITH CHECK (id = auth.uid());

DROP POLICY IF EXISTS users_update_self ON public.users;
CREATE POLICY users_update_self ON public.users
  FOR UPDATE TO authenticated USING (id = auth.uid()) WITH CHECK (id = auth.uid());

-- friendships
DROP POLICY IF EXISTS friendships_select_own ON public.friendships;
CREATE POLICY friendships_select_own ON public.friendships
  FOR SELECT TO authenticated USING (user_id = auth.uid() OR friend_id = auth.uid());

DROP POLICY IF EXISTS friendships_modify_own ON public.friendships;
CREATE POLICY friendships_modify_own ON public.friendships
  FOR ALL TO authenticated USING (user_id = auth.uid()) WITH CHECK (user_id = auth.uid());

-- device_tokens
DROP POLICY IF EXISTS device_tokens_own ON public.device_tokens;
CREATE POLICY device_tokens_own ON public.device_tokens
  FOR ALL TO authenticated USING (user_id = auth.uid()) WITH CHECK (user_id = auth.uid());

-- cards
DROP POLICY IF EXISTS cards_own ON public.cards;
CREATE POLICY cards_own ON public.cards
  FOR ALL TO authenticated USING (user_id = auth.uid()) WITH CHECK (user_id = auth.uid());

-- trips
DROP POLICY IF EXISTS trips_select_member ON public.trips;
CREATE POLICY trips_select_member ON public.trips
  FOR SELECT TO authenticated USING (public.is_trip_member(id) OR created_by = auth.uid());

DROP POLICY IF EXISTS trips_insert_auth ON public.trips;
CREATE POLICY trips_insert_auth ON public.trips
  FOR INSERT TO authenticated WITH CHECK (created_by = auth.uid());

DROP POLICY IF EXISTS trips_update_organizer ON public.trips;
CREATE POLICY trips_update_organizer ON public.trips
  FOR UPDATE TO authenticated
  USING (public.is_trip_organizer(id) OR created_by = auth.uid())
  WITH CHECK (public.is_trip_organizer(id) OR created_by = auth.uid());

DROP POLICY IF EXISTS trips_delete_organizer ON public.trips;
CREATE POLICY trips_delete_organizer ON public.trips
  FOR DELETE TO authenticated
  USING (public.is_trip_organizer(id) OR created_by = auth.uid());

-- trip_members
DROP POLICY IF EXISTS trip_members_select_member ON public.trip_members;
CREATE POLICY trip_members_select_member ON public.trip_members
  FOR SELECT TO authenticated USING (public.is_trip_member(trip_id));

DROP POLICY IF EXISTS trip_members_insert_organizer_or_self ON public.trip_members;
CREATE POLICY trip_members_insert_organizer_or_self ON public.trip_members
  FOR INSERT TO authenticated WITH CHECK (
    public.is_trip_organizer(trip_id) OR user_id = auth.uid()
  );

DROP POLICY IF EXISTS trip_members_update_organizer ON public.trip_members;
CREATE POLICY trip_members_update_organizer ON public.trip_members
  FOR UPDATE TO authenticated USING (public.is_trip_organizer(trip_id));

DROP POLICY IF EXISTS trip_members_delete_organizer_or_self ON public.trip_members;
CREATE POLICY trip_members_delete_organizer_or_self ON public.trip_members
  FOR DELETE TO authenticated USING (
    public.is_trip_organizer(trip_id) OR user_id = auth.uid()
  );

-- expenses
DROP POLICY IF EXISTS expenses_member_all ON public.expenses;
CREATE POLICY expenses_member_all ON public.expenses
  FOR ALL TO authenticated
  USING (public.is_trip_member(trip_id))
  WITH CHECK (public.is_trip_member(trip_id));

-- expense_splits
DROP POLICY IF EXISTS expense_splits_member_all ON public.expense_splits;
CREATE POLICY expense_splits_member_all ON public.expense_splits
  FOR ALL TO authenticated
  USING (
    EXISTS (
      SELECT 1 FROM public.expenses e
      WHERE e.id = expense_id AND public.is_trip_member(e.trip_id)
    )
  )
  WITH CHECK (
    EXISTS (
      SELECT 1 FROM public.expenses e
      WHERE e.id = expense_id AND public.is_trip_member(e.trip_id)
    )
  );

-- settlements
DROP POLICY IF EXISTS settlements_member_all ON public.settlements;
CREATE POLICY settlements_member_all ON public.settlements
  FOR ALL TO authenticated
  USING (public.is_trip_member(trip_id))
  WITH CHECK (public.is_trip_member(trip_id));

-- trip_plan_items
DROP POLICY IF EXISTS trip_plan_items_member_all ON public.trip_plan_items;
CREATE POLICY trip_plan_items_member_all ON public.trip_plan_items
  FOR ALL TO authenticated
  USING (public.is_trip_member(trip_id))
  WITH CHECK (public.is_trip_member(trip_id));

-- notifications
DROP POLICY IF EXISTS notifications_own ON public.notifications;
CREATE POLICY notifications_own ON public.notifications
  FOR ALL TO authenticated
  USING (user_id = auth.uid())
  WITH CHECK (user_id = auth.uid());

-- ----------------------------------------------------------------------------
-- 7. Supabase Storage (фото чеков)
-- ----------------------------------------------------------------------------

INSERT INTO storage.buckets (id, name, public)
VALUES ('receipts', 'receipts', true)
ON CONFLICT (id) DO NOTHING;

DROP POLICY IF EXISTS receipts_read_auth ON storage.objects;
CREATE POLICY receipts_read_auth ON storage.objects
  FOR SELECT TO authenticated
  USING (bucket_id = 'receipts');

DROP POLICY IF EXISTS receipts_insert_auth ON storage.objects;
CREATE POLICY receipts_insert_auth ON storage.objects
  FOR INSERT TO authenticated
  WITH CHECK (bucket_id = 'receipts');

DROP POLICY IF EXISTS receipts_update_auth ON storage.objects;
CREATE POLICY receipts_update_auth ON storage.objects
  FOR UPDATE TO authenticated
  USING (bucket_id = 'receipts');

-- ----------------------------------------------------------------------------
-- 8. Supabase Realtime (синхронизация между устройствами)
-- ----------------------------------------------------------------------------

DO $$
DECLARE
  v_table text;
  v_tables text[] := ARRAY[
    'trips',
    'trip_members',
    'expenses',
    'expense_splits',
    'settlements',
    'trip_plan_items',
    'notifications'
  ];
BEGIN
  FOREACH v_table IN ARRAY v_tables
  LOOP
    BEGIN
      EXECUTE format('ALTER PUBLICATION supabase_realtime ADD TABLE public.%I', v_table);
    EXCEPTION
      WHEN duplicate_object THEN NULL;
    END;
  END LOOP;
END;
$$;
