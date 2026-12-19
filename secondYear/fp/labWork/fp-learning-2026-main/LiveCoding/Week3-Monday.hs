
-- Attendance : 48357891

import Data.List (sort) 

-- votes :: [String]
-- votes = ["Red", "Blue", "Green", "Blue", "Blue", "Red"]

count :: Eq a => a -> [a] -> Int
count x xs = length (filter (== x) xs)

rmdups :: Eq a => [a] -> [a]
rmdups []     = []
rmdups (x:xs) = x : filter (/= x) (rmdups xs)

result :: Ord a => [a] -> [(Int, a)]
result vs = sort [ (count v vs, v) | v <- rmdups vs ]

winner :: Ord a => [a] -> a
winner vs = snd (last (result vs))


data Party = Red | Blue | Green | Yellow
  deriving (Eq, Ord, Show, Enum, Bounded)

votes :: [Party]
votes = [Red, Blue, Green, Blue, Blue, Red]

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
winner' bs = helper (rant (rmempty bs)) 
  -- case rank (rmempty bs) of
  --              [c]    -> c
  --              (c:_)  -> winner' (elim c bs)
  where
    helper [c] = c
    helper (c:_) = winner' (elim c bs)
