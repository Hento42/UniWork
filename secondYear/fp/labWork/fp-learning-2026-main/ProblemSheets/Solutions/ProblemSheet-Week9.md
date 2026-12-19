# Problem Sheet for Week 9 — Solutions

## Separated Lists

### 1. `sepBy1` — One or More Separated Values

**Task:** Parse at least one value, with a separator between consecutive values. Keep the values, but discard the separators.

```haskell
sepBy1 :: Parser a -> Parser sep -> Parser [a]
sepBy1 p sep = do
  x <- p
  xs <- many (do
    sep
    p)
  return (x : xs)
```

**Explanation**

The first line, `x <- p`, parses the **first value**. It is outside `many`, so at least one value is required.

Next, `many (do sep; p)` repeatedly parses a separator **followed by** another value. The result of `sep` is not assigned to a variable, so we only collect the values returned by `p`.

Finally, `x : xs` puts the first value at the front of the remaining values.

For example, with `p = nat` and `sep = char ','`:

```text
Input:  1,2,3abc

First p:         1             -> x = 1
First repeat:    ,2            -> collect 2
Second repeat:   ,3            -> collect 3
Next repeat:     abc           -> no comma, stop

Result: [1,2,3]
Remaining input: "abc"
```

```haskell
parse (sepBy1 nat (char ',')) "1,2,3abc"
-- [([1,2,3],"abc")]

parse (sepBy1 nat (char ',')) "abc"
-- []

parse (sepBy1 nat (char ',')) "1,2,"
-- [([1,2],",")]
```

In the last example, the final comma is **not** part of a complete `sep`-then-`p` repetition, because no number follows it. The comma remains unread.

### 2. `sepBy` — Zero or More Separated Values

**Task:** Allow the same kind of list, but also accept an empty list.

```haskell
sepBy :: Parser a -> Parser sep -> Parser [a]
sepBy p sep = sepBy1 p sep <|> return []
```

**Explanation**

`sepBy1 p sep` is tried first. If it succeeds, it returns one or more values. If it fails, `return []` succeeds with an empty list and consumes nothing.

```haskell
parse (sepBy nat (char ',')) "1,2,3abc"
-- [([1,2,3],"abc")]

parse (sepBy nat (char ',')) "abc"
-- [([],"abc")]
```

The distinction is:

- `sepBy1`: **at least one** value.
- `sepBy`: **zero or more** values.

### 3. Parsing Haskell Lists of Integers

**Task:** Parse lists such as `[1,-2,3]` and `[ ]`, allowing spaces between tokens.

```haskell
intList :: Parser [Int]
intList = do
  symbol "["
  xs <- sepBy integer (symbol ",")
  symbol "]"
  return xs
```

**Explanation**

First, parse the opening `[`. Next, `sepBy integer (symbol ",")` parses zero or more signed integers separated by commas. Then parse the closing `]` and return the list.

`integer` is useful here because it accepts negative numbers and handles spaces as part of token parsing. `symbol` also handles spaces around punctuation.

```haskell
parseAll intList " [1, -2 , 3] "
-- Just [1,-2,3]

parseAll intList "[ ]"
-- Just []

parseAll intList "[1,2,]"
-- Nothing
```

For `[1,2,]`, the comma after `2` is left unread by `sepBy`. The next parser expects `]`, so the entire `intList` parse fails.

---

## Times of Day

A parsed time is represented by an hour and a minute:

```haskell
data Time = Time Int Int
  deriving (Eq, Show)
```

For instance, `Time 9 30` represents 09:30.

### 1. Helper Parsers for Hours and Minutes

Using a small helper for each number makes the main time parsers easier to read.

```haskell
hourNumber :: Parser Int
hourNumber = do
  ds <- some digit
  if length ds <= 2
    then return (read ds)
    else empty

minuteNumber :: Parser Int
minuteNumber = do
  d1 <- digit
  d2 <- digit
  return (read [d1, d2])
```

**Explanation**

- `some digit` reads one or more digit characters. `length ds <= 2` restricts the hour to **one or two digits**. `read ds` converts the text into an integer.
- `minuteNumber` runs `digit` **twice**, so it reads exactly two digits. `read [d1, d2]` converts them into a number.
- `empty` means that a parser has failed.

These helpers read the digit format. The following functions check whether the numerical values describe a valid time.

### 2. `time` — A 24-Hour Clock

**Task:** Accept hours from `0` to `23` and minutes from `0` to `59`.

```haskell
time :: Parser Time
time = do
  h <- hourNumber
  char ':'
  m <- minuteNumber
  if h <= 23 && m <= 59
    then return (Time h m)
    else empty
```

**Explanation**

The parser reads the hour, then a colon, then two minute digits. The `if` expression checks that the numbers are in range. If they are, `Time h m` is returned; otherwise the parser fails.

