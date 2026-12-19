--
--  Week 7 - Monads
--
--  Attendance : 33830033
--

data Expr = Val Int
          | Add Expr Expr
          | Sub Expr Expr
          | Mul Expr Expr
          | Div Expr Expr
  deriving Show

ex1 = Mul (Add (Val 1) (Val 2)) (Val 3)      -- (1 + 2) * 3
ex2 = Div (Val 10) (Sub (Val 5) (Val 5))     -- 10 / (5 - 5)

safeDiv :: Int -> Int -> Maybe Int
safeDiv _ 0 = Nothing
safeDiv x y = Just $ x `div` y 

-- A naive evaluator

eval :: Expr -> Maybe Int
eval (Val n)     = Just n 
eval (Add e1 e2) =
  case eval e1 of
    Nothing -> Nothing
    Just x -> case eval e2 of
                Nothing -> Nothing
                Just y -> Just $ x + y
eval (Sub e1 e2) = 
  case eval e1 of
    Nothing -> Nothing
    Just x -> case eval e2 of
                Nothing -> Nothing
                Just y -> Just $ x - y
eval (Mul e1 e2) = 
  case eval e1 of
    Nothing -> Nothing
    Just x -> case eval e2 of
                Nothing -> Nothing
                Just y -> Just $ x * y
eval (Div e1 e2) =
  case eval e1 of
    Nothing -> Nothing
    Just x -> case eval e2 of
                Nothing -> Nothing
                Just y -> x `safeDiv` y



