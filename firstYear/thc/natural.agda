open import Relation.Binary.PropositionalEquality
open import Agda.Builtin.Equality

-- module Natural where

-- Define the natural numbers
data ℕ : Set where
  zero : ℕ
  suc  : ℕ → ℕ

-- Define the operations of the natural numbers
_+_ : ℕ → ℕ → ℕ
zero + b = b
(suc a) + b = suc (a + b)

_*_ : ℕ → ℕ → ℕ
zero * b = zero
(suc a) * b = (a * b) + b

-- Basic properties
+0-identity-right : ∀ b → b + zero ≡ b
+0-identity-right zero = refl
+0-identity-right (suc b) = cong suc(+0-identity-right b)

lemma2 : ∀ a → a + suc zero ≡ suc a
lemma2 zero = refl
lemma2 (suc a) = cong suc (lemma2 a)

*1-identity-right : ∀ b → b * suc zero ≡ b
*1-identity-right zero = refl
*1-identity-right (suc b) = trans (lemma2 (b * suc zero)) (cong suc (*1-identity-right b))

+associativity : ∀ a b c → (a + b) + c ≡ a + (b + c)
+associativity zero a b = refl
+associativity (suc a) b c = cong suc (+associativity a b c)

lemma1 : ∀ a b → a + suc b ≡ suc (a + b)
lemma1 zero b = refl
lemma1 (suc a) b = cong suc (lemma1 a b)

+commutativity : ∀ a b → a + b ≡ b + a
+commutativity zero b = sym (+0-identity-right b)
+commutativity (suc a) b = trans (cong suc (+commutativity a b)) (sym (lemma1 b a))

*commutativity : ∀ a b → a * b ≡ b * a
*commutativity zero zero = refl
*commutativity zero (suc b) = sym (trans (+0-identity-right (b * zero)) (trans (*commutativity b zero) refl))
*commutativity (suc a) b = {!!}

*associativity : ∀ a b c → (a * b) * c ≡ a * (b * c)
*associativity zero b c = refl
*associativity (suc a) b c = {!!}


distributivity : ∀ a b c → a * (b + c) ≡ (a * b) + (a * c)
distributivity zero b c = refl
distributivity (suc a) b c = {!!}

x1-identity-left : ∀ a → a * suc zero  ≡ a
x1-identity-left a = {!!}


