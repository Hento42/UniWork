# Problem Sheet for Week 3

## Type Classes and Instances 

1. Run, and understand, the following examples:

	| Expression                          | Result  | Explanation                                                           |
	|-------------------------------------|---------|-----------------------------------------------------------------------|
	| `False == 'c'`                      | Error   | The left side has type `Bool` while the right has type `Char`         |
	| `False == True`                     | `False` |                                                                       |
	| `False == not`                      | Error   | The left side had type `Bool` while the right has type `Bool -> Bool` |
	| `False == not True`                 | `True`  |                                                                       |
	| `not == id`                         | Error   | No instance of `Eq` for `Bool -> Bool`                                |
	| `[not] == [ (id :: Bool -> Bool) ]` | Error   | No instance of `Eq` for `Bool -> Bool`                                |
	
1. Find all the basic instances of the type class `Bounded` that are defined in the GHC Prelude (the libraries that are loaded when starting `ghci`, without importing any additional libraries). Find out what `minBound` and `maxBound` are for each of the instances.

    | Type       | minBound               | maxBound               |
    |------------|------------------------|------------------------|
    | `Word`     | `0`                    | `18446744073709551615` |
    | `Ordering` | `LT`                   | `GT`                   |
    | `Int`      | `-9223372036854775808` | `9223372036854775807`  |
    | `Char`     | `\NUL`                 | `'\1114111'`           |
    | `Bool`     | `False`                | `True`                 |

1. What type classes do the type classes `Fractional`, `Floating`, `Integral` extend? What functions do they provide? Which type class would you choose to implement a trigonometric calculus?

    | Typeclass    | Extends            | Provides                        |
    |--------------|--------------------|---------------------------------|
    | `Fractional` | `Num`              | `(/) :: a -> a -> a`            |
    |              |                    | `recip :: a -> a`               |
    |              |                    | `fromRational :: Rational -> a` |
    | `Floating`   | `Fractional`       | `pi :: a`                       |
    |              |                    | `exp :: a -> a`                 |
    |              |                    | `log :: a -> a`                 |
    |              |                    | ...                             |
    | `Integral`   | `Real a`, `Enum a` | `quot :: a -> a -> a`           |
    |              |                    | `rem :: a -> a -> a`            |
    |              |                    | `div :: a -> a -> a`            |
    |              |                    | ...                             |



1. Add `[()]` to the `Num` type class. 

	```haskell
	type Nat = [()] 

	natZero :: Nat
	natZero = []

	natOne :: Nat
	natOne = [()]

	natPlus :: Nat -> Nat -> Nat
	natPlus [] n = n
	natPlus (():m) n = ():(natPlus m n) 

	natMinus :: Nat -> Nat -> Nat
	natMinus m [] = m
	natMinus [] (():n) = []
	natMinus (():m) (():n) = natMinus m n 

	natTimes :: Nat -> Nat -> Nat
	natTimes m [] = []
	natTimes m (():[]) = m
	natTimes m (():n) = natPlus m (natTimes m n) 

	natFromInteger :: Integer -> Nat 
	natFromInteger i | i <= 0 = []
	natFromInteger i | otherwise = ():(natFromInteger (i-1))

	instance Num Nat where
	  (+) = natPlus
	  (-) = natMinus
	  (*) = natTimes
	  abs n = n
	  signum _ = natOne
	  fromInteger = natFromInteger 
    ``` 

## Constraints and Instances

### 1. Type Constraints

Without using `ghci`, find the most general type of each function, including any class constraints.

| Function | Most general type |
|---|---|
| `f x y = if x == y then x + 1 else y * 2` | `f :: (Eq a, Num a) => a -> a -> a` |
| `g x = show (x + 1)` | `g :: (Show a, Num a) => a -> String` |
| `k x y = [x, y] == [y, x] && x < y` | `k :: Ord a => a -> a -> Bool` |

**Explanation:**

- `f`: `Eq a` is required by `==`, and `Num a` is required by `+` and `*`.
- `g`: `Show a` is required by `show`, and `Num a` is required by `+`.
- `k`: `Eq a` is required by `==`, and `Ord a` is required by `<`. However, `Ord` extends `Eq`, so only `Ord a` is necessary.

The type of `k` only mentions `Ord` because every instance of `Ord` must also be an instance of `Eq`.

### 2. Instance Resolution

