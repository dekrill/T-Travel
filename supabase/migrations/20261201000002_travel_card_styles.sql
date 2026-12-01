-- ============================================================================
-- Разрешаем сохранение дизайнов карты Т-путешествия (travel_metal / gold / leather)
-- ============================================================================

ALTER TABLE public.cards
  DROP CONSTRAINT IF EXISTS cards_card_style_check;

ALTER TABLE public.cards
  ADD CONSTRAINT cards_card_style_check
  CHECK (
    card_style IN (
      'black',
      't_travel',
      'debit',
      'money',
      'travel_metal',
      'travel_gold',
      'travel_leather'
    )
  );
