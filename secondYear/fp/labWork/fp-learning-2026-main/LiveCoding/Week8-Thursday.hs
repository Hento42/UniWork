--
--  Week 8 - Parsing
--
--  Attendance:  60366445
-- 

import Control.Applicative
import Data.Char

-- ------------------------------------------------------------
-- Parsers
-- ------------------------------------------------------------

-- What is a parser?

newtype Parser a = P (String -> [(a, String)])

parse :: Parser a -> String -> [(a, String)]
parse (P p) inp = p inp

-- The simplest parser

item :: Parser Char
item = P (\s -> case s of
                  [] -> []
                  (c:cs) -> [(c,cs)])

-- Parser is applicative

instance Functor Parser where
  -- (a -> b) -> Parser a -> Parser b   
  fmap g p = P (\s -> do (x,s1) <- parse p s
                         return (g x,s1)
                   -- let (x,s1) <- parse p
                   --      (g x,s1) 
               ) 

instance Applicative Parser where
  pure v = P (\s -> return (v,s))

  -- Parser (a -> b) -> Parser a -> Parser b 
  pg <*> px = P (\s -> do (g,s1) <- parse pg s
                          (x,s2) <- parse px s1
                          return (g x,s2))

-- Putting it together

three :: Parser (Char, Char)
three = g <$> item <*> item <*> item 
  where
    g x _ z = (x,z)

-- ------------------------------------------------------------
-- Monad and choice
-- ------------------------------------------------------------

-- Parser is a monad

instance Monad Parser where
  -- (>>=) :: Parser a -> (a -> Parser b) -> Parser b
  p >>= f = P (\s -> do (x,s1) <- parse p s
                        (y,s2) <- parse (f x) s1
                        return (y,s2))

threeM :: Parser (Char, Char)
threeM = do x <- item
            item
            y <- item
            return (x,y) 


instance Alternative Parser where
  -- empty :: Parser a          -- always fails
  empty = P (\_ -> [])

  -- (<|>) :: Parser a -> Parser a -> Parser a
  -- Try p; only if it fails, try q on the SAME input.
  p <|> q = P (\s -> case parse p s of
                       [] -> parse q s
                       success -> success) 

-- ------------------------------------------------------------
-- Primitives
-- ------------------------------------------------------------

-- One character at a time

sat :: (Char -> Bool) -> Parser Char
sat p = do c <- item
           if p c
             then return c
             else empty 


digit :: Parser Char
digit = sat isDigit 

char :: Char -> Parser Char
char c = sat (== c)

-- Depending on what we read

double :: Parser Char
double = do c <- item
            char c
            return c

string :: String -> Parser String
string [] = return [] 
string (c:cs) = do char c
                   string cs
                   return (c:cs)

-- Numbers

-- some digit :: Parser String
-- read :: String -> Int
nat :: Parser Int
nat = read <$> (some digit) 

int :: Parser Int
int = do char '-'
         n <- nat
         return $ negate n
  <|> nat 

-- ------------------------------------------------------------
-- Example: brackets
-- ------------------------------------------------------------

-- Well-matched brackets

matched :: Parser ()
matched = do char '('
             matched 
             char ')'
             matched
      <|> return () 

-- Reading everything

parseAll :: Parser a -> String -> Maybe a
parseAll p inp = case parse p inp of
                   [(x,"")] -> Just x
                   _ -> Nothing


wellMatched :: String -> Bool
wellMatched s = parseAll matched s /= Nothing 

-- More than yes or no

depth :: Parser Int
depth = do char '('
           m <- depth 
           char ')'
           n <- depth
           return $ max (m+1) n 
      <|> return 0 

-- Several kinds of bracket

brackets :: Parser ()
brackets = parens '(' ')' <|> parens '[' ']' <|> parens '{' '}' <|> return () 

  where
    parens open closed = do char open 
                            brackets
                            char closed
                            brackets

-- ------------------------------------------------------------
-- Tokens
-- ------------------------------------------------------------

-- Ignoring spaces

space :: Parser ()
space = do many (sat isSpace) 
           return () 

token :: Parser a -> Parser a
token p = do space
             x <- p
             space
             return x 

symbol :: String -> Parser String
symbol s = token (string s) 

natural :: Parser Int
natural = token nat 

-- Warm-up: a list of numbers

nats :: Parser [Int]
nats = do symbol "["
          start

  where
    start = do symbol "]"
               return []
        <|> do n <- natural
               ns <- tail
               symbol "]"
               return (n:ns)
               
    -- tail :: Parser [Int] 
    tail = many $ do symbol ","
                     natural 

    

-- ------------------------------------------------------------
-- Example: a calculator
-- ------------------------------------------------------------

-- The grammar

data Expr = Val Int | Add Expr Expr | Sub Expr Expr
          | Mul Expr Expr | Div Expr Expr
  deriving (Eq, Show)

-- Factors

factor :: Parser Expr
factor = do symbol "("
            e <- expr
            symbol ")"
            return e 
     <|> do n <- natural
            return (Val n) 

-- parens :: Parser a -> Parser a
-- parens p = undefined

-- Terms and expressions

term :: Parser Expr
term = do f <- factor
          (do symbol "*"
              e <- term
              return (Mul f e)
           <|> return f)

expr :: Parser Expr
expr = do t <- term
          (do symbol "+"
              f <- expr 
              return (Add t f)
           <|> return t)

-- Text in, number out

safeDiv :: Int -> Int -> Maybe Int
safeDiv _ 0 = Nothing
safeDiv x y = Just (x `div` y)

eval :: Expr -> Maybe Int
eval (Val n)     = pure n
eval (Add e1 e2) = (+) <$> eval e1 <*> eval e2
eval (Sub e1 e2) = (-) <$> eval e1 <*> eval e2
eval (Mul e1 e2) = (*) <$> eval e1 <*> eval e2
eval (Div e1 e2) = do x <- eval e1
                      y <- eval e2
                      safeDiv x y

calc :: String -> Maybe Int
calc s = do expr <- parseAll expr s
            eval expr

-- Minus: the obvious idea

exprR :: Parser Expr
exprR = do t <- term
           (do symbol "+"
               f <- exprR 
               return (Add t f)
            <|> do symbol "-"
                   f <- exprR
                   return (Sub t f)
            <|> return t)

-- The fix: an accumulator

expr' :: Parser Expr
expr' = do t <- term
           rest t 

  where
    rest acc = do symbol "+"
                  f <- term' 
                  rest (Add acc f)
           <|> do symbol "-"
                  f <- term'
                  rest (Sub acc f)
           <|> return acc

-- The full calculator

term' :: Parser Expr
term' = do f <- factor
           rest f 

  where
    rest acc = do symbol "*"
                  f <- factor' 
                  rest (Mul acc f)
           <|> do symbol "/"
                  f <- factor'
                  rest (Div acc f)
           <|> return acc

factor' :: Parser Expr
factor' = do symbol "("
             e <- expr'
             symbol ")"
             return e 
      <|> do n <- natural
             return (Val n) 
 
calc' :: String -> Maybe Int
calc' s = do expr <- parseAll expr' s
             eval expr

-- ------------------------------------------------------------
-- If there's time
-- ------------------------------------------------------------

-- The pattern, once and for all

chainl1 :: Parser a -> Parser (a -> a -> a)
                    -> Parser a
chainl1 p op = undefined

-- Using it

addOp, mulOp :: Parser (Expr -> Expr -> Expr)
addOp = undefined
mulOp = undefined

expr'' :: Parser Expr
expr'' = undefined
