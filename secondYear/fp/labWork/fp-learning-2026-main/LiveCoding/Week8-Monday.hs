--
--  Week 8 - Monads, Functors, Applicatives
--
--  Attendance: 42302514
--

-- class Monad m where
--   return :: a -> m a
--   bind :: m a -> (a -> m b) -> m b 

-- m = Maybe
-- m = State s (for any choice of s)
--     State s a = (s -> (a,s))
-- m = []

returnList :: a -> [a]
returnList x = [x] 

bindList :: [a] -> (a -> [b]) -> [b]
bindList xs f = concat (map f xs)


newtype State s a = State (s -> (a, s))

runState :: State s a -> s -> (a, s)
runState (State f) = f

instance Functor (State s) where
  -- (a -> b) -> State s a -> State s b 
  fmap g m = State (\s -> let (x,s') = runState m s in
                            (g x , s')) 


instance Applicative (State s) where
  pure x    = State (\s -> (x,s))
  -- State s (a -> b) -> State s a -> State s b 
  mg <*> mx = State (\s -> let (g,s') = runState mg s in
                             let (x,s'') = runState mx s' in
                               (g x,s''))

              
