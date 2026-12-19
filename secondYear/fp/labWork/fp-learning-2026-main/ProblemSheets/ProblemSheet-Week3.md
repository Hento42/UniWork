# Problem Sheet for Week 3

## Type Classes and Instances

1. Run, and understand, the following examples:
    1. `False == 'c'`
    2. `False == True`
    3. `False == not`
    4. `False == not True`
    5. `not == id`
    6. `[not] == [ (id :: Bool -> Bool) ]`

1. Find all the basic instances of the type class `Bounded` that are defined in the GHC Prelude (the libraries that are loaded when starting `ghci`, without importing any additional libraries). Find out what `minBound` and `maxBound` are for each of the instances.

1. What type classes do the type classes `Fractional`, `Floating`, `Integral` extend? What functions do they provide? Which type class would you choose to implement a trigonometric calculus?

1. The simplest example of a tuple type is the empty tuple type, which has only one element, namely the empty tuple:

   `() :: ()`

   The type `[()]` of lists of empty tuples can be used to encode the non-negative integers (also called natural numbers). For example, addition becomes concatenation. Your task is to add `[()]` to the `Num` type class. Hint. See how we added the type `Bool` to this class in the handout [even more type classes](../LectureNotes/Sections/even-more-typeclasses.md).

## Constraints and Instances

1. Without using `ghci`, find the most general type of each of the following functions, including any class constraints. For each constraint, say which part of the definition it comes from. Then check your answers with `:type`.

    ```hs
    f x y = if x == y then x + 1 else y * 2
    g x   = show (x + 1)
    k x y = [x, y] == [y, x] && x < y
    ```

    The function `k` uses `==` on *lists* as well as `<`. Why does its type only mention `Ord`?

1. Explain, step by step, how Haskell finds the instances needed for the following expression to typecheck:

    ```hs
    [(True, 'a')] < [(True, 'b')]
    ```

    Now explain why the following expression is rejected. At which step does the search for an instance fail?

    ```hs
    [(not, 1)] == []
    ```

1. Consider the following type of playing card suits:

    ```hs
    data Suit = Clubs | Diamonds | Hearts | Spades
    ```

    1. Write instances of `Eq` and `Show` for `Suit` by hand.
    1. Write an instance of `Ord` for `Suit` in which you define **only** the function `compare`. Check that `(<)`, `max` and `sort` (from `Data.List`) all work anyway. Why do they?
    1. Delete your instances and use a `deriving` clause instead. Do you get the same results?

1. Recall the first past the post election from the lecture:

    ```hs
    import Data.List (sort)

    data Party = Red | Blue | Green | Yellow
      deriving (Eq, Ord, Show, Enum, Bounded)

    count :: Eq a => a -> [a] -> Int
    count x xs = length (filter (== x) xs)

    rmdups :: Eq a => [a] -> [a]
    rmdups []     = []
    rmdups (x:xs) = x : filter (/= x) (rmdups xs)

    result :: Ord a => [a] -> [(Int, a)]
    result vs = sort [ (count v vs, v) | v <- rmdups vs ]

    winner :: Ord a => [a] -> a
    winner vs = snd (last (result vs))
    ```

    1. What is `winner [Red, Blue]`? Why?
    1. Remove `Ord` from the `deriving` clause, and write your own instance of `Ord Party` which orders the parties *alphabetically*. What is `winner [Red, Blue]` now?
    1. Notice that you did not change `count`, `rmdups`, `result` or `winner` at all. Explain why their behaviour changed anyway.

1. Combining the classes `Bounded` and `Enum`, we can list *all* the values of a type:

    ```hs
    allValues :: (Bounded a, Enum a) => [a]
    allValues = [minBound .. maxBound]
    ```

    1. Try `allValues :: [Bool]` and `allValues :: [Party]` in `ghci`.
    1. Delete the type signature of `allValues` and reload your file. What goes wrong? (Can you explain the error message?)
    1. Write a function `next :: (Eq a, Bounded a, Enum a) => a -> a` which returns the next value of a type, wrapping around at the end. For example, `next Red == Blue` and `next Yellow == Red`. Why is each of the three constraints needed?
    1. Using `allValues`, write a function `noVotes :: [Party] -> [Party]` which returns the parties which received no votes at all. For example, `noVotes [Red, Blue, Blue]` should be `[Green, Yellow]`.

1. In the lecture we defined our own version of the `Eq` class:

    ```hs
    class MyEq a where
      (===) :: a -> a -> Bool
      (=/=) :: a -> a -> Bool

      x =/= y = not (x === y)
      x === y = not (x =/= y)
    ```

    Define a class `MyOrd`, with `MyEq` as a superclass, providing the operations

    ```hs
    (<<=) :: a -> a -> Bool
    (<<)  :: a -> a -> Bool
    myMax :: a -> a -> a
    ```

    1. Give default definitions of `(<<)` and `myMax` in terms of `(<<=)` and `(===)`, so that an instance only needs to define `(<<=)`.
    1. Write instances of `MyEq` and `MyOrd` for `Bool` (with `False << True`).
    1. Write an instance `(MyOrd a, MyOrd b) => MyOrd (a, b)` which orders pairs *lexicographically*: first by the first component, and then by the second.
    1. **Harder** Write an instance `MyOrd a => MyOrd [a]` which orders lists lexicographically, as in a dictionary.

1. In the lecture we made pairs of numbers into numbers:

    ```hs
    instance (Num a, Num b) => Num (a, b) where
      (x, y) + (u, v) = (x + u, y + v)
      (x, y) * (u, v) = (x * u, y * v)
      negate (x, y)   = (negate x, negate y)
      abs    (x, y)   = (abs x, abs y)
      signum (x, y)   = (signum x, signum y)
      fromInteger n   = (fromInteger n, fromInteger n)
    ```

    Using some examples in `ghci`, decide which of the following familiar laws hold for this instance:

    1. `x - x == 0`
    1. `x * (y + z) == x * y + x * z`
    1. `abs x * signum x == x`
    1. `x * y == 0` implies that `x == 0` or `y == 0`

    Haskell does not check any of these laws for us. Is this instance a sensible one? Is `(1, 2) * (3, 4)` what you would expect, if you think of pairs as vectors?

1. **Challenges.** Our election code from the lecture has some weaknesses. Discuss them with your classmates, and try to improve the code.

    1. Both `winner []` and `winner' [[], []]` crash. What *should* happen in an election with no votes? What type should these functions have?
    1. `winner'` always eliminates the *first* candidate in the ranking. So a tie for last place is decided by the order in which the constructors of `Party` were declared! What would happen if, instead, we eliminated *every* candidate tied for last place?
    1. `winner` has the same problem with ties for first place. Write a function `winners :: Ord a => [a] -> [a]` which returns *every* candidate tied for first place.
    1. What *should* a fair election do about a tie?

## 99 Haskell Problems

  A number of useful exercises (with solutions) can be found at the site [99 Haskell Problems](https://wiki.haskell.org/H-99:_Ninety-Nine_Haskell_Problems).  You are encouraged to do as many of these as necessary in order to get comfortable writing Haskell functions.

  At this stage, the following exercises should be doable using the ideas you have already learned:

  1. [Lists](https://wiki.haskell.org/99_questions/1_to_10)
  2. [Lists continued](https://wiki.haskell.org/99_questions/11_to_20)
  3. [Lists again](https://wiki.haskell.org/99_questions/21_to_28)
  4. [Arithmetic](https://wiki.haskell.org/99_questions/31_to_41)
  5. [Logic and Codes](https://wiki.haskell.org/99_questions/46_to_50)
