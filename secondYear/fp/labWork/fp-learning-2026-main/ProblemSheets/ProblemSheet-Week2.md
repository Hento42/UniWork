# Problem Sheet for Week 2

## Types

Translate the following English language descriptions into Haskell type expressions

1. The type of pairs consisting of a list of integers and string
1. The type of lists of functions from an arbitrary type to the booleans
1. The type of functions from pairs of strings to lists of booleans
1. The type of functions taking a predicate on integers to an integer
   (Recall that a **predicate** on a type `a` is a function from `a` to the booleans).
1. The type of functions taking a function from an arbitrary type to
itself and returning a function from that same type to itself.

## Polymorphism

1. (Requires Section [Polymorphism](../LectureNotes/polymorphism.md))
   Find out the types of the following functions. Decide if they are polymorphic.

   1. `fst`
   2. `(++)`
   3. `not`
   4. `head`
   5. `tail`
   6. `id`

2. Explain, in your own words, what the function `zip` does. In the expression `zip ['x', 'y'] [False]`, what are the type variables `a` and `b` of `zip :: [a] -> [b] -> [(a, b)]` instantiated by?

3. Find a polymorphic function in the GHC [standard library](https://hackage.haskell.org/package/base-4.17.0.0/docs/Prelude.html) whose type contains 3 type variables or more.

4. Read Section 3.7 of [https://rl.talis.com/3/bham/lists/87cf12f1-70a5-45f4-8880-a0247a098c45.html). Compare the types of the examples given there with the types `ghci` indicates. (Note: some of the types that `ghci` shows use "type classes" - you will learn about these in the next lesson.)

## Some basic examples

Here are some example functions which you can try to implement to get started using both the concepts from the lecture as well as the library functions you found above.

1. Write a function `orB :: Bool -> Bool -> Bool` that returns `True` if at least one argument is `True`.

1. Write a function `swap :: (a, b) -> (b, a)` that swaps the elements of a pair.

1. Write a function that removes both the first and the last element of a list.

1. Write a function which returns the reverse of a list if its length is greater than 7.  Now modify the function so that the cutoff length is a parameter.

1. Write a function which doubles all the elements of a list `l :: [Int]` and then keeps only those which are greater than 10.

1. Write a function to return the reverse of a string with all its alphabetic elements capitalized. (The function `toUpper :: Char -> Char` in the `Data.Char` library may be useful here.)

1. Write a function to pair each element of a list with its index. For example, `[76,4,17]` should result in `[(0,76),(1,4),(2,17)]`.

1. Using guarded equations, write a function of type `Int -> Int -> Bool` that returns `True` if the first argument is greater than the second and less than twice the second.

1. (Adapted and expanded from the book "Programming in Haskell)
   Define three variants of a function `third :: [a] -> a` that returns the third element in any list that contains at least 3 elements, using

   1. `head` and `tail`

   1. list indexing `!!`

   1. pattern matching

1. (Adapted and expanded from the book "Programming in Haskell)
   Define a function `safetail :: [a] -> [a]` that behaves like tail except that it maps `[]` to `[]` (instead of throwing an error). Using `tail` and `isEmpty :: [a] -> Bool`,
   define `safetail` using

   1. a conditional expression

   1. guarded equations

   1. pattern matching

## Program some [Haskell Prelude functions]

Solutions  for this are [here](https://people.cs.nott.ac.uk/pszgmh/prelude-new.pdf). Try to solve this on your own before checking the solutions. The solutions there are more general than what we are asking you below.

Compute the *sum*, *product*, logical *and* (`&&`) and logical *or* (`||`) of lists as follows.
```hs
sum' :: [Int] -> Int
sum' = undefined

product' :: [Int] -> Int
product' = undefined

and' :: [Bool] -> Bool
and' = undefined

or' :: [Bool] -> Bool
or' = undefined
```
A natural way to do this is recursively.  A more challenging exercise is to find out about the `foldl`
and `foldr` functions using [Hoogle](https://hoogle.haskell.org/), and define the above three functions using them instead.

Write the following functions and their types.

1. `length'` - compute the length of a list.
1. `reverse'` - rereverse a list.
1. `tail'` - the tail of a list (leave undefined for an empty list).
1. `head'` - the tail of a list (leave undefined for an empty list).
1. `take'` - take the first `n` elements of a given list (leave undefined for lists with fewer than `n` elements).
1. `drop'` - drop the first `n` elements of a given list (leave undefined for lists with fewer than `n` elements).
1. `takeWhile'` - take elements of a list while a condition is satisfied (see examples in [Hoogle](https://hoogle.haskell.org/)).
1. `dropWhile'` - drop elements of a list while a condition is satisfied (see examples in [Hoogle](https://hoogle.haskell.org/)).
