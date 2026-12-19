-- ============================================================
--  L-systems and turtle graphics  (REFERENCE SOLUTION)
-- ============================================================

module LSystem where

import Control.Exception (SomeException, evaluate, try)
import Data.List (isInfixOf)
import Text.Printf (printf)

-- ------------------------------------------------------------
-- Part 1: Rewriting
-- ------------------------------------------------------------

type Rules a = [(a, [a])]

data LSystem = LSystem
  { name  :: String      -- used as the output file name
  , axiom :: String      -- the starting string
  , rules :: Rules Char  -- the rewriting rules
  , angle :: Double      -- turning angle, in degrees
  , depth :: Int         -- how many generations look good
  }

rewrite :: Eq a => Rules a -> a -> [a]
rewrite rs x = maybe [x] id (lookup x rs)

step :: Eq a => Rules a -> [a] -> [a]
step rs = concatMap (rewrite rs)

generations :: Eq a => Rules a -> [a] -> [[a]]
generations rs = iterate (step rs)

expand :: LSystem -> Int -> String
expand ls n = generations (rules ls) (axiom ls) !! n

-- ------------------------------------------------------------
-- Part 2: Turtle programs
-- ------------------------------------------------------------

data Instr
  = Draw
  | Move
  | Turn Double
  | Branch [Instr]
  deriving (Eq, Show)

symbol :: Double -> Char -> Maybe Instr
symbol _ 'F' = Just Draw
symbol _ 'G' = Just Draw
symbol _ 'f' = Just Move
symbol a '+' = Just (Turn a)
symbol a '-' = Just (Turn (-a))
symbol _ '|' = Just (Turn 180)
symbol _ _   = Nothing

