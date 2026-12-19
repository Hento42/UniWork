{-# OPTIONS_GHC -w #-}
{-# LANGUAGE ScopedTypeVariables #-}
-- ============================================================
--  L-systems exercise: grading harness
--
--  Built and run by grade.sh (see README.md); not meant to be
--  run by hand, though you can:
--
--    ghc -isrc -fdefer-type-errors -fdefer-out-of-scope-variables \
--        -fno-omit-yields Grader.hs && ./Grader [--full]
--
--  The submission is imported as  LSystem  (qualified S) and the
--  reference solution as  Ref  (qualified R).  Every test feeds the
--  same input to both and compares.  Output is one line per test:
--
--    RESULT <tab> part <tab> test <tab> STATUS <tab> detail
--
--  STATUS is PASS, FAIL, NOT-DONE (hit undefined), TYPE-ERROR (a
--  compile error that was deferred to run time), CRASH or TIMEOUT.
--  A final DONE line means the harness got to the end.
--
--  With --full (used by  grade.sh --single), each non-passing test is
--  also followed by lines
--
--    DETAIL <tab> text
--
--  giving the failing check as a GHCi expression and the expected and
--  actual results on separate lines, with long values clipped much
--  later than in the one-line detail.
-- ============================================================

module Main (main) where

import qualified LSystem as S
import qualified Ref as R

import Control.Exception
import Control.Monad
import Data.Bits (shiftR, xor)
import Data.Char (isSpace)
import Data.IORef
import Data.List
import qualified Data.Map.Strict as M
import Data.Maybe
import Data.Word (Word64)
import System.Environment (getArgs)
import System.IO
import System.IO.Unsafe (unsafePerformIO)
import System.Timeout (timeout)
import Text.Printf (printf)

-- ------------------------------------------------------------
-- Running tests
-- ------------------------------------------------------------

-- One test case: a description of the input, and a check that
-- returns Nothing (fine) or Just a description of what went wrong.
data Case = Case String (IO (Maybe String))

data Test = Test
  { tPart  :: String   -- "1".."4", or "G" for the gallery
  , tName  :: String
  , tSecs  :: Int      -- time limit for the whole test
  , tCases :: [Case]
  }

check :: String -> Maybe String -> Case
check inp r = Case inp (return r)

expect :: (Eq a, Show a) => String -> a -> a -> Case
expect inp want got = check inp $
  if got == want then Nothing
  else Just ("expected " ++ sh want ++ "\nbut got  " ++ sh got)

-- In a failure description, line breaks separate "expected ..." from
-- "but got ...".  The one-line RESULT detail joins them with spaces.

-- Like expect, but for long lists/strings: point at the first difference.
expectSeq :: (Eq a, Show a) => String -> [a] -> [a] -> Case
expectSeq inp want got = check inp $
  if got == want then Nothing else Just (seqDiff want got)

seqDiff :: (Eq a, Show a) => [a] -> [a] -> String
seqDiff want got
  | length want <= lim && length got <= lim =
      "expected " ++ show want ++ "\nbut got  " ++ show got
  | otherwise =
      let k = length (takeWhile id (zipWith (==) want got))
          ctx xs = sh (take win (drop (max 0 (k - 5)) xs))
      in "expected length " ++ show (length want) ++ ", got length " ++ show (length got)
         ++ "; first difference at position " ++ show k ++ ":"
         ++ "\nexpected ..." ++ ctx want ++ "\nbut got  ..." ++ ctx got
  where
    lim = if full then 400 else 60
    win = if full then 80 else 30

-- status, one-line detail, and the detail as separate lines (for --full)
runTest :: Test -> IO (String, String, [String])
runTest t = do
  cur <- newIORef ""
  let go [] = return Nothing
      go (Case inp act : cs) = do
        writeIORef cur inp
        m <- act
        _ <- evaluate (maybe 0 length m)
        case m of
          Nothing  -> go cs
          Just why -> return (Just (inp, why))
  r <- try (timeout (tSecs t * 1000000) (go (tCases t)))
  inp <- readIORef cur
  let ghci = ["ghci> " ++ inp | not (null inp)]
  return $ case r of
    Right (Just Nothing) -> ("PASS", "", [])
    Right (Just (Just (i, why))) ->
      ("FAIL", i ++ "  ==>  " ++ why, ("ghci> " ++ i) : lines why)
    Right Nothing ->
      let m = "no answer after " ++ show (tSecs t) ++ "s (infinite loop, or far too slow)"
      in ("TIMEOUT", m ++ ", on: " ++ inp, ghci ++ [m])
    Left e ->
      let (st, d) = classify e inp
          (_, m)  = classify' e
          -- the full type error is already under Compilation in the report
          ls | st == "TYPE-ERROR" = take 1 (lines m) ++ ["(type error: see Compilation above)"]
             | otherwise          = take 40 (lines m)
      in (st, d, ghci ++ ls)

classify :: SomeException -> String -> (String, String)
classify e inp = (st, oneLine m ++ on)
  where
    (st, m) = classify' e
    on = if null inp then "" else "  [on: " ++ inp ++ "]"

-- status and the full (multi-line) message
classify' :: SomeException -> (String, String)
classify' e
  | Just (TypeError m) <- fromException e = ("TYPE-ERROR", m)
  | "Prelude.undefined" `isInfixOf` s     = ("NOT-DONE", "hit undefined")
  | otherwise                             = ("CRASH", s)
  where
    s = show e

-- try, but let timeouts and other asynchronous exceptions through
tryNonAsync :: IO a -> IO (Either SomeException a)
tryNonAsync act = do
  r <- try act
  case r of
    Left e | Just (_ :: SomeAsyncException) <- fromException e -> throwIO e
    _ -> return r

-- Set by the --full flag: longer values in failure messages, and
-- DETAIL lines after each RESULT.
{-# NOINLINE full #-}
full :: Bool
full = unsafePerformIO (elem "--full" <$> getArgs)

-- separates the parts of a long message: one per line with --full
sep :: String
sep = if full then "\n" else "; "

sh :: Show a => a -> String
sh = clip (if full then 3000 else 150) . show

clip :: Int -> String -> String
clip n s = case drop n s of
  [] -> s
  _  -> take n s ++ "..."

oneLine :: String -> String
oneLine = clip 600 . unwords . words

-- ------------------------------------------------------------
-- A tiny deterministic random generator (splitmix64), so that
-- the harness needs nothing beyond what ships with GHC and every
-- run tests exactly the same inputs.
-- ------------------------------------------------------------

newtype Gen a = Gen { unGen :: Word64 -> (a, Word64) }

instance Functor Gen where
  fmap f (Gen g) = Gen $ \s -> let (a, s') = g s in (f a, s')
instance Applicative Gen where
  pure a = Gen $ \s -> (a, s)
  (<*>)  = ap
instance Monad Gen where
  Gen g >>= k = Gen $ \s -> let (a, s') = g s in unGen (k a) s'

word :: Gen Word64
word = Gen $ \s ->
  let s' = s + 0x9E3779B97F4A7C15
      z1 = (s' `xor` (s' `shiftR` 30)) * 0xBF58476D1CE4E5B9
      z2 = (z1 `xor` (z1 `shiftR` 27)) * 0x94D049BB133111EB
  in (z2 `xor` (z2 `shiftR` 31), s')

int :: Int -> Int -> Gen Int
int lo hi = do
  w <- word
  return (lo + fromIntegral (w `mod` fromIntegral (hi - lo + 1)))

oneof :: [a] -> Gen a
oneof xs = (xs !!) <$> int 0 (length xs - 1)

listOf :: Int -> Int -> Gen a -> Gen [a]
listOf lo hi g = int lo hi >>= \n -> replicateM n g

-- n samples; the i-th has "size" growing slowly with i
sample :: Int -> (Int -> Gen a) -> [a]
sample n g = [ fst (unGen (g (min 30 (i `div` 5))) (0x5EED + fromIntegral i * 1000003))
             | i <- [0 .. n - 1] ]

genRules :: Gen (R.Rules Int)
genRules = do
  ks <- nub <$> listOf 0 5 (int 0 5)
  forM ks $ \k -> (,) k <$> listOf 0 4 (int 0 7)

angles :: [Double]
angles = [90, 60, 45, 22.5, 30, 120]

-- a symbol string with balanced brackets
genProg :: Int -> Gen String
genProg size = concat <$> listOf 0 (2 + size) (item (2 :: Int))
  where
    item d = do
      k <- int 0 9
      if k < 2 && d > 0
        then (\s -> "[" ++ concat s ++ "]") <$> listOf 0 4 (item (d - 1))
        else (: []) <$> oneof "FFGf+-+-|XA"

turnVals :: [Double]
turnVals = [0, 90, -90, 45, -45, 22.5, -22.5, 60, -60, 180, 360]

genInstrs :: Int -> Gen [R.Instr]
genInstrs size = listOf 0 (2 + size) (instr (2 :: Int))
  where
    instr d = do
      k <- int 0 9
      case () of
        _ | k < 3          -> pure R.Draw
          | k == 3         -> pure R.Move
          | k < 8          -> R.Turn <$> oneof turnVals
          | d > 0          -> R.Branch <$> listOf 0 4 (instr (d - 1))
          | otherwise      -> pure R.Draw

coord :: Gen Double
coord = do
  k <- int 0 2
  if k == 0 then fromIntegral <$> int (-10) 10
            else (/ 1000) . fromIntegral <$> int (-20000) 20000

genPoint :: Gen R.Point
genPoint = (,) <$> coord <*> coord

genLines :: Int -> Int -> Gen [R.Line]
genLines lo size = listOf lo (lo + size) ((,) <$> genPoint <*> genPoint)

genTurtle :: Gen R.Turtle
genTurtle = R.Turtle <$> genPoint <*> oneof [90, 0, 45, 135, -30, 270, 22.5, 400]

-- ------------------------------------------------------------
-- Converting between the submission's types and the reference's
-- ------------------------------------------------------------

toR :: S.Instr -> R.Instr
toR S.Draw       = R.Draw
toR S.Move       = R.Move
toR (S.Turn a)   = R.Turn a
toR (S.Branch b) = R.Branch (map toR b)

fromR :: R.Instr -> S.Instr
fromR R.Draw       = S.Draw
fromR R.Move       = S.Move
fromR (R.Turn a)   = S.Turn a
fromR (R.Branch b) = S.Branch (map fromR b)

sT :: R.Turtle -> S.Turtle
sT (R.Turtle p h) = S.Turtle p h

sLS :: R.LSystem -> S.LSystem
sLS l = S.LSystem (R.name l) (R.axiom l) (R.rules l) (R.angle l) (R.depth l)

-- ------------------------------------------------------------
-- Comparing geometry
-- ------------------------------------------------------------

approxD :: Double -> Double -> Bool
approxD a b = abs (a - b) < 1e-6

approxP :: R.Point -> R.Point -> Bool
approxP (a, b) (c, d) = approxD a c && approxD b d

sameHeading :: Double -> Double -> Bool
sameHeading h h' = approxD (cos (r h)) (cos (r h')) && approxD (sin (r h)) (sin (r h'))
  where r x = x * pi / 180

shP :: R.Point -> String
shP (x, y) = printf "(%.3f, %.3f)" x y

shL :: R.Line -> String
shL (p, q) = shP p ++ "-" ++ shP q

-- Nothing if the same lines in the same order (up to rounding)
linesMsg :: [R.Line] -> [R.Line] -> Maybe String
linesMsg want got
  | length want /= length got =
      Just ("expected " ++ show (length want) ++ " lines but got " ++ show (length got))
  | and (zipWith same want got) = Nothing
  | sort (map key want) == sort (map key got) =
      Just "the right lines, but not in the order they are drawn"
  | otherwise =
      let (k, (w, g)) = head [ x | x@(_, (w', g')) <- zip [0 :: Int ..] (zip want got), not (same w' g') ]
      in Just ("line " ++ show k ++ " should be " ++ shL w ++ " but is " ++ shL g)
  where
    same (p, q) (p', q') = approxP p p' && approxP q q'
    key ((a, b), (c, d)) = map (\x -> round (x * 1e5) :: Integer) [a, b, c, d]

-- Is a program fully simplified?  Nothing if so.
untidy :: [R.Instr] -> Maybe String
untidy = listToMaybe . go
  where
    go [] = []
    go (R.Turn t : _) | abs t < 1e-9 = ["contains a Turn 0"]
    go (R.Turn a : R.Turn b : _)    = ["contains adjacent turns " ++ show a ++ ", " ++ show b]
    go (R.Branch [] : _)            = ["contains an empty branch"]
    go (R.Branch b : rest)          = go b ++ go rest
    go (_ : rest)                   = go rest

-- ------------------------------------------------------------
-- Reading SVG output.  We compare pictures, not text: the viewBox
-- numbers, and the multiset of (undirected) line segments in the
-- path(s), rounded to hundredths.  Layout, attribute order, quoting,
-- line direction and drawing order are all ignored.
-- ------------------------------------------------------------

type DLine = ((Double, Double), (Double, Double))
type Seg   = ((Integer, Integer), (Integer, Integer))

-- all values of attribute k (preceded by white space)
attrVals :: String -> String -> [String]
attrVals k = go ' '
  where
    go _ [] = []
    go prev str@(c : cs)
      | isSpace prev, Just r <- stripPrefix k str, Just v <- value (dropWhile isSpace r)
                  = v : go c cs
      | otherwise = go c cs
    value ('=' : r) = case dropWhile isSpace r of
      q : r' | q `elem` "\"'" -> Just (takeWhile (/= q) r')
      _                       -> Nothing
    value _ = Nothing

readD :: String -> Maybe Double
readD t0 = case reads (fixup t0) of
  [(x, "")] -> Just x
  _         -> Nothing
  where
    fixup ('+' : t) = fixup t
    fixup ('-' : t) = '-' : fixup t
    fixup ('.' : t) = '0' : '.' : t
    fixup t | not (null t) && last t == '.' = t ++ "0"
            | otherwise = t

numbers :: String -> Maybe [Double]
numbers = mapM readD . words . map (\c -> if c == ',' then ' ' else c)

pathLines :: String -> Either String [DLine]
pathLines d = go Nothing Nothing (words (concatMap spaced d))
  where
    spaced c | c `elem` "MLml" = [' ', c, ' ']
             | c == ','        = " "
             | otherwise       = [c]
    go _ _ [] = Right []
    go _ cur (t : ts) | t `elem` ["M", "L", "m", "l"] = go (Just t) cur ts
    go cmd cur (a : b : ts) | Just x <- readD a, Just y <- readD b =
      case (cmd, cur) of
        (Just "M", _)       -> go (Just "L") (Just (x, y)) ts
        (Just "m", _)       -> go (Just "l") (Just (rel cur (x, y))) ts
        (Just "L", Just p)  -> ((p, (x, y)) :) <$> go cmd (Just (x, y)) ts
        (Just "l", Just p)  -> let q = rel cur (x, y) in ((p, q) :) <$> go cmd (Just q) ts
        _                   -> Left "path: line drawn before any M"
    go _ _ (t : _) = Left ("path: cannot read " ++ show (clip 20 t)
                           ++ " (expected M, L or a number)")
    rel Nothing  p              = p
    rel (Just (x0, y0)) (dx, dy) = (x0 + dx, y0 + dy)

data SvgInfo = SvgInfo [Double] [DLine]

readSvg :: String -> Either String SvgInfo
readSvg s = do
  vb <- case attrVals "viewBox" s of
    []    -> Left "no viewBox attribute found"
    v : _ -> case numbers v of
      Just xs | length xs == 4 -> Right xs
      _                        -> Left ("viewBox " ++ show (clip 60 v) ++ " is not four numbers")
  ds <- case attrVals "d" s of
    [] -> Left "no path d=\"...\" attribute found"
    ds -> Right ds
  ls <- concat <$> mapM pathLines ds
  return (SvgInfo vb ls)

hund :: Double -> Integer
hund x = round (x * 100)

norm :: ((Integer, Integer), (Integer, Integer)) -> Seg
norm (p, q) = (min p q, max p q)

toSeg :: DLine -> Seg
toSeg ((a, b), (c, d)) = norm ((hund a, hund b), (hund c, hund d))

bag :: [Seg] -> M.Map Seg Int
bag = M.fromListWith (+) . map (\s -> (s, 1))

-- (missing, extra), allowing each coordinate to be off by 0.01
segDiff :: [Seg] -> [Seg] -> ([Seg], [Seg])
segDiff want got
  | length missing0 > 5000 = (missing0, expand extra0)
  | otherwise              = (missing1, expand extra1)
  where
    bw = bag want
    bg = bag got
    pos = M.filter (> 0)
    missing0 = expand (pos (M.unionWith (+) bw (M.map negate bg)))
    extra0   = pos (M.unionWith (+) bg (M.map negate bw))
    (missing1, extra1) = tolerant missing0 extra0
    expand m = concat [replicate n k | (k, n) <- M.toList m]
    tolerant [] ex = ([], ex)
    tolerant (m : ms) ex =
      case [k | k <- near m, M.findWithDefault 0 k ex > 0] of
        k : _ -> tolerant ms (pos (M.adjust (subtract 1) k ex))
        []    -> let (r, ex') = tolerant ms ex in (m : r, ex')
    near ((a, b), (c, d)) =
      [ norm ((a + i, b + j), (c + k, d + l))
      | i <- [-1, 0, 1], j <- [-1, 0, 1], k <- [-1, 0, 1], l <- [-1, 0, 1] ]

shSeg :: Seg -> String
shSeg ((a, b), (c, d)) = printf "(%.2f %.2f)-(%.2f %.2f)" (f a) (f b) (f c) (f d)
  where f x = fromIntegral x / 100 :: Double

segsMsg :: [DLine] -> [DLine] -> Maybe String
segsMsg want got
  | null missing && null extra = Nothing
  | otherwise = Just $
      show (length missing) ++ " of " ++ show (length want) ++ " expected line segments missing, "
      ++ show (length extra) ++ " unexpected ones (" ++ show (length got) ++ " in total)"
      ++ concat [sep ++ "e.g. missing " ++ shSeg m | m : _ <- [missing]]
      ++ concat [sep ++ "e.g. unexpected " ++ shSeg e | e : _ <- [extra]]
      ++ (if mirrored then sep ++ "the picture is upside down (y not flipped?)" else "")
  where
    (missing, extra) = segDiff (map toSeg want) (map toSeg got)
    flipY ((a, b), (c, d)) = ((a, -b), (c, -d))
    mirrored = let (m, e) = segDiff (map toSeg want) (map (toSeg . flipY) got)
               in null m && null e

viewBoxMsg :: [Double] -> [Double] -> Maybe String
viewBoxMsg want got
  | and (zipWith (\a b -> abs (a - b) < 0.0151) want got) = Nothing
  | otherwise = Just ("viewBox should be " ++ show (unwords (map R.num want))
                      ++ " but is " ++ show (unwords (map R.num got)))

-- compare two SVG documents as pictures
svgProblems :: Bool -> String -> String -> Maybe String
svgProblems withViewBox want got =
  case (readSvg want, readSvg got) of
    (Left e, _) -> Just ("(harness problem: reference SVG unreadable: " ++ e ++ ")")
    (_, Left e) -> Just ("could not read the SVG: " ++ e)
    (Right (SvgInfo vw lw), Right (SvgInfo vg lg)) ->
      case catMaybes [ if withViewBox then viewBoxMsg vw vg else Nothing, segsMsg lw lg ] of
        [] -> Nothing
        ps -> Just (intercalate sep ps)

formatProblems :: String -> [String]
formatProblems s = [ m | (False, m) <- reqs ]
  where
    flat = filter (not . isSpace) s
    reqs =
      [ ("<svg" `isInfixOf` s,   "no <svg element")
      , ("</svg>" `isInfixOf` s, "no closing </svg>")
      , ("http://www.w3.org/2000/svg" `isInfixOf` s,
           "no xmlns=\"http://www.w3.org/2000/svg\" (browsers will not draw the file)")
      , (not (null (attrVals "viewBox" s)), "no viewBox")
      , ("<path" `isInfixOf` s,  "no <path element")
      , (any ((== "none") . trim) (attrVals "fill" s) || "fill:none" `isInfixOf` flat,
           "path is not fill=\"none\" (shapes come out filled black)")
      , (not (null (attrVals "stroke" s)) || "stroke:" `isInfixOf` flat,
           "no stroke colour (lines may be invisible)")
      ]
    trim = dropWhileEnd isSpace . dropWhile isSpace

-- ------------------------------------------------------------
-- Part 1: Rewriting
-- ------------------------------------------------------------

part1 :: [Test]
part1 =
  [ Test "1" "rewrite" 10 $
      [ expect "rewrite [('a',\"ab\")] 'a'" "ab" (S.rewrite [('a', "ab")] 'a')
      , expect "rewrite [('a',\"ab\")] 'z'" "z"  (S.rewrite [('a', "ab")] 'z') ]
      ++ [ expect ("rewrite " ++ show rs ++ " " ++ show x) (R.rewrite rs x) (S.rewrite rs x)
         | (rs, x) <- sample 150 (\_ -> (,) <$> genRules <*> int 0 7) ]

  , Test "1" "step" 10 $
      [ expectSeq "step (rules algae) \"ABAAB\"" "ABAABABA" (S.step (R.rules R.algae) "ABAAB")
      , expectSeq "step [(1,[1,2]),(2,[])] [1,2,1]" [1, 2, 1, 2]
                  (S.step [(1, [1, 2]), (2, [])] [1, 2, 1 :: Int]) ]
      ++ [ expectSeq ("step " ++ show rs ++ " " ++ show xs) (R.step rs xs) (S.step rs xs)
         | (rs, xs) <- sample 150 (\n -> (,) <$> genRules <*> listOf 0 (1 + n) (int 0 7)) ]

  , Test "1" "generations" 10 $
      [ expect "map length (take 8 (generations (rules algae) \"A\"))"
               [1, 2, 3, 5, 8, 13, 21, 34]
               (map length (take 8 (S.generations (R.rules R.algae) "A"))) ]
      ++ [ expect ("take 5 (generations " ++ show rs ++ " " ++ show xs ++ ")")
                  (take 5 (R.generations rs xs)) (take 5 (S.generations rs xs))
         | (rs, xs) <- sample 100 (\n -> (,) <$> genRules <*> listOf 0 (1 + n `div` 3) (int 0 7)) ]

  , Test "1" "expand" 30 $
      [ expectSeq "expand koch 1" "-F+F-F-F+F" (S.expand (sLS R.koch) 1)
      , expect "length (expand dragon 3)" 30 (length (S.expand (sLS R.dragon) 3)) ]
      ++ [ expectSeq ("expand " ++ R.name ls ++ " " ++ show n) (R.expand ls n) (S.expand (sLS ls) n)
         | ls <- R.algae : R.gallery, n <- [0 .. R.depth ls] ]
  ]

-- ------------------------------------------------------------
-- Part 2: Turtle programs
-- ------------------------------------------------------------

part2 :: [Test]
part2 =
  [ Test "2" "symbol" 10
      [ expect ("symbol " ++ show a ++ " " ++ show c) (R.symbol a c) (fmap toR (S.symbol a c))
      | a <- [90, 60, 22.5], c <- "FGf+-|XYAB z" ]

  , Test "2" "parseBlock" 10 $
      [ expect "parseBlock 90 \"F+F]G-X\"" ([R.Draw, R.Turn 90, R.Draw], "G-X") (pb 90 "F+F]G-X")
      , expect "parseBlock 90 \"F[F]G]X\"" ([R.Draw, R.Branch [R.Draw], R.Draw], "X") (pb 90 "F[F]G]X") ]
      ++ [ expect ("parseBlock " ++ show a ++ " " ++ show s) (R.parseBlock a s) (pb a s)
         | (a, s) <- sample 200 genBlock ]

  , Test "2" "parse" 10 $
      [ expect "parse 90 \"F[+F][-F[F]]F\""
          [R.Draw, R.Branch [R.Turn 90, R.Draw], R.Branch [R.Turn (-90), R.Draw, R.Branch [R.Draw]], R.Draw]
          (map toR (S.parse 90 "F[+F][-F[F]]F"))
      , expect "parse 90 \"[F[F]+F]-F\""
          [R.Branch [R.Draw, R.Branch [R.Draw], R.Turn 90, R.Draw], R.Turn (-90), R.Draw]
          (map toR (S.parse 90 "[F[F]+F]-F")) ]
      ++ [ expect ("parse " ++ show a ++ " " ++ show s) (R.parse a s) (map toR (S.parse a s))
         | (a, s) <- sample 200 (\n -> (,) <$> oneof angles <*> genProg n) ]

  , Test "2" "countDraws" 10 $
      [ expect "countDraws (parse 90 \"F[+F][-F[F]]FX\")" 5 (S.countDraws (S.parse 90 "F[+F][-F[F]]FX")) ]
      ++ [ expect ("countDraws " ++ show p) (R.countDraws p) (S.countDraws (map fromR p))
         | p <- sample 150 genInstrs ]

  , Test "2" "nesting" 10 $
      [ expect "nesting (parse 90 \"F[+F][-F[F]]F\")" 2 (S.nesting (map fromR (R.parse 90 "F[+F][-F[F]]F")))
      , expect "nesting [Draw]" 0 (S.nesting [S.Draw])
      , expect "nesting []" 0 (S.nesting [])
      , expect "nesting [Branch []]" 1 (S.nesting [S.Branch []]) ]
      ++ [ expect ("nesting " ++ show p) (R.nesting p) (S.nesting (map fromR p))
         | p <- sample 150 genInstrs ]

  , Test "2" "simplify (examples)" 10
      [ expect "simplify (parse 90 \"F+-+[X][+F-]+F\")"
          [R.Draw, R.Turn 90, R.Branch [R.Turn 90, R.Draw, R.Turn (-90)], R.Turn 90, R.Draw]
          (simp (R.parse 90 "F+-+[X][+F-]+F"))
      , expect "simplify (parse 90 \"F+[]-F\")" [R.Draw, R.Draw] (simp (R.parse 90 "F+[]-F")) ]

  , Test "2" "simplify (same picture)" 10
      [ check ("simplify " ++ show p) (linesMsg (R.draw p) (R.draw (simp p)))
      | p <- sample 200 genInstrs ]

  , Test "2" "simplify (fully tidied)" 10
      [ check ("simplify " ++ show p)
              (fmap (\m -> "the result " ++ m ++ ":\n" ++ sh q) (untidy q))
      | p <- sample 200 genInstrs, let q = simp p ]
  ]
  where
    pb a s = let (is, rest) = S.parseBlock a s in (map toR is, rest)
    simp = map toR . S.simplify . map fromR
    genBlock n = do
      a     <- oneof angles
      body  <- genProg n
      close <- int 0 3
      tl    <- genProg 2
      extra <- oneof ["", "]F", "]]", "]"]
      return (a, if close == 0 then body else body ++ "]" ++ tl ++ extra)

-- ------------------------------------------------------------
-- Part 3: The turtle
-- ------------------------------------------------------------

part3 :: [Test]
part3 =
  [ Test "3" "forward" 10 $
      [ check "position (forward start)" (pointMsg (0, 1) (S.position (S.forward S.start))) ]
      ++ [ check ("forward (" ++ show t ++ ")") (turtleMsg (R.forward t) (S.forward (sT t)))
         | t <- sample 100 (const genTurtle) ]

  , Test "3" "turn" 10 $
      [ check "turn 45 (Turtle (1, 2) 90)"
          (if S.turn 45 (S.Turtle (1, 2) 90) == S.Turtle (1, 2) 135 then Nothing
           else Just ("expected Turtle (1.0,2.0) 135.0\nbut got  " ++ sh (S.turn 45 (S.Turtle (1, 2) 90)))) ]
      ++ [ check ("turn " ++ show d ++ " (" ++ show t ++ ")") (turtleMsg (R.turn d t) (S.turn d (sT t)))
         | (d, t) <- sample 100 (const ((,) <$> oneof turnVals <*> genTurtle)) ]

  , Test "3" "run" 20 $
      [ check "run start [Draw, Turn (-90), Draw, Draw]"
          (linesMsg [((0, 0), (0, 1)), ((0, 1), (1, 1)), ((1, 1), (2, 1))]
                    (snd (S.run S.start [S.Draw, S.Turn (-90), S.Draw, S.Draw])))
      , check "run start [Draw, Branch [Turn (-90), Draw], Turn 90, Draw]" (runMsg R.start branchy) ]
      ++ [ check ("run (" ++ show t ++ ") " ++ show p) (runMsg t p)
         | (t, p) <- sample 200 (\n -> (,) <$> genTurtle <*> genInstrs n) ]

  , Test "3" "draw" 20 $
      [ check "draw [Turn (-90), Draw, Move, Draw]"
          (linesMsg [((0, 0), (1, 0)), ((2, 0), (3, 0))] (S.draw [S.Turn (-90), S.Draw, S.Move, S.Draw])) ]
      ++ [ check ("draw " ++ show p) (linesMsg (R.draw p) (S.draw (map fromR p)))
         | p <- sample 200 genInstrs ]
  ]
  where
    branchy = [R.Draw, R.Branch [R.Turn (-90), R.Draw], R.Turn 90, R.Draw]
    pointMsg want got
      | approxP want got = Nothing
      | otherwise = Just ("expected position " ++ shP want ++ " but got " ++ shP got)
    turtleMsg (R.Turtle p h) (S.Turtle p' h')
      | not (approxP p p')    = Just ("expected position " ++ shP p ++ " but got " ++ shP p')
      | not (sameHeading h h') = Just ("expected heading " ++ show h ++ " but got " ++ show h')
      | otherwise             = Nothing
    runMsg t p =
      let (tw, lw) = R.run t p
          (tg, lg) = S.run (sT t) (map fromR p)
      in case linesMsg lw lg of
           Just m  -> Just ("lines: " ++ m)
           Nothing -> fmap ("final turtle: " ++) (turtleMsg tw tg)

-- ------------------------------------------------------------
-- Part 4: SVG output
-- ------------------------------------------------------------

part4 :: [Test]
part4 =
  [ Test "4" "bounds" 10 $
      [ expect "bounds [((0,0),(1,2)), ((-1,5),(3,1))]" ((-1, 0), (3, 5))
               (S.bounds [((0, 0), (1, 2)), ((-1, 5), (3, 1))]) ]
      ++ [ expect ("bounds " ++ show ls) (R.bounds ls) (S.bounds ls)
         | ls <- sample 150 (genLines 1) ]

  , Test "4" "svgPoint" 10 $
      [ expectSeq "svgPoint (1.5, 2)" "1.50 -2.00" (S.svgPoint (1.5, 2))
      , expectSeq "svgPoint (0, 0)" (R.svgPoint (0, 0)) (S.svgPoint (0, 0))
      , expectSeq "svgPoint (-3, -4.5)" (R.svgPoint (-3, -4.5)) (S.svgPoint (-3, -4.5)) ]
      ++ [ expectSeq ("svgPoint " ++ show p) (R.svgPoint p) (S.svgPoint p)
         | p <- sample 150 (const genPoint) ]

  , Test "4" "svgPath" 10 $
      [ expectSeq "svgPath [((0,0),(1,0)), ((1,0),(1,1))]"
          "M 0.00 0.00 L 1.00 0.00 M 1.00 0.00 L 1.00 -1.00"
          (S.svgPath [((0, 0), (1, 0)), ((1, 0), (1, 1))]) ]
      ++ [ expectSeq ("svgPath " ++ show ls) (R.svgPath ls) (S.svgPath ls)
         | ls <- sample 150 (genLines 0) ]

  , Test "4" "toSVG (format)" 10
      [ check ("toSVG " ++ show ls)
          (case formatProblems (S.toSVG ls) of
             [] -> Nothing
             ps -> Just (intercalate "; " ps))
      | ls <- [[((0, 0), (0, 1))], [((0, 0), (0, 40)), ((0, 40), (10, 30))]] ]

  , Test "4" "toSVG (viewBox)" 10 $
      [ vbCase [((0, 0), (0, 1))] (Just [-1, -2, 2, 3])
      , vbCase [((0, 0), (0, 40)), ((0, 40), (10, 30))] (Just [-2, -42, 14, 44]) ]
      ++ [ vbCase ls Nothing | ls <- sample 150 (genLines 1) ]

  , Test "4" "toSVG (lines)" 10
      [ check ("toSVG " ++ show ls) (svgProblems False (R.toSVG ls) (S.toSVG ls))
      | ls <- sample 150 (genLines 1) ]
  ]
  where
    vbCase ls known = check ("toSVG " ++ show ls) $
      let want = fromMaybe (vbOf (R.toSVG ls)) known
      in case readSvg (S.toSVG ls) of
           Left e                  -> Just ("could not read the SVG: " ++ e)
           Right (SvgInfo got _)   -> viewBoxMsg want got
    vbOf s = case readSvg s of
      Right (SvgInfo v _) -> v
      Left _              -> []

-- ------------------------------------------------------------
-- The gallery: render each picture at its usual depth and compare
-- with the reference as pictures.  On a mismatch, also run each
-- stage of the pipeline on the reference's input to locate the bug.
-- ------------------------------------------------------------

gallery :: [Test]
gallery = map one R.gallery
  where
    one ls = Test "G" (R.name ls) 60 [Case ("render " ++ R.name ls ++ " " ++ show n) act]
      where
        n = R.depth ls
        act = do
          r <- tryNonAsync $ do
            let m = svgProblems True (R.render ls n) (S.render (sLS ls) n)
            _ <- evaluate (maybe 0 length m)
            return m
          case r of
            Right Nothing  -> return Nothing
            Right (Just m) -> Just . ((m ++ sep) ++) <$> diagnose ls
            Left e         -> do
              let (st, d) = classify e ""
                  d' | full && st == "TYPE-ERROR" =
                         concat (take 1 (lines (snd (classify' e)))) ++ " (see Compilation above)"
                     | otherwise = d
              Just . ((st ++ ": " ++ d' ++ sep) ++) <$> diagnose ls

diagnose :: R.LSystem -> IO String
diagnose ls = do
  let n    = R.depth ls
      a    = R.angle ls
      str  = R.expand ls n
      prog = R.parse a str
      lns  = R.draw prog
  s1 <- stage "expand" (S.expand (sLS ls) n == str)
  s2 <- stage "parse"  (map toR (S.parse a str) == prog)
  s3 <- stage "draw"   (isNothing (linesMsg lns (S.draw (map fromR prog))))
  s4 <- stage "toSVG"  (isNothing (svgProblems True (R.toSVG lns) (S.toSVG lns)))
  return ("each stage on the reference's input: " ++ intercalate ", " [s1, s2, s3, s4])
  where
    stage nm b = do
      r <- tryNonAsync (evaluate b)
      return $ nm ++ case r of
        Right True  -> " ok"
        Right False -> " DIFFERS"
        Left e      -> " " ++ fst (classify e "")

-- ------------------------------------------------------------

main :: IO ()
main = do
  hSetEncoding stdout utf8
  hSetBuffering stdout LineBuffering
  putStrLn "HARNESS\tlsystems-grader\t1"
  forM_ (part1 ++ part2 ++ part3 ++ part4 ++ gallery) $ \t -> do
    (st, d, ds) <- runTest t
    putStrLn (intercalate "\t" ["RESULT", tPart t, tName t, st, oneLine d])
    when (full && st /= "PASS") $
      forM_ ds $ \l -> putStrLn ("DETAIL\t" ++ map (\c -> if c == '\t' then ' ' else c) l)
    hFlush stdout
  putStrLn "DONE"
