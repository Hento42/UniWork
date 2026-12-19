open import Data.Nat
  using (_+_ ; _*_ ; zero ; suc)
  renaming (ℕ to Nat)
open import Data.Bool
  using (Bool ; true ; false ; if_then_else_ ; _∧_ ; _∨_ ; not)
open import Agda.Builtin.Equality
open import Relation.Binary.PropositionalEquality
  using (cong ; sym ; trans)

data Exp : Set
data Boolean : Set

-- ℕ -- \bN - 'b' is for blackboard font
-- → -- \to or \r
data Exp where
  Num : Nat → Exp
  Add : Exp → Exp → Exp
  Mul : Exp → Exp → Exp
  Ite : Boolean → Exp → Exp → Exp

data Boolean where
  True  : Boolean
  False : Boolean
  And   : Boolean → Boolean → Boolean
  Or    : Boolean → Boolean → Boolean
  Neg   : Boolean → Boolean

interp  : Exp → Nat
interpB : Boolean → Bool

interp (Num x)     = x
interp (Add n m)   = interp n + interp m
interp (Mul n m)   = interp n * interp m
interp (Ite b n m) = if interpB b then interp n else interp m

interpB True      = true
interpB False     = false
interpB (And a b) = interpB a ∧ interpB b
interpB (Or a b)  = interpB a ∨ interpB b
interpB (Neg b)   = not (interpB b)

-- We want to express that (Add n (Num 0)) is 'equivalent' to n
-- which we can write as: Add n (Num 0) ∼ n
-- (The symbol ∼ is typed as \sim)
-- We will define an equivalence between the expressions and b as:
--   a and b interpret to the same value (the same nat).

_∼_ : (a b : Exp) → Set
a ∼ b = interp a ≡ interp b

-- cong says that if 'a ≡ b' then 'f a ≡ f b'
-- So, to prove 'f a ≡ f b' apply 'cong f e', where e is a proof of 'a ≡ b'

0-is-right-identity-of-+ : (n : Nat) → n + 0 ≡ n
0-is-right-identity-of-+ zero = refl
0-is-right-identity-of-+ (suc n) = cong suc (0-is-right-identity-of-+ n)

-- If you want to do a bit of computation when focusing on a goal:
-- C-u C-u C-c C-,

example∼ : (n : Exp) → Add n (Num 0) ∼ n
example∼ n = 0-is-right-identity-of-+ (interp n)

∼refl : (a : Exp) → a ∼ a
∼refl a = refl

∼sym : (a b : Exp) → a ∼ b → b ∼ a
∼sym a b a∼b = sym a∼b

∼trans : (a b c : Exp) → a ∼ b → b ∼ c → a ∼ c
∼trans a b c a∼b b∼c = trans a∼b b∼c

example2∼ : (n m : Exp) → Ite True n m ∼ n
example2∼ n m = refl

example3∼ : (a : Boolean) (n : Exp) → Ite a n n ∼ n
example3∼ a n with interpB a
... | true  = refl
... | false = refl

-- How do we get these to parse?

-- \simeq
_≃_ : (a b : Boolean) → Set
a ≃ b = interpB a ≡ interpB b

example4∼ : (a : Boolean) → Or False a ≃ a
example4∼ a = refl

example5∼ : (a : Boolean) → Or True a ≃ True
example5∼ a = refl

vfalse : (a : Bool) → a ∨ false ≡ a
vfalse false = refl
vfalse true = refl

vtrue : (a : Bool) → a ∨ true ≡ true
vtrue a = {!!}

example6∼ : (a : Boolean) → Or a False ≃ a
example6∼ a = vfalse (interpB a)

-- Another way to prove the same is to pattern match directly on (interpB a) instead of through using vfalse
-- example6∼' : (a : Boolean) → Or a False ≃ a
-- example6∼' a with 

example7∼ : (a : Boolean) → Or a True ≃ True
example7∼ a = {!!}
