# Problem Sheet for Week 9

This week's sheet is short, so you have time in the lab to work on
[Assignment 2](../Assignments/Assignment2/README.md).  The exercises
below practise the monadic parsing we built in last week's lecture.

For all of them, start your file with

```haskell
import Parsing
```

where `Parsing.hs` is the parsing library from the textbook, found
[here](../Resources/Book/code/Parsing.hs).  Copy it into the same
folder as your solution file.  It defines `Parser`, `parse`, `item`,
`sat`, `digit`, `char`, `string`, `nat`, `int`, `token`, `symbol`,
`natural` and `integer`.  It also re-exports `empty`, `<|>`, `many`
and `some` from `Control.Applicative`.

As in the lecture, the following function runs a parser and succeeds
only if the parser reads **all** of the input:

```haskell
parseAll :: Parser a -> String -> Maybe a
parseAll p inp = case parse p inp of
                   [(v, "")] -> Just v
                   _         -> Nothing
```

## Separated Lists

1. Write a parser combinator

	```haskell
	sepBy1 :: Parser a -> Parser sep -> Parser [a]
	sepBy1 = undefined
	```
	such that `sepBy1 p sep` parses **one or more** occurrences of `p`,
	separated by occurrences of `sep`.  It should keep the results of
	`p` and throw away the results of `sep`.  Then write `sepBy`, which
	does the same thing but also accepts **zero** occurrences:

	```haskell
	sepBy :: Parser a -> Parser sep -> Parser [a]
	sepBy = undefined
	```

	Examples:

	```
	ghci> parse (sepBy1 nat (char ',')) "1,2,3abc"
	[([1,2,3],"abc")]
	ghci> parse (sepBy1 nat (char ',')) "abc"
	[]
	ghci> parse (sepBy nat (char ',')) "abc"
	[([],"abc")]
	ghci> parse (sepBy1 nat (char ',')) "1,2,"
	[([1,2],",")]
	```
	Note the last example.  The trailing comma is not followed by a
	number, so it is left unread.

1. Use `sepBy` to write a parser for lists of integers written in
   Haskell syntax, allowing spaces anywhere between the tokens:

	```haskell
	intList :: Parser [Int]
	intList = undefined
	```

	Examples:

	```
	ghci> parseAll intList " [1, -2 , 3] "
	Just [1,-2,3]
	ghci> parseAll intList "[ ]"
	Just []
	ghci> parseAll intList "[1,2,]"
	Nothing
	```

## Times of Day

Consider the following type of times of day, made of an hour and a
minute:

```haskell
data Time = Time Int Int
  deriving (Eq, Show)
```

1. Write a parser for times on a 24-hour clock:

	```haskell
	time :: Parser Time
	time = undefined
	```
	The hour can have one or two digits, but the minutes must have
	**exactly two** digits.  The parser should **fail** if the hour is
	not between `0` and `23` or if the minutes are not between `0` and
	`59`.

	Examples:

	```
	ghci> parseAll time "09:30"
	Just (Time 9 30)
	ghci> parseAll time "9:30"
	Just (Time 9 30)
	ghci> parseAll time "24:00"
	Nothing
	ghci> parseAll time "12:60"
	Nothing
	ghci> parseAll time "12:5"
	Nothing
	```
	Hint: you need to look at the numbers you have read to decide
	whether to succeed or fail.  Which of `Applicative` or `Monad` do
	you need for this?

1. Now write a parser `time12 :: Parser Time` for times on a 12-hour
   clock, such as `"9:30am"` or `"11:59pm"`.  The hour must be between
   `1` and `12`.  The result should be converted to the 24-hour clock.
   Be careful with `12`: `"12:15am"` is a quarter past midnight and
   `"12:15pm"` is a quarter past noon.

	Then combine your two parsers into one parser that accepts either
	format:

	```haskell
	anyTime :: Parser Time
	anyTime = undefined
	```

	Examples:

	```
	ghci> parseAll anyTime "9:30am"
	Just (Time 9 30)
	ghci> parseAll anyTime "12:15am"
	Just (Time 0 15)
	ghci> parseAll anyTime "11:59pm"
	Just (Time 23 59)
	ghci> parseAll anyTime "13:00pm"
	Nothing
	ghci> parseAll anyTime "13:00"
	Just (Time 13 0)
	```
	Does the order of the two parsers in `anyTime` matter?  Try both
	orders on `"9:30am"`.

## Extending the Calculator

Here is the calculator from the lecture.  It uses an accumulator so
that `-` and `/` group to the left: `10 - 2 - 3` means
`(10 - 2) - 3`.

```haskell
data Expr = Val Int
          | Add Expr Expr
          | Sub Expr Expr
          | Mul Expr Expr
          | Div Expr Expr
  deriving (Eq, Show)

-- expr   ::=  term   (('+' | '-') term)*
-- term   ::=  factor (('*' | '/') factor)*
-- factor ::=  '(' expr ')'  |  natural

expr :: Parser Expr
expr = do t <- term
          rest t
  where
    rest acc = do symbol "+"
                  t <- term
                  rest (Add acc t)
           <|> do symbol "-"
                  t <- term
                  rest (Sub acc t)
           <|> return acc

term :: Parser Expr
term = do f <- factor
          rest f
  where
    rest acc = do symbol "*"
                  f <- factor
                  rest (Mul acc f)
           <|> do symbol "/"
                  f <- factor
                  rest (Div acc f)
           <|> return acc

factor :: Parser Expr
factor = do symbol "("
            e <- expr
            symbol ")"
            return e
         <|> (Val <$> natural)

eval :: Expr -> Maybe Int
eval (Val n)     = Just n
eval (Add e1 e2) = (+) <$> eval e1 <*> eval e2
eval (Sub e1 e2) = (-) <$> eval e1 <*> eval e2
eval (Mul e1 e2) = (*) <$> eval e1 <*> eval e2
eval (Div e1 e2) = do x <- eval e1
                      y <- eval e2
                      if y == 0 then Nothing else Just (x `div` y)

calc :: String -> Maybe Int
calc s = parseAll expr s >>= eval
```

1. Add exponentiation to the calculator by adding a constructor
   `Pow Expr Expr` to the `Expr` type.  Exponentiation should bind
   **more tightly** than `*` and `/`.  Unlike `-`, it should group to
   the **right**: `2 ^ 3 ^ 2` means `2 ^ (3 ^ 2)`, as it does in
   Haskell.  Evaluating a negative power should fail.

	Examples:

	```
	ghci> parseAll expr "2 ^ 3 ^ 2"
	Just (Pow (Val 2) (Pow (Val 3) (Val 2)))
	ghci> calc "2 ^ 3 ^ 2"
	Just 512
	ghci> calc "(2 ^ 3) ^ 2"
	Just 64
	ghci> calc "2 * 3 ^ 2"
	Just 18
	ghci> calc "2 ^ (0 - 1)"
	Nothing
	```
	Hint: start by writing down the new grammar.  In the lecture, the
	"obvious" recursive grammar for `-` gave the wrong grouping.  Is it
	still wrong for `^`?

1. Add unary minus by adding a constructor `Neg Expr`.  A minus sign
   should be allowed in front of any number, bracketed expression or
   power, as in `-(1 + 2) * 3` or `10 - -3`.  It should bind **less
   tightly** than `^`, so `-2 ^ 2` means `-(2 ^ 2)`.

	Examples:

	```
	ghci> calc "-(1 + 2) * 3"
	Just (-9)
	ghci> calc "10 - -3"
	Just 13
	ghci> calc "-2 ^ 2"
	Just (-4)
	ghci> calc "(-2) ^ 2"
	Just 4
	```
