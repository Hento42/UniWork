# Problem Sheet for Week 2 (Solutions)

## Types

Translate the following English language descriptions into Haskell type expressions

1. The type of pairs consisting of a list of integers and string
   ```haskell
   ([Int],String)
   ```
1. The type of lists of functions from an arbitrary type to the booleans
   ```haskell
   [ a -> Bool ]
   ```
1. The type of functions from pairs of strings to lists of booleans
   ```haskell
   (String,String) -> [Bool]
   ```
1. The type of functions taking a predicate on integers to an integer
   (Recall that a **predicate** on a type `a` is a function from `a` to the booleans).
      ```haskell
   (Int -> Bool) -> Int
   ```
1. The type of functions taking a function from an arbitrary type to
itself and returning a function from that same type to itself.
   ```haskell
   (a -> a) -> (a -> a)
   ```

## Polymorphism

1. (Requires Section [Polymorphism](../LectureNotes/Sections/polymorphism.md))
   Find out the types of the following functions. Decide if they are polymorphic.

    | Function | Type                | Polymorphic |
    |----------|---------------------|-------------|
    | `fst`    | `(a, b) -> a`       | yes         |
    | `(++)`   | `[a] -> [a] -> [a]` | yes         |
    | `not`    | `Bool -> Bool`      | no          |
    | `head`   | `[a] -> a`          | yes         |
    | `tail`   | `[a] -> [a]`        | yes         |
    | `id`     | `a -> a`            | yes         |
    

1. Explain, in your own words, what the function `zip` does. In the expression `zip ['x', 'y'] [False]`, what are the type variables `a` and `b` of `zip :: [a] -> [b] -> [(a, b)]` instantiated by?

    The function zip traverses the two lists simultaneously while
    returning the pairs of the elements it encounters in a new list.
    If the lists are not the same length, the result will have the
    length of the shorter list.  In the example, we have `a = Char`
    and `b = Bool`.


