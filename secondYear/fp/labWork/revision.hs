data BT a = Empty | Fork a (BT a) (BT a) deriving Show

labelFrom :: Int -> BT a -> (BT (Int, a), Int)
labelFrom n Empty = (Empty, n)
labelFrom n (Fork x l r) = (Fork (n, x) l' r', n'')
    where (l', n') = labelFrom (n + 1) l
          (r', n'') = labelFrom n' r

data T a = Branch a [T a]

mapT :: (a -> b) -> T a -> T b
mapT f (Branch x ts) = Branch (f x) (map (mapT f) ts)

g :: Integer -> (Integer -> Bool)
g y = \x -> x == y

k :: Int -> Int -> Bool
k x = \y -> x < y && x `mod` 13 == y `mod` 17

ascSort :: Ord a => [a] -> Bool
ascSort [a,b] = b > a
ascSort (a:b:as) = b > a && ascSort (b:as)
ascSort _ = True