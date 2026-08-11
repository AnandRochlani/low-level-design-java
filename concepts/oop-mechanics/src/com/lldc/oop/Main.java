package com.lldc.oop;

import com.lldc.oop.billing.AccessDemo;
import com.lldc.oop.contract.ContractDemo;
import com.lldc.oop.diamond.DiamondDemo;
import com.lldc.oop.dispatch.DispatchDemo;
import com.lldc.oop.init.InitDemo;
import com.lldc.oop.overload.OverloadDemo;

/**
 * Companion project for the S2 Beginner Depth Pack (lessons 9a, 10a, 11a, 11b, 12a).
 * Every number printed below is produced by the code in this project.
 */
public final class Main {

    private Main() { }

    public static void main(String[] args) {
        banner("A. OVERLOADING - the compiler chooses (lesson 12a)");
        OverloadDemo.run();

        banner("B. OVERRIDING - the object chooses (lesson 12a)");
        DispatchDemo.run();

        banner("C. INTERFACE vs ABSTRACT CLASS (lesson 10a)");
        ContractDemo.run();

        banner("D. FIVE SHAPES OF INHERITANCE + THE DIAMOND (lesson 11a)");
        DiamondDemo.run();

        banner("E. ACCESS MODIFIERS ACROSS PACKAGES (lesson 9a)");
        AccessDemo.run();

        banner("F. INITIALIZATION ORDER (lesson 11b)");
        InitDemo.run();
    }

    private static void banner(String title) {
        System.out.println();
        System.out.println("---------- " + title + " ----------");
    }
}