```haskell
parseAll time "09:30"
-- Just (Time 9 30)

parseAll time "9:30"
-- Just (Time 9 30)

parseAll time "24:00"
-- Nothing

parseAll time "12:60"
-- Nothing

parseAll time "12:5"
-- Nothing
```

**Why is a monad helpful?** The result of parsing `h` and `m` determines what happens next. In `do` notation, we can examine those values with `if`, then choose `return` or `empty`.

### 3. `time12` — A 12-Hour Clock

**Task:** Parse times such as `9:30am` and `11:59pm`, converting the result into 24-hour format.

```haskell
time12 :: Parser Time
time12 = do
  h <- hourNumber
  char ':'
  m <- minuteNumber
  suffix <- string "am" <|> string "pm"
  if h >= 1 && h <= 12 && m <= 59
    then do
      let h24 = if suffix == "am" then h `mod` 12
                else (h `mod` 12) + 12
      return (Time h24 m)
    else empty
```

**Explanation**

The first three steps read the hour, colon and minutes. The expression `string "am" <|> string "pm"` accepts either suffix.

The `h24` calculation handles the conversion:

| Input hour | Suffix | Converted hour |
|---|---|---|
| `9` | `am` | `9` |
| `11` | `pm` | `23` |
| `12` | `am` | `0` (midnight) |
| `12` | `pm` | `12` (noon) |

The operator `mod` gives the remainder after division: ``12 `mod` 12`` is `0`. That makes the special behaviour of 12 o'clock easy to express.

```haskell
parseAll time12 "9:30am"
-- Just (Time 9 30)

parseAll time12 "12:15am"
-- Just (Time 0 15)

parseAll time12 "11:59pm"
-- Just (Time 23 59)
```

### 4. `anyTime` — Accept Either Format

```haskell
anyTime :: Parser Time
anyTime = time12 <|> time
```

**Explanation**

`<|>` means “try one parser, otherwise try the other”. Here, we try `time12` **first**, then `time`.

The order matters with the textbook's parser because `time` can successfully read `9:30` from `9:30am` while leaving `am` unread. If `time` were tried first, `parseAll` would then reject the leftover text rather than trying the other format.

```haskell
parseAll anyTime "9:30am"
-- Just (Time 9 30)

parseAll anyTime "12:15am"
-- Just (Time 0 15)

parseAll anyTime "11:59pm"
-- Just (Time 23 59)

parseAll anyTime "13:00pm"
-- Nothing

parseAll anyTime "13:00"
-- Just (Time 13 0)
```

---

## Extending the Calculator

We start with the lecture's expression tree and add two constructors: `Pow` for exponentiation and `Neg` for unary minus.

```haskell
data Expr = Val Int
          | Add Expr Expr
          | Sub Expr Expr
          | Mul Expr Expr
          | Div Expr Expr
          | Pow Expr Expr
          | Neg Expr
  deriving (Eq, Show)
```

### 1. Understanding Precedence and Grouping

The parsing rules need to capture two ideas:

- **Precedence:** `^` binds more tightly than unary minus; unary minus binds more tightly than `*` and `/`; multiplication/division bind more tightly than addition/subtraction.
- **Grouping:** subtraction and division group to the **left**, while exponentiation groups to the **right**.

For example:

```text
10 - 2 - 3   means  (10 - 2) - 3
2 ^ 3 ^ 2    means  2 ^ (3 ^ 2)
-2 ^ 2       means  -(2 ^ 2)
(-2) ^ 2     means  (-2) ^ 2
```

We use one parser for each level:

```text
expr   ::= term   (('+' | '-') term)*
term   ::= factor (('*' | '/') factor)*
factor ::= '-' factor | power
power  ::= atom ('^' factor)?
atom   ::= '(' expr ')' | natural
```

Here `*` means **zero or more repetitions**, while `?` means an **optional** part; these symbols describe the grammar rather than Haskell code.

### 2. Addition and Subtraction: `expr`

This is the same accumulator-based approach as in the lecture.

```haskell
expr :: Parser Expr
expr = do
  t <- term
  rest t
  where
    rest acc =
          do symbol "+"
             t <- term
             rest (Add acc t)
      <|> do symbol "-"
             t <- term
             rest (Sub acc t)
      <|> return acc
```

**Explanation**

The parser first reads a `term`. The helper `rest acc` then looks for more `+` or `-` operations. Each new operation updates the accumulated expression `acc`.

For `10 - 2 - 3`, the tree grows like this:

```text
Start:          Val 10
After - 2:     Sub (Val 10) (Val 2)
After - 3:     Sub (Sub (Val 10) (Val 2)) (Val 3)
```

This is why subtraction groups to the **left**. When no further `+` or `-` is found, `return acc` finishes the parser.

### 3. Multiplication and Division: `term`

