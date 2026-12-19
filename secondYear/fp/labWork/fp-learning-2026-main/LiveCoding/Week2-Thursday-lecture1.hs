-- ============================================================
--  Lecture 2 — Type classes
--  Companion code for lecture2.tex. Load with:  ghci lecture2.hs
-- ============================================================

import Data.List (sort)

-- ------------------------------------------------------------
-- Part 1: Warming up
-- ------------------------------------------------------------

-- Three ways to define the same function.

abs1 :: Int -> Int
abs1 n = if n < 0 then negate n else n

abs2 :: Int -> Int
abs2 n | n < 0     = negate n
       | otherwise = n

abs3 :: Int -> Int
abs3 n = case n < 0 of
           True  -> negate n
           False -> n

-- Wildcards and short-circuiting.

(&&&) :: Bool -> Bool -> Bool
True  &&& b = b
False &&& _ = False

(|||) :: Bool -> Bool -> Bool
True  ||| _ = True
False ||| b = b

-- Try:  False &&& undefined     and     True ||| undefined

-- Appending and concatenating lists.

(+++) :: [a] -> [a] -> [a]
[]     +++ ys = ys
(x:xs) +++ ys = x : (xs +++ ys)

concat' :: [[a]] -> [a]
concat' []       = []
concat' (xs:xss) = xs +++ concat' xss

-- The same shape, three times.

sum' :: [Int] -> Int
sum' []     = 0
sum' (x:xs) = x + sum' xs

product' :: [Int] -> Int
product' []     = 1
product' (x:xs) = x * product' xs

and' :: [Bool] -> Bool
and' []     = True
and' (b:bs) = b && and' bs

-- Capturing the pattern: this is the Prelude's foldr.

foldr' :: (a -> b -> b) -> b -> [a] -> b
foldr' f z []     = z
foldr' f z (x:xs) = f x (foldr' f z xs)

sum'' :: [Int] -> Int
sum'' = foldr' (+) 0

product'' :: [Int] -> Int
product'' = foldr' (*) 1

and'' :: [Bool] -> Bool
and'' = foldr' (&&) True

concat'' :: [[a]] -> [a]
concat'' = foldr' (+++) []

-- Quiz: what do  foldr' (:) []  and  foldr' (\_ n -> 1 + n) 0  do?

-- Mutual recursion.

evens, odds :: [a] -> [a]
evens []     = []
evens (x:xs) = x : odds xs

odds []     = []
odds (_:xs) = evens xs

-- Functions of several arguments: tupled vs curried.

between' :: (Int, Int, Int) -> Bool
between' (lo, hi, x) = lo <= x && x <= hi

between :: Int -> Int -> Int -> Bool
between lo hi x = lo <= x && x <= hi

-- Try:  :t between 1     :t between 1 10     filter (between 1 10) [0, 5, 12, 7]

-- Operator sections.

halveAll :: [Int] -> [Int]
halveAll = map (`div` 2)

bigOnes :: [Int] -> [Int]
bigOnes = filter (> 10)

-- Tuples.

addVector :: (Int, Int) -> (Int, Int) -> (Int, Int)
addVector (x, y) (u, v) = (x + u, y + v)

-- ------------------------------------------------------------
-- Part 2: The missing ingredient
-- ------------------------------------------------------------

-- This does not type check (uncomment to see the error):
--
-- sumAny :: [a] -> a
-- sumAny []     = 0
-- sumAny (x:xs) = x + sumAny xs

sumAny :: Num a => [a] -> a
sumAny []     = 0
sumAny (x:xs) = x + sumAny xs

elem' :: Eq a => a -> [a] -> Bool
elem' _ []     = False
elem' y (x:xs) = x == y || elem' y xs

-- Our own version of Eq, from scratch.

class MyEq a where
  (===) :: a -> a -> Bool
  (=/=) :: a -> a -> Bool

  x =/= y = not (x === y)       -- default method
  x === y = not (x =/= y)       -- default method

instance MyEq Bool where
  True  === True  = True
  False === False = True
  _     === _     = False

instance MyEq Int where
  x === y = x == y

instance (MyEq a, MyEq b) => MyEq (a, b) where
  (x, y) === (u, v) = x === u && y === v

instance MyEq a => MyEq [a] where
  []     === []     = True
  (x:xs) === (y:ys) = x === y && xs === ys
  _      === _      = False

-- We *can* compare functions out of Bool.
instance MyEq a => MyEq (Bool -> a) where
  f === g = f True === g True && f False === g False

-- ------------------------------------------------------------
-- Part 3: Vectors as numbers
-- ------------------------------------------------------------

instance (Num a, Num b) => Num (a, b) where
  (x, y) + (u, v) = (x + u, y + v)
  (x, y) * (u, v) = (x * u, y * v)
  negate (x, y)   = (negate x, negate y)
  abs    (x, y)   = (abs x, abs y)
  signum (x, y)   = (signum x, signum y)
  fromInteger n   = (fromInteger n, fromInteger n)

-- Try:  (1,2) + (10,20)     3 * (1,2)     (1,2) - 1

type Cell = (Int, Int)

offsets :: [Cell]
offsets = [ (i, j) | i <- [-1 .. 1], j <- [-1 .. 1], (i, j) /= 0 ]

neighbours :: Cell -> [Cell]
neighbours c = [ c + d | d <- offsets ]

-- ------------------------------------------------------------
-- Part 4: Our own type
-- ------------------------------------------------------------

data Party = Red | Blue | Green | Yellow
  deriving (Eq, Ord, Show, Enum, Bounded)

-- What `deriving Eq` writes for us, more or less:
--
-- instance Eq Party where
--   Red    == Red    = True
--   Blue   == Blue   = True
--   Green  == Green  = True
--   Yellow == Yellow = True
--   _      == _      = False

slogan :: Party -> String
slogan Red    = "Workers unite!"
slogan Blue   = "Steady as she goes."
slogan Green  = "Save the planet!"
slogan Yellow = "Why not?"

allParties :: [Party]
allParties = [minBound .. maxBound]

-- ------------------------------------------------------------
-- Part 5: An election
-- (after Hutton, Programming in Haskell, chapter 7)
-- ------------------------------------------------------------

-- First past the post

votes :: [String]
votes = ["Red", "Blue", "Green", "Blue", "Blue", "Red"]

votes' :: [Party]
votes' = [Red, Blue, Green, Blue, Blue, Red]

count :: Eq a => a -> [a] -> Int
count x xs = length (filter (== x) xs)

rmdups :: Eq a => [a] -> [a]
rmdups []     = []
rmdups (x:xs) = x : filter (/= x) (rmdups xs)

result :: Ord a => [a] -> [(Int, a)]
result vs = sort [ (count v vs, v) | v <- rmdups vs ]

winner :: Ord a => [a] -> a
winner vs = snd (last (result vs))

-- The same thing, written with composition.
winnerC :: Ord a => [a] -> a
winnerC = snd . last . result

-- Alternative vote

ballots :: [[Party]]
ballots = [ [Red, Green]
          , [Blue]
          , [Green, Red, Blue]
          , [Blue, Green, Red]
          , [Green]
          ]

rmempty :: Eq a => [[a]] -> [[a]]
rmempty = filter (/= [])

elim :: Eq a => a -> [[a]] -> [[a]]
elim x = map (filter (/= x))

rank :: Ord a => [[a]] -> [a]
rank bs = map snd (result (map head bs))

winner' :: Ord a => [[a]] -> a
winner' bs = case rank (rmempty bs) of
               [c]    -> c
               (c:_)  -> winner' (elim c bs)
