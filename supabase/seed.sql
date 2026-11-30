-- ============================================================================
-- Стартовый справочник стран и опциональные демо-данные под макет Figma
-- ============================================================================

-- 1. Справочник стран (обязательно накатить после основной миграции)
INSERT INTO public.countries (code, name, currency_code, exchange_rate_to_rub, greeting_phrase, hat_code)
VALUES
  ('JP', 'Япония',   'JPY', 0.6500, 'Конничива',  'hat_japan'),
  ('CN', 'Китай',    'CNY', 13.8000, 'Нихао',     'hat_china'),
  ('TH', 'Тайланд',  'THB', 2.9500, 'Саватди',    'hat_thailand'),
  ('BY', 'Беларусь', 'BYN', 30.2000, 'Добры дзень', 'hat_belarus'),
  ('TR', 'Турция',   'TRY', 2.8500, 'Мерхаба',    'hat_turkey'),
  ('AE', 'ОАЭ',      'AED', 27.1000, 'Салам',     'hat_uae')
ON CONFLICT (code) DO UPDATE SET
  name = EXCLUDED.name,
  currency_code = EXCLUDED.currency_code,
  exchange_rate_to_rub = EXCLUDED.exchange_rate_to_rub,
  greeting_phrase = EXCLUDED.greeting_phrase,
  hat_code = EXCLUDED.hat_code;

-- ============================================================================
-- 2. Опциональные демо-данные (Кирилл, Полина, Ева, Евгений + поездка ЧУВАЧКИ)
-- Запускайте при необходимости для тестирования UI без ручного ввода.
-- В продакшен/демо с реальным Auth лучше создавать users с id = auth.uid().
-- ============================================================================
DO $$
DECLARE
  v_kirill_id uuid := '11111111-1111-4111-8111-111111111111';
  v_polina_id uuid := '22222222-2222-4222-8222-222222222222';
  v_eva_id    uuid := '33333333-3333-4333-8333-333333333333';
  v_evg_id    uuid := '44444444-4444-4444-8444-444444444444';

  v_card_black  uuid := 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1';
  v_card_travel uuid := 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa2';

  v_trip_jp uuid := 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbb1';
  v_trip_cn uuid := 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbb2';
  v_trip_th uuid := 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbb3';
  v_trip_by uuid := 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbb4';

  v_exp_asics uuid := 'cccccccc-cccc-4ccc-8ccc-ccccccccccc1';
  v_exp_rt    uuid := 'cccccccc-cccc-4ccc-8ccc-ccccccccccc2';
BEGIN
  INSERT INTO public.users (id, name, avatar_preset, active_hat_code, invite_code)
  VALUES
    (v_kirill_id, 'Кирилл',  'male',   NULL,        'KIRILL'),
    (v_polina_id, 'Полина',  'female', 'hat_china', 'POLINA'),
    (v_eva_id,    'Ева',     'female', NULL,        'EVA001'),
    (v_evg_id,    'Евгений', 'male',   NULL,        'EVGENY')
  ON CONFLICT (id) DO NOTHING;

  INSERT INTO public.friendships (user_id, friend_id)
  VALUES
    (v_kirill_id, v_polina_id), (v_polina_id, v_kirill_id),
    (v_kirill_id, v_eva_id),    (v_eva_id, v_kirill_id),
    (v_kirill_id, v_evg_id),    (v_evg_id, v_kirill_id)
  ON CONFLICT DO NOTHING;

  INSERT INTO public.cards (id, user_id, title, last4, card_style, balance_kopecks)
  VALUES
    (v_card_black,  v_kirill_id, 'Black',    '2847', 'black',    4713345),
    (v_card_travel, v_kirill_id, 'T-travel', '1345', 't_travel', 4752300)
  ON CONFLICT (id) DO NOTHING;

  INSERT INTO public.trips (id, title, country_code, start_date, end_date, budget_kopecks, status, payment_card_id, invite_code, created_by)
  VALUES
    (v_trip_jp, 'ЧУВАЧКИ',  'JP', '2026-11-30', '2026-12-14', 15000000, 'active',    v_card_black, 'JP2026', v_kirill_id),
    (v_trip_cn, 'Китай',    'CN', '2026-06-01', '2026-06-15', 12000000, 'completed', v_card_black, 'CN2026', v_kirill_id),
    (v_trip_th, 'Тайланд',  'TH', '2025-11-01', '2025-11-22', 18000000, 'completed', v_card_black, 'TH2025', v_kirill_id),
    (v_trip_by, 'Беларусь', 'BY', '2025-05-01', '2025-05-08',  6000000, 'completed', v_card_black, 'BY2025', v_kirill_id)
  ON CONFLICT (id) DO NOTHING;

  INSERT INTO public.trip_members (trip_id, user_id, system_role, travel_role)
  VALUES
    (v_trip_jp, v_polina_id, 'participant', 'Переводчик'),
    (v_trip_jp, v_eva_id,    'participant', 'Душа компании'),
    (v_trip_cn, v_polina_id, 'participant', 'Переводчик'),
    (v_trip_th, v_polina_id, 'participant', 'Гид'),
    (v_trip_by, v_polina_id, 'participant', 'Гид')
  ON CONFLICT DO NOTHING;

  INSERT INTO public.expenses (
    id, trip_id, paid_by_user_id, card_id, payment_type, merchant_name, category,
    address, total_amount_kopecks, split_amount_kopecks, cashback_kopecks,
    split_mode, is_shared, status, occurred_at, idempotency_key
  )
  VALUES
    (
      v_exp_asics, v_trip_jp, v_kirill_id, v_card_black, 'card',
      'AsicsTiger', 'Гипермаркет',
      'Япония, 〒135-8707 Tokyo, Minato City, Daiba, 1 Chome−7−1 アクアシティお台場 3F',
      2135600, 1375400, 2300, 'custom', true, 'active',
      '2026-12-03 13:02:00+09', 'dddddddd-dddd-4ddd-8ddd-ddddddddddd1'
    ),
    (
      v_exp_rt, v_trip_jp, v_polina_id, NULL, 'card',
      'RT-mart', 'Гипермаркет',
      NULL,
      59012, 12309, 0, 'equal', true, 'active',
      '2026-12-02 18:40:00+09', 'dddddddd-dddd-4ddd-8ddd-ddddddddddd2'
    )
  ON CONFLICT (idempotency_key) DO NOTHING;

  INSERT INTO public.expense_splits (expense_id, user_id, share_amount_kopecks)
  VALUES
    (v_exp_asics, v_polina_id, 612300),
    (v_exp_asics, v_eva_id,    763100),
    (v_exp_rt,    v_kirill_id, 12309)
  ON CONFLICT DO NOTHING;

  INSERT INTO public.trip_plan_items (trip_id, title, estimated_kopecks, status, created_by)
  VALUES
    (v_trip_jp, 'Авиабилеты Москва — Токио', 6500000, 'approved', v_kirill_id),
    (v_trip_jp, 'Отель в Синдзюку (7 ночей)', 4200000, 'approved', v_polina_id),
    (v_trip_jp, 'Экскурсия на Фудзи',         1200000, 'proposed', v_eva_id)
  ON CONFLICT DO NOTHING;
END;
$$;
