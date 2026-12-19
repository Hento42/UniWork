pyths :: Int -> [(Int,Int,Int)]
pyths n = [(x, y, z) | x <- [1 .. n], y <- [1 .. n], z <- [1 .. n], x*x+y*y==z*z]

factors :: Int -> [Int]
factors n = [x | x <- [1 .. n-1], n `mod` x == 0]

perfects :: Int -> [Int]
perfects n = [x | x <- [1 .. n], (sum (factors x)) == x]

scalar :: [Int] -> [Int] -> Int
scalar [] [] = 0
scalar (x:xs) (y:ys) = x*y + scalar xs ys

matrix_mul :: Int -> Int -> Int -> [[Int]] -> [[Int]] -> [[Int]]
matrix_mul a b c [[]] [[]] = [[]]
matrix_mul a b c x y = [ [ n |  ] ]
