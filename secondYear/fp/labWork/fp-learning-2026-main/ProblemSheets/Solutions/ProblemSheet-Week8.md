# Problem Sheet for Week 8 — Solutions

## Computing Factorial with the State Monad

The **State monad** lets a computation carry and update a value (the *state*) without passing that value explicitly to every recursive call. For factorial, the state acts as an accumulator, initially set to `1`.

### Computing factorial

```haskell
facHelper :: Integer -> State Integer ()
facHelper 0 = pure ()
facHelper n = do facHelper (n-1)
                 modify ((*) n)

factorial :: Integer -> Integer
factorial n = snd (runState (facHelper n) 1)
```

The type `State Integer ()` tells us that `facHelper` works with an `Integer` state and produces no separate useful result: `()` is the *unit* value. The answer is stored in the state instead.

The two cases of `facHelper` do the following:

- `facHelper 0 = pure ()` ends the recursion without changing the state.
- `facHelper n` first calls `facHelper (n-1)`, then uses `modify ((*) n)` to multiply the current state by `n`.

`modify` takes a function that transforms the current state. For example, `modify ((*) 3)` multiplies the state by `3`.

For `facHelper 3`, the recursive calls reach `0` first. The state then changes as the calls return:

```text
Initial state: 1
Multiply by 1: 1
Multiply by 2: 2
Multiply by 3: 6
```

Finally, `runState` executes the stateful computation:

```haskell
-- runState (facHelper 3) 1 == ((), 6)
-- factorial 3 == 6
```

`runState` returns a pair `(result, finalState)`. The expression `snd` selects the second component, so `factorial` returns the accumulated number.

---

## Monadic Calculator

The calculator exercises use two monadic interfaces:

- **`MonadError String m`** allows a computation to stop with an error message through `throwError`.
- **`MonadState Int m`** allows a computation to read or update an integer state using `get`, `put`, and `modify`.

The `do` notation runs the operations in sequence, letting later steps use values obtained from earlier ones.

### 1. Evaluating expressions

Calculator expressions are represented as follows:

```haskell
data CalcExpr = Val Int
              | Add CalcExpr CalcExpr
              | Mult CalcExpr CalcExpr
              | Div CalcExpr CalcExpr
              | Sub CalcExpr CalcExpr
```

The evaluator recursively calculates each part of an expression. It uses the `MonadError` interface so that division by zero can be reported as an error.

```haskell
eval :: MonadError String m => CalcExpr -> m Int
eval (Val i) = pure i
eval (Add e f) = do ev <- eval e
                    fv <- eval f
                    return (ev + fv)
eval (Mult e f) = do ev <- eval e
                     fv <- eval f
                     return (ev * fv)
eval (Sub e f) = do ev <- eval e
                    fv <- eval f
                    return (ev - fv)
eval (Div e f) = do ev <- eval e
                    fv <- eval f
                    if (fv == 0)
                      then throwError "Divide by zero!"
                      else return (ev `div` fv)
```

For a value such as `Val 5`, `pure 5` puts the number `5` into the monadic context.

For a binary operator, `ev <- eval e` evaluates its first subexpression and extracts the result, while `fv <- eval f` does the same for the second. For example, `Add` then returns `ev + fv`.

The `Div` case is similar, except that it checks the divisor `fv`. If `fv` is `0`, `throwError` produces an error instead of an integer result.

#### Examples

```haskell
expr1 = Mult (Add (Val 4) (Val 7)) (Div (Val 10) (Val 2))
expr2 = Sub (Val 10) (Div (Val 14) (Val 0))

-- eval expr1 :: Either String Int
-- Right 55

-- eval expr2 :: Either String Int
-- Left "Divide by zero!"
```

`Either String Int` provides a concrete way to run the evaluator: `Right` represents a successful calculation, and `Left` contains the error message.

### 2. Running calculator commands

Instead of representing an expression, the following datatype represents a sequence of instructions operating on a stored integer:

```haskell
data CalcCmd = EnterC
             | StoreC Int CalcCmd
             | AddC Int CalcCmd
             | MultC Int CalcCmd
             | DivC Int CalcCmd
             | SubC Int CalcCmd
```

