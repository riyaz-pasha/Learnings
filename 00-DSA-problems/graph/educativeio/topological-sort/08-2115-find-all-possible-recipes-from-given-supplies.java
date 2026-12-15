import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * ============================================================================
 * FIND ALL POSSIBLE RECIPES FROM GIVEN SUPPLIES (LeetCode 2115)
 * ============================================================================
 * 
 * STATEMENT:
 * You have information about 'n' different recipes. Each recipe is listed in 
 * 'recipes', and its ingredients are provided in a 2D array 'ingredients'. 
 * A recipe can be an ingredient for another recipe.
 * You also have a 'supplies' array of initially available ingredients (infinite supply).
 * Return a list of all recipes you can create.
 * 
 * ----------------------------------------------------------------------------
 * RESTATING THE PROBLEM:
 * We are dealing with a dependency resolution problem. We have a set of items 
 * (supplies) that are "unlocked" from the start. We have tasks (recipes) that 
 * require prerequisites (ingredients) to be unlocked. Once a recipe is created, 
 * it becomes a new supply that might unlock further recipes. If a group of 
 * recipes depend on each other in a loop, none of them can be created.
 * We need to simulate this chain reaction and return all unlocked recipes.
 * 
 * ----------------------------------------------------------------------------
 * CLARIFYING QUESTIONS FOR THE INTERVIEWER (4-10):
 * 1. Q: What happens if two recipes depend on each other (circular dependency)?
 *    A: They can never be fulfilled, so they should be excluded from the result.
 * 2. Q: Do we need to worry about the quantity of supplies?
 *    A: No, the problem states we have an infinite supply of any available item.
 * 3. Q: Can an ingredient be completely missing from both supplies and recipes?
 *    A: Yes, if a recipe needs an ingredient that doesn't exist anywhere, it 
 *       can never be made.
 * 4. Q: Is the order of the output list important?
 *    A: The problem allows returning the answer in any order.
 * 5. Q: Are there duplicate strings in a single recipe's ingredient list?
 *    A: Constraints specify each ingredients[i] does not contain duplicates.
 * 
 * ----------------------------------------------------------------------------
 * HOW TO APPROACH THIS PROBLEM IN INTERVIEWS:
 * 1. Acknowledge the core concept: "This is a Directed Graph problem where edges 
 *    represent dependencies. We can solve this using Topological Sorting."
 * 2. Point out the optimization: "Instead of adding standard supplies as nodes 
 *    in our graph, we can treat them as 'already resolved'. A recipe's in-degree 
 *    is only the count of ingredients it needs that are NOT in the initial supplies."
 * 3. Discuss the two standard approaches:
 *    a) BFS / Kahn's Algorithm: Count in-degrees. As recipes reach 0 in-degree, 
 *       add them to a queue, "make" them, and reduce in-degrees of dependent recipes.
 *    b) DFS with Memoization: Recursively check if a recipe can be made. Use 
 *       a state map (Unvisited, Visiting, True, False) to detect cycles and cache results.
 * 4. Time/Space Complexity: Both run in O(V + E) time, where V is recipes and 
 *    E is the total number of ingredient dependencies.
 * 
 * ============================================================================
 */
public class FindAllPossibleRecipes {

    /**
     * ========================================================================
     * SOLUTION 1: KAHN'S ALGORITHM (Breadth-First Search / Topological Sort)
     * ========================================================================
     * 
     * IDEA & INTUITION:
     * Think of `in-degree` as the number of ingredients a recipe needs that we 
     * DO NOT CURRENTLY HAVE. 
     * If a recipe needs 3 ingredients, and 2 are in our starting `supplies`, 
     * its in-degree is just 1. We build a graph mapping that 1 missing ingredient 
     * to the recipe.
     * When a recipe's in-degree hits 0, we can make it! We put it in a queue.
     * As we make recipes from the queue, we treat them as newly found supplies, 
     * traverse our graph to find recipes that were waiting for them, and decrease 
     * their in-degrees. 
     * 
     * VISUAL TRACING:
     * recipes = ["bread", "sandwich", "burger"]
     * ingredients = [["yeast","flour"], ["bread","meat"], ["sandwich","meat","bread"]]
     * supplies = ["yeast", "flour", "meat"]
     * 
     * 1. Build Graph & In-Degrees:
     *    - "bread": needs yeast, flour (both in supplies). In-degree = 0.
     *    - "sandwich": needs meat (in supplies), bread (NOT in supplies). 
     *                  Add edge: bread -> sandwich. In-degree = 1.
     *    - "burger": needs meat (in supplies), sandwich (NOT), bread (NOT).
     *                Add edges: sandwich -> burger, bread -> burger. In-degree = 2.
     * 
     * 2. Execution (Queue):
     *    - Queue: ["bread"]
     *    - Pop "bread". Add to result. 
     *      Edges from bread: "sandwich" (in-degree 1 -> 0), "burger" (in-degree 2 -> 1).
     *    - Queue is now ["sandwich"].
     *    - Pop "sandwich". Add to result.
     *      Edges from sandwich: "burger" (in-degree 1 -> 0).
     *    - Queue is now ["burger"].
     *    - Pop "burger". Add to result. No edges.
     * 
     * Output: ["bread", "sandwich", "burger"]
     */
    public List<String> findAllRecipesBFS(String[] recipes, List<List<String>> ingredients, String[] supplies) {
        // Fast lookup for initially available supplies
        Set<String> availableSupplies = new HashSet<>(Arrays.asList(supplies));
        
        // graph: ingredient -> list of recipes that need this ingredient
        Map<String, List<String>> adj = new HashMap<>();
        // inDegree: recipe -> count of missing ingredients
        Map<String, Integer> inDegree = new HashMap<>();
        
        // 1. Build Graph
        for (int i = 0; i < recipes.length; i++) {
            String recipe = recipes[i];
            int missingIngredientsCount = 0;
            
            for (String ingredient : ingredients.get(i)) {
                if (!availableSupplies.contains(ingredient)) {
                    // Ingredient is missing, so this recipe depends on it being made later
                    adj.putIfAbsent(ingredient, new ArrayList<>());
                    adj.get(ingredient).add(recipe);
                    missingIngredientsCount++;
                }
            }
            inDegree.put(recipe, missingIngredientsCount);
        }
        
        // 2. Find all recipes that can be made immediately (0 missing ingredients)
        Queue<String> queue = new LinkedList<>();
        for (String recipe : recipes) {
            if (inDegree.get(recipe) == 0) {
                queue.offer(recipe);
            }
        }
        
        List<String> result = new ArrayList<>();
        
        // 3. Process level-by-level
        while (!queue.isEmpty()) {
            String currentRecipe = queue.poll();
            result.add(currentRecipe); // We successfully made this recipe
            
            // Treat the newly made recipe as an available ingredient for others
            if (adj.containsKey(currentRecipe)) {
                for (String dependentRecipe : adj.get(currentRecipe)) {
                    inDegree.put(dependentRecipe, inDegree.get(dependentRecipe) - 1);
                    
                    // If a dependent recipe now has all ingredients, queue it!
                    if (inDegree.get(dependentRecipe) == 0) {
                        queue.offer(dependentRecipe);
                    }
                }
            }
        }
        
        return result;
    }