Explain how Haskell finds the instances needed for the following expressions.

**Expression 1:**

```haskell
[(True, 'a')] < [(True, 'b')]
```

Result: `True`

Haskell searches for instances in the following order:

| Step | Required instance | Explanation |
|---|---|---|
| 1 | `Ord [(Bool, Char)]` | `<` requires an `Ord` instance for lists |
| 2 | `Ord (Bool, Char)` | Comparing lists requires their elements to be orderable |
| 3 | `Ord Bool`, `Ord Char` | Comparing tuples requires both components to be orderable |
| 4 | Existing instances | Both `Bool` and `Char` have `Ord` instances |

The two lists contain one tuple each. Since `True == True`, Haskell compares `'a'` and `'b'`. As `'a' < 'b'`, the result is `True`.

**Expression 2:**

```haskell
[(not, 1)] == []
```

Result: `Error`

| Step | Required instance | Explanation |
|---|---|---|
| 1 | `Eq [(Bool -> Bool, a)]` | `==` requires an `Eq` instance for lists |
| 2 | `Eq (Bool -> Bool, a)` | Comparing lists requires their elements to support equality |
| 3 | `Eq (Bool -> Bool)`, `Eq a` | Comparing tuples requires equality for both components |
| 4 | `Eq (Bool -> Bool)` | **Fails:** Haskell does not provide an `Eq` instance for functions |

Haskell cannot compare functions using `==`, so the expression is rejected.

### 3. Defining Instances for Suit

Consider the following type of playing card suits:

```haskell
data Suit = Clubs | Diamonds | Hearts | Spades
```

**(1) Write instances of `Eq` and `Show` by hand.**

```haskell
instance Eq Suit where
  Clubs    == Clubs    = True
  Diamonds == Diamonds = True
  Hearts   == Hearts   = True
  Spades   == Spades   = True
  _        == _        = False

instance Show Suit where
  show Clubs    = "Clubs"
  show Diamonds = "Diamonds"
  show Hearts   = "Hearts"
  show Spades   = "Spades"
```

**(2) Write an instance of `Ord` defining only `compare`.**

```haskell
suitRank :: Suit -> Int
suitRank Clubs    = 0
suitRank Diamonds = 1
suitRank Hearts   = 2
suitRank Spades   = 3

instance Ord Suit where
  compare x y = compare (suitRank x) (suitRank y)
```

Examples:

```haskell
> Clubs < Diamonds
True

> max Hearts Spades
Spades

> import Data.List (sort)
> sort [Spades, Clubs, Hearts, Diamonds]
[Clubs,Diamonds,Hearts,Spades]
```

These functions work because `Ord` provides default implementations of operations such as `<` and `max` using `compare`, while `sort` uses the `Ord` instance to compare elements.

**(3) Replace the instances with `deriving`.**

```haskell
data Suit = Clubs | Diamonds | Hearts | Spades
  deriving (Eq, Ord, Show)
```

The results are the same because the automatically derived `Ord` instance follows the order in which the constructors are declared.

### 4. First-Past-the-Post Election

Consider the first-past-the-post election code.

**(1) What is `winner [Red, Blue]`? Why?**

Result: `Blue`

The `Ord` instance derived automatically follows the constructor declaration order:

```haskell
Red < Blue < Green < Yellow
```

Both parties receive one vote:

```haskell
> result [Red, Blue]
[(1,Red),(1,Blue)]
```

Since `winner` selects the last element of the sorted result, `Blue` wins.

**(2) Define an `Ord` instance that orders parties alphabetically.**

```haskell
data Party = Red | Blue | Green | Yellow
  deriving (Eq, Show, Enum, Bounded)

instance Ord Party where
  compare x y = compare (show x) (show y)
```

The new ordering is:

```haskell
Blue < Green < Red < Yellow
```

Therefore:

```haskell
> result [Red, Blue]
[(1,Blue),(1,Red)]

> winner [Red, Blue]
Red
```

**(3) Why does the behaviour change without modifying the functions?**

The functions `count`, `rmdups`, `result` and `winner` are polymorphic. They operate on values using type class instances rather than a fixed ordering.

Changing the `Ord Party` instance changes how `sort` orders the results. Therefore, it also changes which party is selected by `winner` when votes are tied.

### 5. Combining Bounded and Enum