Each constructor except `EnterC` includes the **next command**. For example, `StoreC 7 (AddC 14 EnterC)` means: store `7`, add `14`, and stop.

```haskell
run :: (MonadState Int m, MonadError String m) => CalcCmd -> m ()
run EnterC = pure ()
run (StoreC i cs) = do put i
                       run cs
run (AddC i cs) = do modify ((+) i)
                     run cs
run (MultC i cs) = do modify ((*) i)
                      run cs
run (SubC i cs) = do modify (\x -> x - i)
                     run cs
run (DivC i cs) | i == 0 = throwError "Divide by zero!"
                | otherwise = do modify (`div` i)
                                 run cs
```

The type signature requires **both** state handling and error handling:

```haskell
(MonadState Int m, MonadError String m) => CalcCmd -> m ()
```

Here is what each command does:

- `EnterC` finishes the calculation with `pure ()`.
- `StoreC i cs` uses `put i` to replace the current state with `i`, then continues with `cs`.
- `AddC` and `MultC` use `modify` to add or multiply the current state.
- `SubC` uses `\x -> x - i`, where `x` is the current state.
- `DivC` checks whether `i` is zero; otherwise it divides the current state by `i` and continues.

The call `run cs` is important: it moves on to the rest of the command sequence after updating the state.

#### Examples

To run a calculator that combines state and errors, we can use this type synonym:

```haskell
type CS a = StateT Int (Either String) a
```

`StateT Int` manages the integer state, while `Either String` handles success or an error message.

```haskell
cmd1 = StoreC 7 (AddC 14 (DivC 3 EnterC))
cmd2 = StoreC 10 (MultC 2 (DivC 0 EnterC))

-- runStateT (run cmd1 :: CS ()) (0 :: Int)
-- Right ((),7)

-- runStateT (run cmd2 :: CS ()) (0 :: Int)
-- Left "Divide by zero!"
```

In `cmd1`, the state changes from `0` to `7`, then to `21`, then to `7` after dividing by `3`. The final `7` appears as the state in `Right ((),7)`.

---

## Using Monads to Manipulate Directories

We use a recursive datatype to represent files and folders:

```haskell
data Dir = File String String
         | SubDir String [Dir]
         deriving Show

recipes :: Dir
recipes = SubDir "Recipes" [ SubDir "Tex-Mex" [ File "Tacos" "meat, cheese, tomato"
                                              , File "Burrito" "tortilla, rice, beans"
                                              ]
                           , SubDir "Italian" [ File "Pizza" "dough, sauce, pepperoni"
                                              , File "Bolognese" "pasta, ground beef, tomato sauce"
                                              ]
                           , SubDir "French"  [ File "Ratatouille" "tomato, bell peppers, eggplant"
                                              , File "Croque Monsieur" "toast, cheese, ham"
                                              ]
                           ]
```

`File String String` stores a filename and its contents. `SubDir String [Dir]` stores a folder name and a list of entries, each of which may be a file or another folder. This is what makes the datatype recursive.

### 1. Recording a traversal with the Writer monad

The **Writer monad** lets us accumulate a log while a computation runs. We use a list of strings as the log:

```haskell
logTraverse :: Dir -> Writer [String] ()
logTraverse (File nm _) = tell $ ["Passing file: " ++ nm ]
logTraverse (SubDir nm fs) =
  do tell $ ["Entering directory: " ++ nm ]
     sequence' (map logTraverse fs)
     tell $ ["Leaving directory: " ++ nm ]
```

`logTraverse` handles two kinds of entries:

- For a `File`, it adds one message to the log. The `_` ignores the file contents because the log only needs the name.
- For a `SubDir`, it logs entering the folder, traverses each entry inside it, and then logs leaving the folder.

The expression `tell ["Passing file: " ++ nm]` adds a message to the Writer log. The `$` in the suggested code is an alternative to surrounding the argument in parentheses.

The middle line is:

```haskell
sequence' (map logTraverse fs)
```