    /**
     * ========================================================================
     * SOLUTION 2: DEPTH-FIRST SEARCH WITH MEMOIZATION (Modern Java Style)
     * ========================================================================
     * 
     * IDEA & INTUITION:
     * Instead of building the graph from ingredients to recipes, we can work 
     * backward. For a given recipe, can we make all its ingredients?
     * We use a recursive DFS approach. To avoid re-evaluating the same recipes 
     * and to catch circular dependencies (cycles), we use a Memoization Map:
     * - Key present & Value TRUE: We can definitely make this.
     * - Key present & Value FALSE: We cannot make this (or it's currently visiting).
     * 
     * If we see a node that is currently VISITING, it means we looped back to 
     * it -> Cycle detected -> return FALSE.
     */
    public List<String> findAllRecipesDFS(String[] recipes, List<List<String>> ingredients, String[] supplies) {
        Set<String> supplySet = new HashSet<>(Arrays.asList(supplies));
        
        // Map recipes to their ingredient lists for quick lookup
        // Using Java Streams to build the map elegantly
        Map<String, List<String>> recipeMap = IntStream.range(0, recipes.length)
            .boxed()
            .collect(Collectors.toMap(i -> recipes[i], ingredients::get));
            
        // state map acts as both visited set and memoization cache
        // null = unvisited, false = cannot make / visiting, true = can make
        Map<String, Boolean> memo = new HashMap<>();
        
        List<String> result = new ArrayList<>();
        
        for (String recipe : recipes) {
            if (canMake(recipe, recipeMap, supplySet, memo)) {
                result.add(recipe);
            }
        }
        
        return result;
    }
    
    private boolean canMake(String item, Map<String, List<String>> recipeMap, 
                            Set<String> supplies, Map<String, Boolean> memo) {
        
        // Base case 1: It's a raw supply we already have
        if (supplies.contains(item)) return true;
        
        // Base case 2: It's not a supply, and not a recipe we know how to make
        if (!recipeMap.containsKey(item)) return false;
        
        // Base case 3: Already computed or currently in the recursion stack (cycle)
        if (memo.containsKey(item)) return memo.get(item);
        
        // Mark as VISITING (Assume false until proven otherwise to break cycles)
        memo.put(item, false);
        
        // Recursively check all ingredients needed for this recipe
        for (String ingredient : recipeMap.get(item)) {
            if (!canMake(ingredient, recipeMap, supplies, memo)) {
                // If any ingredient fails, the whole recipe fails.
                return false; 
            }
        }
        
        // If we made it here, all ingredients can be successfully made!
        memo.put(item, true);
        return true;
    }

    /**
     * ========================================================================
     * MAIN METHOD & TESTING
     * ========================================================================
     * Using modern Java 14+ Record feature to elegantly structure test cases.
     */
    
    record TestCase(String[] recipes, List<List<String>> ingredients, String[] supplies, String description) {}

    public static void main(String[] args) {
        FindAllPossibleRecipes solver = new FindAllPossibleRecipes();

        var testCases = List.of(
            new TestCase(
                new String[]{"bread"}, 
                List.of(List.of("yeast", "flour")), 
                new String[]{"yeast", "flour", "corn"}, 
                "Single Recipe (All supplies present)"
            ),
            new TestCase(
                new String[]{"bread", "sandwich"}, 
                List.of(List.of("yeast", "flour"), List.of("bread", "meat")), 
                new String[]{"yeast", "flour", "meat"}, 
                "Chained Recipe (Sandwich needs Bread)"
            ),
            new TestCase(
                new String[]{"bread", "sandwich", "burger"}, 
                List.of(List.of("yeast", "flour"), List.of("bread", "meat"), List.of("sandwich", "meat", "bread")), 
                new String[]{"yeast", "flour", "meat"}, 
                "Multi-Dependency Chained Recipes"
            ),
            new TestCase(
                new String[]{"recipe1", "recipe2"}, 
                List.of(List.of("recipe2"), List.of("recipe1")), 
                new String[]{}, 
                "Direct Circular Dependency (Should return empty)"
            ),
            new TestCase(
                new String[]{"impossible"}, 
                List.of(List.of("unicorn_tears")), 
                new String[]{"water"}, 
                "Missing unknown ingredient"
            )
        );

        System.out.println("Running test cases for Find All Possible Recipes...");
        System.out.println("-".repeat(70));

        IntStream.range(0, testCases.size()).forEach(i -> {
            var tc = testCases.get(i);
            var resultBFS = solver.findAllRecipesBFS(tc.recipes(), tc.ingredients(), tc.supplies());
            var resultDFS = solver.findAllRecipesDFS(tc.recipes(), tc.ingredients(), tc.supplies());
            
            System.out.printf("Test Case %d: %s\n", i + 1, tc.description());
            System.out.printf("BFS Result: %s\n", resultBFS);
            System.out.printf("DFS Result: %s\n", resultDFS);
            System.out.println("-".repeat(70));
        });
    }
}









































