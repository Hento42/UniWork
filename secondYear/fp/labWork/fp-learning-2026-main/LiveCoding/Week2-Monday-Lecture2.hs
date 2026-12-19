map' :: (a -> b) -> [a] -> [b]
map' f []     = []
map' f (x:xs) = f x : map f xs

--1 map even [1,2]
--2  = map even (1:[2])
--3  = even 1 : map even [2]
--4  = False : map even (2:[])
--5  = False : even 2 : map even []
--6  = False : True : []
--7  = [False,True]

-- strategy: first map' f to the tail, and do something with this.

filter' :: (a -> Bool) -> [a] -> [a]
filter' p []     = []
filter' p (x:xs) = if p x then x:filter' p xs else filter' p xs

filter'' :: (a -> Bool) -> [a] -> [a]
filter'' p []     = []
filter'' p (x:xs) | p x       = x:filter'' p xs
                  | otherwise = filter'' p xs

factorial :: Integer -> Integer
factorial 0 = 1
factorial n = n * factorial (n-1)

-- if_then_else_ :: Bool -> a -> a -> a
--
-- if b then x else y
--
-- b ? x : y

-- define with if-then-else, with if-then-else, with guards, with case

-- zip, drop, take, splitAt.

zip' :: [a] -> [b] -> [(a,b)]
zip' [] [] = []
zip' [] (x:xs) = []
zip' (x:xs) [] = []
zip' (x:xs) (y:ys) = (x,y):zip' xs ys

zip' :: [a] -> [b] -> [(a,b)]
zip' []     _      = []
zip' _      []     = []
zip' (x:xs) (y:ys) = (x,y):zip' xs ys

-- Mutual recursion: even, odd, evens, odds, shuffle, merge.

-- quicksort

abs' :: Int -> Int
abs' = undefined

(+++) :: [a] -> [a] -> [a]
xs +++ ys = undefined

concat' :: [[a]] -> [a]
concat' = undefined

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
