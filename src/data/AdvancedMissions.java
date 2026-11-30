package data;

import model.*;
import exceptions.*;
import ui.*;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * The later levels. Map 1 (Green Meadow) continues with levels 7 - 16 and Map 2 (Frostpeak)
 * holds levels 17 - 26. Every level has 5 questions that climb from Easy to Hard.
 */
final class AdvancedMissions {
    private AdvancedMissions() { }

    private static MultipleChoiceQuestion mc(String text, Difficulty d, int correct, String why, String... options) {
        return new MultipleChoiceQuestion(text, d, correct, why, options);
    }

    private static TrueFalseQuestion tf(String text, Difficulty d, boolean answer, String why) {
        return new TrueFalseQuestion(text, d, answer, why);
    }

    private static void level(ArrayList<Mission> list, int id, String title, String topic, Difficulty d, Question... qs) {
        int requiredLevel = 1 + (id - 1) / 2;    // two levels per player level, like levels 1 - 6
        list.add(new Mission(id, title, topic, d, requiredLevel, new ArrayList<Question>(Arrays.asList(qs))));
    }

    static void addTo(ArrayList<Mission> m) {
        final Difficulty E = Difficulty.EASY, M = Difficulty.MEDIUM, H = Difficulty.HARD;

        // ================================================================ MAP 1: levels 7 - 16

        level(m, 7, "String Shore", "Strings", M,
            mc("Which type holds text in Java?", E, 1, "String (with a capital S) holds text.",
               "char", "String", "text", "str"),
            tf("Text in a String is written between double quotes, like \"hello\".", E, true,
               "Double quotes make a String. Single quotes make a single char."),
            mc("What does this print?\n   String s = \"Java\";\n   System.out.println(s.length());", M, 1,
               "length() counts the characters: J, a, v, a = 4.", "3", "4", "5", "Java"),
            mc("What is  \"hello\".charAt(1) ?", M, 1,
               "Positions start at 0, so index 1 is the second letter: 'e'.", "'h'", "'e'", "'l'", "\"el\""),
            mc("What does this print?\n   String a = \"hi\";\n   String b = new String(\"hi\");\n   System.out.println(a == b);",
               H, 1, "== compares where the objects are, and new String makes a separate object. Use equals() to compare text.",
               "true", "false", "hi", "Compile error"));

        level(m, 8, "Operator Oasis", "Operators", M,
            mc("What is  10 % 3 ?", E, 1, "% gives the remainder: 10 = 3 * 3 + 1.", "0", "1", "3", "3.33"),
            tf("The expression  5 == 5  gives the value true.", E, true, "== checks if two values are equal."),
            mc("What does this print?\n   int x = 5;\n   x += 3;\n   System.out.println(x);", M, 2,
               "x += 3 means x = x + 3, so x becomes 8.", "5", "3", "8", "53"),
            mc("What is the value of  true && false || true ?", M, 0,
               "&& is done first: (true && false) is false, then false || true is true.",
               "true", "false", "null", "Compile error"),
            mc("What does this print?\n   int i = 3;\n   int j = ++i * 2;\n   System.out.println(i + \" \" + j);", H, 1,
               "++i adds 1 first, so i is 4 and j is 4 * 2 = 8.", "3 6", "4 8", "4 6", "3 8"));

        level(m, 9, "Switch Summit", "Switch and nested ifs", M,
            mc("Which keyword ends a case so the switch does not fall through?", E, 2,
               "break leaves the switch.", "stop", "exit", "break", "return"),
            tf("A switch can have a default case that runs when no case matches.", E, true,
               "default is the \"else\" of a switch."),
            mc("What prints?\n   int d = 2;\n   switch (d) {\n       case 1: System.out.print(\"A\");\n"
               + "       case 2: System.out.print(\"B\");\n       case 3: System.out.print(\"C\"); break;\n"
               + "       default: System.out.print(\"D\");\n   }", M, 1,
               "Case 2 has no break, so it falls into case 3 and prints B then C.", "B", "BC", "BCD", "C"),
            mc("Which correctly checks that n is between 1 and 10?", M, 1,
               "Each comparison needs its own variable, joined with &&.",
               "1 <= n <= 10", "n >= 1 && n <= 10", "n >= 1 & <= 10", "n in 1..10"),
            mc("What prints?\n   int a = 5, b = 10;\n   if (a > 3) {\n       if (b < 5) System.out.println(\"X\");\n"
               + "       else System.out.println(\"Y\");\n   } else System.out.println(\"Z\");", H, 1,
               "a > 3 is true, so we go inside. b < 5 is false, so the inner else prints Y.", "X", "Y", "Z", "Nothing"));

        level(m, 10, "Class Castle", "Classes and objects", M,
            mc("Which keyword creates a new object?", E, 0, "new builds an object from a class.",
               "new", "create", "make", "object"),
            tf("A class is a blueprint, and an object is one thing built from it.", E, true,
               "One class can make many objects."),
            mc("Class Dog has a method bark(). How do you call it on a Dog named d?", M, 1,
               "Use the object, a dot, then the method name.", "bark(d);", "d.bark();", "Dog.bark(d);", "d->bark();"),
            mc("What is a field?", M, 1, "Fields are the variables that live inside a class and describe each object.",
               "A method that returns a value", "A variable declared inside a class", "A loop inside main", "A comment"),
            mc("What prints?\n   class Box { int size = 1; }\n   Box a = new Box();\n   Box b = a;\n   b.size = 9;\n"
               + "   System.out.println(a.size);", H, 1,
               "b = a copies the reference, so a and b are the same object.", "1", "9", "0", "Compile error"));

        level(m, 11, "Constructor Cliffs", "Constructors and this", H,
            mc("What is the name of a constructor?", E, 1, "A constructor always has the same name as its class.",
               "init", "The same as the class", "constructor", "new"),
            tf("A constructor has a return type such as void.", E, false,
               "Constructors have no return type at all, not even void."),
            mc("What does  this  mean inside a constructor?", M, 1,
               "this is the object that is being built right now.",
               "The parent class", "The object being created", "The main method", "The last object made"),
            mc("A class has no constructor written. What happens?", M, 1,
               "Java quietly adds a default constructor that takes no arguments.",
               "Compile error", "Java adds a default no-argument constructor", "Objects cannot be created", "Fields become random"),
            mc("What prints?\n   class P {\n       int x;\n       P(int x) { x = x; }\n   }\n   System.out.println(new P(7).x);", H, 1,
               "x = x just assigns the parameter to itself. The field stays 0. You need this.x = x.",
               "7", "0", "null", "Compile error"));

        level(m, 12, "Encapsulation Estate", "Encapsulation", H,
            mc("Which modifier hides a field from other classes?", E, 1, "private means only this class can touch it.",
               "public", "private", "static", "final"),
            tf("Getters and setters let other classes use private fields in a controlled way.", E, true,
               "The class decides how its data can be read or changed."),
            mc("Why make fields private?", M, 1, "It protects the data so it only changes in ways the class allows.",
               "To make the program faster", "To protect data and control how it changes", "So they cannot be printed",
               "Because Java requires it"),
            mc("Which is a proper getter for  private int score ?", M, 1,
               "A getter returns the value and has the matching type.",
               "public void getScore() { return score; }", "public int getScore() { return score; }",
               "private int getScore() { score; }", "int get(score);"),
            mc("A setter should refuse negative scores. Which body does that?", H, 1,
               "The if check only lets non-negative values through.",
               "score = value;", "if (value >= 0) score = value;", "if (value < 0) score = value;", "score == value;"));

        level(m, 13, "Inheritance Isle", "Inheritance", H,
            mc("Which keyword makes a class inherit from another?", E, 1, "class Cat extends Animal.",
               "implements", "extends", "inherits", "super"),
            tf("A subclass can use the non-private methods of its parent class.", E, true,
               "Inheritance passes down the parent's members."),
            mc("What does super(...) do in a subclass constructor?", M, 0, "It runs the parent class constructor first.",
               "Calls the parent class constructor", "Creates a copy of the class", "Ends the program", "Imports a class"),
            mc("Class Cat extends Animal. Which statement is true?", M, 1, "Inheritance is an \"is-a\" relationship.",
               "An Animal is a Cat", "A Cat is an Animal", "They are unrelated", "Cat cannot add its own methods"),
            mc("How many classes can a Java class extend directly?", H, 0,
               "Java classes have single inheritance. (Interfaces are how you mix in more.)",
               "One", "Two", "As many as needed", "None"));

        level(m, 14, "Polymorphism Peak", "Polymorphism", H,
            mc("Which annotation marks a method that overrides the parent's?", E, 0,
               "@Override makes the compiler check that you really override something.",
               "@Override", "@Replace", "@Super", "@New"),
            tf("Overriding means a subclass gives its own version of a parent method.", E, true,
               "Same name, same parameters, new behavior."),
            mc("Animal a = new Dog();  a.sound();   Which sound() runs?", M, 1,
               "Java picks the method of the real object, a Dog, at run time.",
               "Animal's version", "Dog's version", "Neither", "Compile error"),
            mc("Same method name but DIFFERENT parameters in one class is called:", M, 1,
               "That is overloading. Overriding keeps the same parameters.",
               "Overriding", "Overloading", "Inheritance", "Encapsulation"),
            mc("class A { String who() { return \"A\"; } }\nclass B extends A { String who() { return \"B\"; } }\n"
               + "A x = new B();\nSystem.out.println(x.who());", H, 1,
               "x holds a B object, so B's who() runs.", "A", "B", "AB", "Compile error"));

        level(m, 15, "Abstract Abbey", "Abstract classes and interfaces", H,
            mc("Can you create an object directly from an abstract class?", E, 1,
               "Abstract classes are incomplete. Only a concrete subclass can be built.",
               "Yes, always", "No, only from a subclass", "Only inside main", "Only if it has fields"),
            tf("An interface lists methods that implementing classes must provide.", E, true,
               "An interface is a promise of behavior."),
            mc("Which keyword does a class use to adopt an interface?", M, 1, "class Dog implements Pet.",
               "extends", "implements", "uses", "inherits"),
            mc("What is an abstract method?", M, 1, "It has a signature but no body. Subclasses fill it in.",
               "A method with no name", "A method declared without a body", "A private method", "A static method"),
            mc("Which declaration is allowed in Java?", H, 1,
               "A class can implement many interfaces but extend only one class.",
               "class A extends B, C", "class A implements X, Y", "class A implements B extends C", "class A extends Object, X"));

        level(m, 16, "Exception Keep", "Exception handling", H,
            mc("Which block holds the code that might fail?", E, 1, "Risky code goes inside try.",
               "catch", "try", "finally", "throw"),
            tf("A catch block runs when an exception is thrown inside the try block.", E, true,
               "catch handles the problem so the program does not crash."),
            mc("What prints?\n   try {\n       int x = 5 / 0;\n   } catch (ArithmeticException e) {\n       System.out.println(\"Oops\");\n   }",
               M, 0, "Dividing an int by zero throws ArithmeticException, so the catch prints Oops.",
               "Oops", "0", "Nothing", "The program crashes"),
            mc("The finally block runs...", M, 2, "finally is for clean-up that must always happen.",
               "Only if no exception happens", "Only if an exception happens", "Whether or not an exception happens", "Never"),
            mc("What prints?\n   try {\n       System.out.print(\"A\");\n       throw new RuntimeException();\n"
               + "   } catch (RuntimeException e) {\n       System.out.print(\"B\");\n   } finally {\n       System.out.print(\"C\");\n   }",
               H, 2, "A prints, the exception jumps to catch (B), then finally always runs (C).",
               "AB", "AC", "ABC", "BC"));

        // ================================================================ MAP 2: levels 17 - 26

        level(m, 17, "ArrayList Alps", "ArrayList", M,
            mc("Which class gives you a list that can grow and shrink?", E, 1, "ArrayList resizes itself.",
               "Array", "ArrayList", "ListArray", "Vector3"),
            tf("An ArrayList can grow as you add items to it.", E, true, "Unlike a plain array, its size is not fixed."),
            mc("How do you add \"x\" to an ArrayList<String> named list?", M, 1, "add() puts an item at the end.",
               "list.push(\"x\");", "list.add(\"x\");", "list.append(\"x\");", "list[\"x\"];"),
            mc("list holds [4, 7, 9]. What is list.get(1)?", M, 1, "Index 0 is 4, index 1 is 7.", "4", "7", "9", "1"),
            mc("list is an ArrayList<Integer> holding [1, 2, 3]. After  list.remove(0)  what is list?", H, 1,
               "remove(0) removes the item at index 0, which is the 1.",
               "[1, 2]", "[2, 3]", "[1, 3]", "[0, 2, 3]"));

        level(m, 18, "Map Marsh", "HashMap", M,
            mc("A HashMap stores its data as...", E, 0, "Each entry is a key with a value.",
               "Key-value pairs", "Only numbers", "Sorted letters", "Rows and columns"),
            tf("Each key in a HashMap is unique.", E, true, "Putting the same key again replaces the old value."),
            mc("Which call stores 5 under the key \"gold\" in Map<String, Integer> m?", M, 1, "put(key, value) saves an entry.",
               "m.add(\"gold\", 5);", "m.put(\"gold\", 5);", "m.set(5, \"gold\");", "m[\"gold\"] = 5;"),
            mc("m.get(\"silver\") when \"silver\" was never added gives:", M, 1, "A missing key gives null.",
               "0", "null", "an empty String", "an exception"),
            mc("What prints?\n   Map<String, Integer> m = new HashMap<>();\n   m.put(\"a\", 1);\n   m.put(\"a\", 2);\n"
               + "   System.out.println(m.size() + \" \" + m.get(\"a\"));", H, 1,
               "The second put replaces the first, so there is 1 entry and its value is 2.", "2 1", "1 2", "2 2", "1 1"));

        level(m, 19, "Static Station", "static and final", H,
            mc("Which keyword makes a member belong to the class instead of each object?", E, 1,
               "static members are shared by every object.", "final", "static", "public", "shared"),
            tf("A final variable cannot be changed after it is given a value.", E, true, "final means constant."),
            mc("How do you call the static method help() of class Tool?", M, 1, "Use the class name.",
               "new Tool().help;", "Tool.help();", "help.Tool();", "Tool->help();"),
            mc("What prints?\n   class C { static int n = 0; C() { n++; } }\n   new C(); new C(); new C();\n   System.out.println(C.n);",
               M, 2, "n is shared, and the constructor ran 3 times.", "0", "1", "3", "Error"),
            mc("Which line declares a constant?", H, 0, "Constants are usually public static final.",
               "public static final double PI = 3.14;", "static double PI;", "final PI = 3.14;", "const double PI = 3.14;"));

        level(m, 20, "Recursion Ridge", "Recursion", H,
            mc("A recursive method is one that...", E, 0, "It solves a problem by calling itself on a smaller one.",
               "Calls itself", "Has no parameters", "Never returns", "Only uses loops"),
            tf("Every recursive method needs a base case to stop.", E, true, "Without it the calls never end."),
            mc("What does sum(3) return?\n   static int sum(int n) {\n       if (n == 0) return 0;\n       return n + sum(n - 1);\n   }",
               M, 1, "3 + 2 + 1 + 0 = 6.", "3", "6", "0", "9"),
            mc("What happens when a recursive method has no base case?", M, 1,
               "The calls pile up until Java throws StackOverflowError.",
               "It returns 0", "StackOverflowError", "It prints nothing", "Compile error"),
            mc("What does f(5) return?\n   static int f(int n) {\n       if (n <= 2) return 1;\n       return f(n - 1) + f(n - 2);\n   }",
               H, 1, "This is the Fibonacci sequence: 1, 1, 2, 3, 5.", "3", "5", "8", "10"));

        level(m, 21, "Grid Grotto", "2D arrays", H,
            mc("Which line makes a 2D int array with 3 rows and 4 columns?", E, 1, "new int[3][4] allocates the grid.",
               "int[3][4] a;", "int[][] a = new int[3][4];", "int a = [3][4];", "int[] a = new int[3,4];"),
            tf("In a 2D array, the first index usually picks the row.", E, true, "g[row][column]."),
            mc("int[][] g = {{1, 2}, {3, 4}};   What is g[1][0]?", M, 2, "Row 1 is {3, 4}, and its item 0 is 3.",
               "1", "2", "3", "4"),
            mc("How many items does  new int[2][5]  hold?", M, 1, "2 rows * 5 columns = 10.", "7", "10", "25", "2"),
            mc("What prints?\n   int[][] g = {{1, 2, 3}, {4, 5, 6}};\n   int s = 0;\n   for (int i = 0; i < 2; i++)\n"
               + "       s += g[i][i];\n   System.out.println(s);", H, 1,
               "It adds g[0][0] = 1 and g[1][1] = 5.", "5", "6", "7", "15"));

        level(m, 22, "File Fortress", "Files and saving", H,
            mc("Which Java class represents a file or folder path?", E, 1, "java.io.File.",
               "Path3", "File", "Folder", "Doc"),
            tf("Reading a file can throw an IOException.", E, true, "The file may be missing or unreadable, so Java makes you handle it."),
            mc("Which statement closes a resource for you automatically?", M, 0, "try-with-resources closes it when the block ends.",
               "try-with-resources", "catch-all", "finally-only", "close-me"),
            mc("To save an object with serialization, its class must implement:", M, 1, "Serializable marks a class as saveable.",
               "Comparable", "Serializable", "Runnable", "Cloneable"),
            mc("Which kind of field is NOT saved by serialization?", H, 1, "transient tells Java to skip a field.",
               "A public field", "A field marked transient", "A String field", "A final field"));

        level(m, 23, "Override Orchard", "Object methods and super", H,
            mc("Which method gives an object its printable text?", E, 1, "println calls toString() for you.",
               "print()", "toString()", "text()", "show()"),
            tf("Every class in Java inherits from the Object class.", E, true, "That is why every object has toString() and equals()."),
            mc("Which call checks whether two Strings contain the same text?", M, 1, "equals() compares the content.",
               "a = b", "a.equals(b)", "a.same(b)", "a.compare(b)"),
            mc("Inside a subclass, how do you call the parent's version of show()?", M, 1, "super.show() reaches the parent.",
               "this.show();", "super.show();", "parent.show();", "base.show();"),
            mc("Which signature correctly overrides toString()?", H, 0, "It must be public, return String and take no parameters.",
               "public String toString()", "public void toString()", "private String toString()", "public String toString(int x)"));

        level(m, 24, "Enum Enclave", "Enums", H,
            mc("Which keyword defines a fixed set of named constants?", E, 1, "enum Color { RED, GREEN }.",
               "const", "enum", "set", "fixed"),
            tf("Enum constants are usually written in UPPER_CASE.", E, true, "Like other constants."),
            mc("enum Color { RED, GREEN }   How do you use RED?", M, 0, "Write the enum name, a dot, then the constant.",
               "Color.RED", "Color(RED)", "RED.Color", "new Color.RED"),
            mc("What does Color.values() return?", M, 1, "An array holding every constant in order.",
               "The first constant", "An array of all the constants", "The number of constants", "A String"),
            mc("Which statement about enums is true?", H, 0, "Enums are special classes. They can have fields, constructors and methods.",
               "An enum can have fields, constructors and methods", "An enum cannot have methods",
               "An enum must be created with new", "An enum can extend another class"));

        level(m, 25, "Generics Gorge", "Generics and wrappers", H,
            mc("Which is the wrapper class of int?", E, 1, "Integer wraps an int in an object.",
               "Int", "Integer", "Number", "Digit"),
            tf("ArrayList<int> is a valid declaration in Java.", E, false, "Generics need an object type: ArrayList<Integer>."),
            mc("What does <String> in ArrayList<String> tell Java?", M, 0, "The list may only hold Strings.",
               "The list only holds Strings", "The list has 6 items", "The list is sorted", "The list is empty"),
            mc("What is autoboxing?", M, 1, "Java converts between int and Integer for you.",
               "Putting code in a box", "Automatic conversion between int and Integer", "A kind of loop", "Copying an array"),
            mc("Which reliably compares two Integer objects by value?", H, 1,
               "== compares references. equals() compares the numbers.", "a == b", "a.equals(b)", "a = b", "a.same(b)"));

        level(m, 26, "Boss Tower", "OOP review", H,
            mc("Which OOP idea hides data behind methods?", E, 1, "Encapsulation keeps the details private.",
               "Polymorphism", "Encapsulation", "Recursion", "Casting"),
            tf("Abstraction means showing only the essential features.", E, true, "Users of a class do not need every detail."),
            mc("Which idea lets one call behave differently for different object types?", M, 2, "That is polymorphism.",
               "Encapsulation", "Overloading only", "Polymorphism", "Serialization"),
            mc("Which keyword stops a class from being extended?", M, 1, "A final class cannot have subclasses.",
               "abstract", "final", "static", "private"),
            mc("What prints?\n   abstract class S {\n       abstract String n();\n       public String toString() { return \"S:\" + n(); }\n   }\n"
               + "   class T extends S { String n() { return \"T\"; } }\n   System.out.println(new T());", H, 1,
               "println calls toString(), which calls T's n(), giving S:T.", "T", "S:T", "S:n()", "Compile error"));
    }
}
