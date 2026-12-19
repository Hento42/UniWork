# Playing TicTacToe optimally using game trees

```haskell
import System.IO
import Data.Char
```

There is plenty of room for making things more efficient.  We favour
clarity here. But we do care a little bit about efficiency. For
example, we work with sorted lists of moves, and we implement a form
of alpha-beta pruning.

The board and moves are
```
             0 | 1 | 2
            ---+---+---
             3 | 4 | 5
            ---+---+---
             6 | 7 | 8
```

```haskell
type Move = Int
```
We will use only 0..8 for the type `Move`.
```haskell
possibleMoves :: [Move]
possibleMoves = [0..8]
```

A list of moves wins if it contains a line, a column or a diagonal.
```haskell
wins :: [Move] -> Bool
wins = someContained [[0,1,2],[3,4,5],[6,7,8], -- lines
                      [0,3,6],[1,4,7],[2,5,8], -- columns
                      [0,4,8],[2,4,6]]         -- diagonals
```

The players are
```haskell
data Player = X | O deriving (Eq,Show)
```
The outcome of the game can be
```
    1  = X wins
    0  = draw
   -1  = O wins
```
Player `X` tries to maximize the outcome, and
player `O` tries to minimize it.
```haskell
type Outcome = Int
```
We will use only `-1, 0, 1` for the type `Outcome`.

A board can be represented by a pair `(xs,os)` where `xs` is the list of `X`
moves and `os` is the list of `O` moves.

   * When the length of the list `xs++os` is even, it is `X`'s turn to
     play.

   * However, in order to make things more efficient, we will store
     whose turn it is.

   * The list of available moves consists of all moves in `possibleMoves`
     which are not in `xs++os`.

   * But, again for the sake of efficiency, we will keep the list of
     allowed moves in the board representation.

   * We will also store the optimal outcome of the game for
     efficiency, even though it can again be computed from the other data.

```haskell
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
```
To play a move, we don't check whether is valid or the board is
valid. We instead assume that whenever the funcion play is called, it
is called with an allowed move. Crucially, the function play updates
the allowed moves, in particular to be empty when a player wins. This
is a potential source of bugs, and so should be used carefully.
```haskell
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
```
We define our game trees with record syntax:
```haskell
data Tree = Fork {root :: Board, children :: [(Move,Tree)]}
```
We refer to an element of the type `[(Move,Tree)]` as a forest.  A leaf
is a fork with an empty forest.

Given a board, we build the game tree that starts with that board, at
the same time computing and storing the optimal outcomes, using the
minimax algorithm during the construction of the tree:
```haskell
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
```
NB. It is tempting to remove the above case distinction, because when
there are no allowed moves, the forest gets empty anyway. However, the
minimum and maximum functions are undefined for the empty list. We
could replace them by infimum and supremum over the set `{-1,0,1}`, in
which case for the empty list we get 1 and -1 respectively, but these
are the wrong results in general, as the board may be a draw.
```haskell
optimalOutcome :: Tree -> Outcome
optimalOutcome (Fork board forest) = outcome board
```
We also have a function `treeOf'` below, which uses a form of alpha-beta pruning,
making things significantly faster.
```haskell
tictactoe :: Tree
tictactoe = treeOf' initialBoard
```
The number of plays is the number of paths, which is the same as the
number of leaves:
```haskell
noplays :: Tree -> Int
noplays (Fork _ []) = 1
noplays (Fork _ forest) = sum [noplays tree | (_,tree) <- forest]
```
```
*Main> noplays tictactoe
255168
```
This means that there are 255168 valid plays (which is less than
`9!=362880`) . This is `2^6 * 3^2 * 443`, where 443 is a prime
number. However, some of these 443 plays end up in the same board
position.
```haskell
optimalMoves :: Tree -> [(Move,Tree)]
optimalMoves (Fork board forest) = [(m,t) | (m,t)<-forest,
                                            outcome (root t) == outcome board]
```
We now play interactively by navigating the tree. We show the board as
follows:
```haskell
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
```
We call this function when it is the user's turn to play:
```haskell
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
```
We call this function when it is the computer's turn to play:
```haskell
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
```
Now choose who starts:
```haskell
main :: IO ()
main = computersTurn tictactoe
```
That's it.

