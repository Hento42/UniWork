# Problem Sheet for Week 7 — Solutions

## Binary Search Trees

In this section, binary search trees have the following representation:

```haskell
data BT a = Empty | Fork a (BT a) (BT a)
  deriving (Eq, Show)
```

A `Fork` stores its value first, followed by its left and right subtrees. The `Eq` instance permits comparison with `Empty` in the deletion exercise. A binary search tree stores smaller values to the left and larger values to the right.

### 1. Checking whether a tree is a BST in linear time

The two solutions use **bounds** instead of constructing an in-order traversal list. At each node, its value must lie strictly between its inherited lower and upper bounds.

**Version A — using `Bounded`:**

```haskell
isBST' :: (Bounded a, Ord a) => BT a -> Bool
isBST' = isBSTWithBounds minBound maxBound
  where
    isBSTWithBounds :: Ord a => a -> a -> BT a -> Bool
    isBSTWithBounds minB maxB Empty = True
    isBSTWithBounds minB maxB (Fork x l r) =
      (minB < x) && (x < maxB) &&
      isBSTWithBounds minB x l &&
      isBSTWithBounds x maxB r
```

`Bounded` supplies the smallest and largest values of a type, such as `minBound` and `maxBound` for `Int`. Moving into the left subtree changes the **upper bound** to the current value; moving into the right subtree changes the **lower bound**.


**Version B — using `Maybe` for optional bounds:**

```haskell
isBST'' :: Ord a => BT a -> Bool
isBST'' = isBSTWithBounds Nothing Nothing
  where
    isBSTWithBounds :: Ord a => Maybe a -> Maybe a -> BT a -> Bool
    isBSTWithBounds minB maxB Empty = True
    isBSTWithBounds minB maxB (Fork x l r) =
      largeEnough minB x &&
      smallEnough maxB x &&
      isBSTWithBounds minB (Just x) l &&
      isBSTWithBounds (Just x) maxB r

    largeEnough Nothing x = True
    largeEnough (Just m) x = m < x
    smallEnough Nothing x = True
    smallEnough (Just m) x = x < m
```

Here `Nothing` means **no lower or upper bound** (conceptually negative or positive infinity), not an actual element of the ordered type. `Just x` introduces a bound when descending the tree.

For example, the left child of a node storing `10` must be less than `10`; its right child must be greater than `10`. The inherited bounds also rule out incorrectly placed grandchildren.

Both versions visit each node at most once, giving **O(n)** time for a tree with `n` nodes. The important idea is that each recursive call carries information about the allowed range for values in its subtree.

### 2. Deleting a value using `Maybe`

The deletion function uses two helpers from the lecture: `largestOf` finds the largest value in a subtree, while `withoutLargest` removes that value. The function returns `Nothing` when the requested value is absent, and `Just updatedTree` when deletion succeeds.

```haskell
delete' :: Ord a => a -> BT a -> Maybe (BT a)
delete' x Empty = Nothing
delete' x (Fork y l r)
  | x < y                = case delete' x l of
                             Nothing -> Nothing
                             Just l' -> Just $ Fork y l' r
  | x > y                = case delete' x r of
                             Nothing -> Nothing
                             Just r' -> Just $ Fork y l r'
  | x == y && l == Empty = Just r
  | x == y && r == Empty = Just l
  | otherwise            = Just $ Fork (largestOf l) (withoutLargest l) r
```

When `x < y` or `x > y`, the function recursively searches the corresponding subtree and rebuilds its ancestors. When it finds `x`, an empty child means it can return the other child directly. If both children exist, the deleted node is replaced by its **in-order predecessor** (the largest value of its left subtree).

The `Just $ Fork ...` syntax is shorthand for `Just (Fork ...)`; `$` changes how the expression is grouped.

### 3. Combining `largestOf` and `withoutLargest`

The function merges the two traversals into one operation returning a pair:

```haskell
largestAndWithoutLargest :: Ord a => BT a -> (a, BT a)
largestAndWithoutLargest Empty = undefined
largestAndWithoutLargest (Fork x l Empty) = (x, l)
largestAndWithoutLargest (Fork x l r) =
  let (lrgst, r') = largestAndWithoutLargest r in
    (lrgst, Fork x l r')
```

The pair contains **(largest value, tree without that value)**. When there is no right subtree, the current node stores the largest value, so its left subtree is the remainder. Otherwise, the function recursively searches the right subtree and rebuilds the path on its way back.

The key advantage is that the path to the largest node is traversed **once**, rather than separately by `largestOf` and `withoutLargest`.

