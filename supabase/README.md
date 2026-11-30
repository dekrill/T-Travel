# Supabase Backend — Т-Путешествия (Кейс 4)

Схема БД спроектирована под макеты Figma и все требования Кейса 4:
- Хранение сумм строго в копейках (`BIGINT`)
- Идемпотентность офлайн-запросов (`UNIQUE(idempotency_key)` + RPC `create_expense_with_splits`)
- Спорные расходы (`status = 'disputed'`, `dispute_reason`, автоматические уведомления)
- Согласование плана поездки (`trip_plan_items`)
- Имитация переводов и запросов долга (`settlements`)
- Друзья и поездки по 6-значному коду / QR без доступа к контактам (`add_friend_by_code`, `join_trip_by_code`)

---

## Быстрый старт (3 минуты в Supabase Dashboard)

1. Создай проект в [Supabase](https://supabase.com).
2. **Включи анонимную авторизацию** *(Authentication → Providers → Anonymous Sign-Ins → Enable)* — так каждое устройство получит реальный `auth.uid()` для RLS без лишней регистрации.
3. Открой **SQL Editor** и выполни по очереди:
   1. [migrations/20261130000001_init_schema.sql](migrations/20261130000001_init_schema.sql) — создаст все 12 таблиц, индексы, триггеры, RPC, RLS-политики, Storage bucket `receipts` и включит Realtime.
   2. [seed.sql](seed.sql) — заполнит справочник стран (Япония, Китай, Тайланд, Беларусь и др.) и тестовые данные под экраны Figma.
4. Скопируй **Project URL** и **anon public key** из *Project Settings → API* для подключения в KMP-клиенте.

---

## Важное для KMP-клиента (Android + iOS)

- **Анонимная сессия:** при первом запуске на устройстве вызываем `signInAnonymously()`, затем создаём/обновляем строку в `public.users` с `id = auth.uid()`.
- **Создание расхода (offline-first):** клиент генерирует `idempotency_key` (`UUID v4`), кладёт трату в локальную очередь, при наличии сети сначала загружает фото чека в bucket `receipts`, затем вызывает RPC `create_expense_with_splits(...)`.
- **Подписки:** можно подписаться через Supabase Realtime на `expenses`, `expense_splits`, `settlements`, `trip_plan_items` и `notifications` с фильтром по `trip_id` / `user_id`.
