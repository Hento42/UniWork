import Data.List (sort)

instance Num [()] where
    (+) :: [()] -> [()] -> [()]
    (+) [] ys = ys
    (+) (x:xs) ys = x:(+) xs ys

    (*) :: [()] -> [()] -> [()]
    (*) [] ys = []
    (*) xs [] = []
    (*) (x:xs) ys = ys ++ (*) xs ys

    abs :: [()] -> [()]
    abs xs = xs

    signum :: [()] -> [()]
    signum [] = []
    signum xs = [()]

    fromInteger :: Integer -> [()]
    fromInteger x = if x <= 0 then [] else ():fromInteger(x-1)

    negate :: [()] -> [()]
    negate xs = []



not' :: Bool -> Bool
not' True = False
not' False = True

f x y = if x == y then x + 1 else y * 2
g x   = show (x + 1)
k x y = [x, y] == [y, x] && x < y


data Suit = Clubs | Diamonds | Hearts | Spades
    deriving (Eq, Show, Ord)



data Party = Red | Blue | Green | Yellow
  deriving (Eq, Show, Enum, Bounded)

instance Ord Party where
    compare :: Party -> Party -> Ordering
    compare a b = compare (show a) (show b)

count :: Eq a => a -> [a] -> Int
count x xs = length (filter (== x) xs)

rmdups :: Eq a => [a] -> [a]
rmdups []     = []
rmdups (x:xs) = x : filter (/= x) (rmdups xs)

result :: Ord a => [a] -> [(Int, a)]
result vs = sort [ (count v vs, v) | v <- rmdups vs ]

winner :: Ord a => [a] -> a
winner vs = snd (last (result vs))


allValues :: (Bounded a, Enum a) => [a]
allValues = [minBound .. maxBound]

next :: (Eq a, Bounded a, Enum a) => a -> a
next a = if a == maxBound then minBound else succ a

noVotes :: [Party] -> [Party] 
noVotes a = [ x | x <- allValues, notElem x (rmdups a)]


class MyEq a where
  (===) :: a -> a -> Bool
  (=/=) :: a -> a -> Bool

  x =/= y = not (x === y)
  x === y = not (x =/= y)

class MyEq a => MyOrd a where
    (<<=) :: a -> a -> Bool
    (<<=) a b = undefined
    
    (<<)  :: a -> a -> Bool
    (<<) a b = if a <<= b && a === b then True else False
    
    myMax :: a -> a -> a
    myMax a b = undefined