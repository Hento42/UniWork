# Problem Sheet for Week 7

## Binary Search Trees

The following challenges occur in the LectureNotes on [Binary search trees](../LectureNotes/Data2.md#binary-search-trees).  See if you can solve them:

1. Can you write another version of isBST that runs in linear time without producing the in-order traversal list as an intermediate step?

2. Can you write a function delete' with a Maybe return type to indicate that there is nothing to delete?

3. Can you combine the last two functions largestOf and withoutLargest into a single one, using a pair type as the result, so as to get a more efficient version of the delete function? And then this together with Maybe rather than using undefined?

## Rose Trees

Recall the definition of [Rose trees](../LectureNotes/Data2.md#rose-trees):

```hs
data Rose a = Branch a [Rose a]
```

Just as binary trees have a notion of "direction" and "address" which allows us to access specific nodes in the tree (See [here](../LectureNotes/Data1.md#directions-addresses-and-paths-in-binary-trees)), so do Rose trees.

Let us defined a **direction** as an `Int` representing the position in the list of descendants and an **address** as a list of directions.

```haskell
type Direction = Int
type Address = [Direction]
```
1. Write a function `validAddresses :: Rose a -> [Address]` which returns all the valid addresses in a given tree.
2. Write a function `getAtAddress :: Rose a -> Address -> Maybe a` which returns the value found at the node specified by the given
address provided that it is valid.

## Game Trees

1. Define datatypes for representing Naughts and Crosses boards and moves and implement the analog of the `nimPlays` function described in the section of [Game Trees](../LectureNotes/Data2.md#game-trees) for this game.

## Exercise 1 - Applying Functions to Trees

### Background Material

There are many possible variants of the type of binary trees
introduced in the Lecture Notes.  For example, consider the following
definition:

```haskell
data Tree a b = Leaf b | Fork (Tree a b) a (Tree a b)
  deriving (Eq, Show)
```
Notice how now, the tree stores two different types
of data: an element of type `a` at each fork and an element of type
`b` at each leaf.

### Implementation Task

Your task is to write a higher-order function `applyfuns` that takes
two functions `f :: a -> b` and `g :: b -> d`, as well as an element
of type `Tree a b` as input and applies the first function to the
values found at the forks, and the second function to the values found
at the leaves.  That is, implement the function:

```haskell
applyfuns :: (a -> c) -> (b -> d) -> Tree a b -> Tree c d
applyfuns = undefined
```
### Examples

Lets consider the following two functions:

```haskell
str2int :: String -> Int
str2int xs = length xs

int2bool :: Int -> Bool
int2bool n = n /= 0
```

and the following binary tree:
```
       "John"
       /    \
      /      \
  "Oliver" "Benjamin"
   /   \      /   \
  /     \    /     \
 2       4  0       6
```

Then the expression `applyfuns str2int int2bool` should return the tree
```
          4
       /    \
      /      \
     6          8
   /   \      /   \
  /     \    /     \
True   True False  True
```

```hs
*Main> applyfuns str2int int2bool (Fork (Fork (Leaf 2) "Oliver" (Leaf 4)) "John" (Fork (Leaf 0) "Benjamin" (Leaf 6)))
Fork (Fork (Leaf True) 6 (Leaf True)) 4 (Fork (Leaf False) 8 (Leaf True))

```

As a second example, the tree
```
                   "New York"
                    /      \
                   /        \
              "Paris"      "Dubai"
              /    \	   /    \
             /      \     /      \
        "London"    14   5    "Shanghai"
           /   \                /     \
          /     \              /       \
         0      10            0        21
```
is transformed into the tree
```
                       8
                    /      \
                   /        \
                 5           5
              /    \	   /    \
             /      \     /      \
             6     True True       8
           /   \                /     \
          /     \              /       \
        False  True          False     True
```

```hs
*Main> applyfuns str2int int2bool (Fork (Fork (Fork (Leaf 0) "London" (Leaf 10)) "Paris" (Leaf 14)) "New York" (Fork (Leaf 5) "Dubai" (Fork (Leaf 0) "Shanghai" (Leaf 21))))
Fork (Fork (Fork (Leaf False) 6 (Leaf True)) 5 (Leaf True)) 8 (Fork (Leaf True) 5 (Fork (Leaf False) 8 (Leaf True)))

```

## Exercise 2 - Updating Nodes Along a Route

### Background Material

In this exercise, we return to a version of binary trees which stores data only at the nodes.  We will use the following definition:
```haskell
data BinTree a = Empty | Node (BinTree a) a (BinTree a)
  deriving (Eq, Show)
```

Next, we define a type `Route` which will describe the "route" one must take to arrive at a particular node in one of our trees.

```haskell
data Direction = GoLeft | GoRight
  deriving (Eq, Show, Bounded, Enum)

type Route = [Direction]
```

So a route is a list of directions, which tell you whether to go left or right,
starting from the root of the binary tree. For example,

1. The route to the root of any binary tree is `[] :: Route`.
1. In the tree `Node (Node Empty 'b' Empty) 'a' (Node (Node Empty 'd'
   Empty) 'c' (Node Empty 'e' Empty))`, pictured below, the route `[GoLeft]`
   takes you to the node with value 'b', while the routes to the nodes
   with values 'd' and 'e' are `[GoRight,GoLeft]` and
   `[GoRight,GoRight]` respectively.
   ```
                  'a'
                  / \
                 /   \
               'b'   'c'
                     / \
                    /   \
                  'd'   'e'
   ```

### Implementation Task

Your task is to implement the function
```haskell
updateNodes :: Route -> (a -> a) -> BinTree a -> BinTree a
updateNodes = undefined
```
such that `updateNodes r f t` applies `f` to the values of all nodes along the route `r` in the tree `t`.

**NB**:
1. If you run out of directions before hitting a leaf, e.g. if running
`updateNodes` on the route `[GoRight]` in the tree above, then you
stop and do **not** modify the remainder of the tree (the values `'d'`
and `'e'` in the example).
1. If the route is too long, e.g. if running `updateNodes` on the
route `[GoLeft,GoLeft]` in the tree above, then you discard the
remainder of the route (so in the example, you would only update the
values `'a'` and `'b'` and then stop).

The examples given below should also help to clarify these points.

### Examples

For the following binary tree:
```
       1
      / \
     2   \
    / \	  99
   /   \   \
  3     4   \
            100
```

```hs
*Main> let t = Node (Node (Node Empty 3 Empty) 2 (Node Empty 4 Empty)) 1 (Node Empty 99 (Node Empty 100 Empty))
*Main> updateNodes [] (*8) t
Node (Node (Node Empty 3 Empty) 2 (Node Empty 4 Empty)) 8 (Node Empty 99 (Node Empty 100 Empty))
*Main> updateNodes [GoRight] (*8) t
Node (Node (Node Empty 3 Empty) 2 (Node Empty 4 Empty)) 8 (Node Empty 792 (Node Empty 100 Empty))
*Main> updateNodes [GoRight,GoLeft] (*8) t
Node (Node (Node Empty 3 Empty) 2 (Node Empty 4 Empty)) 8 (Node Empty 792 (Node Empty 100 Empty))
*Main> updateNodes [GoRight,GoRight] (*8) t
Node (Node (Node Empty 3 Empty) 2 (Node Empty 4 Empty)) 8 (Node Empty 792 (Node Empty 800 Empty))
*Main> updateNodes [GoRight,GoRight,GoLeft] (*8) t
Node (Node (Node Empty 3 Empty) 2 (Node Empty 4 Empty)) 8 (Node Empty 792 (Node Empty 800 Empty))
*Main> updateNodes [GoLeft,GoLeft,GoLeft] (*15) t
Node (Node (Node Empty 45 Empty) 30 (Node Empty 4 Empty)) 15 (Node Empty 99 (Node Empty 100 Empty))
```

**NB**: Remember that we are not storing the results of running `updateNodes`
above, so all examples above are run on the same tree
`t = Node (Node (Node Empty 3 Empty) 2 (Node Empty 4 Empty)) 1 (Node Empty 99 (Node Empty 100 Empty))`.

## Improving Show for Expression Trees

Recall the type of expressions for the `Num` typeclass from the [lecture notes](https://git.cs.bham.ac.uk/fp/fp-learning-2024/-/blob/main/files/LectureNotes/Data2.md#expression-trees).

```haskell
data NumExpr a = Value a
            | FromInteger Integer
            | Negate (NumExpr a)
            | Abs (NumExpr a)
            | SigNum (NumExpr a)
            | Add (NumExpr a) (NumExpr a)
            | Mul (NumExpr a) (NumExpr a)
```

We can provide expressions with a helpful `Show` instance as follows:

```haskell
instance Show a => Show(NumExpr a) where
  show (Value x)       = show x
  show (FromInteger n) = "fromInteger(" ++ show n ++ ")"
  show (Negate e)      = "negate(" ++ show e  ++ ")"
  show (Abs e)         = "abs(" ++ show e ++ ")"
  show (SigNum e)      = "signum(" ++ show e ++ ")"
  show (Add e e')      = "(" ++ show e ++ "+" ++ show e' ++ ")"
  show (Mul e e')      = "(" ++ show e ++ "*" ++ show e' ++ ")"
```

This implementation is unnecessarily verbose given the usual rules of
operator precedence.  For example, the following expressions

```haskell
ex1 :: NumExpr Int
ex1 = Abs $ Add (FromInteger 6) (Value 9)

ex2 :: NumExpr Int 
ex2 = Add (Add (Value 4) (Value 5)) (Add (Value 6) (Value 7)) 

ex3 :: NumExpr Int 
ex3 = Mul (Add (Value 4) (Value 5)) (Add (Value 6) (Value 7)) 

ex4 :: NumExpr Int 
ex4 = Add (Mul (Value 4) (Value 5)) (Add (Value 6) (Value 7)) 
```

are displayed as follow:

```haskell
λ> ex1
abs((fromInteger(6)+9))
λ> ex2
((4+5)+(6+7))
λ> ex3
((4+5)*(6+7))
λ> ex4
((4*5)+(6+7))
```

But with a refined implementation, they are displayed as 

```haskell
λ> ex1
abs(fromInteger(6)+9)
λ> ex2
4+5+6+7
λ> ex3
(4+5)*(6+7)
λ> ex4
4*5+6+7
```

**Task** Try to improve this implementation of `Show` to take into
account precedence and to avoid duplicating parentheses for function applications.

## Expressions in an Environment 

Let's consider some more sophisticated expressions.  First, we'll
define a **value** to be either an `Int` or a `Bool`:

```haskell
data Value = BVal Bool
           | IVal Int
           deriving (Show,Eq)
```

Now we'll have expressions which can denote either of these kinds of values:
		   
```haskell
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
```

So for example, in the `If` constructor, the first argument should be
an expression which evaluates to a `Bool` in order that we can select
one of the two branches.

Additionally, we have added **variables** which are provided with a
name in the form of a string.

All together, we can now write things like:

```haskell 
exprEx :: Expr
exprEx = If (Lt (Var "x") (Val $ IVal 7)) (Plus (Var "x") (Val $ IVal 14)) (Val $ IVal 0) 
```

corresponding the informal expression "if x < 7 then (x + 14) else 0".

If we naively start writing an evaluation function, we'll see that we
need something new for variables, since we'll have a case like this:

```
eval :: Expr -> Value 
eval ....
eval (Var nm) = ???? 
eval ....
```

This is because expressions with variables must be evaluated in an
**environment**, that is, an assignment of values to each of the
variables.  So let's define

```haskell
type Env = String -> Maybe Value
           
emptyEnv :: Env
emptyEnv _ = Nothing 

bind :: Env -> String -> Value -> Env 
bind env nm v nm' | nm == nm' = Just v
bind env nm v nm' | otherwise = env nm' 
```

The function `bind` takes an "old" environment and returns the "new"
environment in which the provided variable has been bound to the given
value.  We can lookup variables just by applying the function:

```haskell
lookupEnv :: Env -> String -> Maybe Value
lookupEnv env nm = env nm 
```

Here are some examples

```
λ> lookupEnv emptyEnv "x"
Nothing
λ> lookupEnv (bind emptyEnv "x" (IVal 7)) "x"
Just (IVal 7)
λ> lookupEnv (bind emptyEnv "y" (IVal 7)) "x"
Nothing
λ> lookupEnv (bind (bind emptyEnv "y" (IVal 7)) "z" (IVal 14)) "z"
Just (IVal 14)
```

**Task** Write an evaluator for `Expr` of the following type

```haskell
eval :: Env -> Expr -> Maybe Value 
```

For example:

```
λ> eval emptyEnv exprEx
Nothing
λ> eval (bind emptyEnv "x" (IVal 13)) exprEx
Just (IVal 0)
λ> eval (bind emptyEnv "x" (IVal 3)) exprEx
Just (IVal 17)
λ> eval (bind emptyEnv "x" (IVal 1)) exprEx
Just (IVal 15)
```

Notice that there are a number of ways the evaluation might fail:

  1. A variable name could be missing from the environment
  1. There could be a typing error.  For example, in an `If`
     expression, evaluating the conditional returns an `Int`
     instead of a `Bool`
	 
**Extra Task** Now modify the type of the evaluator to return an error message
describing why the evaluation failed.

## Cycle Decomposition 

Let's define a **permutation** to be a permutation, in the sense of
the [lecture](../LectureNotes/Data2.md#ptrees), of the list `[0..n]` for some `n`. This means that it 
is an element of `[Int]` which has the property that **every** number 
from `0` to `n` occurs.  We can easily check this condition as follow:

```haskell
type Perm = [Int] 

isPerm :: [Int] -> Bool
isPerm ns = and [ elem k ns | k <- [0..length ns -1] ]
```

For example, consider the following:

```haskell
p :: Perm
p = [5,2,4,0,1,3]

q :: Perm
q = [7,3,2,0,8,9,1,4,6,5]

r :: [Int]
r = [0,3,2] 
```

Then we have 

```
λ> isPerm p
True
λ> isPerm q
True
λ> isPerm r
False
```

In `r`, we see that `1` is missing.

Now, if `p` is a permutatation and `k` is an element of `[0..length p-1]`, 
then this `k` generates a **cycle** by repeatedly replacing `k` with the 
value found at the index `k`.  For example, taking `p` as above and `k = 1`
we get the sequence 1 -> 2 -> 4 -> 1.  Every such cycle will eventually return 
where it started simply because the list is finite.

**Task**  Define a function `cycleOf` which finds the cycle of a given index in a permutation:

```haskell
cycleOf :: Int -> Perm -> [Int]
```

For example:
```
λ> cycleOf 1 p
[4,2,1]
λ> cycleOf 2 q
[2]
λ> cycleOf 3 q
[1,6,8,4,7,0,3]
```

**Note** This implementation is return the cycles in reverse order from the
notation above, but that's okay.

**Task** Now write a function which finds *all* the cycles of a permutation.  This is 
called its **cycle decomposition**.

```haskell
cycles :: Perm -> [[Int]]
```

Here are the results for `p` and `q`:

```
λ> cycles p
[[4,2,1],[3,5,0]]
λ> cycles q
[[9,5],[2],[3,1,6,8,4,7,0]]
```