Combining `Bounded` and `Enum` to list all values of a type:

```haskell
allValues :: (Bounded a, Enum a) => [a]
allValues = [minBound .. maxBound]
```

**(1) Try `allValues` in `ghci`.**

```haskell
> allValues :: [Bool]
[False,True]

> allValues :: [Party]
[Red,Blue,Green,Yellow]
```

**(2) What happens when the type signature is removed?**

```haskell
allValues = [minBound .. maxBound]
```

Result: `Error`

Because of the *monomorphism restriction*, Haskell does not generalise this binding into a polymorphic value with the required constraints. It cannot determine which concrete type should be used for `minBound` and `maxBound`.

The explicit type signature allows `allValues` to be used with any type that is an instance of both `Bounded` and `Enum`.

**(3) Write `next` that wraps around at the end.**

```haskell
next :: (Eq a, Bounded a, Enum a) => a -> a
next x
  | x == maxBound = minBound
  | otherwise     = succ x
```

Examples:

```haskell
> next Red
Blue

> next Blue
Green

> next Yellow
Red

> next False
True

> next True
False
```

| Constraint | Why it is needed |
|---|---|
| `Eq a` | To compare `x == maxBound` |
| `Bounded a` | To obtain `minBound` and `maxBound` |
| `Enum a` | To obtain the next value using `succ` |

**(4) Write `noVotes` using `allValues`.**

```haskell
noVotes :: [Party] -> [Party]
noVotes vs = [p | p <- allValues, p `notElem` vs]
```

Examples:

```haskell
> noVotes [Red, Blue, Blue]
[Green,Yellow]

> noVotes [Red, Blue, Green, Yellow]
[]

> noVotes []
[Red,Blue,Green,Yellow]
```

### 6. Defining MyOrd

Define a class `MyOrd` with `MyEq` as a superclass.

**(1) Define `MyOrd` with default implementations.**

```haskell
class MyEq a => MyOrd a where
  (<<=) :: a -> a -> Bool
  (<<)  :: a -> a -> Bool
  myMax :: a -> a -> a

  x << y = (x <<= y) && not (x === y)

  myMax x y = if x <<= y then y else x
```

Here, `<<=` means less than or equal to, while `<<` means strictly less than. The two default definitions use `<<=` and `===`, so an instance only needs to implement `<<=`.

**(2) Write `MyEq` and `MyOrd` instances for `Bool`.**

```haskell
instance MyEq Bool where
  False === False = True
  True  === True  = True
  _     === _     = False

instance MyOrd Bool where
  False <<= _     = True
  True  <<= True  = True
  True  <<= False = False
```

Examples:

```haskell
> False << True
True

> True << False
False

> False <<= False
True

> myMax False True
True
```

**(3) Write an instance of `MyOrd` for pairs, using lexicographical ordering.**

First, define `MyEq` for pairs because `MyOrd` requires `MyEq` as a superclass.

```haskell
instance (MyEq a, MyEq b) => MyEq (a, b) where
  (x, y) === (u, v) = (x === u) && (y === v)
```

Then define `MyOrd`:

```haskell
instance (MyOrd a, MyOrd b) => MyOrd (a, b) where
  (x, y) <<= (u, v) =
    (x << u) || ((x === u) && (y <<= v))
```

Lexicographical ordering compares the first components first. If they are equal, it compares the second components.

Examples:

```haskell
> (False, True) << (True, False)
True

> (False, False) << (False, True)
True

> (True, False) << (False, True)
False
```

**(4) Write an instance of `MyOrd` for lists.**

First, define `MyEq` for lists:

```haskell
instance MyEq a => MyEq [a] where
  []     === []     = True
  (x:xs) === (y:ys) = (x === y) && (xs === ys)
  _      === _      = False
```

Then define `MyOrd`:

```haskell
instance MyOrd a => MyOrd [a] where
  [] <<= _ = True
  (_:_) <<= [] = False

  (x:xs) <<= (y:ys)
    | x === y    = xs <<= ys
    | otherwise  = x << y
```

Examples:

```haskell
> [False] << [True]
True

> [False, False] << [False, True]
True

> [False] << [False, True]
True

> [True] << [False, True]
False

> [False, True] <<= [False, True]
True
```

The comparison follows dictionary ordering:

