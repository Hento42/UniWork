--
--  Attendance code: 30228359
--

data Colour = Red | Green| Blue | Yellow | Orange | Purple 
  deriving (Eq, Ord, Enum, Bounded)

instance Show Colour where
  show c = "\ESC[38;5;" ++ ansi c ++ "m\9679\ESC[0m"
    where
      ansi Red    = "196"
      ansi Green  = "34"
      ansi Blue   = "33"
      ansi Yellow = "220"
      ansi Orange = "208"
      ansi Purple = "135"
  showList cs s = concatMap show cs ++ s

type Code = [Colour]
type Feedback = (Int, Int)

pegs :: Int
pegs = 4 

colours :: [Colour]
colours = [minBound .. maxBound] 

s :: Code
s = [Red,Blue,Green,Red]

g :: Code
g = [Red,Red,Blue,Yellow]

allCodes :: Int -> [Code]
allCodes 0 = [[]]
allCodes n = [ c:code  | code <- allCodes (n-1) , c <- colours ]

feedbacks :: [Feedback]
feedbacks = [ (b,w) | b <- [0 .. pegs] , w <- [0 .. pegs] , b + w <= pegs , (b,w) /= (pegs - 1,1) ] 

blacks :: Code -> Code -> Int
blacks secret guess =  length $ filter (uncurry (==)) $ zip secret guess 

rmOne :: Eq a => a -> [a] -> [a]
rmOne x [] = []
rmOne x (y:ys) | x == y = ys
rmOne x (y:ys) | otherwise = y:(rmOne x ys)

common :: Code -> Code -> Int
common secret guess = length secret - length remaining

  where
    remaining = foldr rmOne secret guess 

score :: Code -> Code -> Feedback
score secret guess = (perfect , common secret guess - perfect) 
  where
    perfect = blacks secret guess

consistent :: Code -> Feedback -> [Code] -> [Code]
consistent guess fb cands = filter (\ c -> score c guess == fb) cands

type Strategy = [Code] -> Code

firstCandidate :: Strategy
firstCandidate = head

play :: Strategy -> Code -> [Code]
play strat secret = playLoop (allCodes pegs) 

  where
    playLoop candidates | guess == secret = [secret]
                        | otherwise = guess : playLoop (consistent guess fb candidates) 

      where
        guess = strat candidates
        fb = score secret guess 

worstCase :: [Code] -> Code -> Int
worstCase cands guess = maximum [ length $ consistent guess fb cands | fb <- feedbacks ]
    
knuth :: Strategy
knuth cands | length cands == length (allCodes pegs) = [Red,Red,Green,Green]
            | length cands == 1 = head cands
            | otherwise = guess 

              where
                (_,_,guess) = minimum [ (worstCase cands code , guess `notElem` cands , code) |
                                        code <- allCodes pegs ] 
