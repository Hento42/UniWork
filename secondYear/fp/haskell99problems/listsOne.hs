-- Problems 1-10

myLast :: [a] -> a
myLast xs = last xs

--myLast' :: [a] -> a
--myLast' xs = head $ reverse xs

myLast'' :: [a] -> a
myLast'' [x] = x
myLast'' (_ : x) = myLast x


myButLast :: [a] -> a
myButLast [a,b] = a
myButLast (x:xs) = myButLast xs

myButLast' :: [a] -> a
myButLast' xs = case reverse xs of
                (a:b:as) -> b

elementAt :: [a] -> Int -> a
elementAt xs i = xs !! i

myLength :: [a] -> Int
myLength [] = 0
myLength (x:xs) = 1 + myLength xs

myReverse :: [a] -> [a]
myReverse [x] = [x]
myReverse (x:xs) = (myReverse xs) ++ [x]

isPalindrome :: Eq a => [a] -> Bool
isPalindrome xs = xs == reverse xs

data NestedList a = Elem a | List [NestedList a]

flatten :: NestedList a -> [a]
flatten (Elem a) = [a]
flatten (List (x:xs)) = flatten x ++ flatten (List xs)
flatten (List []) = []

compress :: Eq a => [a] -> [a]
compress [] = []
compress [x] = [x]
compress (x:y:ys) = if x == y then compress (y:ys) else x : compress (y:ys)

compress' :: Eq a => [a] -> [a]
compress' [] = []
compress' [x] = [x]
compress' (x:y:ys)
    | x == y = compress' (y:ys)
    | otherwise = x : compress' (y:ys)

countDup :: Eq a => a -> [a] -> Int
countDup y [] = 0
countDup y (x:xs) = if x == y then 1 + countDup y xs else 0

rmDup :: Eq a => a -> [a] -> [a]
rmDup y [] = []
rmDup y (x:xs) = if x == y then rmDup y xs else (x:xs)

pack :: Eq a => [a] -> [[a]]
pack [] = []
pack y@(x:xs) = replicate (countDup x y) x : pack (rmDup x xs)

encode :: Eq a => [a] -> [(Int,a)]
encode [] = []
encode y@(x:xs) = ((countDup x y), x) : encode (rmDup x xs)