- An empty list is smaller than or equal to any list.
- If the first elements differ, compare those elements.
- If the first elements are equal, compare the remaining lists recursively.
- If one list is a proper prefix of another, the shorter list is smaller.

### 7. Num Instance for Pairs

Consider the `Num` instance for pairs of numbers.

```haskell
instance (Num a, Num b) => Num (a, b) where
  (x, y) + (u, v) = (x + u, y + v)
  (x, y) * (u, v) = (x * u, y * v)
  negate (x, y)   = (negate x, negate y)
  abs    (x, y)   = (abs x, abs y)
  signum (x, y)   = (signum x, signum y)
  fromInteger n   = (fromInteger n, fromInteger n)
```

**Which familiar laws hold?**

| Law | Holds? | Explanation |
|---|---|---|
| `x - x == 0` | Yes | Each component subtracts itself to give zero |
| `x * (y + z) == x * y + x * z` | Yes | Multiplication distributes over addition independently in each component |
| `abs x * signum x == x` | Yes | This identity holds independently for each component |
| `x * y == 0` implies `x == 0` or `y == 0` | No | Two non-zero pairs can multiply to produce zero |

The first three hold for ordinary exact numeric types such as `Integer`. They are not guaranteed for every possible `Num` instance or for exceptional floating-point values.

**Examples:**

```haskell
> (3, 4) - (3, 4) == (0, 0)
True

> (2, 3) * ((4, 5) + (6, 7))
(20,36)

> (2, 3) * (4, 5) + (2, 3) * (6, 7)
(20,36)

> abs (-3, 4) * signum (-3, 4)
(-3,4)
```

**Counterexample to the fourth law:**

```haskell
> (1, 0) * (0, 1)
(0,0)

> (1, 0) == (0, 0)
False

> (0, 1) == (0, 0)
False
```

This shows that the fourth law does not hold.

**Is this instance sensible?**

The instance is mathematically sensible as component-wise arithmetic, but it does not behave like conventional vector multiplication.

For example:

```haskell
> (1, 2) * (3, 4)
(3,8)
```

For vectors, a more familiar operation is the dot product.

Component-wise multiplication is a valid operation, but it is different from the dot product. Haskell does not enforce the mathematical laws that programmers might expect from `Num` instances.

### 8. Challenges: Improving the Election Code

**(1) What should happen when there are no votes?**

The original functions can crash because operations such as `last []` are undefined.

One solution is to use `Maybe` to represent the possibility that no winner exists.

```haskell
winnerSafe :: Ord a => [a] -> Maybe a
winnerSafe [] = Nothing
winnerSafe vs = Just (winner vs)
```

Examples:

```haskell
> winnerSafe []
Nothing

> winnerSafe [Red, Blue, Blue]
Just Blue
```

Similarly, a safe ranked-choice election function could return:

```haskell
winner' :: Ord a => [[a]] -> Maybe a
```

It should return `Nothing` when there are no valid votes or no candidate can be selected. Its implementation depends on the original `winner'` algorithm.

**(2) What happens if every candidate tied for last place is eliminated?**

Eliminating every candidate tied for last place avoids arbitrarily selecting a candidate based on constructor ordering.

However, if all remaining candidates have the same number of votes, they would all be eliminated, leaving no winner.

A better approach may be to recognise this situation as a tie rather than eliminate every candidate.

**(3) Write `winners` to return every candidate tied for first place.**

```haskell
winners :: Ord a => [a] -> [a]
winners vs =
  case result vs of
    [] -> []
    rs -> let highest = fst (last rs)
          in [p | (n, p) <- rs, n == highest]
```

Examples:

```haskell
> winners [Red, Blue]
[Red,Blue]

> winners [Red, Blue, Blue]
[Blue]

> winners [Red, Red, Blue, Blue, Green]
[Red,Blue]

> winners []
[]
```

The function returns every party that receives the maximum number of votes, rather than arbitrarily choosing one.

**(4) What should a fair election do about a tie?**

There is no single universally correct tie-breaking method. Possible approaches include:

- Holding a runoff election.
- Conducting a recount where appropriate.
- Using an agreed random selection procedure.
- Declaring a tie.

The important principle is that tie-breaking rules should be established in advance and should not depend accidentally on implementation details such as constructor declaration order.


## 99 Haskell Problems

	Solutions to these problems may be found [here](https://wiki.haskell.org/99_questions/Solutions).
