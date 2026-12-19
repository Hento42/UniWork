(?) = undefined

-- Goal
-- x + 10
-- let x := 5 in x + 10
-- let x := 5 in (x + (let x := 4 in x))

data Exp = Num Integer 
          | Add Exp Exp 
          | Mul Exp Exp
          | ITE Boolean Exp Exp
          | Var String
          | Let String Exp Exp -- 'Let s n m' stands for 'let s := n in m'
  deriving Show
data Boolean = T 
              | F
              | And Boolean Boolean
              | Or Boolean Boolean
              | Neg Boolean
  deriving Show
  
-- x + 10
example1 :: Exp
example1 = Add (Var "x")(Num 10)

-- let x := 5 in x + 10
example2 :: Exp
example2 = Let "x" (Num 5) example1

-- let x := 5 in (x + (let x := 4 in x))
example3 :: Exp
example3 = Let "x" (Num 5) (Add (Var "x") (Let "x" (Num 4) (Var "x")))

-- data List a = Nil | Cons a (List a)
-- or use a Map/HashMap
type State = [(String, Integer)]

initialState :: State
initialState = []

defaultValue :: Integer
defaultValue = -1

-- insert 'v n s' adds (v,n) to the front of the list
insert :: String -> Integer -> State -> State
insert v n s = (v,n) : s

-- for now we will simply return a default value if the variable is not in the state
-- 'lookup v s' returns the "value" of v in s
lup :: String -> State -> Maybe Integer
lup v [] = Nothing
lup v ((w,n):s) = 
  if v == w
  then Just n
  else lup v s
  
instance Num (Maybe Integer) where
  Just n + Just m = Just (n+m)
  _ + _ = Nothing
  Just n - Just m = Just (n-m)
  _ - _ = Nothing
  Just n * Just m = Just (n*m)
  _ * _ = Nothing
  abs (Just n) = Just (abs n)
  abs _ = Nothing
  
class Logical a where
  (<||>) :: a -> a -> a
  (<&&>) :: a -> a -> a
  neg :: a -> a

instance Logical Bool where
  (<||>) = (||)
  (<&&>) = (&&)
  neg = not
  
instance Logical (Maybe Bool) where
  Just x <||> Just y = Just (x || y)
  _ <||> _ = Nothing
  Just x <&&> Just y = Just (x && y)
  _ <&&> _ = Nothing
  neg (Just x) = Just (not x)
  neg _ = Nothing
  

-- interp turns an expression 'Exp' into an integer
interp :: State -> Exp -> Maybe Integer -- or error
interpB :: Boolean -> Maybe Bool

interp s (Num i) = Just i
interp s (Add n m) = interp s n + interp s m
interp s (Mul n m) = interp s n * interp s m
interp s (ITE b n m) = 
  --if interpB b then interp s n else interp s m
  aux (interpB b)
  where
    aux (Just c) = if c then interp s n else interp s m
    aux Nothing = Nothing
interp s (Var x) = lup x s
interp s (Let x n m) = 
  -- interp s n <-- is the value of x in interp ? m
  --let valueOfX = interp s n
  --in interp (insert x valueOfX s) m
  aux (interp s n)
  where
    aux (Just valueOfX) = interp (insert x valueOfX s) m
    aux Nothing = Nothing

interpB T = Just True
interpB F = Just False
interpB (And a b) = interpB a <&&> interpB b
interpB (Or a b) = interpB a <||> interpB b
interpB (Neg a) = neg (interpB a)

-- "x" + 0
example4 :: Exp
example4 = Add (Var "x")(Num 0)

-- "x" * 1
example5 :: Exp
example5 = Mul (Var "x")(Num 1)

-- Let "x" = 0 in x * 10
example6 :: Exp
example6 = Let "x" (Num 0)(Mul (Var "x")(Num 10))

-- Let "x" = 0 in x * y
example7 :: Exp
example7 = Let "x" (Num 0)(Mul (Var "x")(Var "y"))

-- Let "x" = 0 in 10 * y
example8 :: Exp
example8 = Let "x" (Num 0)(Mul (Num 10)(Var "y"))

-- x + 1
example9 :: Exp
example9 = Add (Var "x")(Num 1)

--Let x=0 in let x=1 in 10 + x
example10 :: Exp
example10 = (?)

occursIn :: String -> Exp -> Bool
occursIn v (Num n) = False
occursIn v (Add n m) = occursIn v n || occursIn v m
occursIn v (Mul n m) = occursIn v n || occursIn v m
occursIn v (ITE b n m) = occursIn v n || occursIn v m
occursIn v (Var w) = v == w
occursIn v (Let w n m) = 
  if v == w
  then occursIn v n
  else occursIn v m

simplify :: State -> Exp -> Exp
simplifyB :: Boolean -> Boolean

-- Assume we have a negation, could we simplify (Negation a a) to (Num 0)?

-- Num
simplify s (Num n) = Num n

-- Add
simplify s (Add n m) = aux (simplify s n) (simplify s m)
  where 
  aux (Num 0) m' = m'
  aux n' (Num 0) = n'
  aux n' m = Add n' m

-- Mul
simplify s (Mul n m) = aux (simplify s n) (simplify s m)
  where
  aux (Num 0) m' = Num 0
  aux n' (Num 0) = Num 0
  aux (Num 1) m' = m'
  aux n' (Num 1) = n'
  aux n' m' = Mul n' m'

-- ITE
simplify s (ITE b n m) = aux (simplifyB b) (simplify s n) (simplify s m)
  where
  aux T n' m' = n'
  aux F n' m' = m'
  aux b' n' m' = ITE b' n' m'
  
simplify s (Var x) = Var x
simplify s (Let x n m) = 
  if occursIn x m
  then Let x (simplify s n)(simplify s m)
  else simplify s m
  
  
simplifyB T = T
simplifyB F = F

simplifyB (Or a b) = aux (simplifyB a) (simplifyB b)
  where
  aux T b' = T
  aux a' T = T
  aux F b' = b'
  aux a' F = a'
  aux a' b' = Or a' b'

simplifyB (And a b) = aux (simplifyB a) (simplifyB b)
  where
  aux T b' = b'
  aux a' T = a'
  aux F b' = F
  aux a' F = F
  aux a' b' = And a' b'
  
simplifyB (Neg a) = aux (simplifyB a)
  where
  aux T = F
  aux F = T
  aux a' = Neg a'

pred :: Integer -> Integer
pred 0 = 0
pred n = n - 1

-- Could be defined as 'goodAdd n m = n + m'
-- This is to experiment with recursive functions
goodAdd :: Integer -> Integer -> Integer
goodAdd 0 m = m
goodAdd n m = succ (goodAdd (n - 1) m)

-- Loops forever because badAdd is called on the same argument 'n'
badAdd :: Integer -> Integer -> Integer
badAdd 0 m =5
badAdd n m = succ (badAdd (n ) m)

main :: IO()
--main = print(simplify (Add (Mul (Num 4) (Num 0)) (Num 10)))
main = print (interp initialState example7)
--main = print(simplify example6)
