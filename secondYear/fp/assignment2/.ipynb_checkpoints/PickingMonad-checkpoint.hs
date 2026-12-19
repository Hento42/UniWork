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
--    | Henry Thomas             | 2908984    |
--    |                          |            |
--    |                          |            |
-- ============================================================

module PickingMonad (choose , simulate , cut , shuffle , riffles , permute , genTree) where

import Types

---------------------------------------------------------------------------------
---------------- DO **NOT** MAKE ANY CHANGES ABOVE THIS LINE --------------------
---------------------------------------------------------------------------------

choose :: PickingMonad m => [a] -> m a
choose xs = pick 0 ((length xs) - 1) >>= \i -> return (xs!!i)


simulate :: Monad m => m Bool -> Integer -> m Integer
simulate bm n | n < 0 = pure 0
              | n == 0 = pure 0
              | otherwise = do
                              b <- bm
                              case b of
                                  True -> do
                                      result <- simulate bm (n-1)
                                      return (result + 1)
                                  False -> simulate bm (n-1)


cut :: PickingMonad m => [a] -> m ([a],[a])
cut [] = return ([],[])
cut xs = pick 0 (length xs) >>= \i -> return (splitAt i xs)


shuffle :: PickingMonad m => ([a],[a]) -> m [a]
shuffle ([],[]) = return []
shuffle (xs,[]) = return xs
shuffle ([],ys) = return ys
shuffle (x:xs, y:ys) = pick 1 (length (x:xs) + length (y:ys))  >>= \i -> if i <= length (x:xs) then do
                                                            result <- shuffle (xs,y:ys)
                                                            return (x : result)
                                                        else do
                                                            result <- shuffle (x:xs,ys)
                                                            return (y : result)


riffles :: PickingMonad m => ([a] -> m ([a],[a])) -> (([a],[a]) -> m [a]) -> Int -> [a] -> m [a]
riffles cf sf 1 xs = do
                        cutList <- cf xs
                        sf cutList
riffles cf sf n xs = do
                        shuffled <- riffles cf sf (n-1) xs
                        do
                            cutList <- cf shuffled
                            sf cutList


permute :: PickingMonad m => [a] -> m [a]
permute [] = return []
permute [x] = return [x]
permute (x:xs) = do
                    perm <- permute(xs)
                    do
                        (a,b) <- cut perm
                        return  ((a ++ [x]) ++ b)


nodeAddresses :: Bin a -> [[Bool]]
nodeAddresses (L a) = [[]]
nodeAddresses (B l r) = []:([False : a | a <- nodeAddresses l] ++ [True : a | a <- nodeAddresses r])

insertAt :: a -> Bool -> [Bool] -> Bin a -> Bin a
insertAt x True [] t = B t (L x)
insertAt x False [] t = B (L x) t
insertAt x d (True:bs) (B l r) = B l (insertAt x d bs r)
insertAt x d (False:bs) (B l r) = B (insertAt x d bs l) r


genTree :: PickingMonad m => [a] -> m (Bin a)
genTree [] = undefined
genTree [x] = return (L x)
genTree (x:xs) = do 
                    t <- genTree xs
                    let ns = nodeAddresses t
                    n <- choose ns
                    d <- choose [True,False]
                    return (insertAt x d n t)