For example, if the largest value is somewhere in the right subtree, the recursive call returns both that value (`lrgst`) and the updated right subtree (`r'`). `Fork x l r'` then reconstructs the current node. Finding and removing the largest value in one traversal makes the helper more efficient.

---

## Rose Trees

A rose tree stores a value at every branch and can have any number of children:

```haskell
data Rose a = Branch a [Rose a]
  deriving (Eq, Show)

type Direction = Int
type Address = [Direction]
```

The root has address `[]`. A child's position is indexed from `0`, so `[1,0]` means “second child, then first child.”

### 1. Finding all valid addresses

```haskell
validAddresses :: Rose a -> [Address]
validAddresses (Branch _ []) = [[]]
validAddresses (Branch _ bs) = [] : (concat $ map branchAddresses bsWithIndex)
  where
    bsWithIndex = zip bs [0..]
    branchAddresses (b,i) = map (i:) (validAddresses b)
```

`zip bs [0..]` pairs each child with its index. For each child, `branchAddresses` adds that index to the front of every address inside the child. `concat` joins those lists together. The initial `[]` represents the current branch itself.

Example:

```haskell
roseTree :: Rose Char
roseTree = Branch 'a'
  [ Branch 'b' []
  , Branch 'c' [Branch 'd' []]
  ]

-- validAddresses roseTree
-- [[],[0],[1],[1,0]]
```

### 2. Finding a value at an address

```haskell
getAtAddress :: Rose a -> Address -> Maybe a
getAtAddress (Branch x _) [] = Just x
getAtAddress (Branch x []) _ = Nothing
getAtAddress (Branch _ bs) (i:ds) = getAtAddress (bs !! i) ds
```

An empty address means the current node, so the result is `Just x`. For a nonempty address `(i:ds)`, the function selects child `i` with `!!` and recursively follows the remaining directions `ds`.

```haskell
-- getAtAddress roseTree [1,0] == Just 'd'
-- getAtAddress roseTree [0,0] == Nothing
```


---

## Game Trees — Naughts and Crosses

The board is represented by a function from a position to `Nothing` (empty) or `Just Naught` / `Just Cross` (occupied):

```haskell
data NC = Naught | Cross

data NCPos = UL | UC | UR
           | CL | CC | CR
           | LL | LC | LR
           deriving (Eq, Show, Bounded, Enum)

type NCBoard = NCPos -> Maybe NC
type NCMove = (NCPos,NC)

allPositions :: [NCPos]
allPositions = [minBound..maxBound]

emptyBoard :: NCBoard
emptyBoard _ = Nothing
```

### Generating possible next plays

```haskell
ncPlays :: NCBoard -> [(NCMove,NCBoard)]
ncPlays board = concat $ map (\p -> [((p,Naught),playMove board p Naught),
                                   ((p,Cross) ,playMove board p Cross )]) openPositions
  where
    isOpen Nothing = True
    isOpen _ = False
    openPositions = [ p | p <- allPositions , isOpen (board p)  ]
    playMove brd pos nc pos' | pos == pos' = Just nc
    playMove brd pos nc pos' | otherwise = brd pos'
```

First, `openPositions` collects the unoccupied squares. The `map` produces **two possible moves** for each open square: placing a Naught or placing a Cross. `concat` flattens the resulting list of lists.

`playMove` returns a *new board function*. At the chosen position, it returns `Just nc`; everywhere else, it looks up the old board `brd`.

On an empty board, there are **9 × 2 = 18** possible results. This illustrates how `map` and `concat` can generate a collection of possible game states from a list of open positions.

---

## Exercise 1 — Applying Functions to Trees

In this exercise, a tree stores type `a` at forks and type `b` at leaves:

```haskell
data Tree a b = Leaf b | Fork (Tree a b) a (Tree a b)
  deriving (Eq, Show)
```

### Applying separate functions to forks and leaves

```haskell
applyfuns :: (a -> c) -> (b -> d) -> Tree a b -> Tree c d
applyfuns _ g (Leaf y)     = Leaf (g y)
applyfuns f g (Fork l x r) = Fork (applyfuns f g l) (f x) (applyfuns f g r)
```

On a `Leaf`, only `g` is needed to transform its stored value. On a `Fork`, `f` transforms the node's value while `applyfuns` recursively transforms its left and right subtrees. The **shape of the tree remains unchanged**.

Example:

```haskell
str2int :: String -> Int
str2int = length

int2bool :: Int -> Bool
int2bool n = n /= 0

exampleTree :: Tree String Int
exampleTree =
  Fork (Fork (Leaf 2) "Oliver" (Leaf 4))
       "John"
       (Fork (Leaf 0) "Benjamin" (Leaf 6))

-- applyfuns str2int int2bool exampleTree
-- Fork (Fork (Leaf True) 6 (Leaf True)) 4
--      (Fork (Leaf False) 8 (Leaf True))
```

