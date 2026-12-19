{-# OPTIONS_GHC -Wno-noncanonical-monad-instances #-}
--
--  Week7 - Monads
--
--  Attendance Code: 30648182
--

import Control.Monad (ap, liftM)

newtype State s a = State (s -> (a, s))

--
--  State s a is a *new* type which is *isomorphic* to (s -> (a,s))
--
-- toState :: (s -> (a,s)) -> State s a
-- toState f = State f 
-- 
-- fromState :: State s a -> (s -> (a,s))
-- fromState (State f) = f

runState :: State s a -> s -> (a, s)
runState (State f) = f

-- State is a monad

instance Monad (State s) where
  -- State s a 
  return x = State (\s -> (x,s))
  -- State s a -> (a -> State s b) -> State s b 
  m >>= k  = State (\s -> let (result,newState) = runState m s in
                              runState (k result) newState)

-- Boilerplate GHC insists on (Functor and Applicative: later!)
instance Functor (State s) where
  fmap = liftM

instance Applicative (State s) where
  pure  = return
  (<*>) = ap


evalState :: State s a -> s -> a
evalState m s = fst $ runState m s

execState :: State s a -> s -> s
execState m s = snd $ runState m s 

data BT a = Empty | Fork a (BT a) (BT a)  deriving Show

tree = Fork 'a' (Fork 'b' Empty Empty)
                (Fork 'c' (Fork 'd' Empty Empty) Empty)


get :: State s s
get = State (\s -> (s,s))

put :: s -> State s ()
put s = State (\_ -> ((),s)) 

modify :: (s -> s) -> State s ()
modify f = do x <- get
              put (f x) 

fresh :: State Int Int
fresh = do n <- get
           put (n+1) 
           return n 

-- evalM :: Expr -> Maybe Int
-- evalM (Val n)     = return n
-- evalM (Add e1 e2) = do x <- evalM e1       Maybe Int
--                        y <- evalM e2       Maybe Int 
--                        return (x + y)
-- evalM (Sub e1 e2) = do x <- evalM e1       Maybe Int 
--                        y <- evalM e2       Maybe Int
--                        return (x - y)
-- evalM (Mul e1 e2) = do x <- evalM e1       Maybe Int
--                        y <- evalM e2       Maybe Int
--                        return (x * y)
-- evalM (Div e1 e2) = do x <- evalM e1       Maybe Int
--                        y <- evalM e2       Maybe Int
--                        safeDiv x y


labelM :: BT a -> State Int (BT (Int, a))
labelM Empty        = return Empty
labelM (Fork x l r) = do n <- fresh
                         -- n <- get                    -- State Int Int
                         -- _ <- put (n+1)              -- State Int ()
                         l' <- labelM l              -- State Int (BT (Int,a))
                         r' <- labelM r              -- State Int (BT (Int,a))
                         return (Fork (n,x) l' r')


label :: BT a -> BT (Int, a)
label t = evalState (labelM t) 0

numberNodes :: BT a -> Int
numberNodes t = execState (labelM t) 0

fib :: Int -> Integer
fib 0 = 0
fib 1 = 1
fib n = fib (n-1) + fib (n-2)

fibCount :: Int -> State Int Integer
fibCount n = do modify (+1)
                if n < 2
                  then return $ toInteger n
                  else do x <- fibCount (n-1)
                          y <- fibCount (n-2)
                          return (x + y)

calls :: Int -> Int
calls n = execState (fibCount n) 0


step :: State (Int,Int) ()
step = do (a,b) <- get
          put (b,a+b)

loop :: Int -> State s () -> State s ()
loop 0 m = return ()
loop n m = do m
              loop (n-1) m

fibS :: Int -> Int
fibS n = fst $ execState (loop n step) (0,1)

type Stack = [Int]

push :: Int -> State Stack ()
push x = modify (x:) 
  -- do s <- get
  --    put (x:s) 

pop :: State Stack Int
pop = do s <- get
         put (tail s)
         return (head s) 


data Instr = Push Int | Plus | Times

exec :: Instr -> State Stack ()
exec (Push n) = push n
exec Plus = do x <- pop
               y <- pop
               push (x + y)
exec Times = do x <- pop
                y <- pop
                push (x * y)

run :: [Instr] -> State Stack ()
run [] = return ()
run (i:is) = do exec i
                run is 


hello :: IO ()
hello = do putStrLn "Hello, what is your name?"
           name <- getLine
           putStrLn $ "Nice to meet you " ++ name ++ "!" 

shout :: IO ()
shout = do putStrLn "Tell me something"
           line <- getLine
           let n = length line 
           putStrLn $ "Your line had " ++ show n ++ " characters"
               


sumLines :: IO Int
sumLines = do
  line <- getLine
  if null line
    then return 0
    else do rest <- sumLines
            return (read line + rest) 

adder :: IO ()
adder = do putStrLn "Say some numbers"
           n <- sumLines
           putStrLn $ "Your sum is " ++ show n ++ "."   
