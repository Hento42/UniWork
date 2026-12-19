-- Problems 11-20

countDup :: Eq a => a -> [a] -> Int
countDup y [] = 0
countDup y (x:xs) = if x == y then 1 + countDup y xs else 0

rmDup :: Eq a => a -> [a] -> [a]
rmDup y [] = []
rmDup y (x:xs) = if x == y then rmDup y xs else (x:xs)

encode :: Eq a => [a] -> [(Int,a)]
encode [] = []
encode y@(x:xs) = ((countDup x y), x) : encode (rmDup x xs)

data Encoded a = Single a | Multiple Int a
    deriving Show

encodeNew :: Eq a => [a] -> [Encoded a]
encodeNew = map encoder . encode
    where
        encoder (1,m) = Single m
        encoder (n,m) = Multiple n m

decodeNew :: Eq a => [Encoded a] -> [a]
decodeNew [] = []
decodeNew (x:xs) = case x of
                        Single m -> m : decodeNew xs
                        Multiple n m -> replicate n m ++ decodeNew xs

dupli :: [a] -> [a]
dupli [] = []
dupli (x:xs) = replicate 2 x ++ dupli xs

repli :: [a] -> Int -> [a]
repli [] _ = []
repli (x:xs) n = replicate n x ++ repli xs n

dropEvery :: [a] -> Int -> [a]
dropEvery [] _ = []
dropEvery xs n = take (n-1) xs ++ dropEvery (drop n xs) n

split :: [a] -> Int -> ([a],[a])
split [] _ = ([],[])
split xs n = (take n xs, drop n xs)

slice :: [a] -> Int -> Int -> [a]
slice [] _ _ = []
slice xs n m = drop (n-1) (take m xs)

rotate :: [a] -> Int -> [a]
rotate [] _ = []
rotate xs n 
    | n > 0 = drop n xs ++ take n xs
    | n == 0 = xs
    | n < 0 = drop (length xs - (0-n)) xs ++ take (length xs - (0-n)) xs

removeAt :: Int -> [a] -> (a,[a])
removeAt n xs
    | n <= 0 = error "removeAt: Index too small"
    | n > length xs = error "removeAt: Index too large"
    | otherwise = (xs !! (n-1), take (n-1) xs ++ drop n xs)