---

## Exercise 2 — Updating Nodes Along a Route

Here a node stores a value between its left and right subtrees, and a route is a sequence of left/right directions:

```haskell
data BinTree a = Empty | Node (BinTree a) a (BinTree a)
  deriving (Eq, Show)

data Direction = GoLeft | GoRight
  deriving (Eq, Show, Bounded, Enum)

type Route = [Direction]
```

### Updating nodes on a route

```haskell
updateNodes :: Route -> (a -> a) -> BinTree a -> BinTree a
updateNodes _            _ Empty        = Empty
updateNodes []           f (Node l x r) = Node l (f x) r
updateNodes (GoLeft :ds) f (Node l x r) = Node (updateNodes ds f l) (f x) r
updateNodes (GoRight:ds) f (Node l x r) = Node l (f x) (updateNodes ds f r)
```

The function transforms the value at **every node visited along the route**, including the starting node. `GoLeft` recursively updates the left subtree, whereas `GoRight` updates the right subtree. If the route finishes at a node, only that final node is updated; if the tree reaches `Empty`, recursion stops.

Example:

```haskell
t :: BinTree Int
t = Node
      (Node (Node Empty 3 Empty) 2 (Node Empty 4 Empty))
      1
      (Node Empty 99 (Node Empty 100 Empty))

-- updateNodes [GoRight] (*8) t
-- Node (Node (Node Empty 3 Empty) 2 (Node Empty 4 Empty))
--      8
--      (Node Empty 792 (Node Empty 100 Empty))
```

---

## Improving `Show` for Expression Trees

The expression type contains numeric values, arithmetic operations, and unary functions:

```haskell
data NumExpr a
  = Value a
  | FromInteger Integer
  | Negate (NumExpr a)
  | Abs (NumExpr a)
  | SigNum (NumExpr a)
  | Add (NumExpr a) (NumExpr a)
  | Mul (NumExpr a) (NumExpr a)
```

### Printing expressions with fewer parentheses

```haskell
show1 :: Show a => NumExpr a -> String
show1 (Add e e') = show1 e ++ "+" ++ show1 e'
show1 e = show2 e

show2 :: Show a => NumExpr a -> String
show2 (Mul e e') = show2 e ++ "*" ++ show2 e'
show2 e = show3 e

show3 :: Show a => NumExpr a -> String
show3 (Value x)       = show x
show3 (FromInteger n) = "fromInteger(" ++ show n ++ ")"
show3 (Negate e)      = "negate(" ++ show1 e  ++ ")"
show3 (Abs e)         = "abs(" ++ show1 e ++ ")"
show3 (SigNum e)      = "signum(" ++ show1 e ++ ")"
show3 e               = "(" ++ show1 e ++ ")"

instance Show a => Show(NumExpr a) where
  show = show1
```

The helpers encode precedence: `show1` handles addition, `show2` multiplication, and `show3` values, unary functions, and expressions requiring parentheses. Because multiplication binds more tightly than addition, a sum appearing *inside* multiplication needs parentheses.

Example:

```haskell
ex1 :: NumExpr Int
ex1 = Abs (Add (FromInteger 6) (Value 9))

ex2 :: NumExpr Int
ex2 = Add (Add (Value 4) (Value 5))
          (Add (Value 6) (Value 7))

ex3 :: NumExpr Int
ex3 = Mul (Add (Value 4) (Value 5))
          (Add (Value 6) (Value 7))

ex4 :: NumExpr Int
ex4 = Add (Mul (Value 4) (Value 5))
          (Add (Value 6) (Value 7))

-- show ex1 == "abs(fromInteger(6)+9)"
-- show ex2 == "4+5+6+7"
-- show ex3 == "(4+5)*(6+7)"
-- show ex4 == "4*5+6+7"
```


---

## Expressions in an Environment

Values can be integers or Booleans; expressions can also refer to variables whose values are supplied by an environment:

```haskell
data Value = BVal Bool
           | IVal Int
           deriving (Show,Eq)

data Expr = Val Value
          | Var String
          | Plus Expr Expr
          | Times Expr Expr
          | If Expr Expr Expr
          | And Expr Expr
          | Or Expr Expr
          | Not Expr
          | Lt Expr Expr
          deriving (Show,Eq)

type Env = String -> Maybe Value

emptyEnv :: Env
emptyEnv _ = Nothing

bind :: Env -> String -> Value -> Env
bind env nm v nm' | nm == nm' = Just v
bind env nm v nm' | otherwise = env nm'

lookupEnv :: Env -> String -> Maybe Value
lookupEnv env nm = env nm
```

