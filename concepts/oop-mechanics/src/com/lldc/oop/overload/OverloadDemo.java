package com.lldc.oop.overload;

import java.util.ArrayList;
import java.util.List;

/**
 * Overload resolution: the compiler picks the method, using the STATIC types
 * of the arguments, in three phases.
 *
 *   phase 1  widening only        (no boxing, no varargs)
 *   phase 2  widening + boxing    (still no varargs)
 *   phase 3  varargs allowed
 *
 * Each "Round" below removes one candidate so you can watch the winner move.
 */
public final class OverloadDemo {

    private OverloadDemo() { }

    /** All four candidates present. */
    static final class Round1 {
        static String fare(int p)     { return "fare(int)"; }
        static String fare(long p)    { return "fare(long)"; }
        static String fare(Integer p) { return "fare(Integer)"; }
        static String fare(int... p)  { return "fare(int...)"; }
    }

    /** fare(int) deleted. */
    static final class Round2 {
        static String fare(long p)    { return "fare(long)"; }
        static String fare(Integer p) { return "fare(Integer)"; }
        static String fare(int... p)  { return "fare(int...)"; }
    }

    /** fare(int) and fare(long) deleted. */
    static final class Round3 {
        static String fare(Integer p) { return "fare(Integer)"; }
        static String fare(int... p)  { return "fare(int...)"; }
    }

    /** Only varargs left. */
    static final class Round4 {
        static String fare(int... p)  { return "fare(int...)"; }
    }

    // --- overloading is decided by the STATIC type of the argument ---
    static String describe(Object o) { return "describe(Object)"; }
    static String describe(String s) { return "describe(String)"; }

    public static void run() {
        System.out.println("== 1. same call, four candidates, one winner ==");
        System.out.println("  fare(5) with int/long/Integer/int...  -> " + Round1.fare(5));
        System.out.println("  fare(5) with     long/Integer/int...  -> " + Round2.fare(5));
        System.out.println("  fare(5) with          Integer/int...  -> " + Round3.fare(5));
        System.out.println("  fare(5) with                  int...  -> " + Round4.fare(5));

        System.out.println("== 2. the argument's declared type is what counts ==");
        short coins = 5;
        long paise = 5L;
        System.out.println("  fare(coins)  coins is short  -> " + Round1.fare(coins));
        System.out.println("  fare(paise)  paise is long   -> " + Round1.fare(paise));
        System.out.println("  fare(1,2,3)  three arguments -> " + Round1.fare(1, 2, 3));
        Integer boxed = 5;
        System.out.println("  fare(boxed)  boxed is Integer-> " + Round1.fare(boxed));

        System.out.println("== 3. the trap: static type wins, even when it is wrong ==");
        String plate = "MH12-AB-0007";
        Object same = plate;
        System.out.println("  describe(plate)  declared String -> " + describe(plate));
        System.out.println("  describe(same)   declared Object -> " + describe(same));
        System.out.println("  runtime class of both            -> " + same.getClass().getSimpleName());

        System.out.println("== 4. the same trap, inside the JDK ==");
        List<Integer> ids = new ArrayList<>(List.of(10, 20, 30));
        ids.remove(1);
        System.out.println("  after ids.remove(1)                   -> " + ids);
        ids.remove(Integer.valueOf(30));
        System.out.println("  after ids.remove(Integer.valueOf(30)) -> " + ids);
    }
}
