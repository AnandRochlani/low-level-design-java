package com.lldc.oop.access;

/**
 * One class, four visibility levels, so the other package can prove what it
 * can and cannot reach.
 */
public class Meter {

    public    int publicReading    = 11;
    protected int protectedReading = 22;
              int packageReading   = 33;   // no modifier == package-private
    private   int privateReading   = 44;

    public    String publicPing()    { return "public"; }
    protected String protectedPing() { return "protected"; }
              String packagePing()   { return "package-private"; }
    private   String privatePing()   { return "private"; }

    /** Inside the class every one of them is visible. */
    public String selfCheck() {
        return "inside Meter: " + publicReading + "/" + protectedReading
             + "/" + packageReading + "/" + privateReading
             + "  and " + publicPing() + "," + protectedPing()
             + "," + packagePing() + "," + privatePing();
    }
}