We now play interactively in another sense, exploiting laziness:
```haskell
computerFirst :: Tree -> [Move] -> [Move]
computerFirst tree ms = case optimalMoves tree of
    [] -> []
    (m, tree'):_ -> m : computerSecond tree' ms
```
Laziness behaviour: For the above function, the first move of the
output doesn't depend on the input at all, and the (n+1)th move of the
output depends only on the nth move of the input. For the next
function, on the other hand, the the nth move of the output depends on
the nth move of the input.
```haskell
computerSecond :: Tree -> [Move] -> [Move]
computerSecond (Fork _ [])          _ = []
computerSecond _                   [] = []
computerSecond (Fork _ forest) (m:ms) = case lookup m forest of
    Nothing -> error "invalid move"
    Just tree -> computerFirst tree ms
```
Back and forth conversions for use in `IO` interaction:
```haskell
back :: String -> [Move]
back xs = [ord x - ord '0' | x <- xs]

forth :: [Move] -> String
forth ms = [chr(m + ord '0') | m <- ms]

main' :: IO ()
main' = interact f
 where
   f :: String -> String
   f xs = forth(computerFirst tictactoe (back xs)) ++ "\n"
```
We can use `computerFirst/Second` to make the computer play against
itself without using `IO` interaction.
```haskell
iplay :: ([Move]->[Move]) -> ([Move]->[Move]) -> [Move]
iplay f g = interleave ys xs
  where
    ys = f xs
    xs = g ys

interleave :: [a] -> [a] -> [a]
interleave []     ys = ys
interleave (x:xs) ys = x : interleave ys xs
```
For example, to let the computer play against itself, we can do
```haskell
example :: [Move]
example = iplay (computerFirst tictactoe) (computerSecond tictactoe)
```
```
*Main> example
[0,4,1,2,6,3,5,7,8]
```
This works only because of the laziness behaviour discussed above.

The following gives a form of alpha-beta pruning, by simply changing
the minimum and maximum functions with cleverer ones which avoid
consuming their whole input if they can, making things significantly
faster:
```haskell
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
```
This is about 5.5 times faster than the original version when applied to
tictactoe:
```
*Main> :set +s
*Main> let t  = treeOf  initialBoard
*Main> let t' = treeOf' initialBoard

*Main> iplay (computerFirst t) (computerSecond t)
[0,4,1,2,6,3,5,7,8]
(11.08 secs, 4835668384 bytes)

*Main> iplay (computerFirst t') (computerSecond t')
[0,4,1,2,6,3,5,7,8]
(1.98 secs, 876604512 bytes)
```
We use the following to achieve a cheap form alpha-beta pruning, based on laziness:
```haskell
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
```
# Computation of additional information

The list of all optimal outcomes of a tree (its leaves):
```haskell
outcomes :: Tree -> [Outcome]
outcomes (Fork board []) = [outcome board]
outcomes (Fork _ trees) = concat [outcomes tree | (_,tree) <- trees]
```
This takes a long time to compute (and print unless we sort and remove
duplicates).

We use functions Outcome -> Bool to represent (decidable) subsets of
the type Outcome. Only non-empty subsets will arise.
```haskell
type Set a = a -> Bool

singleton :: Eq a => a -> Set a
singleton x = \y -> x == y

union :: [Set a] -> Set a
union ps = \x -> or [p x | p <- ps]

outcomesSet :: Tree -> Set Outcome
outcomesSet (Fork board []) = singleton(outcome board)
outcomesSet (Fork _ forest) = union[outcomesSet tree | (_,tree) <- forest]
```
Then the following definition sorts and removes duplicates from
outcomes, without doing that explicitly, and is much faster (thanks to
both short cut evaluation || used to define "or" and to lazy
evaluation).
```haskell
outcomes' :: Tree -> [Outcome]
outcomes' tree = [x | x<-[-1,0,1], outcomesSet tree x]
```
This is fast because it doesn't require the full tictactoe tree to be
evaluated:
```
*Main> outcomes' tictactoe
[-1,0,1]
(0.01 secs, 5190440 bytes)
```
This is more useful when applied to subtrees of tictactoe.

Exercise. Using this, we may consider an improvement of
optimalMoves. If the opponent is not rational or occasionally makes
mistakes, we should choose moves which lead to subtrees in which it is
possible to win, even if the optimal outcome is a draw.

If we want to use probabilities to play better against a player that
makes mistakes, perhaps we can use functions Outcome -> Int to
represent multisets of outcome.
```haskell
type MSet a = a -> Int

msingleton :: Eq a => a -> MSet a
msingleton x = \y -> if x == y then 1 else 0

munion :: [MSet a] -> MSet a
munion ps = \x -> sum [p x | p <- ps]

outcomesMSet :: Tree -> MSet Outcome
outcomesMSet (Fork board []) = msingleton(outcome board)
outcomesMSet (Fork _ forest) = munion[outcomesMSet tree | (_,tree) <- forest]
```
This is slow (compared to outcomesSet), but gives useful information:
```haskell
outcomes'' :: Tree -> [Int]
outcomes'' tree = [outcomesMSet tree x | x <- [-1,0,1]]
```
```
*Main> outcomes'' tictactoe
[77904,46080,131184]
(11.07 secs, 4856875368 bytes)
```
Once the tictactoe tree is fully computed, the same evaluation gets
faster:
```
*Main> outcomes'' tictactoe
[77904,46080,131184]
(2.34 secs, 1101247176 bytes)
```
This means that of all possible plays,
 * 77904 are won by O,
 * 46080 are draws, and
 * 131184 are won by `X`.

This is respectively 31%, 18%, 51%.

# Our list library

For the sake of self-containedness, we define everything ourselves.
We work with ordered lists without repetitions, for
the sake of efficiency.
```haskell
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
```
