import System.IO
import Data.Char

type Move = Int

possibleMoves :: [Move]
possibleMoves = [0..8]

wins :: [Move] -> Bool
wins = someContained [[0,1,2],[3,4,5],[6,7,8], -- lines
                      [0,3,6],[1,4,7],[2,5,8], -- columns
                      [0,4,8],[2,4,6]]         -- diagonals

data Player = X | O deriving (Eq,Show)

type Outcome = Int

data Board = Board {
                player       :: Player   -- next player
              , xmoves       :: [Move]   -- X moves so far (sorted)
              , omoves       :: [Move]   -- O moves so far (sorted)
              , allowedMoves :: [Move]   -- allowed moves in this board
              , outcome      :: Outcome  -- optimal outcome for this board
             }

initialBoard :: Board
initialBoard = Board X [] [] possibleMoves 0

winning :: Board -> Bool
winning board = outcome board /= 0 && allowedMoves board == []

play :: Move -> Board -> Board
play m (Board X xs os as 0) = let xs' = insert m xs in
  if wins xs'
     then Board O xs' os []            1
     else Board O xs' os (delete m as) 0
play m (Board O xs os as 0) = let os' = insert m os in
  if wins os'
     then Board X xs os' []          (-1)
     else Board X xs os' (delete m as) 0
play m board = error "Bug when using function play."

data Tree = Fork {root :: Board, children :: [(Move,Tree)]}

treeOf :: Board -> Tree
treeOf board | allowedMoves board == [] = Fork board []
             | otherwise                = Fork board' forest
  where
    forest = [(m, treeOf (play m board)) | m <- allowedMoves board]
    board'
     | player board == X =
         board {outcome = maximum [outcome (root t) | (_,t) <- forest]}
     | otherwise         =
         board {outcome = minimum [outcome (root t) | (_,t) <- forest]}

optimalOutcome :: Tree -> Outcome
optimalOutcome (Fork board forest) = outcome board

tictactoe :: Tree
tictactoe = treeOf' initialBoard

noplays :: Tree -> Int
noplays (Fork _ []) = 1
noplays (Fork _ forest) = sum [noplays tree | (_,tree) <- forest]

optimalMoves :: Tree -> [(Move,Tree)]
optimalMoves (Fork board forest) = [(m,t) | (m,t)<-forest,
                                            outcome (root t) == outcome board]

instance Show Board where
  show (Board pl xs os as oc) =
       show pl ++ " plays next\n"
    ++ "The optimal outcome is " ++ show oc ++ "\n\n"
    ++ f 0 ++ " | " ++ f 1 ++ " | " ++ f 2 ++ "\n"
    ++ "--+---+--\n"
    ++ f 3 ++ " | " ++ f 4 ++ " | " ++ f 5 ++ "\n"
    ++ "--+---+--\n"
    ++ f 6 ++ " | " ++ f 7 ++ " | " ++ f 8 ++ "\n"
    where
      f m | m `elem` xs = show X
          | m `elem` os = show O
          | otherwise   = show m

usersTurn :: Tree -> IO ()
usersTurn (Fork board []) =
  putStrLn ("Game over with outcome " ++ show(outcome board))