`map logTraverse fs` builds a list of Writer computations, one for each entry in `fs`. `sequence'` executes those computations in sequence, accumulating their log messages. Because `logTraverse` calls itself on subdirectories, this processes the entire directory structure.

To display the log, we use:

```haskell
putStr $ unlines $ execWriter $ logTraverse recipes
```

`execWriter` extracts the list of log messages, `unlines` joins them with newline characters, and `putStr` prints the resulting string.

### 2. Counting files with the State monad

We can traverse the same structure while keeping a count of the files found:

```haskell
countFiles :: Dir -> State Int ()
countFiles (File _ _) = modify (+1)
countFiles (SubDir _ fs) = do sequence' $ map countFiles fs
                             return ()
```

Here the state is an `Int` representing the current number of files.

When the function encounters a `File`, `modify (+1)` increases the count by one. For a `SubDir`, `map countFiles fs` creates counting computations for all its entries, and `sequence'` executes them. `return ()` finishes without producing a separate result.

Since `recipes` contains six files, we obtain:

```haskell
-- execState (countFiles recipes) 0
-- 6
```

`execState` starts the computation with the given initial count (`0`) and returns the final state (`6`).

**Comparing the two monads:** `Writer [String]` accumulates messages, while `State Int` maintains and updates a number. Both allow the recursive traversal to focus on the directory structure.

---

## Functors

The familiar `map` function transforms each element of a list:

```haskell
map :: (a -> b) -> [a] -> [b]
```

A **Functor** generalizes this idea to other type constructors, such as `Maybe` and tree structures:

```haskell
class Functor f where
  fmap :: (a -> b) -> f a -> f b
```

The function `fmap` applies a function to the values **inside** a structure while keeping the same kind of structure.

For example, `Maybe` is a functor:

```haskell
instance Functor Maybe where
  fmap f Nothing = Nothing
  fmap f (Just x) = Just (f x)
```

This means `fmap (+1) (Just 5)` produces `Just 6`, while `fmap (+1) Nothing` remains `Nothing`.

### 1. Making a binary tree a Functor

The tree datatype contains a value at each `Nd` node:

```haskell
data Bin a = Lf
           | Nd a (Bin a) (Bin a)
```

The suggested implementation is:

```haskell
instance Functor (Bin) where
  fmap f (Lf) = Lf
  fmap f (Nd a l r) = Nd (f a) (fmap f l) (fmap f r)
```

The two cases correspond to the two constructors:

- `fmap f Lf = Lf`: an empty leaf has no value to transform.
- `fmap f (Nd a l r)`: apply `f` to the value `a`, then recursively apply `fmap f` to both the left subtree `l` and the right subtree `r`.

For example, applying `(*2)` to this tree:

```haskell
Nd 5 Lf (Nd 3 Lf Lf)
```

produces the tree:

```haskell
Nd 10 Lf (Nd 6 Lf Lf)
```

The values change from `5` to `10` and from `3` to `6`, but the shape remains the same.

### 2. Making a sum of Functors into a Functor

This datatype stores a value inside either `f` or `g`:

```haskell
data FSum f g a = FLeft (f a) | FRight (g a)
  deriving Show
```

If both `f` and `g` are functors, we can define `fmap` for `FSum f g`:

```haskell
instance (Functor f, Functor g) => Functor (FSum f g) where
  fmap f (FLeft x) = FLeft (fmap f x)
  fmap f (FRight x) = FRight (fmap f x)
```

The part before `=>` in the instance declaration says that **both** `f` and `g` must already support `fmap`.

If the value is wrapped in `FLeft`, the implementation applies `fmap` to the `f a` value inside it and keeps the `FLeft` constructor. The `FRight` case does the same for the `g a` value.

For example, choosing `Maybe` for `f` and lists for `g`:

```haskell
-- fmap (*2) (FLeft (Just 5) :: FSum Maybe [] Int)
-- FLeft (Just 10)

-- fmap (*2) (FRight [1,2,3] :: FSum Maybe [] Int)
-- FRight [2,4,6]
```

In both cases, `FSum` delegates the transformation to the appropriate inner functor and preserves whether the value is an `FLeft` or an `FRight`.
