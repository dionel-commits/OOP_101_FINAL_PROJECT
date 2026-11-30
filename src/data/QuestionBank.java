package data;

import model.*;
import exceptions.*;
import ui.*;

import java.util.ArrayList;
import java.util.Arrays;

/** The fixed set of preset missions and questions (see Project Limitations). */
public final class QuestionBank {
    private QuestionBank() { }

    private static MultipleChoiceQuestion mc(String text, Difficulty d, int correct,
                                             String why, String... options) {
        return new MultipleChoiceQuestion(text, d, correct, why, options);
    }

    private static TrueFalseQuestion tf(String text, Difficulty d, boolean answer, String why) {
        return new TrueFalseQuestion(text, d, answer, why);
    }

    public static ArrayList<Mission> createMissions() {
        ArrayList<Mission> missions = new ArrayList<Mission>();

        missions.add(new Mission(1, "Variable Valley", "Variables and Data Types", Difficulty.EASY, 1,
            new ArrayList<Question>(Arrays.asList(
                mc("Which data type stores whole numbers?", Difficulty.EASY, 1,
                   "int stores whole numbers such as 5 or -12.",
                   "String", "int", "boolean", "double"),
                tf("In Java, the double type can store decimal values.", Difficulty.EASY, true,
                   "double holds numbers with decimals, like 3.14."),
                mc("What value does this store?\n   int x = 7 / 2;", Difficulty.MEDIUM, 2,
                   "Both numbers are int, so Java does integer division and drops the .5.",
                   "3.5", "4", "3", "3.0"),
                mc("Which of these is a valid variable declaration?", Difficulty.MEDIUM, 1,
                   "Names cannot start with a digit or contain '-', and the type is int, not integer.",
                   "int 2score = 5;", "int score = 5;", "int score-1 = 5;", "integer score = 5;"),
                mc("What does this print?\n   int a = 5;\n   int b = a++ + 2;\n   System.out.println(a + \" \" + b);",
                   Difficulty.HARD, 1,
                   "a++ uses 5 first (so b = 7), then a becomes 6.",
                   "5 7", "6 7", "6 8", "5 8")))));

        missions.add(new Mission(2, "Conditional Cave", "Conditionals (if / else)", Difficulty.EASY, 1,
            new ArrayList<Question>(Arrays.asList(
                tf("The block of  if (x > 5)  runs only when x is greater than 5.", Difficulty.EASY, true,
                   "An if block runs only when its condition is true."),
                mc("Which keyword gives the alternative branch when the if condition is false?", Difficulty.EASY, 0,
                   "Java uses else (there is no 'then', 'otherwise' or 'elif').",
                   "else", "then", "otherwise", "elif"),
                mc("What is printed?\n   int n = 10;\n   if (n > 5 && n < 8) System.out.println(\"A\");\n"
                   + "   else if (n >= 10) System.out.println(\"B\");\n   else System.out.println(\"C\");",
                   Difficulty.MEDIUM, 1,
                   "n > 5 is true but n < 8 is false, so the first test fails; n >= 10 is true, so B prints.",
                   "A", "B", "C", "Nothing"),
                tf("In Java, a single = is used to compare two values inside an if condition.", Difficulty.MEDIUM, false,
                   "= assigns a value. Use == to compare."),
                mc("What happens?\n   int x = 4;\n   if (x % 2 == 0 || x / 0 > 1) System.out.println(\"Even\");",
                   Difficulty.HARD, 0,
                   "|| short-circuits: x % 2 == 0 is already true, so x / 0 is never evaluated.",
                   "Prints Even", "ArithmeticException", "Compile error", "Prints nothing")))));

        missions.add(new Mission(3, "Loop Lagoon", "Loops", Difficulty.MEDIUM, 2,
            new ArrayList<Question>(Arrays.asList(
                mc("Which loop is guaranteed to run its body at least once?", Difficulty.EASY, 2,
                   "do-while checks its condition AFTER the body.",
                   "for", "while", "do-while", "for-each"),
                tf("for (int i = 0; i < 3; i++) runs its body exactly 3 times.", Difficulty.EASY, true,
                   "i takes the values 0, 1 and 2."),
                mc("What is printed?\n   int sum = 0;\n   for (int i = 1; i <= 4; i++) sum += i;\n   System.out.println(sum);",
                   Difficulty.MEDIUM, 2,
                   "1 + 2 + 3 + 4 = 10.",
                   "4", "6", "10", "24"),
                mc("What does break do inside a loop?", Difficulty.MEDIUM, 1,
                   "break leaves the loop immediately. (continue skips to the next round.)",
                   "Skips one round", "Exits the loop immediately", "Restarts the loop", "Pauses the loop"),
                mc("What is printed?\n   int count = 0;\n   for (int i = 0; i < 5; i++) {\n"
                   + "       if (i % 2 == 0) continue;\n       count += i;\n   }\n   System.out.println(count);",
                   Difficulty.HARD, 0,
                   "Even i are skipped, so only i = 1 and i = 3 are added: 1 + 3 = 4.",
                   "4", "6", "10", "0")))));

        missions.add(new Mission(4, "Array Archipelago", "Arrays", Difficulty.MEDIUM, 2,
            new ArrayList<Question>(Arrays.asList(
                mc("What is the index of the FIRST element of a Java array?", Difficulty.EASY, 1,
                   "Java arrays are zero-indexed.",
                   "1", "0", "-1", "It depends"),
                tf("int[] a = new int[5]; creates an array that holds 5 ints.", Difficulty.EASY, true,
                   "The number in brackets is the array length."),
                mc("What is printed?\n   int[] nums = {4, 8, 15, 16};\n   System.out.println(nums[nums.length - 1]);",
                   Difficulty.MEDIUM, 2,
                   "length is 4, so the last index is 3, which holds 16.",
                   "4", "15", "16", "An exception"),
                mc("Which exception is thrown when you use an index outside the array?", Difficulty.MEDIUM, 1,
                   "ArrayIndexOutOfBoundsException is thrown for a bad index.",
                   "NullPointerException", "ArrayIndexOutOfBoundsException",
                   "NumberFormatException", "ArithmeticException"),
                mc("What is printed?\n   int[] a = {2, 5, 1, 4};\n   int total = 0;\n"
                   + "   for (int i = 0; i < a.length; i += 2) total += a[i];\n   System.out.println(total);",
                   Difficulty.HARD, 0,
                   "i jumps by 2, so only a[0] = 2 and a[2] = 1 are added: 3.",
                   "3", "7", "12", "9")))));

        missions.add(new Mission(5, "Function Forest", "Methods / Functions", Difficulty.HARD, 3,
            new ArrayList<Question>(Arrays.asList(
                mc("Which keyword means a method returns no value?", Difficulty.EASY, 1,
                   "void means the method returns nothing.",
                   "null", "void", "empty", "none"),
                tf("A method declared with return type int must return an int value.", Difficulty.EASY, true,
                   "The compiler enforces that the declared return type is honored."),
                mc("Given:  static int square(int n) { return n * n; }\nWhat is  square(5) + 1 ?",
                   Difficulty.MEDIUM, 1,
                   "square(5) is 25, and 25 + 1 = 26.",
                   "25", "26", "11", "6"),
                mc("Two methods share a name but have different parameters. This is called:", Difficulty.MEDIUM, 1,
                   "Same name + different parameter lists = overloading.",
                   "Overriding", "Overloading", "Overwriting", "Recursion"),
                mc("What does f(4) return?\n   static int f(int n) {\n       if (n <= 1) return 1;\n"
                   + "       return n * f(n - 1);\n   }",
                   Difficulty.HARD, 2,
                   "f(4) = 4 * 3 * 2 * 1 = 24 (this is factorial).",
                   "10", "16", "24", "4")))));

        missions.add(new Mission(6, "Debug Dungeon", "Debugging", Difficulty.HARD, 3,
            new ArrayList<Question>(Arrays.asList(
                mc("A missing semicolon is which kind of error?", Difficulty.EASY, 0,
                   "The compiler catches it before the program runs: a syntax error.",
                   "Syntax (compile-time) error", "Runtime error", "Logic error", "Not an error"),
                tf("A logic error stops your program from compiling.", Difficulty.EASY, false,
                   "A logic error compiles and runs, but gives wrong results."),
                mc("What happens?\n   String s = null;\n   System.out.println(s.length());",
                   Difficulty.MEDIUM, 0,
                   "Calling a method on null throws a NullPointerException.",
                   "NullPointerException", "ArithmeticException", "Prints 0", "Compile error"),
                mc("This loop should print 1 to 3 but never stops. Best fix?\n   int i = 1;\n"
                   + "   while (i <= 3) {\n       System.out.println(i);\n   }",
                   Difficulty.MEDIUM, 1,
                   "Nothing changes i, so the condition stays true forever. Add i++ inside the loop.",
                   "Change <= to <", "Add i++ inside the loop", "Change while to if", "Make i a double"),
                mc("We want the average of 3 and 4 to be 3.5, but this prints 3.0. Which line fixes it?\n"
                   + "   double avg = (3 + 4) / 2;",
                   Difficulty.HARD, 0,
                   "(3 + 4) / 2 is integer division. Dividing by 2.0 makes it decimal division.",
                   "double avg = (3 + 4) / 2.0;", "double avg = (double) (3 + 4 / 2);",
                   "double avg = 7 / 2;", "int avg = 7 / 2.0;")))));

        AdvancedMissions.addTo(missions);   // levels 7 - 26 (rest of Map 1 and all of Map 2)
        return missions;
    }
}