/*
 * LeetCode 2115 - Find All Possible Recipes from Given Supplies
 *
 * Difficulty: Medium
 *
 * ========================================================================
 * PROBLEM STATEMENT
 * ========================================================================
 *
 * We are given:
 *
 *     recipes[i]
 *         Name of the i-th recipe.
 *
 *     ingredients[i]
 *         List of ingredients required to prepare recipes[i].
 *
 *     supplies
 *         Ingredients that are initially available.
 *
 * A recipe can be prepared only when ALL its required ingredients
 * are available.
 *
 * Important:
 *
 *     1. A recipe can itself be an ingredient for another recipe.
 *
 *     2. Once we prepare a recipe, it becomes an available ingredient.
 *
 *     3. We have an infinite supply of every initially available supply.
 *
 *     4. Recipes may depend on each other, potentially forming cycles.
 *
 * Return all recipes that can be prepared.
 *
 *
 * ========================================================================
 * 1. UNDERSTANDING THE PROBLEM
 * ========================================================================
 *
 * The important observation is:
 *
 *     A RECIPE BECOMES AVAILABLE ONLY AFTER ALL ITS INGREDIENTS
 *     BECOME AVAILABLE.
 *
 * Consider Example 1:
 *
 *     recipes = ["bread"]
 *
 *     ingredients = [
 *         ["yeast", "flour"]
 *     ]
 *
 *     supplies = ["yeast", "flour", "corn"]
 *
 * We initially have:
 *
 *     yeast
 *     flour
 *     corn
 *
 * Bread requires:
 *
 *     yeast + flour
 *
 * Both ingredients are available.
 *
 * Therefore:
 *
 *     We can prepare bread.
 *
 * Result:
 *
 *     ["bread"]
 *
 *
 * ------------------------------------------------------------------------
 * EXAMPLE 2: RECIPES CAN BE INGREDIENTS
 * ------------------------------------------------------------------------
 *
 *     recipes = [
 *         "bread",
 *         "sandwich"
 *     ]
 *
 *     ingredients = [
 *         ["yeast", "flour"],
 *         ["bread", "meat"]
 *     ]
 *
 *     supplies = [
 *         "yeast",
 *         "flour",
 *         "meat"
 *     ]
 *
 * Initially available:
 *
 *     yeast
 *     flour
 *     meat
 *
 * Step 1:
 *
 *     Bread requires yeast and flour.
 *
 *     Both are available.
 *
 *     Therefore, we can make bread.
 *
 *     bread becomes available.
 *
 * Step 2:
 *
 *     Sandwich requires bread and meat.
 *
 *     Bread is now available.
 *     Meat was available initially.
 *
 *     Therefore, we can make sandwich.
 *
 * Result:
 *
 *     ["bread", "sandwich"]
 *
 *
 * ------------------------------------------------------------------------
 * EXAMPLE 3: DEPENDENCY CHAIN
 * ------------------------------------------------------------------------
 *
 *     recipes = [
 *         "bread",
 *         "sandwich",
 *         "burger"
 *     ]
 *
 *     ingredients = [
 *         ["yeast", "flour"],
 *         ["bread", "meat"],
 *         ["sandwich", "meat", "bread"]
 *     ]
 *
 *     supplies = [
 *         "yeast",
 *         "flour",
 *         "meat"
 *     ]
 *
 * Dependencies:
 *
 *     yeast ----\
 *                \
 *     flour ------> bread
 *                      |
 *                      |
 *                      v
 *                    sandwich <----- meat
 *                      |
 *                      |
 *                      v
 *                    burger <------- meat
 *                      ^
 *                      |
 *                    bread
 *
 * Processing:
 *
 *     Initially:
 *         yeast, flour, meat
 *
 *     After preparing bread:
 *         yeast, flour, meat, bread
 *
 *     After preparing sandwich:
 *         yeast, flour, meat, bread, sandwich
 *
 *     After preparing burger:
 *         yeast, flour, meat, bread, sandwich, burger
 *
 * Result:
 *
 *     ["bread", "sandwich", "burger"]
 *
 *
 * ========================================================================
 * 2. GRAPH MODELING
 * ========================================================================
 *
 * This problem is naturally modeled using a directed dependency graph.
 *
 * The important question is:
 *
 *     What should the graph nodes represent?
 *
 * We can represent ingredients and recipes as nodes.
 *
 * If ingredient A is required to prepare recipe B:
 *
 *     A -> B
 *
 * This means:
 *
 *     B depends on A.
 *
 * Example:
 *
 *     recipes = ["bread", "sandwich"]
 *
 *     ingredients = [
 *         ["yeast", "flour"],
 *         ["bread", "meat"]
 *     ]
 *
 * Graph:
 *
 *     yeast ----\
 *                \
 *     flour ------> bread ----\
 *                              \
 *                               ---> sandwich
 *                              /
 *     meat -------------------/
 *
 *
 * IMPORTANT:
 *
 * An edge:
 *
 *     ingredient -> recipe
 *
 * means that when the ingredient becomes available, it contributes
 * toward unlocking that recipe.
 *
 *
 * WHAT DOES A RECIPE NEED?
 *
 * A recipe can be represented by its number of remaining ingredients.
 *
 * For each recipe:
 *
 *     remainingIngredients[i] =
 *         Number of ingredients required by recipe i
 *
 * Example:
 *
 *     ingredients[0] = ["yeast", "flour"]
 *
 *     remainingIngredients[0] = 2
 *
 *     ingredients[1] = ["bread", "meat"]
 *
 *     remainingIngredients[1] = 2
 *
 * Whenever an ingredient becomes available:
 *
 *     Decrement the remaining ingredient count of every recipe
 *     that requires it.
 *
 * When:
 *
 *     remainingIngredients[i] == 0
 *
 * we can prepare that recipe.
 *
 * The prepared recipe itself becomes a new available ingredient.
 *
 * This naturally suggests:
 *
 *     KAHN'S ALGORITHM / TOPOLOGICAL SORT.
 *
 *
 * ========================================================================
 * 3. WHY KAHN'S ALGORITHM?
 * ========================================================================
 *
 * Kahn's algorithm is commonly used for topological sorting.
 *
 * In a normal directed graph:
 *
 *     indegree[node] = Number of incoming edges.
 *
 * We start with nodes having indegree 0.
 *
 * Once a node is processed, we remove its outgoing edges.
 *
 * When a neighbor's indegree becomes 0, that neighbor can be processed.
 *
 *
 * HOW DOES THIS RELATE TO RECIPES?
 *
 * Think of:
 *
 *     remainingIngredients[recipe]
 *
 * as the number of prerequisites that are still unavailable.
 *
 * Initially:
 *
 *     remainingIngredients[i] =
 *         ingredients[i].length
 *
 * We do not start from recipes with zero indegree.
 *
 * Instead, we start from the INGREDIENTS THAT ARE ALREADY AVAILABLE:
 *
 *     supplies
 *
 * When an ingredient is processed:
 *
 *     1. Find every recipe that requires it.
 *
 *     2. Decrease the remaining ingredient count of those recipes.
 *
 *     3. If a recipe has no remaining ingredients:
 *
 *            It can now be prepared.
 *
 *     4. Add that recipe to the queue because it is now an available
 *        ingredient for other recipes.
 *
 * Therefore, our queue contains:
 *
 *     AVAILABLE INGREDIENTS
 *
 * Initially:
 *
 *     The queue contains supplies.
 *
 * Later:
 *
 *     The queue also contains recipes that have been prepared.
 *
 *
 * ========================================================================
 * 4. APPROACH 1: KAHN'S ALGORITHM - RECOMMENDED
 * ========================================================================
 *
 * CORE IDEA:
 *
 * Maintain a mapping:
 *
 *     ingredientToRecipes
 *
 * This tells us which recipes depend on a particular ingredient.
 *
 * Also maintain:
 *
 *     remainingIngredients[i]
 *
 * This tells us how many ingredients recipe i still needs.
 *
 * Finally, use a queue containing all currently available ingredients.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 1: BUILD INGREDIENT -> RECIPES MAPPING
 * ------------------------------------------------------------------------
 *
 * Example:
 *
 *     recipes = [
 *         "bread",
 *         "sandwich",
 *         "burger"
 *     ]
 *
 *     ingredients = [
 *         ["yeast", "flour"],
 *         ["bread", "meat"],
 *         ["sandwich", "meat", "bread"]
 *     ]
 *
 * Mapping:
 *
 *     yeast    -> [bread]
 *     flour    -> [bread]
 *     bread    -> [sandwich, burger]
 *     meat     -> [sandwich, burger]
 *     sandwich -> [burger]
 *
 * In Java:
 *
 *     Map<String, List<Integer>> ingredientToRecipes
 *
 * Why store recipe indexes instead of recipe names?
 *
 * Because we can directly update:
 *
 *     remainingIngredients[recipeIndex]
 *
 * without needing another lookup.
 *
 *
 * ------------------------------------------------------------------------
 * STEP 2: INITIALIZE REMAINING INGREDIENT COUNTS
 * ------------------------------------------------------------------------
 *
 * For every recipe:
 *
 *     remainingIngredients[i] = ingredients[i].size()
 *
 * Example:
 *
 *     bread:
 *
 *         ["yeast", "flour"]
 *
 *         remainingIngredients = 2
 *
 *     sandwich:
 *
 *         ["bread", "meat"]
 *
 *         remainingIngredients = 2
 *
 *     burger:
 *
 *         ["sandwich", "meat", "bread"]
 *
 *         remainingIngredients = 3
 *
 *
 * ------------------------------------------------------------------------
 * STEP 3: INITIALIZE QUEUE WITH SUPPLIES
 * ------------------------------------------------------------------------
 *
 * All supplies are available initially.
 *
 * Add them to the queue:
 *
 *     queue = [yeast, flour, meat]
 *
 *
 * ------------------------------------------------------------------------
 * STEP 4: PROCESS AVAILABLE INGREDIENTS
 * ------------------------------------------------------------------------
 *
 * While the queue is not empty:
 *
 *     ingredient = queue.poll()
 *
 *     Find all recipes requiring this ingredient:
 *
 *         ingredientToRecipes[ingredient]
 *
 *     For every such recipe:
 *
 *         remainingIngredients[recipe]--
 *
 *         If remainingIngredients[recipe] == 0:
 *
 *             Add recipe to answer.
 *
 *             Add recipe to queue.
 *
 * Why add the recipe to the queue?
 *
 * Because a successfully prepared recipe becomes an available
 * ingredient for other recipes.
 *
 *
 * ------------------------------------------------------------------------
 * 5. DRY RUN - EXAMPLE 3
 * ------------------------------------------------------------------------
 *
 * Input:
 *
 *     recipes = [
 *         "bread",
 *         "sandwich",
 *         "burger"
 *     ]
 *
 *     ingredients = [
 *         ["yeast", "flour"],
 *         ["bread", "meat"],
 *         ["sandwich", "meat", "bread"]
 *     ]
 *
 *     supplies = [
 *         "yeast",
 *         "flour",
 *         "meat"
 *     ]
 *
 *
 * STEP 1: BUILD MAPPING
 *
 *     yeast    -> [bread]
 *     flour    -> [bread]
 *     bread    -> [sandwich, burger]
 *     meat     -> [sandwich, burger]
 *     sandwich -> [burger]
 *
 *
 * STEP 2: INITIAL COUNTS
 *
 *     remainingIngredients:
 *
 *         bread    = 2
 *         sandwich = 2
 *         burger   = 3
 *
 *
 * STEP 3: INITIAL QUEUE
 *
 *     Queue:
 *
 *         yeast
 *         flour
 *         meat
 *
 *
 * ITERATION 1:
 *
 *     Process "yeast".
 *
 *     Recipes requiring yeast:
 *
 *         bread
 *
 *     Update:
 *
 *         remainingIngredients[bread] = 2 - 1 = 1
 *
 *     Bread is not ready yet.
 *
 *     Queue:
 *
 *         flour, meat
 *
 *
 * ITERATION 2:
 *
 *     Process "flour".
 *
 *     Recipes requiring flour:
 *
 *         bread
 *
 *     Update:
 *
 *         remainingIngredients[bread] = 1 - 1 = 0
 *
 *     Bread is now ready.
 *
 *     Add bread to result.
 *
 *     Add bread to queue.
 *
 *     Queue:
 *
 *         meat, bread
 *
 *     Result:
 *
 *         [bread]
 *
 *
 * ITERATION 3:
 *
 *     Process "meat".
 *
 *     Recipes requiring meat:
 *
 *         sandwich
 *         burger
 *
 *     Update:
 *
 *         remainingIngredients[sandwich] = 2 - 1 = 1
 *
 *         remainingIngredients[burger] = 3 - 1 = 2
 *
 *     Neither recipe is ready yet.
 *
 *     Queue:
 *
 *         bread
 *
 *
 * ITERATION 4:
 *
 *     Process "bread".
 *
 *     Recipes requiring bread:
 *
 *         sandwich
 *         burger
 *
 *     Update:
 *
 *         remainingIngredients[sandwich] = 1 - 1 = 0
 *
 *         remainingIngredients[burger] = 2 - 1 = 1
 *
 *     Sandwich is now ready.
 *
 *     Add sandwich to result.
 *
 *     Add sandwich to queue.
 *
 *     Queue:
 *
 *         sandwich
 *
 *     Result:
 *
 *         [bread, sandwich]
 *
 *
 * ITERATION 5:
 *
 *     Process "sandwich".
 *
 *     Recipes requiring sandwich:
 *
 *         burger
 *
 *     Update:
 *
 *         remainingIngredients[burger] = 1 - 1 = 0
 *
 *     Burger is now ready.
 *
 *     Add burger to result.
 *
 *     Add burger to queue.
 *
 *     Queue:
 *
 *         burger
 *
 *     Result:
 *
 *         [bread, sandwich, burger]
 *
 *
 * ITERATION 6:
 *
 *     Process "burger".
 *
 *     No recipe requires burger.
 *
 *     Nothing else happens.
 *
 *     Queue becomes empty.
 *
 *
 * FINAL ANSWER:
 *
 *     ["bread", "sandwich", "burger"]
 *
 *
 * ========================================================================
 * 6. WHY DOES THIS HANDLE CYCLES?
 * ========================================================================
 *
 * The problem explicitly says:
 *
 *     Two recipes may contain each other in their ingredients.
 *
 * This means the dependency graph may contain cycles.
 *
 * Example:
 *
 *     recipes = ["bread", "sandwich"]
 *
 *     ingredients = [
 *         ["sandwich", "flour"],
 *         ["bread", "meat"]
 *     ]
 *
 *     supplies = ["flour", "meat"]
 *
 * Dependencies:
 *
 *     sandwich -> bread
 *     bread    -> sandwich
 *
 * Both recipes depend on each other.
 *
 * Initial counts:
 *
 *     bread    = 2
 *     sandwich = 2
 *
 * Queue:
 *
 *     flour, meat
 *
 * Process flour:
 *
 *     bread = 1
 *
 * Process meat:
 *
 *     sandwich = 1
 *
 * Queue becomes empty.
 *
 * Neither recipe reaches zero.
 *
 * Therefore:
 *
 *     Neither bread nor sandwich can be prepared.
 *
 * Result:
 *
 *     []
 *
 *
 * WHY IS THIS CORRECT?
 *
 * A recipe in a cycle cannot become available until another recipe
 * in the same dependency cycle becomes available.
 *
 * But none of them can become available first.
 *
 * Kahn's algorithm naturally leaves these unresolved recipes unprocessed.
 *
 *
 * IMPORTANT:
 *
 * A cycle does not mean every recipe in the entire graph is impossible.
 *
 * There may be independent recipes that can still be prepared.
 *
 * Example:
 *
 *     Recipe A <-> Recipe B
 *
 *     Recipe C requires only flour.
 *
 * If flour is supplied:
 *
 *     Recipe C can still be prepared.
 *
 * Kahn's algorithm processes whatever can be unlocked and leaves
 * only the impossible dependencies unresolved.
 *
 *
 * ------------------------------------------------------------------------
 * WHAT ABOUT AN INGREDIENT THAT IS NEITHER A SUPPLY NOR A RECIPE?
 * ------------------------------------------------------------------------
 *
 * Example:
 *
 *     recipes = ["bread"]
 *
 *     ingredients = [
 *         ["yeast", "flour"]
 *     ]
 *
 *     supplies = ["yeast"]
 *
 * Flour:
 *
 *     - Is not initially available.
 *     - Is not a recipe that can be prepared.
 *
 * Therefore, flour is never added to the queue.
 *
 * Bread's remaining ingredient count never reaches zero.
 *
 * Bread cannot be prepared.
 *
 *
 * ========================================================================
 * 7. WHY DO WE NOT NEED A VISITED SET?
 * ========================================================================
 *
 * In many graph traversals, we use a visited set to avoid processing
 * the same node multiple times.
 *
 * Here, the queue contains available ingredients.
 *
 * Could a recipe be added multiple times?
 *
 * No.
 *
 * A recipe is added only when:
 *
 *     remainingIngredients[recipe] == 0
 *
 * Each recipe's ingredient list contains no duplicates.
 *
 * Also, every available ingredient is processed only once:
 *
 *     - Each initial supply is inserted once.
 *
 *     - Each successfully prepared recipe is inserted once.
 *
 * Therefore, each required ingredient contributes exactly once
 * to each recipe's remaining count.
 *
 * No separate visited set is required.
 *
 *
 * ========================================================================
 * 8. TIME AND SPACE COMPLEXITY
 * ========================================================================
 *
 * Let:
 *
 *     R = Number of recipes.
 *
 *     S = Number of initial supplies.
 *
 *     M = Total number of ingredient entries across all recipes.
 *
 *         M = sum of ingredients[i].length
 *
 *
 * BUILD INGREDIENT -> RECIPES MAPPING:
 *
 *     Every ingredient entry is processed once.
 *
 *     O(M)
 *
 *
 * INITIALIZE QUEUE:
 *
 *     Add every initial supply once.
 *
 *     O(S)
 *
 *
 * PROCESS QUEUE:
 *
 *     Each initial supply is processed at most once.
 *
 *     Each successfully created recipe is processed at most once.
 *
 *     Total queue elements:
 *
 *         O(S + R)
 *
 *
 * PROCESS DEPENDENCY MAPPING:
 *
 *     Each ingredient occurrence belongs to exactly one recipe.
 *
 *     When its ingredient becomes available, its corresponding
 *     mapping entry is processed once.
 *
 *     Therefore, total mapping-list processing:
 *
 *         O(M)
 *
 *
 * TOTAL EXPECTED TIME:
 *
 *     O(R + S + M)
 *
 * HashMap operations are expected O(1) on average.
 *
 *
 * SPACE COMPLEXITY:
 *
 * ingredientToRecipes:
 *
 *     O(M)
 *
 * remainingIngredients:
 *
 *     O(R)
 *
 * queue:
 *
 *     O(S + R)
 *
 * result:
 *
 *     O(R)
 *
 * Total:
 *
 *     O(R + S + M)
 *
 * This is essentially linear in the input size.
 *
 *
 * ========================================================================
 * 9. APPROACH 2: REPEATED SCANNING / SIMULATION
 * ========================================================================
 *
 * This is a simple approach that does not explicitly use graph
 * algorithms.
 *
 * CORE IDEA:
 *
 * Repeatedly scan all recipes.
 *
 * If all ingredients of a recipe are available:
 *
 *     1. Add the recipe to the result.
 *
 *     2. Add the recipe to the available ingredients set.
 *
 * Continue until a complete scan produces no new recipe.
 *
 *
 * ALGORITHM:
 *
 *     available = Set(supplies)
 *
 *     while we can make progress:
 *
 *         progress = false
 *
 *         for every recipe:
 *
 *             if recipe is not already prepared:
 *
 *                 check whether all ingredients are in available
 *
 *                 if all are available:
 *
 *                     mark recipe prepared
 *
 *                     add recipe to result
 *
 *                     add recipe to available
 *
 *                     progress = true
 *
 *     return result
 *
 *
 * WHY DOES THIS WORK?
 *
 * We repeatedly apply the rule:
 *
 *     If all required ingredients are available, make the recipe.
 *
 * Every time we successfully prepare a recipe, we may unlock more recipes.
 *
 * When a complete pass creates no recipe, no further recipe can become
 * available.
 *
 *
 * TIME COMPLEXITY:
 *
 * Let:
 *
 *     R = Number of recipes.
 *
 *     M = Total number of ingredient entries.
 *
 * A single complete scan costs:
 *
 *     O(R + M)
 *
 * In the worst case, only one recipe becomes available per scan.
 *
 * Therefore, we may need O(R) productive scans and one final
 * unsuccessful scan.
 *
 * Total:
 *
 *     O(R * (R + M))
 *
 * Since every recipe has at least one ingredient, M >= R.
 *
 * We can simplify this to:
 *
 *     O(R * M)
 *
 * SPACE COMPLEXITY:
 *
 *     Available set: O(S + R)
 *
 *     Prepared array: O(R)
 *
 *     Result: O(R)
 *
 * This approach is easy to understand and works for the small constraints,
 * but Kahn's algorithm is more efficient.
 *
 *
 * ========================================================================
 * 10. APPROACH 3: DFS + MEMOIZATION + CYCLE DETECTION
 * ========================================================================
 *
 * Another possible approach is to recursively check whether a recipe
 * can be prepared.
 *
 * Define:
 *
 *     canMake(recipe)
 *
 * Returns true if this recipe can eventually be prepared.
 *
 *
 * LOGIC:
 *
 * To prepare recipe A:
 *
 *     1. Check every required ingredient.
 *
 *     2. If an ingredient is an initial supply:
 *
 *            It is available.
 *
 *     3. Otherwise, if the ingredient is another recipe:
 *
 *            Recursively check whether that recipe can be prepared.
 *
 *     4. If any ingredient cannot be obtained:
 *
 *            The current recipe cannot be prepared.
 *
 *     5. If all ingredients can be obtained:
 *
 *            The current recipe can be prepared.
 *
 *
 * WHY DO WE NEED THREE STATES?
 *
 * We need to distinguish:
 *
 *     0 = UNKNOWN
 *         We have not evaluated this recipe.
 *
 *     1 = VISITING
 *         We are currently evaluating this recipe.
 *
 *     2 = CAN_BE_MADE
 *         We have determined that it can be prepared.
 *
 *     3 = CANNOT_BE_MADE
 *         We have determined that it cannot be prepared.
 *
 *
 * WHY IS VISITING IMPORTANT?
 *
 * Consider:
 *
 *     A requires B.
 *     B requires A.
 *
 * DFS:
 *
 *     canMake(A)
 *         canMake(B)
 *             canMake(A)
 *
 * But A is already VISITING.
 *
 * We have found a dependency cycle.
 *
 * Neither recipe can be prepared from the available supplies.
 *
 * Therefore, return false.
 *
 *
 * IMPORTANT:
 *
 * The DFS result is memoized.
 *
 * Once we determine whether a recipe can be prepared, we do not
 * need to evaluate its ingredients again.
 *
 *
 * TIME COMPLEXITY:
 *
 * Each recipe is evaluated at most once.
 *
 * Each ingredient entry is examined at most once for its recipe.
 *
 * Expected:
 *
 *     O(R + S + M)
 *
 * SPACE COMPLEXITY:
 *
 * Recipe lookup:
 *
 *     O(R)
 *
 * Supplies set:
 *
 *     O(S)
 *
 * DFS state:
 *
 *     O(R)
 *
 * Recursion stack:
 *
 *     O(R)
 *
 * Total:
 *
 *     O(R + S + M)
 *
 *
 * IMPORTANT:
 *
 * Here R <= 100, so recursive DFS is safe for the given constraints.
 *
 * However, Kahn's algorithm is still the more natural solution because
 * the problem is fundamentally about repeatedly unlocking dependencies.
 *
 *
 * ========================================================================
 * 11. APPROACH COMPARISON
 * ========================================================================
 *
 * Approach                         Time Complexity
 * ---------------------------------------------------------------
 * Repeated scanning                O(R * (R + M))
 *
 * Kahn's algorithm                 O(R + S + M) expected
 *
 * DFS + memoization                O(R + S + M) expected
 *
 *
 * RECOMMENDATION:
 *
 *     1. Use Kahn's algorithm for the actual problem.
 *
 *     2. Understand repeated scanning as the straightforward baseline.
 *
 *     3. Learn DFS + memoization to understand recursive dependency
 *        resolution and cycle detection.
 *
 *
 * ========================================================================
 * 12. IMPORTANT EDGE CASES
 * ========================================================================
 *
 * CASE 1: Every ingredient is initially available.
 *
 *     recipes = ["bread"]
 *
 *     ingredients = [["yeast", "flour"]]
 *
 *     supplies = ["yeast", "flour"]
 *
 *     Result = ["bread"]
 *
 *
 * CASE 2: Missing ingredient.
 *
 *     recipes = ["bread"]
 *
 *     ingredients = [["yeast", "flour"]]
 *
 *     supplies = ["yeast"]
 *
 *     Result = []
 *
 *
 * CASE 3: Dependency chain.
 *
 *     A requires flour.
 *     B requires A.
 *     C requires B.
 *
 *     supplies = [flour]
 *
 *     Result = [A, B, C]
 *
 *
 * CASE 4: Independent recipes.
 *
 *     A requires flour.
 *     B requires yeast.
 *
 *     supplies = [flour, yeast]
 *
 *     Both can be prepared.
 *
 *
 * CASE 5: Circular dependency.
 *
 *     A requires B.
 *     B requires A.
 *
 *     supplies = []
 *
 *     Result = []
 *
 *
 * CASE 6: Circular dependency with an independent recipe.
 *
 *     A requires B.
 *     B requires A.
 *     C requires flour.
 *
 *     supplies = [flour]
 *
 *     Result = [C]
 *
 *     A and B remain impossible, but C is independent.
 *
 *
 * CASE 7: Recipe depends on an impossible recipe.
 *
 *     A requires B.
 *     B requires A.
 *     C requires A and flour.
 *
 *     supplies = [flour]
 *
 *     Result = []
 *
 *     C cannot be prepared because A cannot be prepared.
 *
 *
 * CASE 8: A recipe is also required by multiple recipes.
 *
 *     A requires flour.
 *     B requires A.
 *     C requires A.
 *
 *     Once A is created, both B and C can use it.
 *
 *     We process A once, but it can unlock multiple recipes.
 *
 *
 * ========================================================================
 * 13. FINAL INTERVIEW TAKEAWAY
 * ========================================================================
 *
 * Whenever a problem describes:
 *
 *     - Tasks depending on other tasks.
 *     - Recipes depending on ingredients.
 *     - A dependency becoming available after its prerequisites.
 *     - Unlocking further tasks after completing one task.
 *     - Possible circular dependencies.
 *
 * Think about:
 *
 *     KAHN'S ALGORITHM / TOPOLOGICAL SORT.
 *
 *
 * THE CORE MODEL:
 *
 *     ingredient -> recipe
 *
 *
 * THE CORE STATE:
 *
 *     remainingIngredients[recipe]
 *
 *
 * THE CORE TRANSITION:
 *
 *     When an ingredient becomes available:
 *
 *         remainingIngredients[recipe]--
 *
 *     When:
 *
 *         remainingIngredients[recipe] == 0
 *
 *     The recipe becomes available:
 *
 *         result.add(recipe)
 *         queue.offer(recipe)
 *
 *
 * The queue starts with supplies and grows as recipes are prepared.
 *
 * This is a classic dependency-resolution / topological-processing
 * problem.
 */


