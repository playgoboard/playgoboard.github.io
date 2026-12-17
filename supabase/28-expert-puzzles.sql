-- GoBoard step 28: the Expert puzzles (13x13 and 19x19, 6 to 10 moves) join Rated puzzles.
-- Run this AFTER the site update that has js/expert-puzzles.js is live.
-- Paste this into Supabase: SQL Editor -> New query -> Run. Safe to run more than once.
--
-- They are numbered 10000 + their place in js/expert-puzzles.js, so both puzzle lists can grow at the end.
-- One digit per puzzle: how many moves it takes (0 = 10).
insert into public.puzzle_ratings (puzzle, rating)
  select 10000 + pos - 1, case digit when '6' then 1900 when '7' then 2000 when '8' then 2100 when '9' then 2250 else 2400 end
  from unnest(string_to_array('66666666666777777778888888888888888888889906666666666666666777777778888880', NULL)) with ordinality as t(digit, pos)
  on conflict (puzzle) do nothing;

select 'expert puzzles ready' as status;