3.  Find a polymorphic function in the GHC [standard library](https://hackage.haskell.org/package/base-4.17.0.0/docs/Prelude.html) whose type contains 3 type variables or more.

    Examples are `zipWith :: (a -> b -> c) -> [a] -> [b] -> [c]` and `flip :: (a -> b -> c) -> b -> a -> c`.

4. Read Section 3.7 of [https://rl.talis.com/3/bham/lists/87cf12f1-70a5-45f4-8880-a0247a098c45.html). Compare the types of the examples given there with the types `ghci` indicates. (Note: some of the types that `ghci` shows use "type classes" - you will learn about these in the next lesson.)

   The only one which differs is `length :: Foldable t => t a -> Int`
    which is generalized from just the type `[a]` of lists to
    arbitrary members of the `Foldable` typeclass.

## Some basic examples

Here are some example functions which you can try to implement to get started using both the concepts from the lecture as well as the library functions you found above.

1. Write a function `orB :: Bool -> Bool -> Bool` that returns `True` if at least one argument is `True`.

    ```haskell
    orB :: Bool -> Bool -> Bool
    orB True True = True
    orB True False = True
    orB False True = True
    orB False False = False

    orB' :: Bool -> Bool -> Bool
    orB' True _ = True
    orB' _ True = True
    orB' _ _ = False
    ```

1. Write a function `swap :: (a, b) -> (b, a)` that swaps the elements of a pair.

   ```haskell
    swap :: (a,b) -> (b,a)
    swap (x,y) = (y,x)
    ```

1. Write a function that removes both the first and the last element of a list.

   
    ```haskell
    removeFirstAndLast :: [a] -> [a]
    removeFirstAndLast = reverse . tail . reverse . tail
    ```

1. Write a function which returns the reverse of a list if its length is greater than 7.  Now modify the function so that the cutoff length is a parameter.
  
    ```haskell
    reverse7 :: [a] -> [a]
    reverse7 l = if (length l > 7) then reverse l else l

    reverse7guard :: [a] -> [a]
    reverse7guard l | length l > 7 = reverse l
                    | otherwise    = l

    reverseParam :: Int -> [a] -> [a]
    reverseParam n l | length l > n = reverse l
                     | otherwise    = l
    ```


1. Write a function which doubles all the elements of a list `l :: [Int]` and then keeps only those which are greater than 10.

    ```haskell
    doubleGtTen :: [Int] -> [Int]
    doubleGtTen l = filter (> 10) $ map (\x -> x + x) l
    ```

1. Write a function to return the reverse of a string with all its alphabetic elements capitalized. (The function `toUpper :: Char -> Char` in the `Data.Char` library may be useful here.)


    ```haskell
    revToUpper :: String -> String
    revToUpper s = reverse $ map toUpper s
    ```

1. Write a function to pair each element of a list with its index. For example, `[76,4,17]` should result in `[(0,76),(1,4),(2,17)]`.


    ```haskell
    withIndex :: [a] -> [(Int,a)]
    withIndex l = zip [0 .. length l - 1] l

    withIndex' :: [a] -> [(Int,a)]
    withIndex' l = [ (i, l !! i) | i <- [0 .. length l-1] ]
    ```

1. Using guarded equations, write a function of type `Int -> Int -> Bool` that returns `True` if the first argument is greater than the second and less than twice the second.


    ```haskell
    betweenNand2n :: Int -> Int -> Bool
    betweenNand2n k n | k > n && k < 2 * n = True
                      | otherwise          = False
    ```

1. (Adapted and expanded from the book "Programming in Haskell)
   Define three variants of a function `third :: [a] -> a` that returns the third element in any list that contains at least 3 elements, using

   1. `head` and `tail`

        ```haskell
        thirdHeadTail :: [a] -> a
        thirdHeadTail = head . tail . tail
        ```

   1. list indexing `!!`

        ```haskell
        thirdIndex :: [a] -> a
        thirdIndex l = l !! 2
        ```

   1. pattern matching

        ```haskell
        thirdMatching :: [a] -> a
        thirdMatching (_:_:x:_) = x
        ```


1. (Adapted and expanded from the book "Programming in Haskell)
   Define a function `safetail :: [a] -> [a]` that behaves like tail except that it maps `[]` to `[]` (instead of throwing an error). Using `tail` and `isEmpty :: [a] -> Bool`,
   define `safetail` using

   1. a conditional expression

        ```haskell
        isEmpty :: [a] -> Bool
        isEmpty [] = True
        isEmpty _  = False

        safeTailCond :: [a] -> [a]
        safeTailCond l = if isEmpty l then [] else tail l
        ```

   1. guarded equations

        ```haskell
        safeTailGuard :: [a] -> [a]
        safeTailGuard l | isEmpty l = []
                        | otherwise = tail l
        ```

   1. pattern matching

        ```haskell
        safeTailMatch :: [a] -> [a]
        safeTailMatch [] = []
        safeTailMatch (_:xs) = xs
        ```


## Program some [Haskell Prelude functions]

Solutions  for this are [here](https://people.cs.nott.ac.uk/pszgmh/prelude-new.pdf). Try to solve this on your own before checking the solutions. The solutions there are more general than what we are asking you below.

Compute the *sum*, *product*, logical *and* (`&&`) and logical *or* (`||`) of lists as follows.
```hs
sum' :: [Int] -> Int
sum' []     = 0
sum' (x:xs) = x + sum' xs

product' :: [Int] -> Int
product' []     = 1
product' (x:xs) = x * product' xs

and' :: [Bool] -> Bool
and' []     = True
and' (x:xs) = x && and' xs

or' :: [Bool] -> Bool
or' []     = False
or' (x:xs) = x || or' xs
```
A natural way to do this is recursively.  A more challenging exercise is to find out about the `foldl`
and `foldr` functions using [Hoogle](https://hoogle.haskell.org/), and define the above three functions using them instead.

Compute the *sum*, *product*, logical *and* (`&&`) and logical *or* (`||`) of lists as follows.
```hs
sumF :: [Int] -> Int
sumF xs = foldr (+) 0 xs

productF :: [Int] -> Int
productF xs = foldr (*) 1 xs

andF :: [Bool] -> Bool
andF xs = foldr (&&) True xs

orF :: [Bool] -> Bool
orF xs = foldr (||) False xs
```

Write the following functions and their types.

1. `length'` - compute the length of a list.

   ```haskell
   length' :: [a] -> Int
   length' []     = 0
   length' (x:xs) = 1 + length' xs
   ```

1. `reverse'` - rereverse a list.

   ```haskell
   reverse' :: [a] -> [a]
   reverse' []     = []
   reverse' (x:xs) = (reverse' xs) ++ [x]
   ```
   
1. `tail'` - the tail of a list (leave undefined for an empty list).

   ```haskell
   tail' :: [a] -> a
   tail' [x]    = x
   tail' (_:xs) = tail' xs
   ```
1. `head'` - the tail of a list (leave undefined for an empty list).

   ```haskell
   head' :: [a] -> a
   head' (x:_) = x
   ```
1. `take'` - take the first `n` elements of a given list (leave undefined for lists with fewer than `n` elements).

   ```haskell
   take' :: Int -> [a] -> [a]
   take' 0 _      = []
   take' n (x:xs) = x:(take n-1 xs)
   ```
   
1. `drop'` - drop the first `n` elements of a given list (leave undefined for lists with fewer than `n` elements).

   ```haskell
   drop' :: Int -> [a] -> [a]
   drop' 0 xs     = xs
   drop' n (x:xs) = drop n-1 xs 
   ``` 
1. `takeWhile'` - take elements of a list while a condition is satisfied (see examples in [Hoogle](https://hoogle.haskell.org/)).

   ```haskell
   takeWhile' :: (a -> Bool) -> [a] -> [a]
   takeWhile' _ []     = []
   takeWhile' f (x:xs)
   | f x       = x:(takeWhile' f xs)
   | otherwise = []
   ```
   
1. `dropWhile'` - drop elements of a list while a condition is satisfied (see examples in [Hoogle](https://hoogle.haskell.org/)).

   ```haskell
   dropWhile' :: (a -> Bool) -> [a] -> [a]
   dropWhile' _ [] = []
   dropWhile f (x:xs)
   | f x       = dropWhile' f xs
   | otherwise = x:xs
   ```
