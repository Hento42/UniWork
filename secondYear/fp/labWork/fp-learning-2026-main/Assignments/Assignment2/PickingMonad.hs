-- ============================================================
--  The Picking Monad
--
--  Load with:   ghci PickingMonad.hs
--  Then run     checks     to test what you have written so far.
--
--  Do not change the types or the names of the functions below:
--  we test your code against them.  You may add as many helper
--  functions as you like.
--
--  Group members (one row each):
--
--    | Name                     | Student ID |
--    |--------------------------|------------|
--    |                          |            |
--    |                          |            |
--    |                          |            |
-- ============================================================

module PickingMonad (choose , simulate , cut , shuffle , riffles , permute , genTree) where

import Types

---------------------------------------------------------------------------------
---------------- DO **NOT** MAKE ANY CHANGES ABOVE THIS LINE --------------------
---------------------------------------------------------------------------------

choose :: PickingMonad m => [a] -> m a
choose = undefined

simulate :: Monad m => m Bool -> Integer -> m Integer
simulate = undefined

cut :: PickingMonad m => [a] -> m ([a],[a])
cut = undefined

shuffle :: PickingMonad m => ([a],[a]) -> m [a]
shuffle = undefined

riffles :: PickingMonad m => ([a] -> m ([a],[a])) -> (([a],[a]) -> m [a]) -> Int -> [a] -> m [a]
riffles = undefined

permute :: PickingMonad m => [a] -> m [a]
permute = undefined

genTree :: PickingMonad m => [a] -> m (Bin a)
genTree = undefined