usersTurn (tree@(Fork board forest)) = do
  putStrLn (show board)
  putStrLn ("The list of outcomes from now on is " ++ show(outcomes' tree))
  putStr ("Please play: ")
  hFlush stdout
  s <- getLine
  let m = read s
  case lookup m forest of
    Nothing -> do
      putStrLn "Invalid move. Try again."
      usersTurn (Fork board forest)
    Just tree -> do
      if winning board
         then putStrLn (show board ++ "\nYou win.")
         else computersTurn tree

computersTurn :: Tree -> IO ()
computersTurn (Fork board []) =
  putStrLn ("Game over with outcome " ++ show(outcome board))
computersTurn (tree@(Fork board forest)) = do
  putStrLn (show board)
  putStrLn ("The list of outcomes from now on is " ++ show(outcomes' tree))
  putStrLn ("I am thinking...")
  putStrLn ("The optimal outcome is " ++ show(outcome board))
  let myMoves = optimalMoves tree
  putStrLn ("My optimal moves are " ++ show [ m | (m,_) <- myMoves])
  if null myMoves
     then putStrLn "Draw."
     else do
       let (m,subtree) = head myMoves -- Or any member of myMoves.
       putStrLn ("I play " ++ show m)
       let Fork board' forest' = subtree
       if winning board'
          then putStrLn (show board' ++ "\nI win.")
          else if null forest'
                  then putStrLn ("Draw")
                  else usersTurn subtree

main :: IO ()
main = computersTurn tictactoe

computerFirst :: Tree -> [Move] -> [Move]
computerFirst tree ms = case optimalMoves tree of
    [] -> []
    (m, tree'):_ -> m : computerSecond tree' ms

computerSecond :: Tree -> [Move] -> [Move]
computerSecond (Fork _ [])          _ = []
computerSecond _                   [] = []
computerSecond (Fork _ forest) (m:ms) = case lookup m forest of
    Nothing -> error "invalid move"
    Just tree -> computerFirst tree ms

back :: String -> [Move]
back xs = [ord x - ord '0' | x <- xs]

forth :: [Move] -> String
forth ms = [chr(m + ord '0') | m <- ms]

main' :: IO ()
main' = interact f
 where
   f :: String -> String
   f xs = forth(computerFirst tictactoe (back xs)) ++ "\n"

iplay :: ([Move]->[Move]) -> ([Move]->[Move]) -> [Move]
iplay f g = interleave ys xs
  where
    ys = f xs
    xs = g ys

interleave :: [a] -> [a] -> [a]
interleave []     ys = ys
interleave (x:xs) ys = x : interleave ys xs

example :: [Move]
example = iplay (computerFirst tictactoe) (computerSecond tictactoe)

treeOf' :: Board -> Tree
treeOf' board | allowedMoves board == [] = Fork board  forest
              | otherwise                = Fork board' forest
  where
    forest = [(m, treeOf'(play m board)) | m <- allowedMoves board]
    board'
     | player board == X =
         board {outcome = supremum [outcome(root t) | (_,t)<-forest]}
     | otherwise         =
         board {outcome = infimum  [outcome(root t) | (_,t)<-forest]}

supremum :: [Outcome] -> Outcome
supremum []        = -1
supremum (1:xs)    =  1  -- Pruning takes place here.
supremum ((-1):xs) = supremum  xs
supremum (0:xs)    = supremum0 xs -- We now know that supremum xs >= 0.
  where
    supremum0 []     = 0
    supremum0 (1:xs) = 1 -- Pruning takes place here too.
    supremum0 (_:xs) = supremum0 xs

infimum :: [Outcome] -> Outcome
infimum []        =  1
infimum (1:xs)    = infimum  xs
infimum ((-1):xs) = -1
infimum (0:xs)    = infimum0 xs
  where
    infimum0 []        = 0
    infimum0 ((-1):xs) = -1
    infimum0 (_:xs)    = infimum0 xs

outcomes :: Tree -> [Outcome]
outcomes (Fork board []) = [outcome board]
outcomes (Fork _ trees) = concat [outcomes tree | (_,tree) <- trees]

type Set a = a -> Bool

singleton :: Eq a => a -> Set a
singleton x = \y -> x == y

union :: [Set a] -> Set a
union ps = \x -> or [p x | p <- ps]

outcomesSet :: Tree -> Set Outcome
outcomesSet (Fork board []) = singleton(outcome board)
outcomesSet (Fork _ forest) = union[outcomesSet tree | (_,tree) <- forest]

outcomes' :: Tree -> [Outcome]
outcomes' tree = [x | x<-[-1,0,1], outcomesSet tree x]

type MSet a = a -> Int

msingleton :: Eq a => a -> MSet a
msingleton x = \y -> if x == y then 1 else 0

munion :: [MSet a] -> MSet a
munion ps = \x -> sum [p x | p <- ps]

outcomesMSet :: Tree -> MSet Outcome
outcomesMSet (Fork board []) = msingleton(outcome board)
outcomesMSet (Fork _ forest) = munion[outcomesMSet tree | (_,tree) <- forest]

outcomes'' :: Tree -> [Int]
outcomes'' tree = [outcomesMSet tree x | x <- [-1,0,1]]

contained :: Ord x => [x] -> [x] -> Bool
contained [] ys = True
contained xs [] = False
contained (us@(x : xs)) (y : ys)
    | x == y    = contained xs ys
    | x >= y    = contained us ys
    | otherwise = False

someContained :: Ord x => [[x]] -> [x] -> Bool
someContained [] ys = False
someContained xss [] = False
someContained (xs : xss) ys = contained xs ys || someContained xss ys

insert :: Ord x => x -> [x] -> [x]
insert x [] = [x]
insert x (vs@(y : ys))
    | x == y       = vs
    | x <  y       = x : vs
    | otherwise    = y : insert x ys

delete :: Ord x => x -> [x] -> [x]
delete x [] = []
delete x (vs@(y : ys))
    | x == y    = ys
    | x <  y    = vs
    | otherwise = y : delete x ys

