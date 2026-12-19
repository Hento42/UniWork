--
--  Week 3 - Mastermind
--

data Colour = Red | Green | Blue | Yellow | Orange | Purple 
  deriving (Eq , Ord , Enum , Bounded)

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
type Feedback = (Int,Int) -- black pegs , white pegs 

s :: Code
s = [Red,Blue,Green,Red]

g :: Code
g = [Red,Green,Green,Yellow]

pegs :: Int
pegs = 4

colours :: [Colour]
colours = [minBound .. maxBound]

allCodes :: Int -> [Code]
allCodes 0 = [[]]
allCodes n = [ c:code | code <- allCodes (n-1) , c <- colours ] 

feedbacks :: [Feedback]
feedbacks = [ (i,j) | i <- [0 .. pegs] , j <- [0 ..pegs] , i + j <= pegs , (i,j) /= (pegs - 1 , 1) ]  

blacks :: Code -> Code -> Int
blacks secret guess = length $ filter (uncurry (==)) $ zip secret guess

rmOne :: Eq a => a -> [a] -> [a]
rmOne x [] = []
rmOne x (y:ys) | x == y = ys 
               | otherwise = y : rmOne x ys 

common :: Code -> Code -> Int
common secret guess = length secret - length rem 
  where
    rem = foldr rmOne secret guess

score :: Code -> Code -> Feedback
score secret guess = ( blackPegs , whitePegs)
  where
    blackPegs = blacks secret guess
    whitePegs = common secret guess - blackPegs

consistent :: Code -> Feedback -> [Code] -> [Code]
consistent guess fb candidates = [ c | c <- candidates , fb == score c guess ]

type Strategy = [Code] -> Code

firstCandidate :: Strategy
firstCandidate = head

play :: Strategy -> Code -> [Code]
play strat secret = playLoop (allCodes pegs) 

  where
    playLoop candidates | guess == secret = [guess]
                        | otherwise = guess : playLoop (consistent guess fb candidates)

      where
        guess = strat candidates
        fb = score secret guess
    
  
worstCase :: [Code] -> Code -> Int
worstCase candidates guess = maximum [ length $ consistent guess fb candidates | fb <- feedbacks ]

knuth :: Strategy
knuth candidates | length candidates == length (allCodes pegs) = [Red,Red,Green,Green]
                 | length candidates == 1 = head candidates
                 | otherwise = guess

                 where
                   (_,_,guess) = minimum [ (worstCase candidates code , code `notElem` candidates , code) | code <- allCodes pegs ]
                                  

  