```haskell
term :: Parser Expr
term = do
  f <- factor
  rest f
  where
    rest acc =
          do symbol "*"
             f <- factor
             rest (Mul acc f)
      <|> do symbol "/"
             f <- factor
             rest (Div acc f)
      <|> return acc
```

**Explanation**

This uses the same idea as `expr`, but handles `*` and `/`. Because `expr` reads complete `term`s, multiplication and division are handled before addition and subtraction.

For example, `2 + 3 * 4` becomes:

```haskell
Add (Val 2) (Mul (Val 3) (Val 4))
```

### 4. Unary Minus: `factor`

```haskell
factor :: Parser Expr
factor =
      do symbol "-"
         e <- factor
         return (Neg e)
  <|> power
```

**Explanation**

If there is a leading minus sign, parse another `factor` and wrap it with `Neg`. Otherwise, try a `power`.

For example, `-3` becomes `Neg (Val 3)`. Since the minus sign appears **outside** `power`, `-2 ^ 2` becomes `Neg (Pow (Val 2) (Val 2))`, giving `-4`.

The recursive call to `factor` also allows unary minus to appear after another operator, as in `10 - -3`.

### 5. Exponentiation: `power`

```haskell
power :: Parser Expr
power = do
  base <- atom
  (do symbol "^"
      exponent <- factor
      return (Pow base exponent))
    <|> return base
```

**Explanation**

First, read the base, such as `2`. If `^` follows, parse an exponent and build `Pow base exponent`. If not, just return the base.

Unlike the `expr` and `term` parsers, `power` does **not** use a left-growing accumulator. The exponent is parsed as another `factor`, which can itself contain a power. This creates **right grouping**:

```haskell
parseAll expr "2 ^ 3 ^ 2"
-- Just (Pow (Val 2) (Pow (Val 3) (Val 2)))
```

The exponent is allowed to be negative syntactically, but evaluation will reject negative powers.

### 6. Parentheses and Numbers: `atom`

```haskell
atom :: Parser Expr
atom =
      do symbol "("
         e <- expr
         symbol ")"
         return e
  <|> (Val <$> natural)
```

**Explanation**

The parser accepts either a parenthesised expression or a natural number. Parentheses call `expr` again, so a complete expression can appear inside them.

`Val <$> natural` means: parse a natural number and wrap the resulting integer with the `Val` constructor.

### 7. Evaluating Expressions: `eval`

The parser builds an **expression tree**. The evaluator calculates the value of that tree.

```haskell
eval :: Expr -> Maybe Int
eval (Val n)     = Just n
eval (Add e f)   = (+) <$> eval e <*> eval f
eval (Sub e f)   = (-) <$> eval e <*> eval f
eval (Mul e f)   = (*) <$> eval e <*> eval f

eval (Div e f) = do
  x <- eval e
  y <- eval f
  if y == 0 then Nothing else Just (x `div` y)

eval (Pow e f) = do
  x <- eval e
  y <- eval f
  if y < 0 then Nothing else Just (x ^ y)

eval (Neg e) = do
  x <- eval e
  return (-x)
```

**Explanation**

- `Val` returns a number as `Just n`.
- `Add`, `Sub`, and `Mul` evaluate both subexpressions, then apply the corresponding operation. The operators `<$>` and `<*>` let us apply a function to values inside `Maybe`.
- `Div` returns `Nothing` if the divisor is zero.
- `Pow` returns `Nothing` if the exponent is negative; otherwise it uses Haskell's `^` operator.
- `Neg` evaluates its subexpression and changes the sign.

The `Maybe` type is useful because evaluation may either produce `Just result` or fail with `Nothing`.

### 8. Connecting Parsing and Evaluation: `calc`

```haskell
calc :: String -> Maybe Int
calc s = parseAll expr s >>= eval
```

**Explanation**

`parseAll expr s` first converts the input text into an expression tree. The operator `>>=` then passes the parsed tree to `eval` **if parsing succeeded**. If parsing returned `Nothing`, evaluation is skipped.

For example:

```text
"2 * 3 ^ 2"
      |
      v
Mul (Val 2) (Pow (Val 3) (Val 2))
      |
      v
Just 18
```

### 9. Calculator Examples

```haskell
parseAll expr "2 ^ 3 ^ 2"
-- Just (Pow (Val 2) (Pow (Val 3) (Val 2)))

calc "2 ^ 3 ^ 2"
-- Just 512

calc "(2 ^ 3) ^ 2"
-- Just 64

calc "2 * 3 ^ 2"
-- Just 18

calc "2 ^ (0 - 1)"
-- Nothing

calc "-(1 + 2) * 3"
-- Just (-9)

calc "10 - -3"
-- Just 13

calc "-2 ^ 2"
-- Just (-4)

calc "(-2) ^ 2"
-- Just 4
```
