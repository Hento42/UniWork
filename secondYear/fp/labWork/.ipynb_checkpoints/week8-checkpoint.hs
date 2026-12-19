import Control.Monad.State

facHelper :: Integer -> State Integer ()
facHelper n = if n > 0 then do 
                s <- get 
                put (s*n)
                facHelper (n-1)
            else pure ()

factorial :: Integer -> Integer
factorial n = snd (runState (facHelper n) 1)