parseBlock :: Double -> String -> ([Instr], String)
parseBlock _ [] = ([], [])
parseBlock _ (']' : cs) = ([], cs)
parseBlock a ('[' : cs) = (Branch inner : more, rest')
  where
    (inner, rest)  = parseBlock a cs
    (more,  rest') = parseBlock a rest
parseBlock a (c : cs) = (maybe more (: more) (symbol a c), rest)
  where
    (more, rest) = parseBlock a cs

parse :: Double -> String -> [Instr]
parse a = fst . parseBlock a

countDraws :: [Instr] -> Int
countDraws = sum . map one
  where
    one Draw        = 1
    one (Branch is) = countDraws is
    one _           = 0

nesting :: [Instr] -> Int
nesting is = maximum (0 : [1 + nesting b | Branch b <- is])

simplify :: [Instr] -> [Instr]
simplify [] = []
simplify (Branch b : is) = case simplify b of
  [] -> simplify is
  b' -> Branch b' : simplify is
simplify (Turn x : is) = case simplify is of
  Turn y : rest -> addTurn (x + y) rest
  rest          -> addTurn x rest
  where
    addTurn 0 rest = rest
    addTurn t rest = Turn t : rest
simplify (i : is) = i : simplify is

-- ------------------------------------------------------------
-- Part 3: The turtle
-- ------------------------------------------------------------

type Point = (Double, Double)
type Line  = (Point, Point)

data Turtle = Turtle Point Double
  deriving (Eq, Show)

start :: Turtle
start = Turtle (0, 0) 90

position :: Turtle -> Point
position (Turtle p _) = p

forward :: Turtle -> Turtle
forward (Turtle (x, y) h) = Turtle (x + cos r, y + sin r) h
  where
    r = h * pi / 180

turn :: Double -> Turtle -> Turtle
turn d (Turtle p h) = Turtle p (h + d)

run :: Turtle -> [Instr] -> (Turtle, [Line])
run t [] = (t, [])
run t (Draw : is) = (t'', (position t, position t') : ls)
  where
    t'        = forward t
    (t'', ls) = run t' is
run t (Move : is)      = run (forward t) is
run t (Turn d : is)    = run (turn d t) is
run t (Branch b : is)  = (t', inner ++ ls)
  where
    (_,  inner) = run t b
    (t', ls)    = run t is

draw :: [Instr] -> [Line]
draw = snd . run start

-- ------------------------------------------------------------
-- Part 4: SVG output
-- ------------------------------------------------------------

num :: Double -> String
num x = printf "%.2f" (fromIntegral (round (x * 100) :: Integer) / 100 :: Double)

bounds :: [Line] -> (Point, Point)
bounds ls = ((minimum xs, minimum ys), (maximum xs, maximum ys))
  where
    ps = concat [[p, q] | (p, q) <- ls]
    xs = map fst ps
    ys = map snd ps

svgPoint :: Point -> String
svgPoint (x, y) = num x ++ " " ++ num (-y)

svgPath :: [Line] -> String
svgPath ls = unwords [ "M " ++ svgPoint p ++ " L " ++ svgPoint q | (p, q) <- ls ]

toSVG :: [Line] -> String
toSVG ls = unlines
  [ "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"800\" height=\"800\""
  , "     viewBox=\"" ++ unwords (map num [x0 - pad, -y1 - pad, w + 2 * pad, h + 2 * pad]) ++ "\">"
  , "  <path fill=\"none\" stroke=\"black\" stroke-width=\"1.5\""
  , "        vector-effect=\"non-scaling-stroke\""
  , "        d=\"" ++ svgPath ls ++ "\"/>"
  , "</svg>"
  ]
  where
    ((x0, y0), (x1, y1)) = bounds ls
    w   = x1 - x0
    h   = y1 - y0
    pad = max 1 (0.05 * max w h)

render :: LSystem -> Int -> String
render ls n = toSVG (draw (parse (angle ls) (expand ls n)))

-- ------------------------------------------------------------
-- The gallery (provided)
-- ------------------------------------------------------------

algae :: LSystem
algae = LSystem "algae" "A" [('A', "AB"), ('B', "A")] 0 5

koch :: LSystem
koch = LSystem "koch" "-F" [('F', "F+F-F-F+F")] 90 4

snowflake :: LSystem
snowflake = LSystem "snowflake" "F--F--F" [('F', "F+F--F+F")] 60 4

sierpinski :: LSystem
sierpinski = LSystem "sierpinski" "F" [('F', "G-F-G"), ('G', "F+G+F")] 60 7

dragon :: LSystem
dragon = LSystem "dragon" "FX" [('X', "X+YF+"), ('Y', "-FX-Y")] 90 12

hilbert :: LSystem
hilbert = LSystem "hilbert" "A" [('A', "+BF-AFA-FB+"), ('B', "-AF+BFB+FA-")] 90 5

plant :: LSystem
plant = LSystem "plant" "X" [('X', "F-[[X]+X]+F[+FX]-X"), ('F', "FF")] 22.5 6

bush :: LSystem
bush = LSystem "bush" "F" [('F', "FF-[-F+F+F]+[+F-F-F]")] 22.5 4

gallery :: [LSystem]
gallery = [koch, snowflake, sierpinski, dragon, hilbert, plant, bush]

-- ------------------------------------------------------------
-- Self-test (provided)
-- ------------------------------------------------------------

approx :: Point -> Point -> Bool
approx (a, b) (c, d) = abs (a - c) < 1e-9 && abs (b - d) < 1e-9

approxLines :: [Line] -> [Line] -> Bool
approxLines ls ms =
  length ls == length ms && and [approx p p' && approx q q' | ((p, q), (p', q')) <- zip ls ms]

checks :: IO ()
checks = mapM_ check
  [ ("rewrite",     rewrite [('a', "ab")] 'a' == "ab" && rewrite [('a', "ab")] 'z' == "z")
  , ("step",        step (rules algae) "ABAAB" == "ABAABABA")
  , ("step (poly)", step [(1, [1, 2]), (2, [])] [1, 2, 1 :: Int] == [1, 2, 1, 2])
  , ("generations", map length (take 8 (generations (rules algae) "A")) == [1, 2, 3, 5, 8, 13, 21, 34])
  , ("expand",      expand koch 1 == "-F+F-F-F+F" && length (expand dragon 3) == 30)
  , ("symbol",      symbol 60 '-' == Just (Turn (-60)) && symbol 60 'X' == Nothing)
  , ("parseBlock",  parseBlock 90 "F+F]G-X" == ([Draw, Turn 90, Draw], "G-X")
                      && parseBlock 90 "F[F]G]X" == ([Draw, Branch [Draw], Draw], "X"))
  , ("parse",       parse 90 "F[+F][-F[F]]F" ==
                      [Draw, Branch [Turn 90, Draw], Branch [Turn (-90), Draw, Branch [Draw]], Draw]
                      && parse 90 "[F[F]+F]-F" ==
                      [Branch [Draw, Branch [Draw], Turn 90, Draw], Turn (-90), Draw])
  , ("countDraws",  countDraws (parse 90 "F[+F][-F[F]]FX") == 5)
  , ("nesting",     nesting (parse 90 "F[+F][-F[F]]F") == 2 && nesting [Draw] == 0
                      && nesting [] == 0 && nesting [Branch []] == 1)
  , ("simplify",    simplify (parse 90 "F+-+[X][+F-]+F")
                      == [Draw, Turn 90, Branch [Turn 90, Draw, Turn (-90)], Turn 90, Draw]
                      && simplify (parse 90 "F+[]-F") == [Draw, Draw])
  , ("forward",     approx (position (forward start)) (0, 1))
  , ("turn",        turn 45 (Turtle (1, 2) 90) == Turtle (1, 2) 135)
  , ("run",         approxLines (snd (run start [Draw, Turn (-90), Draw, Draw]))
                      [((0, 0), (0, 1)), ((0, 1), (1, 1)), ((1, 1), (2, 1))])
  , ("run (branch)", approxLines (snd (run start [Draw, Branch [Turn (-90), Draw], Turn 90, Draw]))
                      [((0, 0), (0, 1)), ((0, 1), (1, 1)), ((0, 1), (-1, 1))]
                      && approx (position (fst (run start [Draw, Branch [Turn (-90), Draw], Turn 90, Draw]))) (-1, 1))
  , ("draw",        approxLines (draw [Turn (-90), Draw, Move, Draw]) [((0, 0), (1, 0)), ((2, 0), (3, 0))])
  , ("bounds",      bounds [((0, 0), (1, 2)), ((-1, 5), (3, 1))] == ((-1, 0), (3, 5)))
  , ("svgPoint",    svgPoint (1.5, 2) == "1.50 -2.00")
  , ("svgPath",     svgPath [((0, 0), (1, 0)), ((1, 0), (1, 1))]
                      == "M 0.00 0.00 L 1.00 0.00 M 1.00 0.00 L 1.00 -1.00")
  , ("toSVG",       "viewBox=\"-1.00 -2.00 2.00 3.00\"" `isInfixOf` toSVG [((0, 0), (0, 1))]
                      && "viewBox=\"-2.00 -42.00 14.00 44.00\"" `isInfixOf` toSVG [((0, 0), (0, 40)), ((0, 40), (10, 30))])
  ]
  where
    check (n, ok) = do
      r <- try (evaluate ok) :: IO (Either SomeException Bool)
      putStrLn (n ++ ": " ++ case r of
                               Right True  -> "ok"
                               Right False -> "FAILED"
                               Left _      -> "not done yet (or crashed)")