`Env` is a function: given a variable name, it returns `Just value` if the variable is defined and `Nothing` otherwise. `bind` creates a new environment that assigns a particular name a value while preserving all other bindings.

### Evaluating expressions with `Maybe`

```haskell
eval :: Env -> Expr -> Maybe Value
eval env (Val v) = Just v
eval env (Var nm) = env nm
eval env (Plus e f) =
  case (eval env e, eval env f) of
    (Just (IVal a) , Just (IVal b)) -> Just (IVal (a + b))
    _ -> Nothing
eval env (Times e f) =
  case (eval env e, eval env f) of
    (Just (IVal a) , Just (IVal b)) -> Just (IVal (a * b))
    _ -> Nothing
eval env (If c t e) =
  case eval env c of
    Just (BVal True) -> eval env t
    Just (BVal False) -> eval env e
    _ -> Nothing
eval env (And e f) =
  case (eval env e, eval env f) of
    (Just (BVal a) , Just (BVal b)) -> Just (BVal (a && b))
    _ -> Nothing
eval env (Or e f) =
  case (eval env e, eval env f) of
    (Just (BVal a) , Just (BVal b)) -> Just (BVal (a || b))
    _ -> Nothing
eval env (Not e) =
  case eval env e of
    Just (BVal a) -> Just (BVal (not a))
    _ -> Nothing
eval env (Lt e f) =
  case (eval env e, eval env f) of
    (Just (IVal a) , Just (IVal b)) -> Just (BVal (a < b))
    _ -> Nothing
```

`Val` is already a value; `Var` looks up a name. Arithmetic requires two `IVal` values, logical operators require `BVal` values, and comparison `Lt` returns a Boolean. Missing variables and incorrect operand types produce `Nothing`.

For `If`, the condition must be a Boolean. **Only the chosen branch is evaluated**, so an error in the unused branch does not affect the result.

Example:

```haskell
exprEx :: Expr
exprEx =
  If (Lt (Var "x") (Val (IVal 7)))
     (Plus (Var "x") (Val (IVal 14)))
     (Val (IVal 0))

-- eval emptyEnv exprEx
-- Nothing

-- eval (bind emptyEnv "x" (IVal 13)) exprEx
-- Just (IVal 0)

-- eval (bind emptyEnv "x" (IVal 3)) exprEx
-- Just (IVal 17)

-- eval (bind emptyEnv "x" (IVal 1)) exprEx
-- Just (IVal 15)
```


---

## Cycle Decomposition

A permutation of a list of length `n` maps each index `0..n-1` to another index in that range:

```haskell
type Perm = [Int]

isPerm :: [Int] -> Bool
isPerm ns = and [ elem k ns | k <- [0..length ns -1] ]

p :: Perm
p = [5,2,4,0,1,3]

q :: Perm
q = [7,3,2,0,8,9,1,4,6,5]

r :: [Int]
r = [0,3,2]

-- isPerm p == True
-- isPerm q == True
-- isPerm r == False
```

`isPerm` checks whether every required index occurs. Because the list has exactly `n` entries, checking that all `n` different indices occur is enough to establish that each occurs exactly once.

### 1. Finding the cycle containing an index

```haskell
cycleOf :: Int -> Perm -> [Int]
cycleOf i p = cycleStep (p !! i) [i]
  where
    cycleStep j ns | i == j = ns
    cycleStep j ns | otherwise = cycleStep (p !! j) (j:ns)
```

Start from `i`, then repeatedly follow the mapping given by `p !! currentIndex`. A cycle ends when the next index returns to the starting index. The expression `j:ns` **prepends** each visited index, so the result is listed in reverse traversal order.

```haskell
-- cycleOf 1 p == [4,2,1]
-- cycleOf 2 q == [2]
-- cycleOf 3 q == [1,6,8,4,7,0,3]
```

### 2. Finding all cycles

```haskell
cycles :: Perm -> [[Int]]
cycles p = foldl addCycle [] [0..(length p)-1]
  where
    addCycle cs i | i `elem` concat cs = cs
    addCycle cs i | otherwise = (cycleOf i p):cs
```

`foldl` visits indices from left to right, accumulating a list `cs` of cycles. If an index is already in `concat cs`, its cycle has already been recorded, so it is skipped. Otherwise the function prepends the newly discovered cycle to the list.

```haskell
-- cycles p == [[4,2,1],[3,5,0]]
-- cycles q == [[9,5],[2],[3,1,6,8,4,7,0]]
```