import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;


class Solution {


    /*
     * =====================================================================
     * APPROACH 1: KAHN'S ALGORITHM
     * =====================================================================
     *
     * RECOMMENDED SOLUTION
     *
     * Time Complexity:
     *
     *     O(R + S + M) expected
     *
     * Space Complexity:
     *
     *     O(R + S + M)
     *
     * Where:
     *
     *     R = Number of recipes.
     *
     *     S = Number of initial supplies.
     *
     *     M = Total number of ingredient entries across all recipes.
     *
     *
     * LeetCode method:
     *
     *     findAllRecipes(
     *         String[] recipes,
     *         List<List<String>> ingredients,
     *         String[] supplies
     *     )
     */
    public List<String> findAllRecipes(
            String[] recipes,
            List<List<String>> ingredients,
            String[] supplies) {

        int numberOfRecipes = recipes.length;


        /*
         * ---------------------------------------------------------------
         * STEP 1: BUILD INGREDIENT -> RECIPES MAPPING
         * ---------------------------------------------------------------
         *
         * ingredientToRecipes tells us:
         *
         *     Which recipes require a particular ingredient?
         *
         * Example:
         *
         *     recipes = ["bread", "sandwich"]
         *
         *     ingredients = [
         *         ["yeast", "flour"],
         *         ["bread", "meat"]
         *     ]
         *
         * Mapping:
         *
         *     yeast -> [0]
         *     flour -> [0]
         *     bread -> [1]
         *     meat  -> [1]
         *
         * We store recipe indexes instead of recipe names because
         * we need to update the remaining ingredient count directly.
         */
        Map<String, List<Integer>> ingredientToRecipes =
                new HashMap<>();


        /*
         * remainingIngredients[i]:
         *
         * Number of ingredients that recipe i still needs.
         *
         * Initially, every required ingredient is unavailable.
         *
         * As ingredients become available, this count decreases.
         *
         * When the count reaches zero, the recipe can be prepared.
         */
        int[] remainingIngredients = new int[numberOfRecipes];


        /*
         * Process every recipe.
         */
        for (int recipeIndex = 0;
             recipeIndex < numberOfRecipes;
             recipeIndex++) {

            /*
             * Get all ingredients required by this recipe.
             */
            List<String> requiredIngredients =
                    ingredients.get(recipeIndex);


            /*
             * Initially, the recipe needs every ingredient in its list.
             */
            remainingIngredients[recipeIndex] =
                    requiredIngredients.size();


            /*
             * Add this recipe to the dependency list of each ingredient.
             *
             * If ingredient becomes available, this recipe's remaining
             * ingredient count must be decremented.
             */
            for (String ingredient : requiredIngredients) {

                ingredientToRecipes
                        .computeIfAbsent(
                                ingredient,
                                ignored -> new ArrayList<>()
                        )
                        .add(recipeIndex);
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 2: INITIALIZE QUEUE WITH SUPPLIES
         * ---------------------------------------------------------------
         *
         * Every initial supply is available immediately.
         *
         * Later, successfully prepared recipes will also be added
         * to this queue because they become available ingredients.
         *
         * Therefore, the queue represents:
         *
         *     ALL INGREDIENTS THAT HAVE BECOME AVAILABLE.
         */
        Queue<String> availableQueue = new ArrayDeque<>();


        /*
         * Add every initially available ingredient.
         */
        for (String supply : supplies) {

            availableQueue.offer(supply);
        }


        /*
         * Stores every recipe that we successfully prepare.
         */
        List<String> result = new ArrayList<>();


        /*
         * ---------------------------------------------------------------
         * STEP 3: PROCESS AVAILABLE INGREDIENTS
         * ---------------------------------------------------------------
         *
         * Initially, the queue contains only supplies.
         *
         * As recipes become available, their names are also added.
         *
         * We continue until no more ingredients can be processed.
         */
        while (!availableQueue.isEmpty()) {

            /*
             * Get an ingredient that is now available.
             *
             * Initially, this is one of the supplies.
             *
             * Later, it may be a recipe that we have just prepared.
             */
            String availableIngredient = availableQueue.poll();


            /*
             * Find all recipes requiring this ingredient.
             *
             * There might be no recipe depending on this ingredient.
             *
             * Example:
             *
             *     supplies = ["corn"]
             *
             * If no recipe requires corn, nothing needs to happen.
             */
            List<Integer> dependentRecipes =
                    ingredientToRecipes.get(availableIngredient);


            /*
             * No dependent recipe:
             *
             * Move to the next available ingredient.
             */
            if (dependentRecipes == null) {
                continue;
            }


            /*
             * -----------------------------------------------------------
             * STEP 4: UPDATE EVERY DEPENDENT RECIPE
             * -----------------------------------------------------------
             *
             * The current ingredient is now available.
             *
             * Therefore, it satisfies one requirement of every recipe
             * that depends on it.
             */
            for (int recipeIndex : dependentRecipes) {

                /*
                 * One more required ingredient is now available.
                 *
                 * Decrement the number of remaining ingredients.
                 */
                remainingIngredients[recipeIndex]--;


                /*
                 * -------------------------------------------------------
                 * STEP 5: CHECK WHETHER THE RECIPE IS READY
                 * -------------------------------------------------------
                 *
                 * If the remaining count becomes zero:
                 *
                 *     Every required ingredient is available.
                 *
                 * Therefore, we can prepare this recipe.
                 */
                if (remainingIngredients[recipeIndex] == 0) {

                    /*
                     * Get the recipe name.
                     */
                    String preparedRecipe = recipes[recipeIndex];


                    /*
                     * Add this recipe to the result.
                     */
                    result.add(preparedRecipe);


                    /*
                     * IMPORTANT:
                     *
                     * A prepared recipe becomes a new available ingredient.
                     *
                     * Therefore, add it to the same queue.
                     *
                     * This may unlock other recipes that depend on it.
                     */
                    availableQueue.offer(preparedRecipe);
                }
            }
        }


        /*
         * The queue is empty.
         *
         * This means no more recipes can be unlocked using the
         * ingredients currently available.
         *
         * Recipes that depend on missing ingredients or unresolved
         * dependency cycles remain unprepared.
         */
        return result;
    }


    /*
     * =====================================================================
     * APPROACH 2: REPEATED SCANNING / SIMULATION
     * =====================================================================
     *
     * Straightforward baseline solution.
     *
     * Time Complexity:
     *
     *     O(R * (R + M))
     *
     * Space Complexity:
     *
     *     O(R + S)
     *
     *
     * CORE IDEA:
     *
     * Repeatedly scan all recipes.
     *
     * If every ingredient of a recipe is available:
     *
     *     1. Prepare the recipe.
     *     2. Add it to the result.
     *     3. Add its name to the available ingredients set.
     *
     * Stop when a full scan produces no new recipe.
     *
     *
     * This approach does not need an explicit dependency graph.
     *
     * However, it may repeatedly examine recipes whose ingredients
     * have not changed.
     */
    public List<String> findAllRecipesUsingRepeatedScanning(
            String[] recipes,
            List<List<String>> ingredients,
            String[] supplies) {

        int numberOfRecipes = recipes.length;


        /*
         * ---------------------------------------------------------------
         * STEP 1: INITIALIZE AVAILABLE INGREDIENTS
         * ---------------------------------------------------------------
         *
         * HashSet provides expected O(1) contains() and add() operations.
         *
         * Initially, all supplies are available.
         */
        Set<String> availableIngredients =
                new HashSet<>(Arrays.asList(supplies));


        /*
         * prepared[i] indicates whether recipe i has already been made.
         *
         * This ensures that we do not add the same recipe multiple times.
         */
        boolean[] prepared = new boolean[numberOfRecipes];


        /*
         * Stores all recipes that can be prepared.
         */
        List<String> result = new ArrayList<>();


        /*
         * ---------------------------------------------------------------
         * STEP 2: REPEATEDLY SCAN ALL RECIPES
         * ---------------------------------------------------------------
         *
         * progress tells us whether we successfully prepared at least
         * one new recipe during the current scan.
         *
         * If no recipe is prepared during a complete scan, we are done.
         */
        boolean progress = true;


        while (progress) {

            /*
             * Assume that no recipe will be prepared during this scan.
             *
             * If we successfully prepare a recipe, set this to true.
             */
            progress = false;


            /*
             * Check every recipe.
             */
            for (int recipeIndex = 0;
                 recipeIndex < numberOfRecipes;
                 recipeIndex++) {

                /*
                 * Already prepared:
                 *
                 * Do not process it again.
                 */
                if (prepared[recipeIndex]) {
                    continue;
                }


                /*
                 * Get the required ingredients.
                 */
                List<String> requiredIngredients =
                        ingredients.get(recipeIndex);


                /*
                 * Check whether every ingredient is available.
                 */
                boolean allIngredientsAvailable = true;


                for (String ingredient : requiredIngredients) {

                    /*
                     * One missing ingredient means the recipe cannot
                     * be prepared yet.
                     */
                    if (!availableIngredients.contains(ingredient)) {

                        allIngredientsAvailable = false;

                        break;
                    }
                }


                /*
                 * If at least one ingredient is missing, try this
                 * recipe again during a future scan.
                 */
                if (!allIngredientsAvailable) {
                    continue;
                }


                /*
                 * -------------------------------------------------------
                 * PREPARE THE RECIPE
                 * -------------------------------------------------------
                 *
                 * All required ingredients are available.
                 */
                String preparedRecipe = recipes[recipeIndex];


                /*
                 * Mark the recipe as prepared.
                 */
                prepared[recipeIndex] = true;


                /*
                 * Add it to the result.
                 */
                result.add(preparedRecipe);


                /*
                 * Make the prepared recipe available as an ingredient.
                 *
                 * This may unlock other recipes during the current scan
                 * or during the next scan.
                 */
                availableIngredients.add(preparedRecipe);


                /*
                 * At least one new recipe was prepared during this scan.
                 *
                 * We need another iteration because this recipe may
                 * unlock recipes that were already examined earlier.
                 */
                progress = true;
            }
        }


        /*
         * No more recipes can be prepared.
         */
        return result;
    }


    /*
     * =====================================================================
     * APPROACH 3: DFS + MEMOIZATION + CYCLE DETECTION
     * =====================================================================
     *
     * Alternative recursive solution.
     *
     * Time Complexity:
     *
     *     O(R + S + M) expected
     *
     * Space Complexity:
     *
     *     O(R + S + M)
     *
     *
     * We recursively check whether a recipe can be prepared.
     *
     * State values:
     *
     *     0 = UNKNOWN
     *
     *     1 = VISITING
     *
     *     2 = CAN_BE_MADE
     *
     *     3 = CANNOT_BE_MADE
     *
     *
     * If we encounter a recipe that is already VISITING, we have
     * encountered a dependency cycle.
     *
     * The cycle cannot produce its own first available ingredient,
     * so that dependency chain cannot be prepared.
     *
     * This method is safe for the given constraint of at most 100 recipes.
     */
    public List<String> findAllRecipesUsingDfs(
            String[] recipes,
            List<List<String>> ingredients,
            String[] supplies) {

        int numberOfRecipes = recipes.length;


        /*
         * ---------------------------------------------------------------
         * STEP 1: BUILD RECIPE NAME -> INDEX MAPPING
         * ---------------------------------------------------------------
         *
         * If an ingredient is not an initial supply, it may still be
         * another recipe.
         *
         * This mapping lets us identify that situation quickly.
         *
         * Example:
         *
         *     "bread" -> 0
         *     "sandwich" -> 1
         */
        Map<String, Integer> recipeIndex = new HashMap<>();

        for (int i = 0; i < numberOfRecipes; i++) {

            recipeIndex.put(recipes[i], i);
        }


        /*
         * ---------------------------------------------------------------
         * STEP 2: BUILD INITIAL SUPPLIES SET
         * ---------------------------------------------------------------
         *
         * An ingredient found in this set is immediately available.
         */
        Set<String> availableSupplies =
                new HashSet<>(Arrays.asList(supplies));


        /*
         * ---------------------------------------------------------------
         * STEP 3: INITIALIZE DFS STATES
         * ---------------------------------------------------------------
         *
         * 0 = Not evaluated.
         * 1 = Currently evaluating.
         * 2 = Can be prepared.
         * 3 = Cannot be prepared.
         */
        int[] state = new int[numberOfRecipes];


        /*
         * Stores all recipes that can be prepared.
         */
        List<String> result = new ArrayList<>();


        /*
         * Try every recipe.
         *
         * The DFS helper memoizes the result, so evaluating the same
         * dependency multiple times does not repeat its work.
         */
        for (int recipeIndexValue = 0;
             recipeIndexValue < numberOfRecipes;
             recipeIndexValue++) {

            boolean canMake = canMakeRecipe(
                    recipeIndexValue,
                    recipes,
                    ingredients,
                    recipeIndex,
                    availableSupplies,
                    state
            );


            /*
             * Add recipes that can be prepared.
             */
            if (canMake) {

                result.add(recipes[recipeIndexValue]);
            }
        }

        return result;
    }


    /*
     * Returns true if recipe 'recipeIndexValue' can be prepared.
     *
     * The result is memoized in state[].
     */
    private boolean canMakeRecipe(
            int recipeIndexValue,
            String[] recipes,
            List<List<String>> ingredients,
            Map<String, Integer> recipeIndex,
            Set<String> availableSupplies,
            int[] state) {


        /*
         * ---------------------------------------------------------------
         * CASE 1: ALREADY CAN BE MADE
         * ---------------------------------------------------------------
         *
         * We have already calculated that this recipe can be prepared.
         *
         * Return the cached result.
         */
        if (state[recipeIndexValue] == 2) {
            return true;
        }


        /*
         * ---------------------------------------------------------------
         * CASE 2: ALREADY CANNOT BE MADE
         * ---------------------------------------------------------------
         *
         * We have already calculated that this recipe cannot be prepared.
         *
         * Return the cached result.
         */
        if (state[recipeIndexValue] == 3) {
            return false;
        }


        /*
         * ---------------------------------------------------------------
         * CASE 3: CURRENTLY VISITING
         * ---------------------------------------------------------------
         *
         * We have encountered a recipe that is already present
         * in the current DFS recursion path.
         *
         * This means there is a dependency cycle.
         *
         * Example:
         *
         *     A requires B.
         *     B requires A.
         *
         * DFS:
         *
         *     A -> B -> A
         *
         * The second visit to A finds state[A] == 1.
         *
         * We cannot prepare a recipe by depending on a chain that
         * eventually requires that same recipe to exist first.
         *
         * So this dependency cannot be satisfied.
         *
         * IMPORTANT:
         *
         * We do not modify the state of the currently visiting node here.
         * Its original DFS call will eventually receive false and mark
         * its state as CANNOT_BE_MADE.
         */
        if (state[recipeIndexValue] == 1) {
            return false;
        }


        /*
         * ---------------------------------------------------------------
         * STEP 1: MARK CURRENT RECIPE AS VISITING
         * ---------------------------------------------------------------
         *
         * This allows us to detect a cycle if this recipe is encountered
         * again before the current DFS call finishes.
         */
        state[recipeIndexValue] = 1;


        /*
         * ---------------------------------------------------------------
         * STEP 2: CHECK EVERY REQUIRED INGREDIENT
         * ---------------------------------------------------------------
         *
         * Every ingredient must be available.
         *
         * One unavailable ingredient makes the recipe impossible.
         */
        for (String ingredient : ingredients.get(recipeIndexValue)) {


            /*
             * -----------------------------------------------------------
             * CASE A: INGREDIENT IS AN INITIAL SUPPLY
             * -----------------------------------------------------------
             *
             * Supplies are available immediately.
             *
             * No recursive call is needed.
             */
            if (availableSupplies.contains(ingredient)) {

                continue;
            }


            /*
             * -----------------------------------------------------------
             * CASE B: INGREDIENT IS NOT A RECIPE
             * -----------------------------------------------------------
             *
             * The ingredient is neither:
             *
             *     - An initial supply.
             *     - A recipe that we can potentially prepare.
             *
             * Therefore, it can never become available.
             */
            Integer requiredRecipeIndex =
                    recipeIndex.get(ingredient);


            if (requiredRecipeIndex == null) {

                /*
                 * This recipe cannot be prepared.
                 *
                 * Mark the result as permanently impossible.
                 */
                state[recipeIndexValue] = 3;

                return false;
            }


            /*
             * -----------------------------------------------------------
             * CASE C: INGREDIENT IS ANOTHER RECIPE
             * -----------------------------------------------------------
             *
             * Recursively check whether that recipe can be prepared.
             */
            boolean ingredientCanBePrepared = canMakeRecipe(
                    requiredRecipeIndex,
                    recipes,
                    ingredients,
                    recipeIndex,
                    availableSupplies,
                    state
            );


            /*
             * Every ingredient is mandatory.
             *
             * If even one required recipe cannot be prepared,
             * the current recipe cannot be prepared either.
             */
            if (!ingredientCanBePrepared) {

                state[recipeIndexValue] = 3;

                return false;
            }
        }


        /*
         * ---------------------------------------------------------------
         * STEP 3: ALL INGREDIENTS ARE AVAILABLE
         * ---------------------------------------------------------------
         *
         * We checked every required ingredient.
         *
         * Every ingredient was either:
         *
         *     - An initial supply.
         *     - A recipe that can be prepared.
         *
         * Therefore, this recipe can also be prepared.
         *
         * Cache the successful result.
         */
        state[recipeIndexValue] = 2;

        return true;
    }


    /*
     * =====================================================================
     * FINAL APPROACH COMPARISON
     * =====================================================================
     *
     * APPROACH 1: Kahn's Algorithm
     *
     *     Time:  O(R + S + M) expected
     *     Space: O(R + S + M)
     *
     *     Best fit for the problem.
     *
     *     Uses a queue of available ingredients.
     *
     *     Naturally handles dependencies and cycles.
     *
     *
     * APPROACH 2: Repeated Scanning
     *
     *     Time:  O(R * (R + M))
     *     Space: O(R + S)
     *
     *     Easy baseline solution.
     *
     *     Repeatedly checks whether every recipe can be prepared.
     *
     *
     * APPROACH 3: DFS + Memoization
     *
     *     Time:  O(R + S + M) expected
     *     Space: O(R + S + M)
     *
     *     Recursively resolves recipe dependencies.
     *
     *     Uses three states to detect cycles.
     *
     *
     * =====================================================================
     * WHAT TO SAY IN AN INTERVIEW
     * =====================================================================
     *
     * "I would model this as a dependency-resolution problem.
     *
     *  If an ingredient is required by a recipe, I create a dependency
     *  from that ingredient to the recipe.
     *
     *  For every recipe, I maintain the number of ingredients that are
     *  still unavailable.
     *
     *  I use a queue initialized with all the supplies.
     *
     *  Whenever an ingredient is removed from the queue, I find all
     *  recipes depending on it and decrement their remaining
     *  ingredient counts.
     *
     *  When a recipe's count reaches zero, all its ingredients are
     *  available. I add that recipe to the answer and also enqueue it,
     *  because it can now be used as an ingredient for other recipes.
     *
     *  This is essentially Kahn's topological-processing algorithm.
     *
     *  Any recipe that cannot be unlocked because of a missing ingredient
     *  or a dependency cycle will never enter the answer.
     *
     *  Every ingredient dependency is processed at most once.
     *
     *  Therefore, the expected time complexity is O(R + S + M),
     *  where M is the total number of ingredient entries."
     */
}
