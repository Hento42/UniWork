map' :: (a -> b) -> [a] -> [b]
map' f [] = []
map' f (x:xs) = f x : map' f xs

filter' :: (a -> Bool) -> [a] -> [a]
filter' p []     = []
filter' p (x:xs) = if p x then x : filter' p xs
                          else filter' p xs

filter'' :: (a -> Bool) -> [a] -> [a]
filter'' p []     = []
filter'' p (x:xs) | p x       = x : filter'' p xs
                 | otherwise = filter'' p xs

factorial :: Integer -> Integer
factorial 0 = 1
factorial n = n * factorial (n-1)

-- if_then_else_ :: Bool -> a -> a -> a
-- E.g. if x < 0 then -x else x
-- (x < 0) ? -x : x

-- define with if-then-else, with if-then-else, with guards, with case

-- zip, drop, take, splitAt.

zip' :: [a] -> [b] -> [(a,b)]
zip' _ [] = []
zip' [] _ = []
zip' (x:xs) (y:ys) = (x,y) : zip' xs ys

-- Mutual recursion: even, odd, evens, odds, shuffle, merge.

-- quicksort

abs' :: Int -> Int
abs' = undefined

concat' :: [[a]] -> [a]
concat' = undefined

{- Can this be made to work?
(+++) :: [a] -> [a] -> [a]
xs +++ []     = xs
xs +++ (y:ys) = undefined
-}

(+++) :: [a] -> [a] -> [a]
[]     +++ ys = ys
(x:xs) +++ ys = x : (xs ++ ys)

sum' :: [Int] -> Int
sum' = undefined

product' :: [Int] -> Int
product' = undefined

and' :: [Bool] -> Bool
and' = undefined

fold' :: (a -> b -> b) -> b -> [a] -> b
fold' = undefined

-- Strings are just lists of characters.

-- Functions on booleans, including wildcards and shortcircuit evaluation.

-- operator sections.

-- type classes: Num, Ord, Eq, Bounded

-- tuples fst, snd, addVector.
