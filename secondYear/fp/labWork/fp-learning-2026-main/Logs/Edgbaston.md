Following are the weekly logs of Edgbaston lectures.

This lecture log will be updated as the module progresses.

# Week 1, Monday Lecture (Eric)

  * We discussed the assessments for the module
  * We introduced vLab and GitLab, the two main tools use in the module
  * I demonstrated the process of cloning the repository to vLab
  * We discussed the difference between pure and impure functions
  * We discussed some main themes: typing, recursion and pattern matching
  * We talked about the use of AI in this module
  * We mentioned the importance of functional programming to computer proof assistants
  * We introduced Conway's game of life, stating the rules
  * We talked about our representation of the game in Haskell
  * We walked through some basic functions, illustrating the themes above
  * We examined the "step" function, the core of the game's implementation

# Week 1, Thursday Lecture (Martin)

  * We discussed how to animate the game of life, using the `IO ()` type.
  * This was terminal based, using [ANSI escape codes](https://en.wikipedia.org/wiki/ANSI_escape_code).
  * We discussed higher-order functions, such as `map` and `filter`.
  * We discussed lambda notation, including uses for `map` and `filter`.
  * We discussed how to define functions using `guards`.
  * We discussed polymorphism.
  * We discussed pattern matching on lists (empty and head-and-tail case).
  * We did some recursive definitions on lists, including `length` and `map`.
  * We discussed how to write some list comprehensions using `filter` and `map` instead.

# Week 2, Monday Lecture (Martin)

  * We did more examples of recursive definitions on lists using pattern matching on empty and head-and-tail lists, including `filter` (defined with `if-then-else` and then alternatively with guards) and `zip`.
  * We also discussed recursion on the natural numbers, such as `factorial`, and we took the opportunity to discussed and use the type `Integer` of unbounded size integers.

# Week 2, Thursday Lecture (Eric) 

  * We reviewd some of the various means of defining branching functions: if-then-else, guards and case statements
  * We talked about wildcards in pattern matching
  * We reviewed various forms of recurions: on lists, mutually defined functions
  * We talked about the associativity of -> and how this is related to higher order functions and reading arguments
  * We isolated the "foldr" pattern with various examples
  * We talked briefly about operator sections
  * We started talking about type classes
  * We implemented our own custom MyEq class
  * We talked about the Ord type class
  * We implemented a generic "sum" function using constraints 
  * We talked about some of the most common type classes from the Prelude
  * We started talking about an election system by implementing our own type of "Parties"
  * We showed how many basic instances could be given automatically using Haskell's "deriving" syntax
  * We practiced by implementing some of the basic vote counting functions, being as polymorphic as possible and using constraints
  
# Week 3, Monday Lecture (Eric)

  * We talked about the function composition operator . in some detail
  * We gave a number of examples of function composition
  * We reviewed the idea of a type class
  * We reviewed some of the basic type classes from the Prelude 
  * We polished off the basic implementation of the voting system, highlighting the type classes we used
  * We implemented the *alternative* voting system, where each voter submits a ranked choice of candidates
  * We talked about some of the shortcomings of our implementation with respect to ties
  
# Week 3, Thursday Lecture (Eric)

  * We practiced all the material covered so far with an extended example: Mastermind
  * We talked about the rules of the game
  * We introduced the types we would use to represent the game: Colour, Code, Feedback
  * We recalled how to derive type class instances for basic type classes
  * We provided a *custom* instance of the Show class so that our colours print as pegs in Ghci
  * We wrote functions for enumerating all: colours, codes and feedbacks
  * We talked about to helper functions: `$` for function application and `uncurry` for creating functions on pairs
  * We implemented functions for scoring: the black pegs, a `common` function for couting the number of colors in common, and the `score` function
  * We implemented the `consistent` function, which narrows a list of possibilities to those consistent with a given feedback
  * We defined *strategies* as functions from a list of possible codes to a single code, representing the next guess
  * We implemented the `firstCandidate` strategy, which blindly selects the first possibility
  * We implemented the `play` function which, give a strategy, plays the game to its final outcome
  * We talked about Knuth's minmax strategy, which optimizes by picking the guess with the least worst-case outcome
  * We implemented the `worstCase` function to calculate how many moves might remain after a given guess
  * We talked about the subtle point that it might be smarted to make a guess which is *not* a possibility in the interest of arriving at the correct answer sooner
  * We finished the Knuth strategy and ran some examples
