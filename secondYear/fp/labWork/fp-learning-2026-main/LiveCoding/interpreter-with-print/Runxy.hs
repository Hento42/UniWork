module Main where

import System.Environment

import AbstractSyntax
import Parser
import Interpreter

initialStorage :: Integer -> Storage
initialStorage x = update "x" x emptyStorage

runxy :: Program -> Integer -> IO Storage
runxy p x = run p (initialStorage x)

main :: IO()
main =
  do
    args <- getArgs
    if length args == 2
       then
         do
           concreteProgram <- readFile (args !! 0)
           let abstractProgram = parseProgram concreteProgram
           let x = read(args !! 1)
           _ <- runxy abstractProgram x
           return ()
       else
           putStrLn "Usage: runhaskell Runxy.hs <filename> <Integer>"
